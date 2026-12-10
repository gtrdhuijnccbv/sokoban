package com.hznu.sokoban;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 统一视觉规范的 UI 小工具：主页面、关卡页、看板、弹窗共用同一套配色与控件样式，
 * 避免各页面各写一套导致风格不一（自测意见 3、4）。
 */
public final class UiKit {

    /** 与 docs/art-spec.md 六色规范一致 */
    public static final int BG = 0xFFF4EFE6;
    public static final int PAPER = 0xFFFFFDF8;
    public static final int INK = 0xFF2E2A27;
    public static final int MUTED = 0xFF8A837B;
    public static final int LINE = 0xFFDED4C4;
    public static final int PRIMARY = 0xFF3B4A5F;
    public static final int ACCENT = 0xFFB5651D;
    public static final int BOX = 0xFFD98352;
    public static final int GOAL = 0xFF8FA79B;
    public static final int WALL = 0xFFC9C0B4;
    public static final int STEP_BG = 0xFFEADFCF;

    private UiKit() {}

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable rounded(int fill, float radiusDp, int stroke, float strokeDp, Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0) d.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        return d;
    }

    public static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    /** 主按钮：深墨蓝实心；次按钮：纸色描边 */
    public static TextView button(Context c, String s, boolean primary, View.OnClickListener l) {
        TextView b = text(c, s, 15, primary ? Color.WHITE : INK);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 8), dp(c, 12), dp(c, 8), dp(c, 12));
        GradientDrawable base = primary
                ? rounded(PRIMARY, 10, 0, 0, c)
                : rounded(PAPER, 10, LINE, 1, c);
        b.setBackground(new RippleDrawable(
                ColorStateList.valueOf(primary ? 0x33FFFFFF : 0x1A2E2A27), base, null));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(l);
        return b;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams weight(float w) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
    }

    public static View spacer(Context c, int hDp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, hDp)));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.8f))));
        return v;
    }

    /** 卡片：纸白底 + 细描边 + 圆角，所有页面统一 */
    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14));
        l.setBackground(rounded(PAPER, 14, LINE, 1, c));
        return l;
    }

    /** 例：★★☆ */
    public static String stars(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < n ? "★" : "☆");
        return sb.toString();
    }

    public static void sectionLabel(Context c, LinearLayout parent, String s) {
        TextView t = text(c, s, 12, MUTED);
        t.setPadding(dp(c, 4), dp(c, 14), 0, dp(c, 8));
        parent.addView(t);
    }

    /** 统一弹窗：透明窗口 + 自绘卡片，替代默认 AlertDialog 的白底方角 */
    public static Dialog dialog(Context c, View content) {
        Dialog d = new Dialog(c);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(content);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setLayout(dp(c, 300), ViewGroup.LayoutParams.WRAP_CONTENT);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams p = w.getAttributes();
            p.dimAmount = 0.35f;
            w.setAttributes(p);
        }
        d.setCanceledOnTouchOutside(false);
        return d;
    }
}
