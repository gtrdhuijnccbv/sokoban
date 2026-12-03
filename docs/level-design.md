# 关卡设计表（重点1 证据源 → PPT P3–P4）

> 每加一关填一行。ID 用间隔编号（L10/L20…），显示序号由 List 位置动态算，插关不改历史数据。
> **最优步数由 BFS 求解器算出**（见 `_verify_levels.py`），与 `Levels.java` 中 optimalSteps 一致。

| ID | 显示序号 | 章节/主题 | 箱/目标 | 最优步数 | 设计意图（机制递进） |
|----|---------|----------|:------:|:-------:|---------------------|
| L10 | 1 | 入门·空仓 | 1/1 | 3 | 直线推，零门槛，第一次归位爽感 |
| L20 | 2 | 入门·空仓 | 1/1 | 4 | 绕行，理解站到箱子另一侧 |
| L30 | 3 | 入门·空仓 | 1/1 | 6 | 多绕一步，空间感建立 |
| L40 | 4 | 入门·空仓 | 1/1 | 7 | 远近判断，引出撤销 |
| L50 | 5 | 进阶·满仓 | 2/2 | 5 | 双箱入门，两个归位点 |
| L60 | 6 | 进阶·满仓 | 2/2 | 8 | 箱子相对位置协调 |
| L70 | 7 | 进阶·满仓 | 2/2 | 11 | 顺序依赖，先推哪个 |
| L80 | 8 | 进阶·满仓 | 2/2 | 12 | 综合小考，路径规划 |
| L90 | 9 | 挑战·夜仓 | 3/3 | 9 | 三箱协同起步 |
| L100 | 10 | 挑战·夜仓 | 3/3 | 21 | 强顺序依赖，认知负荷升级 |
| L110 | 11 | 挑战·夜仓 | 4/4 | 15 | 四箱对齐，空间规划 |
| L120 | 12 | 挑战·夜仓 | 4/4 | 22 | 终章，四箱远距离综合 |

## BFS 校验记录（可复现）

```
L10  box=1 goal=1 optimal= 3 solved
L20  box=1 goal=1 optimal= 4 solved
L30  box=1 goal=1 optimal= 6 solved
L40  box=1 goal=1 optimal= 7 solved
L50  box=2 goal=2 optimal= 5 solved
L60  box=2 goal=2 optimal= 8 solved
L70  box=2 goal=2 optimal=11 solved
L80  box=2 goal=2 optimal=12 solved
L90  box=3 goal=3 optimal= 9 solved
L100 box=3 goal=3 optimal=21 solved
L110 box=4 goal=4 optimal=15 solved
L120 box=4 goal=4 optimal=22 solved
```
12 关全部可解，无死关。

## 插关记录
（暂无。示例：在 L50 与 L60 间插入 L55，填此行。）
