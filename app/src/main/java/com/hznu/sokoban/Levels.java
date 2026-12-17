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
 * v1.4（自测意见 3.0）：增加章节内编号 chapter/indexInChapter，每章从 1 开始显示；
 *   L10/L20 等稳定 ID 保留，用于存档/埋点，防止章节内重号混淆。
 * v1.6 新增三种机制（第四章 L130~L160）：
 * - timeLimitSeconds：>0 为限时关卡，超时只能重玩；
 * - railAxis：'H' 本关箱子只能左右推、'V' 只能上下推、' ' 无轨道限制；
 * - 地图字符 'X'：障碍物，玩家与箱子均不可进入（与墙等价，但视觉独立）。
 * optimalSteps 与星级门槛均由 BFS 求解器实测（见 _verify_levels.py），手算一律不作数。
 */
public final class Levels {

    /** 稳定关卡 ID + 地图 + 最优步数 + 星级门槛 + 连推开关 + 限时 + 轨道 + 章节内编号 */
    public static final class Level {
        public final String id;
        public final String[] grid;
        public final int optimalSteps;
        public final int star3Steps;
        public final int star2Steps;
        public final boolean chainPush;
        public final int timeLimitSeconds;   // 0 = 不限时
        public final char railAxis;          // ' ' 无 / 'H' 只能左右推 / 'V' 只能上下推
        /** 第几章（1 起）与本章第几关（1 起），显示层用；L id 仍是存档/埋点主键 */
        public final int chapter;
        public final int indexInChapter;

        public Level(String id, int optimalSteps, int star3Steps, int star2Steps,
                     boolean chainPush, int timeLimitSeconds, char railAxis, String... grid) {
            this.id = id;
            this.grid = grid;
            this.optimalSteps = optimalSteps;
            this.star3Steps = star3Steps;
            this.star2Steps = star2Steps;
            this.chainPush = chainPush;
            this.timeLimitSeconds = timeLimitSeconds;
            this.railAxis = railAxis;
            // 按 id 推导章节：L10-L40 第一章、L50-L80 第二章、L90-L120 第三章、L130-L160 第四章；
            // 每章序号 = (L 数字/10 - 1) % 4 + 1
            int n = Integer.parseInt(id.substring(1)) / 10; // L10→1, L160→16
            this.chapter = (n - 1) / 4 + 1;
            this.indexInChapter = (n - 1) % 4 + 1;
        }

        /** 展示用标签，如「1-2」；L id 不显示给玩家，只在埋点/存档里保留 */
        public String label() {
            return chapter + "-" + indexInChapter;
        }
    }

    public static final List<Level> LEVELS = new ArrayList<>();

    static {
        // 第一章 · 空仓（1 箱）
        LEVELS.add(new Level("L10", 3, 4, 8, false, 0, ' ',
                "#########",
                "#       #",
                "# @ $ . #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L20", 4, 5, 9, false, 0, ' ',
                "########",
                "#      #",
                "#  $ . #",
                "#  @   #",
                "########"));
        LEVELS.add(new Level("L30", 6, 7, 11, false, 0, ' ',
                "########",
                "#      #",
                "# .  $ #",
                "#   @  #",
                "#      #",
                "########"));
        LEVELS.add(new Level("L40", 7, 9, 13, false, 0, ' ',
                "########",
                "#      #",
                "# .    #",
                "#   $  #",
                "# @    #",
                "########"));
        // 第二章 · 满仓（2 箱）
        LEVELS.add(new Level("L50", 5, 6, 10, false, 0, ' ',
                "#########",
                "#       #",
                "#  $.   #",
                "# @  $. #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L60", 8, 9, 13, false, 0, ' ',
                "########",
                "#      #",
                "# $  . #",
                "# @ $. #",
                "#      #",
                "########"));
        LEVELS.add(new Level("L70", 11, 12, 17, false, 0, ' ',
                "##########",
                "#        #",
                "# @ $  . #",
                "#   $  . #",
                "#        #",
                "##########"));
        // 本章起启用「连推」（一个球推动相邻两个箱子），最优步数按连推重算
        LEVELS.add(new Level("L80", 12, 13, 18, true, 0, ' ',
                "##########",
                "#        #",
                "#    ..  #",
                "#        #",
                "#  $$    #",
                "# @      #",
                "##########"));
        // 第三章 · 夜仓（3-4 箱）
        LEVELS.add(new Level("L90", 9, 10, 14, false, 0, ' ',
                "##########",
                "#        #",
                "#  . . . #",
                "#  $ $ $ #",
                "#  @     #",
                "##########"));
        LEVELS.add(new Level("L100", 18, 19, 24, true, 0, ' ',
                "###########",
                "#  ..  .  #",
                "#         #",
                "#   $     #",
                "#   $  $  #",
                "# @       #",
                "###########"));
        LEVELS.add(new Level("L110", 19, 20, 25, true, 0, ' ',
                "###########",
                "#         #",
                "#    ..  .#",
                "#         #",
                "#  $$   $ #",
                "# @       #",
                "###########"));
        LEVELS.add(new Level("L120", 23, 23, 29, true, 0, ' ',
                "###########",
                "#  ..  .. #",
                "#         #",
                "#  $$  $  #",
                "#      $  #",
                "# @       #",
                "###########"));

        // 第四章 · 机制（v1.6）：障碍 / 限时 / 水平轨道 / 垂直轨道
        LEVELS.add(new Level("L130", 12, 12, 16, false, 0, ' ',
                "#########",
                "#   .   #",
                "# X X   #",
                "#   $   #",
                "#   @   #",
                "#########"));
        LEVELS.add(new Level("L140", 12, 12, 16, false, 30, ' ',
                "#########",
                "#  .    #",
                "#   $   #",
                "#       #",
                "# $  .  #",
                "#   @   #",
                "#########"));
        LEVELS.add(new Level("L150", 11, 11, 15, false, 0, 'H',
                "#########",
                "# .   $ #",
                "#       #",
                "# @ $ . #",
                "#       #",
                "#########"));
        LEVELS.add(new Level("L160", 10, 10, 14, false, 0, 'V',
                "#########",
                "# .     #",
                "# $     #",
                "#       #",
                "#     . #",
                "#     $ #",
                "#   @   #",
                "#########"));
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
        if (displayNumber <= 12) return "第三章 · 夜仓";
        return "第四章 · 机制";
    }

    /** 由稳定 id 反查显示序号（1 起） */
    public static int displayNumber(String levelId) {
        for (int i = 0; i < LEVELS.size(); i++) {
            if (LEVELS.get(i).id.equals(levelId)) return i + 1;
        }
        return -1;
    }

    /** 埋点友好的章节位置串：如「第1章第2关」；与 L id 同时记录，防重号混淆 */
    public static String chapterLabel(String levelId) {
        int n = displayNumber(levelId);
        if (n < 0) return "-";
        Level lv = LEVELS.get(n - 1);
        return "第" + lv.chapter + "章第" + lv.indexInChapter + "关";
    }

    /** 某关的前一关（跨章连续）；第一关返回 null */
    public static Level previousOf(Level lv) {
        int n = displayNumber(lv.id);
        return (n <= 1) ? null : LEVELS.get(n - 2);
    }

    private Levels() {}
}
