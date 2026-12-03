# -*- coding: utf-8 -*-
"""BFS 校验 12 关是否可解，并计算最优步数（玩家移动步数）。"""
from collections import deque

WALL, FLOOR, GOAL = '#', ' ', '.'
BOX, BOX_ON_GOAL, PLAYER, PLAYER_ON_GOAL = '$', '*', '@', '+'

LEVELS = {
    "L10": [
        "#########",
        "#       #",
        "# @ $ . #",
        "#       #",
        "#########",
    ],
    "L20": [
        "########",
        "#      #",
        "#  $ . #",
        "#  @   #",
        "########",
    ],
    "L30": [
        "#######",
        "#  .  #",
        "#  $  #",
        "#  @  #",
        "#######",
    ],
    "L40": [
        "########",
        "#      #",
        "# .    #",
        "#   $  #",
        "# @    #",
        "########",
    ],
    "L50": [
        "#########",
        "#       #",
        "# @$ $. #",
        "#       #",
        "#########",
    ],
    "L60": [
        "########",
        "#      #",
        "# $  . #",
        "# @ $. #",
        "#      #",
        "########",
    ],
    "L70": [
        "#########",
        "#       #",
        "#  $.   #",
        "# @  $. #",
        "#       #",
        "#########",
    ],
    "L80": [
        "##########",
        "#        #",
        "# . $  . #",
        "# @ $    #",
        "#        #",
        "##########",
    ],
    "L90": [
        "##########",
        "#        #",
        "# @$ $ $.#",
        "#        #",
        "##########",
    ],
    "L100": [
        "##########",
        "#        #",
        "#  . . . #",
        "#  $ $ $ #",
        "#  @     #",
        "##########",
    ],
    "L110": [
        "###########",
        "#         #",
        "# @$ $ $ $.#",
        "#         #",
        "###########",
    ],
    "L120": [
        "###########",
        "#         #",
        "#  . . . .#",
        "#  $ $ $ $#",
        "#  @      #",
        "###########",
    ],
}

DIRS = [(0, -1), (0, 1), (-1, 0), (1, 0)]  # up down left right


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


def solve(grid, cap=500000):
    walls, goals, boxes, player = parse(grid)
    if not boxes or len(boxes) != len(goals) or player is None:
        return None, "parse: box/goal/player mismatch"
    start = (player, boxes)
    goal_state = boxes == goals
    if goal_state:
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


print(f"{'ID':<6}{'boxes':>6}{'goals':>6}{'optimal':>9}  status")
print("-" * 44)
results = {}
for lid, grid in LEVELS.items():
    walls, goals, boxes, player = parse(grid)
    steps, status = solve(grid)
    results[lid] = steps
    print(f"{lid:<6}{len(boxes):>6}{len(goals):>6}{(str(steps) if steps is not None else '-'):>9}  {status}")
