package com.hznu.sokoban;

import android.content.Context;
import android.content.SharedPreferences;

/** 本地最佳星级存档：主页面据此显示每关拿过的最好成绩（不联网、不上报）。 */
public final class Progress {

    private static final String PREF = "sokoban_progress";

    private Progress() {}

    public static int bestStars(Context c, String levelId) {
        return prefs(c).getInt("stars_" + levelId, 0);
    }

    /** 只升不降：重玩拿了更低的星级不会覆盖历史最好成绩 */
    public static void record(Context c, String levelId, int stars) {
        if (stars <= bestStars(c, levelId)) return;
        prefs(c).edit().putInt("stars_" + levelId, stars).apply();
    }

    public static int clearedCount(Context c) {
        int n = 0;
        for (Levels.Level lv : Levels.LEVELS) if (bestStars(c, lv.id) > 0) n++;
        return n;
    }

    public static int totalStars(Context c) {
        int n = 0;
        for (Levels.Level lv : Levels.LEVELS) n += bestStars(c, lv.id);
        return n;
    }

    /**
     * 关卡是否解锁（自测意见 3.0）。
     * 开发者模式全开；普通模式要求前一关已通关（跨章亦然：第 5 关需第 4 关通关）。
     */
    public static boolean isUnlocked(Context c, int index) {
        if (Settings.devMode(c)) return true;
        if (index <= 0) return true;
        Levels.Level prev = Levels.LEVELS.get(index - 1);
        return bestStars(c, prev.id) > 0;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }
}
