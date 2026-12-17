# -*- coding: utf-8 -*-
"""从 Levels.java 读取全部关卡，实测最短步数，并核对代码里声明的 optimalSteps / star3 / star2。

单一事实来源：关卡数据只在 Levels.java 维护，本脚本不再自带一份副本，
避免"脚本里的关卡"和"App 里的关卡"漂移（历史上就漂过一次：脚本里 L30 最优 1 步、
L50/L90/L110 箱子数与目标数不匹配，而 App 里那三关是多箱关）。

v1.1 求解规则与 GameEngine 严格一致：
  - 已归仓（在目标点上）的箱子锁定，不能再被推动；
  - chainPush 为 true 的关卡允许"一球连推两个相邻箱子"，步数只算 1 步。
求解用 Dijkstra（状态 = 箱子集合 + 小球位置，代价 = 走位步数 + 1），
只对"推箱"转移展开、走位距离用 BFS 精确计算，因此得到的仍是最少总步数，
但状态数远小于逐格 BFS，4 箱关也能秒出结果。

用法：
    python _verify_levels.py
退出码：
    0 = 全部关卡可解，且实测步数、星级门槛、连推收益均自洽
    1 = 存在不可解 / 声明步数不符 / 门槛倒挂 / 解析失败
"""
import heapq
import re
import sys
from collections import deque
from pathlib import Path

WALL, GOAL, OBST = '#', '.', 'X'
BOX, BOX_ON_GOAL, PLAYER, PLAYER_ON_GOAL = '$', '*', '@', '+'

LEVELS_JAVA = Path(__file__).with_name("app") / "src/main/java/com/hznu/sokoban/Levels.java"

# new Level("L10", 3, 4, 8, false, 0, ' ', "#########", ...)
LEVEL_RE = re.compile(
    r'new\s+Level\(\s*"([^"]+)"\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(true|false)\s*,\s*(\d+)\s*,\s*\'([^\\\'])\'\s*,'
    r'\s*((?:"[^"]*"\s*,?\s*)+)\)',
    re.S,
)

DIRS = [(0, -1), (0, 1), (-1, 0), (1, 0)]  # up down left right


def load_levels(path=LEVELS_JAVA):
    """返回 [{id, optimal, star3, star2, chain, time, rail, rows}, ...]，按文件里出现的顺序。"""
    src = path.read_text(encoding="utf-8")
    out = []
    for m in LEVEL_RE.finditer(src):
        out.append({
            "id": m.group(1),
            "optimal": int(m.group(2)),
            "star3": int(m.group(3)),
            "star2": int(m.group(4)),
            "chain": m.group(5) == "true",
            "time": int(m.group(6)),
            "rail": m.group(7),
            "rows": re.findall(r'"([^"]*)"', m.group(8)),
        })
    return out


def parse(grid):
    walls, goals, boxes, player = set(), set(), set(), None
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            p = (x, y)
            if ch in (WALL, OBST):
                walls.add(p)
            elif ch in (GOAL, BOX_ON_GOAL, PLAYER_ON_GOAL):
                goals.add(p)
            if ch in (BOX, BOX_ON_GOAL):
                boxes.add(p)
            if ch in (PLAYER, PLAYER_ON_GOAL):
                player = p
    return frozenset(walls), frozenset(goals), frozenset(boxes), player


