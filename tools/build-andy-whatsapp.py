#!/usr/bin/env python3
"""Generate the WhatsApp derivatives of the 68 checked-in Andy APNGs."""
import argparse
from concurrent.futures import ThreadPoolExecutor
import csv
from hashlib import sha1,sha256
from io import BytesIO,StringIO
import json
from pathlib import Path
from zipfile import ZipFile,ZipInfo

from PIL import Image,ImageSequence,features

SIZE=(512,512)
MAX_BYTES=500_000  # conservative interpretation of the official 500 KB
PACK_SIZE=17      # exact 68 motifs, 4 handy bundles, below WhatsApp's 30 limit

def export(repo, target, entry):
    nr=entry['nr']
    source=repo/'stickers'/'andy'/'animated'/f'andy-{nr:02}.png'
    raw=source.read_bytes()
    blob=sha1(f'blob {len(raw)}\0'.encode()+raw).hexdigest()
    if blob!=entry['sha'] or len(raw)!=entry['bytes']:
        raise ValueError(f'Original nicht im Katalogstand: {source.name}')
    with Image.open(BytesIO(raw)) as original:
        frames=[];durations=[]
        if original.size != SIZE:
            raise ValueError(f'{source.name}: Unerwartete Größe {original.size}')
        for f in ImageSequence.Iterator(original):
            f.load()
            frames.append(f.convert('RGBA'))
            durations.append(round(f.info['duration']))
    if sum(durations)>10_000 or min(durations)<8 or not 1<len(frames)==entry['frames'] or sum(durations)!=entry['durationMs']:
        raise ValueError(f'{source.name}: Ungültige Animationsdauer oder Frameanzahl')
    filename=f'andy-{nr:02}.webp'
    for lossless,quality in [(True,90),(False,90),(False,85),(False,75),(False,65),(False,55),(False,45)]:
        buffer=BytesIO()
        frames[0].save(buffer,format='WEBP',save_all=True,append_images=frames[1:],duration=durations,loop=0,lossless=lossless,quality=quality,method=6,alpha_quality=100,minimize_size=True)
        data=buffer.getvalue()
        if len(data)<=MAX_BYTES:
            break
    else:
        raise ValueError(f'{source.name}: {MAX_BYTES} Bytes nicht erreicht')
    with Image.open(BytesIO(data)) as decoded:
        if decoded.size!=SIZE or not decoded.is_animated or decoded.n_frames!=len(frames) or decoded.info['loop']!=0:
            raise ValueError(f'{filename}: Ungültige Animation')
        for idx,r in enumerate(ImageSequence.Iterator(decoded)):
            r.load()
            reference=frames[idx]
            if r.info['duration']!=durations[idx] or r.getchannel('A').tobytes()!=reference.getchannel('A').tobytes():
                raise ValueError(f'{filename}: Frame {idx} verändert Timing oder Transparenz')
            if lossless:
                ground=Image.new('RGBA',SIZE,'#f8f0da')
                if Image.alpha_composite(ground,r).tobytes()!=Image.alpha_composite(ground,reference).tobytes():
                    raise ValueError(f'{filename}: Frame {idx} verändert sichtbare Pixel')
    (target/filename).write_bytes(data)
    return dict(nr=nr,emoji=entry['emoji'],title=entry['title'],category=entry['category'],file=filename,bytes=len(data),frames=len(frames),durationMs=sum(durations),lossless=lossless,sha256=sha256(data).hexdigest())

def bundle(target, name, items):
    mapping=StringIO(newline='')
    writer=csv.writer(mapping,delimiter=';',lineterminator='\n')
    writer.writerow(['Nr','Emoji','Motiv','Datei'])
    for item in items:
        writer.writerow([item['nr'],item['emoji'],item['title'],item['file']])
    with ZipFile(target/name,'w') as archive:
        for item in items:
            fn=item['file']
            archive.writestr(ZipInfo(fn),(target/fn).read_bytes())
        archive.writestr(ZipInfo('emoji-zuordnung.csv'),mapping.getvalue().encode('utf-8-sig'))
        archive.writestr(ZipInfo('HINWEIS.txt'),(
            'Diese ZIP enthält Sticker-Dateien, kein direkt installierbares Stickerpaket.\n'
            'Zum Import ist ein Weg nötig, der animierte WebP-Sticker unterstützt.\n'
            'Die Bildnummern entsprechen den Motiven des Signal-Sets von Andy.\n'
        ).encode('utf-8'))

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repo',type=Path,default=Path.cwd(),help='Pfad zum Sticker4M3-Repository')
    parser.add_argument('--out',type=Path,required=True,help='Zielordner für WebP, Katalog und ZIPs')
    parser.add_argument('--jobs',type=int,default=4,help='Parallele WebP-Konvertierungen')
    args=parser.parse_args()
    if not features.check('webp'):
        raise RuntimeError('Pillow mit WebP-Unterstützung ist erforderlich')
    catalog=json.loads((args.repo/'stickers'/'andy'/'catalog.json').read_text(encoding='utf-8'))
    if [x['nr'] for x in catalog]!=list(range(1,69)):
        raise ValueError('Andy-Katalog muss genau die Originalmotive 1–68 führen')
    args.out.mkdir(parents=True,exist_ok=True)
    with ThreadPoolExecutor(max_workers=args.jobs) as pool:
        items=list(pool.map(lambda row:export(args.repo,args.out,row),catalog))
    (args.out/'catalog.json').write_text(json.dumps(items,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    bundle(args.out,'andy-whatsapp.zip',items)
    for start in range(0,len(items),PACK_SIZE):
        group=items[start:start+PACK_SIZE]
        bundle(args.out,f'andy-whatsapp-{group[0]["nr"]:02}-{group[-1]["nr"]:02}.zip',group)
    print(f'{len(items)} Dateien, davon {sum(item["lossless"] for item in items)} verlustfrei; '
        f'größte Datei {max(item["bytes"] for item in items)} Bytes')

if __name__=='__main__':
    main()
