package com.hznu.sokoban;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 设置项持久化（自测意见 3.0）：震动 / 音效 / 音乐 / 开发者模式。
 *
 * 开发者模式是测试用临时开关：打开后所有关卡可进入（跳过解锁校验），
 * 关闭后普通用户必须通关前一关才能进入下一关。
 */
public final class Settings {

    private static final String PREF = "sokoban_settings";
    public static final String KEY_VIBRATE = "vibrate";
    public static final String KEY_SFX = "sfx";
    public static final String KEY_MUSIC = "music";
    public static final String KEY_DEV_MODE = "dev_mode";

    private Settings() {}

    public static boolean get(Context c, String key, boolean def) {
        return prefs(c).getBoolean(key, def);
    }

    public static void set(Context c, String key, boolean value) {
        prefs(c).edit().putBoolean(key, value).apply();
    }

    public static boolean vibrate(Context c) { return get(c, KEY_VIBRATE, true); }
    public static boolean sfx(Context c) { return get(c, KEY_SFX, true); }
    public static boolean music(Context c) { return get(c, KEY_MUSIC, false); }
    /** 开发者模式默认关闭：普通用户必须逐关解锁 */
    public static boolean devMode(Context c) { return get(c, KEY_DEV_MODE, false); }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }
}
