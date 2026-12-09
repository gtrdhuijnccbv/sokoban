# -*- coding: utf-8 -*-
"""生成答辩 PPT 骨架（9 页，极简杂志风），六个评分点全覆盖。"""
import os
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "归仓_答辩PPT骨架.pptx")

BG = RGBColor(0xF4, 0xEF, 0xE6)
INK = RGBColor(0x2E, 0x2A, 0x27)
OCHRE = RGBColor(0xD9, 0x83, 0x52)
SAGE = RGBColor(0x8F, 0xA7, 0x9B)
MUTED = RGBColor(0x5F, 0x5E, 0x5A)

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
BLANK = prs.slide_layouts[6]


def add_slide():
    s = prs.slides.add_slide(BLANK)
    bg = s.background.fill
    bg.solid()
    bg.fore_color.rgb = BG
    return s


def textbox(slide, x, y, w, h, text, size=18, color=INK, bold=False, font="宋体", align=PP_ALIGN.LEFT, line=1.3):
    tb = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame
    tf.word_wrap = True
    lines = text.split("\n")
    for i, ln in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = ln
        p.font.size = Pt(size)
        p.font.bold = bold
        p.font.name = font
        p.font.color.rgb = color
        p.alignment = align
        p.line_spacing = line
    return tb


def page_no(slide, n):
    textbox(slide, 12.3, 7.0, 0.8, 0.4, f"{n:02d}", 12, MUTED, align=PP_ALIGN.RIGHT)


def rule(slide, y, color=OCHRE):
    from pptx.enum.shapes import MSO_SHAPE
    shp = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.9), Inches(y), Inches(11.5), Pt(2))
    shp.fill.solid()
    shp.fill.fore_color.rgb = color
    shp.line.fill.background()


def bullets(slide, x, y, w, h, items, size=16):
    tb = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame
    tf.word_wrap = True
    for i, it in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = "· " + it
        p.font.size = Pt(size)
        p.font.name = "微软雅黑"
        p.font.color.rgb = INK
        p.line_spacing = 1.5
    return tb


# P1 封面
s = add_slide()
textbox(s, 0.9, 2.2, 11.5, 1.2, "归 仓", 54, INK, bold=True, font="宋体")
textbox(s, 0.9, 3.5, 11.5, 0.8, "一个把散落货物推回原位的安静解谜游戏", 20, MUTED)
rule(s, 4.6)
textbox(s, 0.9, 4.9, 11.5, 1.2,
        "HZNU Android 课程期末大作业\nJava · 自定义 View · 命令行构建 APK\n2026-12", 15, MUTED, line=1.6)
page_no(s, 1)

# P2 选品理由
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "01  为什么选推箱子", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
bullets(s, 0.9, 1.7, 11.5, 5, [
    "关卡设计是灵魂：每关一道谜题，重点1天然成立（对比 7 个候选，五维打分 22 分最高）",
    "埋点指标极其丰富：步数/推动/撤销/重试/卡关，全部可量化，支撑重点2",
    "爽点清晰：归位咔哒 + 撤销后悔药 + 三星评价，且都能用数据验证",
    "美术可控：极简几何 + 统一配色，不依赖复杂素材",
    "3 天真能做：无物理、无网络、无 SDK，一个自定义 View 装下"
], 17)
page_no(s, 2)

# P3 关卡设计总览
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "02  关卡设计（重点1）", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
textbox(s, 0.9, 1.7, 11.5, 0.6, "共 12 关 · 3 章 · 每关只引入一个新机制", 18, OCHRE, bold=True)
bullets(s, 0.9, 2.4, 11.5, 4, [
    "第一章·空仓（L10–L40）：1 箱，BFS 实测最优步数 3/4/6/7",
    "第二章·满仓（L50–L80）：2 箱，BFS 实测最优步数 5/8/11/12",
    "第三章·夜仓（L90–L120）：3-4 箱，BFS 实测最优步数 9/21/15/22",
    "难度三轴递进：机制数量 × 空间复杂度 × 不可逆风险",
    "12 关全部经 BFS 求解器验证可解，最优步数由程序算出（非拍脑袋）"
], 16)
page_no(s, 3)

# P4 关卡插关设计
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "02  可插关的关卡数据结构", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
bullets(s, 0.9, 1.7, 11.5, 5, [
    "稳定 ID 与显示序号分离：ID 用间隔编号 L10/L20…，显示序号 = 列表位置 + 1 动态算",
    "埋点/进度/三星记录一律用 ID —— 中途插关时历史数据不错位",
    "插关 = LEVELS.add(index, newLevel) 一行；在 L50 与 L60 间插 L55，永不重排",
    "字符地图：# 墙 / 空格 地板 / . 目标 / $ 箱子 / @ 玩家 / * 箱在目标 / + 人在目标",
    "改关卡 = 改字符串数组，零成本迭代"
], 16)
page_no(s, 4)

# P5 美术
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "03  美术：传达什么情感", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
textbox(s, 0.9, 1.7, 11.5, 0.6, "“安静地整理，然后安心地离开。”—— 静谧 / 秩序 / 治愈 / 完成感", 18, OCHRE, bold=True)
bullets(s, 0.9, 2.4, 11.5, 3, [
    "米白纸感底 #F4EFE6 + 墨褐衬线字，极简高级杂志风，大留白",
    "暖赭橙箱子 #D98352（视觉焦点）+ 灰绿目标 #8FA79B（冷静归宿）",
    "AI 生成启动页插画：暖光仓库、纸感肌理，统一 prompt 前缀保风格一致"
], 16)
art = os.path.join(ROOT, "docs", "art", "Minimalist_editorial_illustrat_2026-12-03T02-52-25.png")
if os.path.exists(art):
    s.shapes.add_picture(art, Inches(8.6), Inches(3.4), width=Inches(3.8))
