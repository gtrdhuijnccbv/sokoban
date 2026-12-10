package com.hznu.sokoban;

import java.util.ArrayList;
import java.util.List;

/**
 * 关卡数据集中地。
 * 每关有稳定 id（间隔编号），显示序号由在 LEVELS 中的位置动态计算。
 * 中途插关 = LEVELS.add(index, new Level(...))，历史埋点/进度按 id 关联，不错位。
 *
 * v1.1 字段变化（自测意见 8、9）：
 * - star3Steps / star2Steps：每关独立星级门槛，≤star3 三星、≤star2 二星、其余一星；
 * - chainPush：是否允许"一球连推两个相邻箱子"（仅第三章四关开启）。
 * optimalSteps 与星级门槛均由 BFS 求解器实测（见 _verify_levels.py），手算一律不作数。
 */
public final class Levels {

    /** 稳定关卡 ID + 地图 + 最优步数 + 星级门槛 + 连推开关 */
    public static final class Level {
        public final String id;
        public final String[] grid;
        public final int optimalSteps;
        public final int star3Steps;
        public final int star2Steps;
        public final boolean chainPush;

        public Level(String id, int optimalSteps, int star3Steps, int star2Steps,
                     boolean chainPush, String... grid) {
            this.id = id;
            this.grid = grid;
            this.optimalSteps = optimalSteps;
            this.star3Steps = star3Steps;
            this.star2Steps = star2Steps;
            this.chainPush = chainPush;
        }
    }

    public static final List<Level> LEVELS = new ArrayList<>();

    static {
        // 第一章 · 空仓（1 箱）
        LEVELS.add(new Level("L10", 3, 4, 8, false,
                "#########",
                "#       #",
                "# @ $ . #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L20", 4, 5, 9, false,
                "########",
                "#      #",
                "#  $ . #",
                "#  @   #",
                "########"));
        LEVELS.add(new Level("L30", 6, 7, 11, false,
                "########",
                "#      #",
                "# .  $ #",
                "#   @  #",
                "#      #",
                "########"));
        LEVELS.add(new Level("L40", 7, 9, 13, false,
                "########",
                "#      #",
                "# .    #",
                "#   $  #",
                "# @    #",
                "########"));
        // 第二章 · 满仓（2 箱）
        LEVELS.add(new Level("L50", 5, 6, 10, false,
                "#########",
                "#       #",
                "#  $.   #",
                "# @  $. #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L60", 8, 9, 13, false,
                "########",
                "#      #",
                "# $  . #",
                "# @ $. #",
                "#      #",
                "########"));
        LEVELS.add(new Level("L70", 11, 12, 17, false,
                "##########",
                "#        #",
                "# @ $  . #",
                "#   $  . #",
                "#        #",
                "##########"));
        // 本章起启用「连推」（一个球推动相邻两个箱子），最优步数按连推重算
        LEVELS.add(new Level("L80", 12, 13, 18, true,
                "##########",
                "#        #",
                "#    ..  #",
                "#        #",
                "#  $$    #",
                "# @      #",
                "##########"));
        // 第三章 · 夜仓（3-4 箱）
        LEVELS.add(new Level("L90", 9, 10, 14, false,
                "##########",
                "#        #",
                "#  . . . #",
                "#  $ $ $ #",
                "#  @     #",
                "##########"));
        LEVELS.add(new Level("L100", 18, 19, 24, true,
                "###########",
                "#  ..  .  #",
                "#         #",
                "#   $     #",
                "#   $  $  #",
                "# @       #",
                "###########"));
        LEVELS.add(new Level("L110", 19, 20, 25, true,
                "###########",
                "#         #",
                "#    ..  .#",
                "#         #",
                "#  $$   $ #",
                "# @       #",
                "###########"));
        LEVELS.add(new Level("L120", 23, 23, 29, true,
                "###########",
                "#  ..  .. #",
                "#         #",
                "#  $$  $  #",
                "#      $  #",
                "# @       #",
                "###########"));
    }

    public static int size() {
        return LEVELS.size();
    }

    /** 显示序号从 1 开始；插关后自动顺延 */
    public static int displayNumber(Level level) {
        return LEVELS.indexOf(level) + 1;
    }

    /** 章节名按显示序号取：前 4 关第一章、5~8 关第二章、其余第三章 */
    public static String chapterName(int displayNumber) {
        if (displayNumber <= 4) return "第一章 · 空仓";
        if (displayNumber <= 8) return "第二章 · 满仓";
        return "第三章 · 夜仓";
    }

    private Levels() {}
}
