# -*- coding: utf-8 -*-
"""生成《归仓》答辩 PPT 完整版（16 页，v1.5 口径，数据全部来自仓库实测）。"""
import os
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.oxml.ns import qn

OUT = "归仓_答辩PPT_XXX1.5.pptx"

# ---------- 设计常量 ----------
INK   = RGBColor(0x2B, 0x27, 0x24)
BODY  = RGBColor(0x4A, 0x42, 0x3B)
MUTED = RGBColor(0x86, 0x7C, 0x71)
OCHRE = RGBColor(0xB4, 0x66, 0x38)
OCHRE_L = RGBColor(0xF0, 0xDF, 0xD2)
SAGE  = RGBColor(0x6E, 0x8B, 0x7D)
SAGE_L = RGBColor(0xDD, 0xE6, 0xE0)
PAPER = RGBColor(0xF7, 0xF3, 0xEA)
CARD  = RGBColor(0xFD, 0xFB, 0xF5)
LINE  = RGBColor(0xDF, 0xD4, 0xC2)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)

TITLE_F = "宋体"
BODY_F  = "微软雅黑"
MONO_F  = "Consolas"

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
BLANK = prs.slide_layouts[6]

LM = 0.95          # 左边界
CW = 11.43         # 内容宽度


def _ea(run, name):
    """补 a:ea，保证中文不回落成别的字体。"""
    rPr = run._r.get_or_add_rPr()
    ea = rPr.find(qn("a:ea"))
    if ea is None:
        ea = rPr.makeelement(qn("a:ea"), {})
        latin = rPr.find(qn("a:latin"))
        if latin is not None:
            latin.addnext(ea)
        else:
            rPr.append(ea)
    ea.set("typeface", name)


def style_run(run, size, color, bold=False, font=BODY_F, italic=False):
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.italic = italic
    run.font.color.rgb = color
    run.font.name = font
    _ea(run, font)


def tb(s, x, y, w, h, text, size=14, color=BODY, bold=False, font=BODY_F,
       align=PP_ALIGN.LEFT, anchor=MSO_ANCHOR.TOP, spacing=1.3, after=0, wrap=True):
    box = s.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame
    tf.word_wrap = wrap
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
    tf.vertical_anchor = anchor
    lines = text.split("\n")
    for i, ln in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = spacing
        p.space_after = Pt(after)
        style_run(p.add_run(), size, color, bold, font)
        p.runs[0].text = ln
    return box


def bullets(s, x, y, w, h, items, size=14, color=BODY, gap=10, spacing=1.45):
    box = s.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = box.text_frame
    tf.word_wrap = True
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
    for i, it in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.line_spacing = spacing
        p.space_after = Pt(gap)
        if isinstance(it, tuple):        # (前置强调, 正文)
            r1 = p.add_run(); r1.text = it[0]
            style_run(r1, size, OCHRE, True)
            r2 = p.add_run(); r2.text = it[1]
            style_run(r2, size, color)
        else:
            r = p.add_run(); r.text = "·  " + it
            style_run(r, size, color)
    return box


def rect(s, x, y, w, h, fill=None, line=None, lw=0.65, radius=None, shadow=False):
    shape_type = MSO_SHAPE.ROUNDED_RECTANGLE if radius else MSO_SHAPE.RECTANGLE
    sh = s.shapes.add_shape(shape_type, Inches(x), Inches(y), Inches(w), Inches(h))
    if radius:
        try:
            sh.adjustments[0] = radius
        except Exception:
            pass
    if fill is None:
        sh.fill.background()
    else:
        sh.fill.solid(); sh.fill.fore_color.rgb = fill
    if line is None:
        sh.line.fill.background()
    else:
        sh.line.color.rgb = line; sh.line.width = Pt(lw)
    sh.shadow.inherit = False
    st = sh._element.find(qn("p:style"))
    if st is not None:            # 去掉主题样式引用，避免渲染器仍带投影
        sh._element.remove(st)
    sh.text_frame.text = ""
    return sh


def rule(s, y, x=LM, w=CW, color=LINE, h=0.014):
    rect(s, x, y, w, h, fill=color)


def new_slide(bg=PAPER, footer=True):
    s = prs.slides.add_slide(BLANK)
    rect(s, 0, 0, 13.333, 7.5, fill=bg)
    if footer:
        rule(s, 7.16, LM, CW, LINE, 0.010)
        tb(s, LM, 7.22, 5.0, 0.22, "归仓 · HZNU Android 应用开发", 8.5, MUTED)
        tb(s, 9.0, 7.22, 3.38, 0.22, "v1.5 · 2026", 8.5, MUTED, align=PP_ALIGN.RIGHT)
    return s


def head(s, kicker, title, page):
    rect(s, LM, 0.635, 0.16, 0.028, fill=OCHRE)
    tb(s, LM + 0.26, 0.52, 8.0, 0.28, kicker, 10.5, OCHRE, True)
    tb(s, LM, 0.86, 10.9, 0.7, title, 25, INK, True, TITLE_F, spacing=1.05)
    rule(s, 1.66, LM, 0.62, OCHRE, 0.026)
    rule(s, 1.66, LM + 0.62, CW - 0.62, LINE, 0.014)
    rect(s, 11.98, 0.655, 0.18, 0.022, fill=LINE)
    tb(s, 12.28, 0.50, 1.05, 0.35, f"{page:02d}", 12, OCHRE, True, BODY_F, PP_ALIGN.RIGHT)


def pic(s, path, x, y, w=None, h=None, border=True):
    kw = {}
    if w: kw["width"] = Inches(w)
    if h: kw["height"] = Inches(h)
    p = s.shapes.add_picture(path, Inches(x), Inches(y), **kw)
    if border:
        p.line.color.rgb = LINE
        p.line.width = Pt(0.75)
    return p


