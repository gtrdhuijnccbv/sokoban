# -*- coding: utf-8 -*-
"""把真实的 git log 图谱渲染成图片，作为答辩 PPT 版本管理页的证据。

用法：python _gen_git_evidence.py
输出：docs/evidence/git_log_graph.png
说明：内容直接取自 `git log --graph --oneline --all --decorate`，不手写、不改写。
"""
import os
import re
import subprocess
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "docs", "evidence", "git_log_graph.png")

CMD = ["git", "log", "--graph", "--oneline", "--all", "--decorate", "-14"]
raw = subprocess.run(CMD, cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout
lines = [ln.rstrip() for ln in raw.splitlines() if ln.strip()]

FONT = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 20)
SMALL = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 17)

BG = (250, 247, 240)
INK = (46, 42, 39)
MUTED = (122, 112, 102)
OCHRE = (180, 102, 56)
SAGE = (110, 139, 125)

W = 980
pad_x, pad_y, line_h = 24, 20, 31
H = pad_y * 2 + line_h * len(lines) + 4

img = Image.new("RGB", (W, H), BG)
d = ImageDraw.Draw(img)
d.rectangle([0, 0, W - 1, 3], fill=OCHRE)

PAT = re.compile(r"^([|*\\/\s]*)([0-9a-f]{7,40})(.*)$")
y = pad_y
max_x = W - pad_x
for ln in lines:
    m = PAT.match(ln)
    if not m:
        d.text((pad_x, y), ln, font=FONT, fill=INK)
        y += line_h
        continue
    graph, h, rest = m.group(1), m.group(2), m.group(3)
    x = pad_x
    d.text((x, y), graph, font=FONT, fill=SAGE)
    x += FONT.getlength(graph)
    d.text((x, y), h, font=FONT, fill=OCHRE)
    x += FONT.getlength(h)
    # 装饰（分支 / tag）用灰，提交说明用主色
    deco = ""
    if rest.strip().startswith("("):
        end = rest.find(")")
        if end > 0:
            deco, rest = rest[:end + 1], rest[end + 1:]
    if deco:
        d.text((x, y), deco, font=SMALL, fill=MUTED)
        x += SMALL.getlength(deco)
    room = max_x - x
    txt = rest
    while txt and FONT.getlength(txt) > room:
        txt = txt[:-1]
    if len(txt) < len(rest):
        txt = txt[:-1] + "…"
    d.text((x, y), txt, font=FONT, fill=INK)
    y += line_h

os.makedirs(os.path.dirname(OUT), exist_ok=True)
img.save(OUT)
print("saved", OUT, img.size, "lines", len(lines))
