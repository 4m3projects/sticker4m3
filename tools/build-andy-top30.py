#!/usr/bin/env python3
"""Build a curated WhatsApp pack with motion-compensated in-between frames."""
import argparse
from concurrent.futures import ProcessPoolExecutor
from io import BytesIO
import json
from pathlib import Path
import math
from zipfile import ZipFile, ZIP_STORED

import cv2
import numpy as np
from PIL import Image, ImageSequence

# Everyday reactions drawn from the existing 68 approved poses, not WhatsApp usage statistics.
TOP = (7,19,24,11,8,41,5,16,23,20,45,13,22,25,26,34,4,14,30,27,6,9,29,18,35,10,12,42,44,57)
SIZE = 512
FLOW_SIZE = 256
LIMIT = 500_000
cv2.setNumThreads(1)
GRID = np.dstack(np.meshgrid(np.arange(SIZE,dtype=np.float32),np.arange(SIZE,dtype=np.float32)))

def gray(frame):
    # Work against a neutral backdrop, while keeping alpha in the final warp.
    g = cv2.cvtColor(frame, cv2.COLOR_RGBA2GRAY).astype(np.float32)
    a = frame[:,:,3].astype(np.float32)/255
    return cv2.resize((g*a+64*(1-a)).astype(np.uint8),(FLOW_SIZE,FLOW_SIZE),interpolation=cv2.INTER_AREA)

def remap(a, coords):
    return cv2.remap(a, coords, None, cv2.INTER_LINEAR, borderMode=cv2.BORDER_CONSTANT)

def motion(a,b):
    if np.array_equal(a,b):
        return None
    am = cv2.cvtColor(a, cv2.COLOR_RGBA2GRAY)
    bm = cv2.cvtColor(b, cv2.COLOR_RGBA2GRAY)
    union = np.maximum(a[:,:,3], b[:,:,3])>55
    # Leave deliberate cuts / drastically different poses alone rather than invent a face.
    if not union.any() or float(np.mean(np.abs(am.astype(np.float32)-bm)[union]))>72:
        return None
    dis = cv2.DISOpticalFlow_create(cv2.DISOPTICAL_FLOW_PRESET_MEDIUM)
    ga,gb=gray(a),gray(b)
    def flow(x,y):
        f=dis.calc(x,y,None)
        return cv2.resize(f,(SIZE,SIZE),interpolation=cv2.INTER_LINEAR)*(SIZE/FLOW_SIZE)
    return flow(ga,gb),flow(gb,ga)

def tween(a,b,flow,t):
    f,g=flow
    # Pull each moving part towards its matched position, rather than dissolving syllables or poses.
    aa=GRID-f*t
    bb=GRID-g*(1-t)
    aa=GRID-remap(f,aa)*t
    bb=GRID-remap(g,bb)*(1-t)
    wa=remap(a,aa)
    wb=remap(b,bb)
    fa=remap(f,aa)
    gb=remap(g,bb)
    error=np.sqrt(np.sum((fa+gb)**2,axis=2))
    disagreement=np.mean(np.abs(wa-wb),axis=2)
    trust=1/(1+0.006*error**2+0.0007*disagreement**2)
    # Favor the nearer source in disoccluded/inconsistent regions to avoid double outlines.
    near=round(t>=0.5)
    extra=np.clip((1-trust)*0.88,0,.88)
    weights=(t*(1-extra)+near*extra)[:,:,None]
    p=wa+(wb-wa)*weights
    alpha=p[:,:,3:4]
    rgb=np.zeros_like(p[:,:,:3])
    np.divide(p[:,:,:3]*255,alpha,out=rgb,where=alpha>2)
    out=np.concatenate((rgb,alpha),axis=2)
    return Image.fromarray(np.rint(np.clip(out,0,255)).astype(np.uint8))

def encode(images,durations,step,q):
    b=BytesIO()
    images[0].save(b,format='WEBP',save_all=True,append_images=images[1:],duration=durations,
                   loop=0,quality=q,alpha_quality=100,method=3,minimize_size=True)
    return b.getvalue()