def chip(s, x, y, w, h, text, fill=OCHRE_L, color=OCHRE, size=11, bold=True):
    sh = rect(s, x, y, w, h, fill=fill, line=None, radius=0.35)
    tf = sh.text_frame
    tf.word_wrap = False
    tf.margin_left = tf.margin_right = Inches(0.04)
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    p = tf.paragraphs[0]; p.alignment = PP_ALIGN.CENTER
    r = p.add_run(); r.text = text
    style_run(r, size, color, bold)
    return sh


def table(s, x, y, w, rows, col_w, row_h=0.38, size=11, head_size=10.5,
          head_fill=INK, head_color=WHITE, highlight=None, aligns=None):
    shape = s.shapes.add_table(len(rows), len(rows[0]), Inches(x), Inches(y),
                               Inches(w), Inches(row_h * len(rows)))
    t = shape.table
    t.first_row = False
    t.horz_banding = False
    for i, cw in enumerate(col_w):
        t.columns[i].width = Inches(cw)
    for r in range(len(rows)):
        t.rows[r].height = Inches(row_h)
        for c in range(len(rows[r])):
            cell = t.cell(r, c)
            cell.margin_left = Inches(0.09)
            cell.margin_right = Inches(0.06)
            cell.margin_top = Inches(0.02)
            cell.margin_bottom = Inches(0.02)
            cell.vertical_anchor = MSO_ANCHOR.MIDDLE
            cell.fill.solid()
            if r == 0:
                cell.fill.fore_color.rgb = head_fill
            elif highlight and r in highlight:
                cell.fill.fore_color.rgb = OCHRE_L
            else:
                cell.fill.fore_color.rgb = CARD if r % 2 else WHITE
            tf = cell.text_frame
            tf.word_wrap = True
            p = tf.paragraphs[0]
            p.alignment = (aligns[c] if aligns else (PP_ALIGN.LEFT if c == 0 else PP_ALIGN.CENTER))
            p.line_spacing = 1.05
            r0 = p.add_run(); r0.text = str(rows[r][c])
            if r == 0:
                style_run(r0, head_size, head_color, True)
            else:
                style_run(r0, size, INK if (c == 0 or (highlight and r in highlight)) else BODY,
                          bool(highlight and r in highlight))
    return t


IMG = os.path.join("docs", "evidence")

# =====================================================================
# P1 封面
# =====================================================================
s = new_slide(footer=False)
rect(s, 0, 0, 0.16, 7.5, fill=OCHRE)
tb(s, LM, 0.95, 7.0, 0.3, "HZNU  ·  ANDROID 应用开发  ·  期末大作业", 11, OCHRE, True)
tb(s, 0.90, 1.62, 6.8, 1.35, "归  仓", 66, INK, True, TITLE_F, spacing=0.95)
tb(s, LM, 3.02, 6.5, 0.85, "把散落的货物推回原位\n一个安静的解谜游戏", 19, BODY, False, BODY_F, spacing=1.45)
rule(s, 4.28, LM, 5.3, OCHRE, 0.022)
tb(s, LM, 4.52, 6.2, 0.32, "Java  ·  自定义 View  ·  本地 CSV 埋点  ·  无第三方 UI 依赖", 12, MUTED)
tb(s, LM, 4.92, 6.4, 0.32, "12 关 / 3 章   ·   7 类埋点   ·   v1.5   ·   30 次提交", 12, MUTED)
tb(s, LM, 6.36, 7.0, 0.32, "汇报人：＿＿＿＿＿＿　　2026 年 12 月", 12, MUTED)

pic(s, "app/src/main/res/drawable-nodpi/splash.png", 7.55, 1.55, w=5.0)
tb(s, 7.55, 5.02, 5.0, 0.3, "启动页插画 · AI 生成，统一 prompt 前缀保风格一致", 9.5, MUTED)

# =====================================================================
# P2 一页看懂
# =====================================================================
s = new_slide()
head(s, "OVERVIEW", "一页看懂：6 个评分点，每一页都有可核查的证据", 2)
tb(s, LM, 1.86, CW, 0.34, "10 分钟，从“为什么做它”讲到“它哪里还没做好”。", 14, MUTED)

cards = [
    ("01", "为什么是推箱子", "7 个候选 · 五维打分\n推箱子 22 分居首", "P3"),
    ("02", "关卡设计（重点 1）", "12 关 3 章，BFS 实测\nID 稳定、可插关", "P4–P5"),
    ("03", "美术与情感", "纸感米白 + 赭橙\nAI 插画与配色规范", "P6"),
    ("04", "体验与埋点（重点 2）", "三层爽点 · 7 类事件\n看板闭环修一次真 bug", "P7–P9"),
    ("05", "工程与验证", "自定义 View 分层\nCI 每次 push 复验关卡", "P10–P12"),
    ("06", "AI 用量与边界", "双轨记账 · 25 条记录\n5 条不足如实说", "P13–P14"),
]
for i, (num, title, desc, ref) in enumerate(cards):
    col, row = i % 3, i // 3
    x = LM + col * 3.87
    y = 2.42 + row * 2.28
    rect(s, x, y, 3.55, 2.02, fill=CARD, line=LINE, radius=0.05)
    tb(s, x + 0.28, y + 0.22, 0.8, 0.4, num, 20, OCHRE, True, TITLE_F)
    tb(s, x + 0.28, y + 0.72, 3.0, 0.36, title, 15.5, INK, True, TITLE_F)
    tb(s, x + 0.28, y + 1.14, 3.0, 0.62, desc, 10.5, MUTED, spacing=1.35)
    tb(s, x + 2.72, y + 1.64, 0.66, 0.24, ref, 9.5, SAGE, True, BODY_F, PP_ALIGN.RIGHT, wrap=False)

