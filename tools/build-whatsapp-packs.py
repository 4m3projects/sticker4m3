#!/usr/bin/env python3
"""Build .wastickers archives for a compatible third-party mobile importer."""
import argparse
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile, ZIP_STORED
from PIL import Image, ImageSequence

def check_image(path):
    if path.stat().st_size > 500000:
        raise ValueError(f"{path}: exceeds 500 KB")
    with Image.open(path) as im:
        if im.format != 'WEBP' or im.size != (512, 512) or not im.is_animated:
            raise ValueError(f"{path}: not a 512 × 512 animated WebP")
        duration = 0
        for frame in ImageSequence.Iterator(im):
            frame.load()
            ms = frame.info['duration']
            if ms < 8:
                raise ValueError(f"{path}: frame duration <8 ms")
            if frame.convert('RGBA').getchannel('A').getextrema()[0] != 0:
                raise ValueError(f"{path}: transparency missing")
            duration += ms
        if not 0 < duration <= 10000:
            raise ValueError(f"{path}: animation longer than 10 s")

def pack(file, title, sticker_files, cover=None):
    if not 3 <= len(sticker_files) <= 30 or len(set(sticker_files)) != len(sticker_files):
        raise ValueError(f"{file}: expected 3 to 30 unique stickers")
    for p in sticker_files:
        check_image(p)
    with Image.open(cover or sticker_files[0]) as im:
        tray = im.convert('RGBA').resize((96, 96), Image.Resampling.LANCZOS)
    png = BytesIO()
    tray.save(png, format='PNG', optimize=True)
    file.parent.mkdir(parents=True, exist_ok=True)
    with ZipFile(file, 'w', compression=ZIP_STORED) as z:
        z.writestr('title.txt', title)
        z.writestr('author.txt', 'Sticker4M3')
        z.writestr('cover.png', png.getvalue())
        for n, path in enumerate(sticker_files, 1):
            z.write(path, f'{n:02d}-{path.name}')
    with ZipFile(file) as z:
        if z.testzip() is not None or len(z.namelist()) != len(sticker_files) + 3:
            raise ValueError(f"{file}: incomplete package")
    print(f'{file.name}: {len(sticker_files)} animierte Sticker')

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--site', type=Path, required=True)
    args = parser.parse_args()
    base = args.site / 'stickers'
    wa = base / 'whatsapp'
    andy = wa / 'andy'
    cat = base / 'cat' / 'whatsapp'
    packs = wa / 'packs'
    for k, (start, end) in enumerate(((1, 30), (31, 60), (61, 68)), 1):
        pack(packs / f'andy-{k}.wastickers', f'Andy 4M3 · Teil {k}', [andy / f'andy-{n:02d}.webp' for n in range(start, end+1)], andy / 'andy-06.webp')
    pack(packs / 'cat-und-andy-start.wastickers', 'Cat & Andy 4M3', [cat / 'cat-winken.webp', cat / 'cat-filmklappe.webp', andy / 'andy-06.webp'])

if __name__ == '__main__':
    main()