def solve(grid, chain=False, rail=' ', cap=900000):
    """返回 (最少步数 | None, 状态)。规则与 GameEngine 一致（含障碍 'X' 与轨道方向约束）。"""
    walls, goals, boxes, player = parse(grid)
    if not boxes or len(boxes) != len(goals) or player is None:
        return None, "parse: box/goal/player mismatch"
    if boxes == goals:
        return 0, "already solved"
    grow = {g[1] for g in goals}
    gcol = {g[0] for g in goals}

    def dead(b):
        """贴墙死锁剪枝：箱子被卡在无目标的行/列上，永远推不出去。"""
        if b in goals:
            return False
        x, y = b
        up, dn = (x, y - 1) in walls, (x, y + 1) in walls
        lf, rt = (x - 1, y) in walls, (x + 1, y) in walls
        if (up or dn) and (lf or rt):
            return True
        if (up or dn) and y not in grow:
            return True
        if (lf or rt) and x not in gcol:
            return True
        return False

    def walk(start, blocked):
        dist = {start: 0}
        q = deque([start])
        while q:
            x, y = q.popleft()
            for dx, dy in DIRS:
                n = (x + dx, y + dy)
                if n in walls or n in blocked or n in dist:
                    continue
                dist[n] = dist[(x, y)] + 1
                q.append(n)
        return dist

    pq = [(0, boxes, player)]
    best = {(boxes, player): 0}
    visited = 0
    while pq:
        cost, bx, pl = heapq.heappop(pq)
        if best.get((bx, pl), 1 << 30) < cost:
            continue
        if bx == goals:            # 代价非等长，必须弹出时才能判定最优
            return cost, "solved"
        visited += 1
        if visited > cap:
            return None, "search cap exceeded"
        dist = walk(pl, bx)
        for b in bx:
            if b in goals:          # 已归仓锁定
                continue
            for dx, dy in DIRS:
                if rail == 'H' and dy != 0:   # 水平轨道：只能左右推
                    continue
                if rail == 'V' and dx != 0:   # 垂直轨道：只能上下推
                    continue
                back = (b[0] - dx, b[1] - dy)
                if back not in dist:
                    continue
                nxt = (b[0] + dx, b[1] + dy)
                if nxt in walls:
                    continue
                if nxt in bx:
                    if not chain:
                        continue
                    c = nxt
                    if c in goals:  # 前方箱子已锁定，推不动
                        continue
                    far = (c[0] + dx, c[1] + dy)
                    if far in walls or far in bx:
                        continue
                    if dead(c) or dead(far):
                        continue
                    nb = frozenset((bx - {b, c}) | {c, far})
                else:
                    if dead(nxt):
                        continue
                    nb = frozenset((bx - {b}) | {nxt})
                # 推完之后小球停在箱子的原位置 b
                state = (nb, b)
                nc = cost + dist[back] + 1
                if nc < best.get(state, 1 << 30):
                    best[state] = nc
                    heapq.heappush(pq, (nc, nb, b))
    return None, "unsolvable"


def main():
    levels = load_levels()
    if not levels:
        print(f"[FAIL] 没能从 {LEVELS_JAVA} 解析出任何关卡，检查 new Level(...) 格式")
        return 1

    print(f"来源: {LEVELS_JAVA.as_posix()}")
    print(f"{'ID':<6}{'箱':>3}{'仓':>3}{'连推':>5}{'声明':>5}{'实测':>5}{'不连推':>7}{'三星':>5}{'二星':>5}  status")
    print("-" * 66)

    problems = []
    saves = 0
    for lv in levels:
        walls, goals, boxes, player = parse(lv["rows"])
        bfs, status = solve(lv["rows"], lv["chain"], lv["rail"])
        plain = "-"
        if lv["chain"]:
            off, _ = solve(lv["rows"], False, lv["rail"])
            plain = "-" if off is None else str(off)
            if off is not None and bfs is not None and off > bfs:
                saves += 1

        if bfs is None:
            shown, verdict = "-", status
            problems.append(f"{lv['id']}: {status}")
        elif bfs != lv["optimal"]:
            shown, verdict = str(bfs), f"mismatch (java={lv['optimal']})"
            problems.append(f"{lv['id']}: 声明 {lv['optimal']} 步，实测 {bfs} 步")
        elif lv["star3"] < lv["optimal"] or lv["star2"] <= lv["star3"]:
            shown, verdict = str(bfs), "star threshold invalid"
            problems.append(f"{lv['id']}: 星级门槛 {lv['star3']}/{lv['star2']} 与最优 {bfs} 不自洽")
        elif lv["chain"] and (plain == "-" or int(plain) < bfs):
            shown, verdict = str(bfs), "chain push broken"
            problems.append(f"{lv['id']}: 串联后步数反而更多（不连推 {plain}）")
        else:
            shown, verdict = str(bfs), "solved"
        print(f"{lv['id']:<6}{len(boxes):>3}{len(goals):>3}{('yes' if lv['chain'] else '-'):>5}"
              f"{lv['optimal']:>5}{shown:>5}{plain:>7}{lv['star3']:>5}{lv['star2']:>5}  {verdict}")

    print("-" * 66)
    print(f"关卡数 {len(levels)}，问题 {len(problems)} 项")
    for p in problems:
        print("  ! " + p)
    print(f"连推有效关卡 {saves} 关（要求 ≥2，否则机制等于白做）")
    if problems:
        print("[FAIL] 存在不可解关卡或步数/门槛声明不一致")
        return 1
    if saves < 2:
        print("[FAIL] 连推机制没有体现出省步数效果")
        return 1
    print("[PASS] 全部可解，最优步数与星级门槛均与 Levels.java 一致，连推确有收益")
    return 0


if __name__ == "__main__":
    sys.exit(main())