# =====================================================================
# P3 选品
# =====================================================================
s = new_slide()
head(s, "01 / 选品", "7 个候选，5 个维度，推箱子 22 分居首", 3)
rows = [
    ["候选", "关卡潜力", "埋点潜力", "美术", "3天可行", "风险", "总分"],
    ["推箱子 Sokoban", "5", "4", "4", "5", "低", "22"],
    ["平台跳跃", "5", "4", "5", "3", "中", "20"],
    ["打砖块", "3", "4", "4", "4", "中", "18"],
    ["俄罗斯方块", "3", "4", "4", "3", "中", "17"],
    ["扫雷", "3", "3", "3", "5", "低", "17"],
    ["贪吃蛇", "2", "3", "3", "5", "低", "16"],
    ["2048", "1", "3", "3", "5", "低", "15"],
]
table(s, LM, 1.90, 7.05, rows, [2.05, 0.95, 0.95, 0.75, 0.95, 0.6, 0.8],
      row_h=0.385, size=10.5, head_size=10, highlight={1},
      aligns=[PP_ALIGN.LEFT] + [PP_ALIGN.CENTER] * 6)

tb(s, 8.28, 1.88, 4.1, 0.3, "为什么它三项拿满或接近满", 11, OCHRE, True)
bullets(s, 8.28, 2.28, 4.15, 2.6, [
    "关卡即谜题：每关一道独立题，重点 1 天然成立",
    "埋点天生丰富：步数/推动/撤销/流失全是数字",
    "3 天能做完：无物理、无网络、无数据库，二维数组 + 一个自定义 View",
], 11, BODY, gap=9, spacing=1.4)
rect(s, 8.28, 4.98, 4.12, 1.42, fill=OCHRE_L, line=None, radius=0.06)
tb(s, 8.50, 5.14, 3.72, 1.14, "放弃平台跳跃：美术更强，但要写物理引擎，3 天风险高；放弃 2048：没有关卡概念讲不了重点 1。", 10.3, RGBColor(0x6B, 0x40, 0x28), spacing=1.55)

tb(s, LM, 5.16, 7.05, 0.9, "一句话产品定义：没有倒计时、没有失败惩罚，只有 12 间等待被整理的房间。", 13, INK, True, TITLE_F, spacing=1.4)
tb(s, LM, 5.72, 7.05, 0.6, "打分依据与放弃理由见 docs/decision-log.md，评分表原表在工作区《大作业方案.md》1.1 节。", 9.5, MUTED)

# =====================================================================
# P4 关卡设计
# =====================================================================
s = new_slide()
head(s, "02 / 关卡设计（重点 1）", "12 关 3 章：每关只引入一个新机制", 4)

chap = [
    ("第一章 · 空仓", "L10–L40", "1 箱", "3 / 4 / 6 / 7", "直推 → 绕行 → 多绕一步 → 远近判断"),
    ("第二章 · 满仓", "L50–L80", "2 箱", "5 / 8 / 11 / 12", "双箱入门 → 相对位置 → 顺序依赖 → 综合小考"),
    ("第三章 · 夜仓", "L90–L120", "3–4 箱", "9 / 18 / 19 / 23", "三箱协同 → 强顺序 → 四箱对齐 → 终章"),
]
for i, (name, rng, box, steps, note) in enumerate(chap):
    x = LM + i * 3.87
    rect(s, x, 1.88, 3.55, 1.30, fill=CARD, line=LINE, radius=0.05)
    tb(s, x + 0.24, 2.00, 2.2, 0.28, name, 12, OCHRE, True)
    tb(s, x + 2.62, 2.00, 0.75, 0.26, rng, 9, MUTED, False, BODY_F, PP_ALIGN.RIGHT)
    box_txt = f"{box}  ·  最优 {steps}"
    tb(s, x + 0.24, 2.32, 3.1, 0.28, box_txt, 10.5, INK, True)
    tb(s, x + 0.24, 2.70, 3.15, 0.34, note, 9, MUTED, spacing=1.2)

# 难度柱状图
base_y, max_h = 5.35, 1.25
vals = [3, 4, 6, 7, 5, 8, 11, 12, 9, 18, 19, 23]
ids = ["L10", "L20", "L30", "L40", "L50", "L60", "L70", "L80", "L90", "L100", "L110", "L120"]
slot = CW / 12
for i, (v, lid) in enumerate(zip(vals, ids)):
    h = max_h * v / 23
    x = LM + i * slot + slot * 0.30
    w = slot * 0.40
    color = OCHRE if i < 4 else (RGBColor(0xC9, 0x8A, 0x5E) if i < 8 else SAGE)
    rect(s, x, base_y - h, w, h, fill=color)
    tb(s, x - 0.12, base_y - h - 0.28, w + 0.24, 0.24, str(v), 9, BODY, True, BODY_F, PP_ALIGN.CENTER)
    tb(s, x - 0.24, base_y + 0.07, w + 0.48, 0.24, lid, 8.5, MUTED, False, BODY_F, PP_ALIGN.CENTER)
rule(s, base_y, LM, CW, LINE, 0.012)
tb(s, 6.2, 3.42, 6.0, 0.28, "12 关最优步数（BFS 实测，合计 125 步）", 10, OCHRE, True, BODY_F, PP_ALIGN.RIGHT)
tb(s, LM, 6.28, 7.4, 0.28, "难度三轴同时递进：机制数量 → 最少步数 → 空间迷惑度", 11, INK, True)
tb(s, 8.0, 6.28, 4.38, 0.28, "每一关都能被 BFS 解出，不存在死关", 10.5, MUTED, False, BODY_F, PP_ALIGN.RIGHT)

