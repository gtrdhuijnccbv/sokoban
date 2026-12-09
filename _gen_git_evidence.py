# -*- coding: utf-8 -*-
"""把真实的 git log 图谱渲染成图片，作为 PPT P9 版本管理证据。

用法：python _gen_git_evidence.py
输出：docs/evidence/git_log_graph.png
说明：图片内容直接取自 `git log --graph --oneline --all --decorate`，不手写、不改写。
"""
import os
import subprocess
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "docs", "evidence", "git_log_graph.png")

CMD = ["git", "log", "--graph", "--oneline", "--all", "--decorate", "-16"]
raw = subprocess.run(CMD, cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout
lines = [ln.rstrip() for ln in raw.splitlines() if ln.strip()]

# Consolas 不含中文字形（会渲染成方框），统一用微软雅黑保证中英混排可读
MONO = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 18)
CJK = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 17)

BG = (244, 239, 230)
INK = (46, 42, 39)
MUTED = (95, 94, 90)
OCHRE = (217, 131, 82)

pad_x, pad_y, line_h = 28, 24, 30
caption = "git log --graph --oneline --all --decorate（实际运行输出）"
width = max(MONO.getlength(ln) for ln in lines) + pad_x * 2
width = max(width, CJK.getlength(caption) + pad_x * 2)
height = pad_y * 2 + line_h * len(lines) + 34

img = Image.new("RGB", (int(width), int(height)), BG)
d = ImageDraw.Draw(img)
d.rectangle([0, 0, img.width - 1, 3], fill=OCHRE)
y = pad_y
for ln in lines:
    d.text((pad_x, y), ln, font=MONO, fill=INK)
    y += line_h
d.text((pad_x, y + 8), caption, font=CJK, fill=MUTED)

os.makedirs(os.path.dirname(OUT), exist_ok=True)
img.save(OUT)
print("saved", OUT, img.size, "lines", len(lines))