def frames_of(path):
    with Image.open(path) as im:
        assert im.size==(SIZE,SIZE) and im.is_animated
        items=[(f.convert('RGBA'),round(f.info['duration'])) for f in ImageSequence.Iterator(im)]
    return zip(*items)

def build(job):
    path,out,n=job
    frames,durations=frames_of(path)
    arrays=[np.array(im) for im in frames]
    premul=[a.astype(np.float32) for a in arrays]
    for a in premul:a[:,:,:3]*=a[:,:,3:4]/255
    flows=[motion(a,arrays[(i+1)%len(arrays)]) for i,a in enumerate(arrays)]
    source=sum(durations)
    def create(step):
        seq,ds=[],[]
        for i,(frame,ms) in enumerate(zip(frames,durations)):
            seconds=min(ms,345)
            # Preserve long holds. Small, frequent intervals only apply during actual motion.
            steps=max(1,math.ceil(seconds/step)) if flows[i] is not None else 1
            hold=ms-seconds
            j=(i+1)%len(frames)
            for k in range(steps):
                seq.append(frame if k==0 else tween(premul[i],premul[j],flows[i],k/steps))
                ds.append(round((k+1)*seconds/steps)-round(k*seconds/steps)+(hold if k==0 else 0))
        return seq,ds
    chosen=None
    for step,qs in [(70,(78,65,58)),(90,(76,64,55)),(115,(73,60,48))]:
        images,ds=create(step)
        for q in qs:
            data=encode(images,ds,step,q)
            if len(data)<=LIMIT:
                chosen=(data,step,q);break
        if chosen:break
    if not chosen:raise ValueError(f'{path.name}: cannot encode under 500 KB')
    data,step,q=chosen
    with Image.open(BytesIO(data)) as im:
        frames_out=im.n_frames
        assert im.is_animated and im.size==(SIZE,SIZE) and im.info.get('loop')==0
        total=0
        for f in ImageSequence.Iterator(im):
            f.load()
            ms=f.info['duration'];assert ms>=8
            total+=ms
            assert f.convert('RGBA').getchannel('A').getextrema()[0]==0
        assert total==source and total<=10000
    target=out/f'{n:02d}-{path.stem}.webp'
    target.write_bytes(data)
    return {'nr':int(path.stem.split('-')[-1]),'file':target.name,'source_frames':len(frames),'frames':frames_out,'duration_ms':source,'bytes':len(data),'interpolated_intervals':sum(f is not None for f in flows),'quality':q,'target_step_ms':step}

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repo',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--jobs',type=int,default=3)
    args=parser.parse_args()
    args.out.mkdir(parents=True,exist_ok=True)
    source=args.repo/'stickers'/'andy'
    catalog={m['nr']:m for m in json.loads((source/'catalog.json').read_text(encoding='utf-8'))}
    args_=[(source/'animated'/f'andy-{nr:02d}.png',args.out,n) for n,nr in enumerate(TOP,1)]
    with ProcessPoolExecutor(max_workers=args.jobs) as ex: data=list(ex.map(build,args_))
    for row in data:
        row.update(emoji=catalog[row['nr']]['emoji'],title=catalog[row['nr']]['title'])
        print(row['file'],row['source_frames'],row['frames'],row['bytes'])
    assert len({row['nr'] for row in data})==30
    assert all(r['frames']>r['source_frames'] for r in data)
    (args.out/'catalog.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    with Image.open(source/'animated'/'andy-06.png') as im:
        tray=BytesIO()
        im.convert('RGBA').resize((96,96),Image.Resampling.LANCZOS).save(tray,format='PNG',optimize=True)
    with ZipFile(args.out/'andy-top-30.wastickers','w',compression=ZIP_STORED) as z:
        z.writestr('title.txt','Andy 4M3 · Top 30')
        z.writestr('author.txt','Sticker4M3')
        z.writestr('cover.png',tray.getvalue())
        for row in data:z.write(args.out/row['file'],row['file'])
    with ZipFile(args.out/'andy-top-30.wastickers') as z:
        assert z.testzip() is None and len(z.namelist())==33

if __name__=='__main__':main()