# =====================================================================
# P5 数据结构与插关
# =====================================================================
s = new_slide()
head(s, "02 / 关卡设计（重点 1）", "可插关：ID 稳定，显示序号动态算", 5)

rect(s, LM, 1.90, 6.55, 3.55, fill=RGBColor(0x2E, 0x2A, 0x26), line=None, radius=0.035)
code = [
    ("public static final class Level {", "#E8DFD2"),
    ("    String   id;            // 稳定：L10 … L120", "#9C9186"),
    ("    String[] grid;          // # 墙  . 地  $ 箱  @ 人", "#9C9186"),
    ("    int      optimalSteps;  // BFS 实测，三星基准", "#9C9186"),
    ("}", "#E8DFD2"),
    ("", ""),
    ("// 插关：一行，历史数据不错位", "#9C9186"),
    ("LEVELS.add(5, new Level(\"L55\", grid55, 9));", "#E9B98F"),
    ("", ""),
    ("// 显示序号永远现算，不写死", "#9C9186"),
    ("int show = LEVELS.indexOf(level) + 1;", "#E9B98F"),
]
yy = 2.10
for line, color in code:
    c = RGBColor.from_string(color.lstrip("#")) if color else RGBColor(0x2E, 0x2A, 0x26)
    tb(s, LM + 0.32, yy, 6.0, 0.26, line if line else " ", 11.5, c, False, MONO_F)
    yy += 0.285

tb(s, 7.95, 1.88, 4.4, 0.3, "三个设计取舍", 11, OCHRE, True)
bullets(s, 7.95, 2.26, 4.42, 2.9, [
    ("ID 与序号分离　", "ID 用间隔编号，插 L55 不用改任何历史记录"),
    ("埋点只认 ID　", "CSV 里 L55 永远是 L55，进度与三星记录不迁移"),
    ("插关有联动成本　", "Levels + BFS 重算最优步数 + level-design + 答辩数值，共 4 处"),
], 11, BODY, gap=11, spacing=1.42)

rect(s, LM, 5.62, CW, 0.86, fill=SAGE_L, line=None, radius=0.05)
tb(s, LM + 0.26, 5.76, CW - 0.5, 0.6,
   "已验证：_verify_levels.py 直接解析 Levels.java，BFS 12/12 可解，且最优步数与代码声明逐项一致——插关后跑一次就知道有没有算错。",
   11.5, RGBColor(0x2F, 0x4A, 0x3E), spacing=1.35)

# =====================================================================
# P6 美术
# =====================================================================
s = new_slide()
head(s, "03 / 美术", "安静地整理，然后安心地离开", 6)

tb(s, LM, 1.92, 6.1, 0.95, "情感目标先定，配色和图形都从这四个词里长出来。", 15, INK, True, TITLE_F, spacing=1.4)
kw = ["静谧", "秩序", "治愈", "完成感"]
for i, k in enumerate(kw):
    chip(s, LM + i * 1.28, 2.86, 1.12, 0.38, k, fill=OCHRE_L, color=OCHRE, size=11.5)

swatches = [
    ("米白纸感", "#F4EFE6", "背景：大面积留白，像一张旧纸", PAPER),
    ("暖赭橙", "#D98352", "箱子与强调：唯一的高饱和，视觉焦点", RGBColor(0xD9, 0x83, 0x52)),
    ("灰绿", "#8FA79B", "目标格：冷静的归宿，与箱子形成对照", RGBColor(0x8F, 0xA7, 0x9B)),
]
for i, (name, hexv, use, col) in enumerate(swatches):
    y = 3.52 + i * 1.02
    rect(s, LM, y, 0.52, 0.52, fill=col, line=LINE, lw=0.6)
    tb(s, LM + 0.72, y + 0.02, 1.5, 0.28, name, 11.5, INK, True)
    tb(s, LM + 2.20, y + 0.03, 1.05, 0.26, hexv, 9.5, MUTED, False, MONO_F)
    tb(s, LM + 0.72, y + 0.30, 5.2, 0.28, use, 10, MUTED)

tb(s, LM, 6.34, 6.05, 0.56, "游戏内零位图：墙、箱子、目标、人物全部由 Canvas 绘制；换主题只改三个色值。", 9.8, MUTED, spacing=1.4)

pic(s, "app/src/main/res/drawable-nodpi/splash.png", 7.55, 1.95, w=4.85)
tb(s, 7.55, 5.18, 4.9, 0.3, "启动页：暖光仓库 + 纸感肌理（AI 生成）", 9.8, MUTED, wrap=False)
rect(s, 7.55, 5.60, 4.85, 1.14, fill=CARD, line=LINE, radius=0.05)
tb(s, 7.76, 5.74, 4.44, 0.92,
   "统一 prompt 前缀（暖光 / 纸感 / 低饱和）保证多次生图风格一致；插画只用在启动页，游戏内全部矢量绘制。",
   9.6, BODY, spacing=1.45)

# =====================================================================
# P7 体验三层爽点
# =====================================================================
s = new_slide()
head(s, "04 / 用户体验（重点 2）", "三层爽点，每层都有能测的数字", 7)

