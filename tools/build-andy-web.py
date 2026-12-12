#!/usr/bin/env python3
"""Build transparent, motion-interpolated web stickers from the canonical Andy APNGs.

Requires Pillow, NumPy, SciPy and opencv-python-headless.
Usage: python tools/build-andy-web.py stickers/andy/animated stickers/andy/web
"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageOps, ImageSequence
from scipy.ndimage import map_coordinates
import cv2

cv2.setNumThreads(1)
IDS = ('06','49','12','04')
SIZE=256
def gray(a):
    # Put the transparent silhouette onto a light neutral background.
    return a[:,:,:3]@np.array([.299,.587,.114], np.float32)+.80*(1-a[:,:,3])
def warp(ch,v, k=1):
    y,x=np.indices(v.shape[:2],dtype=np.float32)
    return map_coordinates(ch,[y+k*v[:,:,1],x+k*v[:,:,0]],order=1, mode='constant',cval=0,prefilter=False)
def flow(a,b):
    a0,b0=gray(a),gray(b)
    opt=cv2.DISOpticalFlow_create(cv2.DISOPTICAL_FLOW_PRESET_MEDIUM)
    opt.setUseSpatialPropagation(True)
    return opt.calc(np.uint8(a0*255),np.uint8(b0*255),None)
def prep(a):
    p=np.asarray(a.convert('RGBA').resize((SIZE,SIZE),Image.Resampling.LANCZOS),np.float32)/255
    p[:,:,:3]*=p[:,:,3:4]
    return p
def unprep(p):
    p=np.array(p,copy=True)
    p[:,:,:3]=np.divide(p[:,:,:3],p[:,:,3:4],out=np.zeros_like(p[:,:,:3]),where=p[:,:,3:4]>.001)
    return Image.fromarray(np.uint8(np.clip(p,0,1)*255+.5),'RGBA')
def interp(a,b,t,f,g):
    af=np.stack([warp(a[:,:,i],f,-t) for i in range(4)],axis=2)
    bf=np.stack([warp(b[:,:,i],g,-(1-t)) for i in range(4)],axis=2)
    # Blend transparent edges in premultiplied space, avoiding dark or light halos.
    return unprep((1-t)*af+t*bf)
def build(source,path):
    with Image.open(source) as image:
        source_frames=[(prep(frame),round(frame.info['duration'])) for frame in ImageSequence.Iterator(image)]
    frames,times=[],[]
    for i,(a,ms) in enumerate(source_frames):
        b,_=source_frames[(i+1)%len(source_frames)]
        f,g=flow(a,b),flow(b,a)
        count=round(ms/48)
        for j in range(count):
            frames.append(unprep(a) if not j else interp(a,b,j/count,f,g))
            times.append(round(ms*(j+1)/count)-round(ms*j/count))
    path.parent.mkdir(parents=True,exist_ok=True)
    frames[0].save(path,save_all=True,append_images=frames[1:],duration=times,
                   loop=0,quality=70,alpha_quality=81,method=5)
    print(path, len(frames),sum(times),path.stat().st_size,flush=True)
if __name__=='__main__':
    source,dest=map(Path,sys.argv[1:])
    for id in IDS:
        build(source/f'andy-{id}.png',dest/f'andy-{id}.webp')
