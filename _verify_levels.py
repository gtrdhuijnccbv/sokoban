# -*- coding: utf-8 -*-
"""从 Levels.java 读取 12 关，BFS 校验可解性，并核对代码里声明的 optimalSteps。

单一事实来源：关卡数据只在 Levels.java 维护，本脚本不再自带一份副本，
避免"脚本里的关卡"和"App 里的关卡"漂移（历史上就漂过一次：脚本里 L30 最优 1 步、
L50/L90/L110 箱子数与目标数不匹配，而 App 里那三关是多箱关）。

用法：
    python _verify_levels.py
退出码：
    0 = 12 关全部可解，且 BFS 结果与 Level(...) 里声明的 optimalSteps 一致
    1 = 存在不可解 / 声明步数不符 / 解析失败
"""
import re
import sys
from collections import deque
from pathlib import Path

WALL, GOAL = '#', '.'
BOX, BOX_ON_GOAL, PLAYER, PLAYER_ON_GOAL = '$', '*', '@', '+'

LEVELS_JAVA = Path(__file__).with_name("app") / "src/main/java/com/hznu/sokoban/Levels.java"

# new Level("L10", 3, "#########", "#   #", ...)
LEVEL_RE = re.compile(
    r'new\s+Level\(\s*"([^"]+)"\s*,\s*(\d+)\s*,\s*((?:"[^"]*"\s*,?\s*)+)\)',
    re.S,
)

DIRS = [(0, -1), (0, 1), (-1, 0), (1, 0)]  # up down left right


def load_levels(path=LEVELS_JAVA):
    """返回 [(id, declared_optimal, rows), ...]，按文件里出现的顺序。"""
    src = path.read_text(encoding="utf-8")
    levels = []
    for m in LEVEL_RE.finditer(src):
        lid, declared, blob = m.group(1), int(m.group(2)), m.group(3)
        rows = re.findall(r'"([^"]*)"', blob)
        levels.append((lid, declared, rows))
    return levels


def parse(grid):
    walls, goals, boxes, player = set(), set(), set(), None
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            p = (x, y)
            if ch == WALL:
                walls.add(p)
            elif ch in (GOAL, BOX_ON_GOAL, PLAYER_ON_GOAL):
                goals.add(p)
            if ch in (BOX, BOX_ON_GOAL):
                boxes.add(p)
            if ch in (PLAYER, PLAYER_ON_GOAL):
                player = p
    return frozenset(walls), frozenset(goals), frozenset(boxes), player


def solve(grid, cap=4000000):
    walls, goals, boxes, player = parse(grid)
    if not boxes or len(boxes) != len(goals) or player is None:
        return None, "parse: box/goal/player mismatch"
    start = (player, boxes)
    if boxes == goals:
        return 0, "already solved"
    q = deque([(start, 0)])
    seen = {start}
    while q:
        (pl, bx), steps = q.popleft()
        for dx, dy in DIRS:
            nxt = (pl[0] + dx, pl[1] + dy)
            if nxt in walls:
                continue
            new_boxes = bx
            if nxt in bx:
                beyond = (nxt[0] + dx, nxt[1] + dy)
                if beyond in walls or beyond in bx:
                    continue
                new_boxes = frozenset((bx - {nxt}) | {beyond})
                if new_boxes == goals:
                    return steps + 1, "solved"
            state = (nxt, new_boxes)
            if state not in seen:
                seen.add(state)
                q.append((state, steps + 1))
            if len(seen) > cap:
                return None, "search cap exceeded"
    return None, "unsolvable"


def main():
    levels = load_levels()
    if not levels:
        print(f"[FAIL] 没能从 {LEVELS_JAVA} 解析出任何关卡，检查 new Level(...) 格式")
        return 1

    print(f"来源: {LEVELS_JAVA.as_posix()}")
    print(f"{'ID':<6}{'boxes':>6}{'goals':>6}{'java':>6}{'bfs':>6}  status")
    print("-" * 50)

    problems = []
    for lid, declared, grid in levels:
        walls, goals, boxes, player = parse(grid)
        bfs, status = solve(grid)
        if bfs is None:
            shown, verdict = "-", status
            problems.append(f"{lid}: {status}")
        elif bfs != declared:
            shown, verdict = str(bfs), f"mismatch (java={declared})"
            problems.append(f"{lid}: 声明 {declared} 步，实测 {bfs} 步")
        else:
            shown, verdict = str(bfs), "solved"
        print(f"{lid:<6}{len(boxes):>6}{len(goals):>6}{declared:>6}{shown:>6}  {verdict}")

    print("-" * 50)
    print(f"关卡数 {len(levels)}，问题 {len(problems)} 项")
    for p in problems:
        print("  ! " + p)
    if problems:
        print("[FAIL] 存在不可解关卡或最优步数与代码声明不一致")
        return 1
    print("[PASS] 全部可解，且最优步数与 Levels.java 一致")
    return 0


if __name__ == "__main__":
    sys.exit(main())