page_no(s, 5)

# P6 用户体验与埋点
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "04  用户体验与埋点（重点2）", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
textbox(s, 0.9, 1.7, 11.5, 0.6, "三层爽点 × 可测指标", 18, OCHRE, bold=True)
bullets(s, 0.9, 2.3, 11.5, 4.5, [
    "瞬间爽：箱子归位回弹动画 + 轻震动（无音效文件，降级说明）→ 用 pushes/steps 量化",
    "过程爽：无限撤销 = 后悔药，降低试错焦虑 → 撤销率越低说明关卡越顺",
    "结果爽：三星评价（步数≤最优=3星）激发重玩 → 重玩率/三星达成率",
    "埋点设计 9 类，已实现 7 类写入本地 CSV（box_push/hint_used/tutorial_step 未实现，如实说明）",
    "5 个核心指标：通过率 / 步数效率 / 挫败指数 / 流失关卡 / 心流占比"
], 16)
page_no(s, 6)

# P7 数据驱动优化闭环（真实案例：看板统计与 CSV 不一致 → 定位 → 修复 → 复测）
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "04  埋点驱动优化（闭环）", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
textbox(s, 0.9, 1.6, 6.6, 0.6, "指标先可信，再谈用指标调关卡", 18, OCHRE, bold=True)
bullets(s, 0.9, 2.2, 6.4, 4.4, [
    "现象：CSV 已有 L10 通关记录，看板却显示“未开始”、会话数 0",
    "定位：看板 new EventLogger() 新建实例，内存统计不跨 Activity 共享（风险 R5）",
    "修复：EventLogger.rebuildFromCsv() 以 CSV 为唯一事实源重放，同步累加（+33 行）",
    "复测：L10 通过率 0% → 33%，会话数 0 → 3，与 CSV 逐项一致",
    "结论：埋点不只描述体验，还能暴露统计链路缺陷；全程留痕 docs/优化闭环.md"
], 14)
shot = os.path.join(ROOT, "docs", "evidence", "看板_修复后_裁剪.png")
if os.path.exists(shot):
    s.shapes.add_picture(shot, Inches(7.75), Inches(2.3), width=Inches(4.85))
    textbox(s, 7.75, 5.65, 4.85, 0.4, "修复后看板实机截图（L10 33% = CSV 1/3 通关）", 11, MUTED)
page_no(s, 7)

# P8 Token 消耗
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "05  Token 消耗与 AI 使用", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
bullets(s, 0.9, 1.7, 11.5, 5, [
    "代码 + 文档：WorkBuddy（Claude 系列）做方案、核心代码、调试、答疑",
    "美术：AI 生图模型生成启动页插画（docs/art/）",
    "计价口径：文本按 token（估算 ~330k 输入 + ~100k 输出），生图按张",
    "估算区间 ¥5–20（按公开中转单价，见方案第5节；订阅制下边际成本为 0）",
    "项目隔离：项目内 token-ledger.csv 逐笔记账 + 专属 API Key，不混入其他项目"
], 16)
page_no(s, 8)

# P9 版本管理
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "06  版本管理", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
bullets(s, 0.9, 1.65, 6.2, 4.4, [
    "一个本地仓库推两个远程：Gitee 主库（国内快）+ GitHub 镜像（展示/贡献图）",
    "分支 main 稳定 / dev 开发；4 个里程碑 tag：v0.1 → v0.5 → v0.8 → v1.0",
    "Commit 前缀绑定评分点：feat(level) / feat(analytics) / art(theme) / docs(ppt) / data",
    "12 次提交全部可追溯，tag 即回退点（要退回完整版可 checkout v0.8）",
    "已具备推送条件：无密钥入库，local.properties 与 APK 均被 .gitignore 排除"
], 14)
graph = os.path.join(ROOT, "docs", "evidence", "git_log_graph.png")
if os.path.exists(graph):
    s.shapes.add_picture(graph, Inches(7.25), Inches(1.9), width=Inches(5.4))
    textbox(s, 7.25, 4.95, 5.4, 0.4, "git log --graph 实际输出（12 次提交 / 4 tag）", 11, MUTED)
page_no(s, 9)

# P10 未来展望
s = add_slide()
textbox(s, 0.9, 0.6, 11.5, 0.8, "07  未来展望（架构已预留）", 28, INK, bold=True, font="宋体")
rule(s, 1.4)
bullets(s, 0.9, 1.7, 11.5, 5, [
    "新手引导：几乎不用预留 —— 启动页已有，加「首次启动」标记位即可（半天）",
    "每日关卡：建议预留 —— 日期种子确定性生成，需抽 LevelProvider 接口（半天）",
    "随机关卡：必须预留 —— Java 运行时需 BFS 校验器，否则会生成死关（1.5 天）",
    "已预留：Level 公开构造器可动态建关、稳定 ID 命名空间、埋点 params 自由字段、UI 全代码构建",
    "公共扩展点：数据源抽象 / 埋点加 mode 字段 / 三星判定解耦 / 下一关按钮逻辑",
    "详见 docs/extensibility.md（含四项扩展点核对与实现路径）"
], 16)
page_no(s, 10)

prs.save(OUT)
print("SAVED", OUT)
