#!/usr/bin/env python3
"""Build the Android index from validated packages already in the Pages output."""
import argparse
from hashlib import sha256
from io import BytesIO
import json
from pathlib import Path
import re
from zipfile import ZipFile

from PIL import Image, ImageSequence


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def need(ok, what):
    if not ok:
        raise ValueError(what)


def check_images(package, names):
    with ZipFile(package) as z:
        files = z.infolist()
        need(len(files) == len(names) + 3 and set(z.namelist()) == set(names) | {"title.txt", "author.txt", "cover.png"},
             f"{package}: ZIP entries differ from the sticker list")
        for entry in files:
            name = entry.filename
            cover = name == "cover.png"
            if name in ("title.txt", "author.txt"):
                need(0 < entry.file_size <= 2048, name)
                continue
            need(0 < entry.file_size <= (50000 if cover else 500000), f"{name}: file size")
            with Image.open(BytesIO(z.read(entry))) as im:
                need(im.format == ("PNG" if cover else "WEBP"), f"{name}: image format")
                need(im.size == ((96, 96) if cover else (512, 512)), f"{name}: image dimensions")
                need(getattr(im, "is_animated", False) != cover, f"{name}: animation")
                if not cover:
                    duration = 0
                    for frame in ImageSequence.Iterator(im):
                        frame.load()
                        ms = frame.info["duration"]
                        need(ms >= 8, f"{name}: frame duration")
                        duration += ms
                    need(0 < duration <= 10000, f"{name}: loop duration")


def generate(repo, site):
    base = site / "stickers/whatsapp"
    specs = read(repo / "android/packs.json")
    andy = {x["nr"]: x for x in read(repo / "stickers/andy/catalog.json")}
    need(len(specs) <= 10, "WhatsApp allows up to ten packs per app")
    packs = []
    ids = set()
    for spec in specs:
        pid, name, ver, path = (spec[k] for k in ("id", "name", "version", "archive"))
        need(re.fullmatch(r"[a-z0-9][a-z0-9-]{0,62}", pid) and pid not in ids, f"{pid}: package ID")
        ids.add(pid)
        need(name.strip() and len(name) <= 90 and type(ver) is int and 1 <= ver <= 2147483647, f"{pid}: metadata")
        need(re.fullmatch(r"(?:[a-z0-9][a-z0-9-]*/){0,4}[a-z0-9][a-z0-9-]*\.wastickers", path), f"{pid}: archive path")
        if "andyRange" in spec:
            a, b = spec["andyRange"]
            rows = [dict(andy[n], file=f"{i:02d}-andy-{n:02d}.webp") for i, n in enumerate(range(a, b + 1), 1)]
        elif spec.get("metadata") == "top30":
            rows = read(base / "top30/catalog.json")
        else:
            rows = spec["stickers"]
        rows = [{k: row[k] for k in ("file", "emoji", "title")} for row in rows]
        files = [x["file"] for x in rows]
        need(3 <= len(files) <= 30 and len(set(files)) == len(files), f"{pid}: expected 3–30 unique stickers")
        for row in rows:
            need(re.fullmatch(r"[a-z0-9][a-z0-9_-]{0,70}\.webp", row["file"]), f"{pid}: sticker path")
            need(row["emoji"].strip() and len(row["emoji"].encode("utf-16-le")) <= 48 and "," not in row["emoji"],
                 f"{pid}: emoji")
            need(row["title"].strip() and len(row["title"].encode("utf-16-le")) <= 200, f"{pid}: sticker title")
        package = base / path
        check_images(package, files)
        data = package.read_bytes()
        need(0 < len(data) <= 16000000, f"{pid}: archive size")
        packs.append(dict(id=pid, name=name, version=ver, archive=path, sha256=sha256(data).hexdigest(),
                          bytes=len(data), stickers=rows))
    out = base / "app"
    out.mkdir(parents=True, exist_ok=True)
    (out / "catalog-v1.json").write_text(json.dumps(dict(schema=1, packs=packs), ensure_ascii=False, indent=2) + "\n",
                                         encoding="utf-8")
    print(f"Android catalog: {len(packs)} packs, {sum(len(p['stickers']) for p in packs)} stickers")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path("."))
    parser.add_argument("--site", type=Path, required=True)
    args = parser.parse_args()
    generate(args.repo, args.site)
