package com.hznu.sokoban;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/**
 * 悬浮设置窗（自测意见 3.0）：震动 / 音效 / 音乐 / 开发者模式。
 * 自绘卡片风格与 UiKit.dialog 一致，四个开关即时写 SharedPreferences。
 */
public final class SettingsDialog {

    private SettingsDialog() {}

    public static void show(Context c) {
        LinearLayout card = UiKit.card(c);
        card.setPadding(UiKit.dp(c, 22), UiKit.dp(c, 20), UiKit.dp(c, 22), UiKit.dp(c, 18));

        TextView head = UiKit.text(c, "设置", 19, UiKit.INK);
        card.addView(head);

        TextView sub = UiKit.text(c, "声音与测试选项即时生效", 11, UiKit.MUTED);
        sub.setPadding(0, UiKit.dp(c, 4), 0, UiKit.dp(c, 10));
        card.addView(sub);

        card.addView(row(c, "震动反馈", Settings.KEY_VIBRATE, Settings.vibrate(c), null));
        card.addView(row(c, "音效", Settings.KEY_SFX, Settings.sfx(c), null));
        card.addView(row(c, "背景音乐", Settings.KEY_MUSIC, Settings.music(c), null));
        card.addView(row(c, "开发者模式（解锁全部关卡）", Settings.KEY_DEV_MODE,
                Settings.devMode(c), null));

        TextView note = UiKit.text(c, "开发者模式仅供测试：开启后可进入任意关卡", 10, UiKit.MUTED);
        note.setPadding(0, UiKit.dp(c, 10), 0, 0);
        card.addView(note);

        card.addView(UiKit.spacer(c, 12));
        TextView close = UiKit.button(c, "完成", true, null);
        card.addView(close, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Dialog d = new Dialog(c);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(card);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(UiKit.dp(c, 320), WindowManager.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.CENTER);
        }
        close.setOnClickListener(v -> d.dismiss());
        d.setCanceledOnTouchOutside(true);
        d.show();
    }

    private static View row(Context c, String title, String key, boolean checked,
                            CompoundButton.OnCheckedChangeListener extra) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, UiKit.dp(c, 8), 0, UiKit.dp(c, 8));

        TextView label = UiKit.text(c, title, 14, UiKit.INK);
        row.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(c);
        sw.setChecked(checked);
        // 只在用户主动点击时落盘：程序化 setChecked / View 状态恢复不得改写设置，
        // 否则打开设置窗就可能把开发者模式、音乐等开关全部重置成"开"。
        sw.setOnClickListener(v -> {
            boolean on = sw.isChecked();
            Settings.set(c, key, on);
            if (extra != null) extra.onCheckedChanged(sw, on);
        });
        row.addView(sw);
        return row;
    }
}
