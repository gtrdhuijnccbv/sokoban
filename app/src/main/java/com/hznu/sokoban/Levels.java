package com.hznu.sokoban;

import java.util.ArrayList;
import java.util.List;

/**
 * 关卡数据集中地。
 * 每关有稳定 id（间隔编号），显示序号由在 LEVELS 中的位置动态计算。
 * 中途插关 = LEVELS.add(index, new Level(...))，历史埋点/进度按 id 关联，不错位。
 * optimalSteps 由 BFS 求解器算出（见 _verify_levels.py），用于三星评价。
 */
public final class Levels {

    /** 稳定关卡 ID + 地图 + 最优步数 */
    public static final class Level {
        public final String id;
        public final String[] grid;
        public final int optimalSteps;

        public Level(String id, int optimalSteps, String... grid) {
            this.id = id;
            this.grid = grid;
            this.optimalSteps = optimalSteps;
        }
    }

    public static final List<Level> LEVELS = new ArrayList<>();

    static {
        // 第一章 · 空仓（1 箱）
        LEVELS.add(new Level("L10", 3,
                "#########",
                "#       #",
                "# @ $ . #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L20", 4,
                "########",
                "#      #",
                "#  $ . #",
                "#  @   #",
                "########"));
        LEVELS.add(new Level("L30", 6,
                "########",
                "#      #",
                "# .  $ #",
                "#   @  #",
                "#      #",
                "########"));
        LEVELS.add(new Level("L40", 7,
                "########",
                "#      #",
                "# .    #",
                "#   $  #",
                "# @    #",
                "########"));
        // 第二章 · 满仓（2 箱）
        LEVELS.add(new Level("L50", 5,
                "#########",
                "#       #",
                "#  $.   #",
                "# @  $. #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L60", 8,
                "########",
                "#      #",
                "# $  . #",
                "# @ $. #",
                "#      #",
                "########"));
        LEVELS.add(new Level("L70", 11,
                "##########",
                "#        #",
                "# @ $  . #",
                "#   $  . #",
                "#        #",
                "##########"));
        LEVELS.add(new Level("L80", 12,
                "##########",
                "#        #",
                "# . $  . #",
                "# @ $    #",
                "#        #",
                "##########"));
        // 第三章 · 夜仓（3-4 箱）
        LEVELS.add(new Level("L90", 9,
                "##########",
                "#        #",
                "#  . . . #",
                "#  $ $ $ #",
                "#  @     #",
                "##########"));
        LEVELS.add(new Level("L100", 21,
                "###########",
                "#         #",
                "# @ $ $ $ #",
                "#  . . .  #",
                "#         #",
                "###########"));
        LEVELS.add(new Level("L110", 15,
                "############",
                "#          #",
                "# @$ $ $ $ #",
                "#  . . . . #",
                "#          #",
                "############"));
        LEVELS.add(new Level("L120", 22,
                "############",
                "#          #",
                "# @$ $ $ $ #",
                "#          #",
                "#  . . . . #",
                "#          #",
                "############"));
    }

    public static int size() {
        return LEVELS.size();
    }

    /** 显示序号从 1 开始；插关后自动顺延 */
    public static int displayNumber(Level level) {
        return LEVELS.indexOf(level) + 1;
    }

    private Levels() {}
}