cols = [
    ("瞬间爽", "箱子归位的 0.2 秒", "回弹动画 220ms + 30ms 轻震动。\n配合可开关的轻柔 BGM 与音效，反馈不吵。", "指标：步数效率 pushes/steps"),
    ("过程爽", "随时可以反悔", "无限撤销、无倒计时、无失败惩罚。\n错了就退一步，焦虑值降到最低。", "指标：撤销均值 / 流失次数"),
    ("结果爽", "值得再玩一遍", "三星 = 步数 ≤ 逐关 star3Steps；\n二星 ≤ star2Steps，其余一星。", "指标：三星率 / 重玩率"),
]
for i, (tag, title, desc, metric) in enumerate(cols):
    x = LM + i * 3.87
    rect(s, x, 1.90, 3.55, 2.62, fill=CARD, line=LINE, radius=0.05)
    chip(s, x + 0.24, 2.06, 0.92, 0.32, tag, fill=OCHRE, color=WHITE, size=10.5)
    tb(s, x + 0.24, 2.52, 3.05, 0.34, title, 14.5, INK, True, TITLE_F)
    tb(s, x + 0.24, 2.94, 3.05, 0.86, desc, 10, BODY, spacing=1.42)
    rule(s, 4.02, x + 0.24, 3.05, LINE, 0.01)
    tb(s, x + 0.24, 4.12, 3.05, 0.3, metric, 9.5, SAGE, True)

tb(s, LM, 4.78, 5.6, 0.3, "5 个核心指标（看板逐关显示前三个）", 11, OCHRE, True)
mets = ["通过率", "步数效率", "撤销均值", "流失关卡", "心流占比"]
for i, m in enumerate(mets):
    chip(s, LM + i * 2.3, 5.16, 2.02, 0.42, m, fill=WHITE, color=BODY, size=10.5)

tb(s, LM, 5.86, CW, 0.7,
   "数据不是装饰：下一页就是“指标发现异常 → 定位 → 修复 → 复测”的真实一次闭环。", 13, INK, True, TITLE_F)

# =====================================================================
# P8 埋点设计
# =====================================================================
s = new_slide()
head(s, "04 / 用户体验（重点 2）", "7 类事件写本地 CSV，看板逐关重放", 8)

rows = [
    ["事件", "触发时机", "关键参数", "看板用途"],
    ["session", "App 启动 / 关闭", "app_open · app_close", "会话数"],
    ["level_start", "进入关卡", "attempt · start(ms)", "通过率分母"],
    ["player_move", "每次有效移动", "step", "步数效率"],
    ["level_complete", "箱子全部归位", "steps · pushes · undos · time", "通过率分子 / 三星"],
    ["undo", "点击撤销", "stepIndex", "撤销均值"],
    ["restart", "点击重开", "reason", "挫败指数"],
    ["level_exit", "中途离开关卡", "stepIndex", "流失次数"],
]
table(s, LM, 1.90, CW, rows, [2.35, 3.55, 3.55, 1.98], row_h=0.40, size=10.5, head_size=10,
      aligns=[PP_ALIGN.LEFT, PP_ALIGN.CENTER, PP_ALIGN.CENTER, PP_ALIGN.CENTER])

rect(s, LM, 5.28, CW, 0.78, fill=OCHRE_L, line=None, radius=0.05)
tb(s, LM + 0.24, 5.40, CW - 0.5, 0.55,
   "口径：设计 9 类、实现 7 类。未落地 2 类——box_push（推动明细）、引导类（hint_used / tutorial_step）。答辩按这个口径说，不夸大。",
   11, RGBColor(0x6B, 0x40, 0x28), spacing=1.35)

tb(s, LM, 6.22, CW, 0.4, "落地位置：EventLogger 负责追加与重放，DashboardActivity 负责按关卡聚合；CSV 在应用外部目录，可 adb pull 直接取证。", 9.8, MUTED)

# =====================================================================
# P9 数据闭环
# =====================================================================
s = new_slide()
head(s, "04 / 用户体验（重点 2）", "一次真实闭环：看板错了，指标就一文不值", 9)

steps = [
    ("现象", "CSV 里有 L10 通关，\n看板却显示“未开始”、会话数 0"),
    ("定位", "看板里 new EventLogger()，\n内存统计不跨 Activity 共享"),
    ("修复", "rebuildFromCsv() 重放 CSV，\n以文件为唯一事实源"),
    ("复测", "L10 通过率 0% → 33%，\n会话数 0 → 3，与 CSV 逐项对齐"),
]
for i, (tag, desc) in enumerate(steps):
    x = LM + i * 2.92
    rect(s, x, 1.90, 2.66, 1.62, fill=CARD, line=LINE, radius=0.05)
    tb(s, x + 0.22, 2.02, 2.2, 0.28, tag, 11, OCHRE, True)
    tb(s, x + 0.22, 2.40, 2.22, 1.0, desc, 10, BODY, spacing=1.4)
    if i < 3:
        tb(s, x + 2.68, 2.52, 0.24, 0.3, "→", 13, SAGE, True, BODY_F, PP_ALIGN.CENTER)

pic(s, os.path.join(IMG, "看板_修复后_裁剪.png"), LM, 3.76, w=4.55)
tb(s, LM, 6.74, 4.6, 0.28, "修复后看板实机截图（L10 33% = CSV 中 1/3 通关）", 9.5, MUTED, wrap=False)

stats = [("33%", "L10 通过率\n0% → 33%"), ("3", "会话数\n0 → 3"), ("+33 行", "rebuildFromCsv\n实际改动")]
for i, (num, label) in enumerate(stats):
    x = 6.55 + i * 1.98
    tb(s, x, 3.86, 1.85, 0.62, num, 27, OCHRE, True, TITLE_F)
    tb(s, x, 4.56, 1.9, 0.7, label, 9.5, MUTED, spacing=1.35)

rect(s, 6.55, 5.46, 5.82, 1.16, fill=SAGE_L, line=None, radius=0.05)
tb(s, 6.78, 5.60, 5.4, 0.9,
   "因为完全没有改关卡：12 关基线与最优步数不用再动，口径不漂移。\n修复提交 f2d4491，改动只有 EventLogger +33 行、Dashboard +1 行。",
   10.5, RGBColor(0x2F, 0x4A, 0x3E), spacing=1.45)

