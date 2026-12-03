package com.hznu.sokoban;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 核心玩法引擎：解析地图、移动、推箱、撤销、胜利判定。
 * 用不可变的格子类型 + 状态栈实现撤销，逻辑与绘制解耦。
 */
public class GameEngine {

    public static final char WALL = '#', FLOOR = ' ', GOAL = '.';
    public static final char BOX = '$', BOX_ON_GOAL = '*', PLAYER = '@', PLAYER_ON_GOAL = '+';

    private int rows, cols;
    private char[][] grid;
    private int playerX, playerY;
    private int steps, pushes, undos;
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
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                char c = x < g[y].length() ? g[y].charAt(x) : WALL;
                grid[y][x] = c;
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
        if (!inBounds(nx, ny) || grid[ny][nx] == WALL) return false;

        char target = grid[ny][nx];
        char playerCell = grid[playerY][playerX];

        history.push(new Snapshot(grid, playerX, playerY, steps, pushes));

        if (target == BOX || target == BOX_ON_GOAL) {
            int bx = nx + dx, by = ny + dy;
            if (!inBounds(bx, by) || grid[by][bx] == WALL
                    || grid[by][bx] == BOX || grid[by][bx] == BOX_ON_GOAL) {
                history.pop();
                return false;
            }
            // 推动箱子
            boolean boxWasOnGoal = (target == BOX_ON_GOAL);
            boolean boxNowOnGoal = (grid[by][bx] == GOAL);
            grid[by][bx] = boxNowOnGoal ? BOX_ON_GOAL : BOX;
            grid[ny][nx] = (playerCell == PLAYER_ON_GOAL) ? PLAYER_ON_GOAL : PLAYER;
            pushes++;
            if (boxNowOnGoal && !boxWasOnGoal && listener != null) listener.onBoxOnGoal();
        }

        // 玩家落到新位置
        grid[playerY][playerX] = (playerCell == PLAYER_ON_GOAL) ? GOAL : FLOOR;
        playerX = nx;
        playerY = ny;
        char dest = grid[playerY][playerX];
        grid[playerY][playerX] = (dest == GOAL) ? PLAYER_ON_GOAL : PLAYER;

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

    private long startTime;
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
                if (grid[y][x] == BOX) return false; // 还有箱子没在目标上
        return true;
    }

    /** 三星：步数<=最优=3星，<=最优*1.5=2星，否则1星 */
    public int stars() {
        if (steps <= level.optimalSteps) return 3;
        if (steps <= level.optimalSteps * 1.5) return 2;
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
