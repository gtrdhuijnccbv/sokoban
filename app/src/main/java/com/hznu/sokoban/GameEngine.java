package com.hznu.sokoban;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 核心玩法引擎：解析地图、移动、推箱、撤销、胜利判定。
 * 用不可变的格子类型 + 状态栈实现撤销，逻辑与绘制解耦。
 *
 * v1.1 规则变化（自测意见 6、8）：
 * 1) 已归仓的箱子锁定，不能再被推动；
 * 2) 开启连推的关卡，允许一个小球同时推动前后相邻的两个箱子（省步数）；
 * 3) 星级改为每关独立门槛（star3 / star2），不再统一按最优步数比例算。
 */
public class GameEngine {

    public static final char WALL = '#', FLOOR = ' ', GOAL = '.';
    public static final char OBSTACLE = 'X';  // v1.6：障碍，玩家与箱子均不可进入
    public static final char BOX = '$', BOX_ON_GOAL = '*', PLAYER = '@', PLAYER_ON_GOAL = '+';

    private int rows, cols;
    private char[][] grid;
    private boolean[][] goalMask;
    private int playerX, playerY;
    private int steps, pushes, undos;
    private long startTime;
    private final Deque<Snapshot> history = new ArrayDeque<>();
    private Levels.Level level;
    private EventLogger logger;
    private OnEventListener listener;

    public interface OnEventListener {
        void onChange();
        void onWin(int steps, int pushes, int undos, long timeMs);
        void onBoxOnGoal();
    }

    private static class Snapshot {
        final char[][] grid;
        final int px, py, steps, pushes;
        Snapshot(char[][] grid, int px, int py, int steps, int pushes) {
            this.grid = copy(grid);
            this.px = px;
            this.py = py;
            this.steps = steps;
            this.pushes = pushes;
        }
    }

    private static char[][] copy(char[][] src) {
        char[][] out = new char[src.length][];
        for (int i = 0; i < src.length; i++) out[i] = src[i].clone();
        return out;
    }

    public GameEngine(EventLogger logger, OnEventListener listener) {
        this.logger = logger;
        this.listener = listener;
    }

    /** 载入关卡并重置计数 */
    public void load(Levels.Level lv) {
        this.level = lv;
        String[] g = lv.grid;
        rows = g.length;
        cols = 0;
        for (String row : g) cols = Math.max(cols, row.length());
        grid = new char[rows][cols];
        goalMask = new boolean[rows][cols];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                char c = x < g[y].length() ? g[y].charAt(x) : WALL;
                grid[y][x] = c;
                goalMask[y][x] = (c == GOAL || c == BOX_ON_GOAL || c == PLAYER_ON_GOAL);
                if (c == PLAYER || c == PLAYER_ON_GOAL) {
                    playerX = x;
                    playerY = y;
                }
            }
        }
        steps = pushes = undos = 0;
        history.clear();
        startTime = System.currentTimeMillis();
        logger.log("level_start", level.id, "attempt=1,start=" + startTime);
        if (listener != null) listener.onChange();
    }

    /** 玩家移动：dx/dy 为方向，返回是否有效移动 */
    public boolean move(int dx, int dy) {
        int nx = playerX + dx, ny = playerY + dy;
        if (!inBounds(nx, ny) || grid[ny][nx] == WALL || grid[ny][nx] == OBSTACLE) return false;

        char target = grid[ny][nx];
        if (target == BOX_ON_GOAL) return false; // 已归仓的箱子锁定

        int secondX = -1, secondY = -1;
        if (target == BOX) {
            // v1.6 轨道：本关箱子只能沿固定轴推动（H 只左右 / V 只上下）
            if (level.railAxis == 'H' && dx == 0) return false;
            if (level.railAxis == 'V' && dy == 0) return false;
            int bx = nx + dx, by = ny + dy;
            if (!inBounds(bx, by)) return false;
            char beyond = grid[by][bx];
            if (beyond == WALL || beyond == BOX_ON_GOAL || beyond == OBSTACLE) return false;
            if (beyond == BOX) {
                if (!level.chainPush) return false;
                int cx = bx + dx, cy = by + dy;
                if (!inBounds(cx, cy)) return false;
                char far = grid[cy][cx];
                if (far != FLOOR && far != GOAL) return false;
                secondX = cx;
                secondY = cy;
            }
        }

        history.push(new Snapshot(grid, playerX, playerY, steps, pushes));

        if (target == BOX) {
            int bx = nx + dx, by = ny + dy;
            if (secondX >= 0) {
                // 连推：远端的箱子先落位，近端箱子补进它原来的格子
                grid[secondY][secondX] = goalMask[secondY][secondX] ? BOX_ON_GOAL : BOX;
                grid[by][bx] = goalMask[by][bx] ? BOX_ON_GOAL : BOX;
                pushes += 2;
                if (goalMask[secondY][secondX] || goalMask[by][bx]) notifyBoxOnGoal();
            } else {
                boolean toGoal = goalMask[by][bx];
                grid[by][bx] = toGoal ? BOX_ON_GOAL : BOX;
                pushes++;
                if (toGoal) notifyBoxOnGoal();
            }
        }

        // 玩家落到新位置
        grid[playerY][playerX] = goalMask[playerY][playerX] ? GOAL : FLOOR;
        playerX = nx;
        playerY = ny;
        grid[playerY][playerX] = goalMask[playerY][playerX] ? PLAYER_ON_GOAL : PLAYER;

        steps++;
        logger.log("player_move", level.id, "step=" + steps);
        if (listener != null) listener.onChange();
        if (isSolved()) {
            long timeMs = System.currentTimeMillis() - startTime;
            logger.log("level_complete", level.id,
                    "steps=" + steps + ",pushes=" + pushes + ",undos=" + undos + ",time=" + timeMs);
            if (listener != null) listener.onWin(steps, pushes, undos, timeMs);
        }
        return true;
    }

    private void notifyBoxOnGoal() {
        if (listener != null) listener.onBoxOnGoal();
    }

    public void markStart() { startTime = System.currentTimeMillis(); }

    /** 撤销一步 */
    public void undo() {
        if (history.isEmpty()) return;
        Snapshot s = history.pop();
        grid = s.grid;
        playerX = s.px;
        playerY = s.py;
        steps = s.steps;
        pushes = s.pushes;
        undos++;
        logger.log("undo", level.id, "stepIndex=" + steps);
        if (listener != null) listener.onChange();
    }

    /** 重开当前关 */
    public void restart() {
        if (level != null) {
            logger.log("restart", level.id, "reason=manual");
            load(level);
        }
    }

    public boolean isSolved() {
        for (int y = 0; y < rows; y++)
            for (int x = 0; x < cols; x++)
                if (grid[y][x] == BOX) return false; // 还有箱子没归仓
        return true;
    }

    /** 星级：按关卡独立门槛，≤star3 三星，≤star2 二星，其余一星 */
    public int stars() {
        if (steps <= level.star3Steps) return 3;
        if (steps <= level.star2Steps) return 2;
        return 1;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }

    public char cellAt(int x, int y) { return grid[y][x]; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getSteps() { return steps; }
    public int getPushes() { return pushes; }
    public int getUndos() { return undos; }
    public Levels.Level getLevel() { return level; }
}