# =====================================================================
# P10 架构
# =====================================================================
s = new_slide()
head(s, "05 / 工程实现", "18 个类、2339 行：分层清晰，画面全靠自定义 View", 10)

layers = [
    ("界面层", [("SplashActivity", "28 行", "启动页，1.2 秒后进主界面"), ("MainActivity", "294 行", "四键操作、会话埋点、震动"), ("DashboardActivity", "141 行", "逐关指标看板")]),
    ("渲染层", [("GameView", "202 行", "Canvas 绘制 + 手势识别 + 回弹动画")]),
    ("逻辑层", [("GameEngine", "201 行", "移动/推动判定、撤销栈、通关判定")]),
    ("数据层", [("Levels", "186 行", "12 关字符地图 + 最优步数"), ("EventLogger", "153 行", "CSV 追加、重放、聚合")]),
]
y = 1.90
for name, items in layers:
    tb(s, LM, y + 0.12, 1.05, 0.3, name, 11, OCHRE, True)
    x = LM + 1.15
    n = len(items)
    w = 8.25 if n == 1 else ((8.25 - 0.19) / 2 if n == 2 else (8.25 - 0.38) / 3)
    for cname, loc, note in items:
        rect(s, x, y, w, 0.72, fill=CARD, line=LINE, radius=0.06)
        tb(s, x + 0.18, y + 0.09, w - 0.95, 0.28, cname, 10.5, INK, True, MONO_F, wrap=False)
        tb(s, x + w - 0.80, y + 0.10, 0.62, 0.24, loc, 8.5, MUTED, False, BODY_F, PP_ALIGN.RIGHT, wrap=False)
        tb(s, x + 0.18, y + 0.38, w - 0.32, 0.26, note, 9, MUTED, wrap=False)
        x += w + 0.19
    y += 0.92

rect(s, 10.55, 1.90, 1.83, 3.42, fill=OCHRE_L, line=None, radius=0.05)
tb(s, 10.72, 2.02, 1.55, 0.28, "手感参数", 10, OCHRE, True)
for i, (k, v) in enumerate([("滑动阈值", "24 px"), ("输入节流", "150 ms"), ("回弹动画", "220 ms"), ("震动", "30 ms")]):
    tb(s, 10.72, 2.42 + i * 0.68, 1.55, 0.24, k, 8.5, MUTED)
    tb(s, 10.72, 2.62 + i * 0.68, 1.55, 0.3, v, 12.5, RGBColor(0x6B, 0x40, 0x28), True)

tb(s, LM, 5.86, CW, 0.34, "依赖为零：无第三方 UI 库、无网络、无数据库；APK 5.71 MB。", 12, INK, True, TITLE_F)
tb(s, LM, 6.30, CW, 0.3, "下图为 7 个核心类；画面由 Canvas 逐帧绘制，配色写在代码常量里，改主题只需改三个色值。", 9.8, MUTED)

# =====================================================================
# P11 验证与 CI
# =====================================================================
s = new_slide()
head(s, "05 / 工程实现", "三层验证：从关卡数学到云端流水线", 11)

checks = [
    ("01", "关卡可解性", "_verify_levels.py 直读 Levels.java，BFS 12/12 solved，最优步数与声明逐项一致，不一致即退出码 1。"),
    ("02", "本地冒烟", "模拟器跑主界面、通关三星、看板，截图存 docs/evidence/，数字与 CSV 对齐。"),
    ("03", "云端 CI", "GitHub Actions 每次 push 自动编译 + 复验关卡 + 上传 APK 产物。"),
]
for i, (num, name, desc) in enumerate(checks):
    y = 1.90 + i * 1.42
    tb(s, LM, y, 0.6, 0.3, num, 12, OCHRE, True, TITLE_F)
    tb(s, LM + 0.58, y - 0.02, 5.3, 0.3, name, 12.5, INK, True, TITLE_F)
    tb(s, LM + 0.58, y + 0.34, 5.25, 0.85, desc, 10, BODY, spacing=1.45)

rect(s, 7.05, 1.88, 5.33, 3.62, fill=CARD, line=LINE, radius=0.04)
tb(s, 7.28, 2.00, 4.9, 0.28, "GitHub Actions 实测（run 48340644881）", 10.5, OCHRE, True)
metrics = [("success", "结论"), ("12", "个步骤全绿"), ("≈100 s", "单次耗时"), ("5.71 MB", "产物大小")]
for i, (v, k) in enumerate(metrics):
    col, row = i % 2, i // 2
    x = 7.28 + col * 2.45
    yy = 2.42 + row * 1.20
    tb(s, x, yy, 2.2, 0.5, v, 20, INK if i else SAGE, True, TITLE_F)
    tb(s, x, yy + 0.50, 2.2, 0.26, k, 9.5, MUTED)
tb(s, 7.28, 4.86, 4.9, 0.5, "并核对 4 个 tag 与 51 个文件已同步到两个远程", 9.5, BODY)

rect(s, LM, 6.06, CW, 0.66, fill=SAGE_L, line=None, radius=0.05)
tb(s, LM + 0.24, 6.16, CW - 0.5, 0.46, "关键点：CI 校验的是答辩同一套关卡——脚本读的是 Levels.java，不是一份过期副本。", 11, RGBColor(0x2F, 0x4A, 0x3E), True, BODY_F)

# =====================================================================
# P12 版本管理：仅 GitHub 单一远程（用户指定：1 页讲清怎么管版本）
# =====================================================================
s = new_slide()
head(s, "05 / 工程实现", "用 GitHub 管版本：一条提交链到 v1.5", 12)

tb(s, LM, 1.86, 6.45, 0.30, "三个动作，把每一轮自测意见变成可回溯的版本", 11, MUTED)

flow = [
    ("01", "提交绑定评分点",
     "feat(level) / feat(analytics) / art(theme) / docs(...) / test(...) / fix(...)\n"
     "一条提交只干一件事，出问题时能定位到具体意见"),
    ("02", "tag 冻结里程碑",
     "v0.1 骨架 → v0.5 可玩 → v0.8 完整 → v1.0 终版（9146382 不再前移）\n"
     "v1.1–v1.5 为五轮自测意见迭代，versionCode 1 → 6"),
    ("03", "推到 GitHub 单一事实源",
     "git push github main；tag 单独 git push github --tags\n"
     "git ls-remote github HEAD 自查；GitHub Actions 每次 push 复验 12 关"),
]
for i, (num, name, desc) in enumerate(flow):
    y = 2.26 + i * 1.30
    rect(s, LM, y, 6.45, 1.12, fill=CARD, line=LINE, radius=0.05)
    tb(s, LM + 0.20, y + 0.16, 0.55, 0.32, num, 15, OCHRE, True, TITLE_F)
    tb(s, LM + 0.82, y + 0.13, 5.30, 0.30, name, 12.5, INK, True, TITLE_F)
    tb(s, LM + 0.82, y + 0.50, 5.35, 0.56, desc, 9.3, BODY, spacing=1.35)

tb(s, LM, 6.22, 6.45, 0.32,
   "自查：git remote -v / git ls-remote github HEAD；31 commits 与 4 tags 均已同步", 9.3, MUTED)

stats = [("31", "commits"), ("4", "tags"), ("1", "remote"), ("112", "files")]
for i, (v, k) in enumerate(stats):
    x = 7.55 + i * 1.20
    tb(s, x, 1.90, 1.15, 0.5, v, 20, OCHRE, True, TITLE_F)
    tb(s, x, 2.40, 1.13, 0.24, k, 8.5, MUTED)

tb(s, 7.55, 2.86, 4.8, 0.28, "版本写在五处，评审都能看到", 10.5, OCHRE, True)
bullets(s, 7.55, 3.20, 4.85, 1.95, [
    "build.gradle：versionCode 6 / versionName 1.5",
    "App 首页页脚：从 PackageManager 读，不写死",
    "git tag + 改造记录 v1.1–v1.5 各一份",
    "答辩 PPT 与文档同步标 v1.5",
], 9.6, BODY, gap=6, spacing=1.30)

rect(s, 7.55, 4.72, 4.85, 0.94, fill=CARD, line=LINE, radius=0.05)
tb(s, 7.72, 4.84, 4.55, 0.72,
   "唯一远程 github → gtrdhuijnccbv/sokoban；本机凭据管理器不可用，\n"
   "推送临时内嵌 PAT，推完核查 .git/ 无令牌残留，配置里不存密钥。",
   9.2, BODY, spacing=1.35)

tb(s, LM, 6.10, CW, 0.34,
   "一个大作业也按真实项目走：commit 说清改了什么，tag 冻结里程碑，GitHub 作单一事实源；当前 31 commits / 4 tags 已同步。",
   11.5, INK, True, TITLE_F)

# =====================================================================
# P13 Token 消耗：用了哪些 AI、大约花多少钱（用户指定：1 页）
# =====================================================================
s = new_slide()
head(s, "06 / AI 用量", "用了哪些 AI，token / 积分怎么折成钱", 13)

tb(s, LM, 1.86, CW, 0.32,
   "账本 docs/token-ledger.csv：11 列 × 25 条记录；订阅制 cny=0 指边际支出为 0，下面按公开单价折算机会成本。",
   10.5, MUTED)

tb(s, LM, 2.32, 6.1, 0.30, "用到的 AI 与批次", 11, OCHRE, True)
ais = [
    ("WorkBuddy · Claude", "23 批", "方案/规格、核心代码、调试复盘、文档与答辩"),
    ("WorkBuddy · 均衡", "1 批", "v1.5 换轻柔 BGM + 设置窗开关误写盘修复"),
    ("ImageGen · 图像模型", "1 张", "启动页插画，统一 prompt 前缀保证风格一致"),
]
for i, (name, cnt, desc) in enumerate(ais):
    y = 2.70 + i * 0.90
    rect(s, LM, y, 6.15, 0.76, fill=CARD if i % 2 == 0 else WHITE, line=LINE, lw=0.6, radius=0.04)
    tb(s, LM + 0.16, y + 0.10, 2.35, 0.28, name, 10.5, INK, True, TITLE_F)
    tb(s, LM + 2.55, y + 0.11, 0.60, 0.26, cnt, 10, OCHRE, True)
    tb(s, LM + 0.16, y + 0.42, 5.80, 0.26, desc, 9.3, MUTED)

tb(s, 7.25, 2.32, 5.13, 0.30, "具体换算：token / 积分 → 金额", 11, OCHRE, True)
cost = [
    ("文本 token 估算", "≈ 90 万 in + 23 万 out",
     "入库 29 万字符 ÷ 2.5，再按五轮迭代与上下文重读放大估算"),
    ("按列表价折算", "$3 / $15 每百万 → ≈ ¥44",
     "Claude Sonnet 标准档（Anthropic 价目表 2026-07-24），1 USD≈7.2"),
    ("图像按张计费", "1 张 ≈ ¥1–2 ｜ 合计 ≈ ¥45",
     "仅启动页插画；游戏内零位图，墙/箱/目标/人物全由 Canvas 绘制"),
]
for i, (k, v, desc) in enumerate(cost):
    y = 2.70 + i * 0.90
    rect(s, 7.25, y, 5.13, 0.76, fill=CARD if i % 2 == 0 else WHITE, line=LINE, lw=0.6, radius=0.04)
    tb(s, 7.41, y + 0.09, 1.55, 0.28, k, 10.5, INK, True)
    tb(s, 9.00, y + 0.09, 3.20, 0.28, v, 10.5, OCHRE, True, TITLE_F)
    tb(s, 7.41, y + 0.41, 4.80, 0.28, desc, 9.1, MUTED)

rect(s, LM, 5.55, CW, 0.52, fill=SAGE_L, line=None, radius=0.05)
tb(s, LM + 0.22, 5.66, CW - 0.45, 0.30,
   "换算链：入库字符 → token 估算 → 列表价 → 人民币；图像 1 张 → 积分 → 金额。每一步都留了可复算的系数。",
   10.2, BODY, spacing=1.30)

rect(s, LM, 6.16, CW, 0.68, fill=OCHRE_L, line=None, radius=0.05)
tb(s, LM + 0.24, 6.27, CW - 0.50, 0.46,
   "如实说明：订阅制未回填 input/output token 数，账本记 0；上述 ≈¥45 是按公开单价的机会成本估算，不是发票，实际边际支出为 ¥0。",
   10.5, RGBColor(0x6B, 0x40, 0x28), spacing=1.35)

# =====================================================================
# P14 不足
# =====================================================================
s = new_slide()
head(s, "06 / AI 用量与边界", "五件没做好的事，先自己说出来", 14)

gaps = [
    ("埋点只落地 7 类", "box_push 与引导类事件未实现；设计覆盖 9 类，代码只有 7 类。"),
    ("T16 讲稿未写", "PLAN 中答辩讲稿仍是 ⬜，目前只交付 PPT 与文档。"),
    ("点按只能横走", "代码算了上下半屏却没用上，上下移动只能滑动。"),
    ("v1.1–v1.5 未打 tag", "版本演进只体现在 commit 与改造记录；tag 仍停在 v1.0（9146382）。"),
    ("数据只在本机", "CSV 不上报、不合并多设备；跨设备统计需要补一层同步。"),
]
for i, (name, desc) in enumerate(gaps):
    y = 1.92 + i * 0.92
    tb(s, LM, y, 0.42, 0.3, f"0{i+1}", 10.5, OCHRE, True, TITLE_F)
    tb(s, LM + 0.48, y - 0.04, 3.0, 0.3, name, 12.5, INK, True, TITLE_F)
    tb(s, LM + 3.55, y - 0.02, 7.6, 0.62, desc, 10.5, BODY, spacing=1.35)
    rule(s, y + 0.7, LM, CW, RGBColor(0xE8, 0xDF, 0xD0), 0.008)

tb(s, LM, 6.42, CW, 0.34, "这些不是藏起来的部分，是下一版的任务清单。", 12.5, OCHRE, True, TITLE_F)

# =====================================================================
# P15 展望
# =====================================================================
s = new_slide()
head(s, "07 / 展望", "三步扩展，架构已经预留", 15)

fut = [
    ("新手引导", "0.5 天", "启动页已有，加“首次启动”标记位即可；引导事件已设计未实现。"),
    ("每日关卡", "0.5 天", "日期做种子确定性生成，需抽 LevelProvider 接口。"),
    ("随机关卡", "1.5 天", "运行时需 BFS 校验器，否则会生成死关——这是硬门槛。"),
]
for i, (name, cost, desc) in enumerate(fut):
    x = LM + i * 3.87
    rect(s, x, 1.92, 3.55, 2.42, fill=CARD, line=LINE, radius=0.05)
    tb(s, x + 0.26, 2.08, 2.6, 0.34, name, 15, INK, True, TITLE_F)
    tb(s, x + 0.26, 2.48, 1.6, 0.36, cost, 12, OCHRE, True)
    tb(s, x + 0.26, 3.02, 3.02, 1.16, desc, 10, BODY, spacing=1.45)

tb(s, LM, 4.72, CW, 0.3, "共同前提：Levels 已是可插拔列表，ID 稳定——插关不影响历史埋点与三星记录。", 11.5, INK, True, TITLE_F)
rect(s, LM, 5.24, CW, 1.0, fill=SAGE_L, line=None, radius=0.05)
tb(s, LM + 0.26, 5.38, CW - 0.5, 0.72,
   "优先级建议：先把 7 类埋点用够（真正按数据调一关），再谈随机关卡。功能多不等于作品完整。",
   11, RGBColor(0x2F, 0x4A, 0x3E), spacing=1.4)

# =====================================================================
# P16 结束
# =====================================================================
s = new_slide(footer=False)
rect(s, 0, 0, 0.16, 7.5, fill=OCHRE)
tb(s, 1.35, 1.95, 10.5, 1.4, "把散落的东西，\n一件件放回原处。", 40, INK, True, TITLE_F, spacing=1.25)
rule(s, 4.20, 1.38, 4.6, OCHRE, 0.02)
tb(s, 1.38, 4.46, 10.0, 0.34, "归仓 · v1.5　—— 12 关、7 类埋点、轻柔舒缓 BGM", 14, BODY)
tb(s, 1.38, 5.10, 10.2, 0.3, "github.com/gtrdhuijnccbv/sokoban", 12, MUTED, False, MONO_F)
tb(s, 1.38, 5.44, 10.2, 0.3, "单一远程 main · 31 commits / 4 tags", 12, MUTED, False, MONO_F)
tb(s, 1.38, 6.34, 10.0, 0.34, "谢谢，请提问。", 13, OCHRE, True)

prs.save(OUT)
print("saved", OUT, "slides", len(prs.slides.__iter__.__self__._sldIdLst))
