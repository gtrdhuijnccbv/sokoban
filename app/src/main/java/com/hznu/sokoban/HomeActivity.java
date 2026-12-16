package com.hznu.sokoban;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 首页 / 封面页。
 *
 * v1.2：选关搬到 {@link LevelSelectActivity}，首页只留一个入口。
 * v1.3（第二轮自测意见 2.0）：看板入口放回首页，与「进入关卡」并列；
 *       背景改为 AI 生成的仓库主题图（见 {@link Backdrop}）。
 */
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 状态栏与首页渐变的顶部同色，避免出现一条白带
        getWindow().setStatusBarColor(0xFFFDF9F1);

        FrameLayout root = new FrameLayout(this);

        // 右上角设置图标（自测意见 3.0）：点击弹出悬浮设置窗
        TextView gear = UiKit.text(this, "⚙", 22, UiKit.PRIMARY);
        gear.setGravity(Gravity.CENTER);
        GradientDrawable gearBg = UiKit.rounded(UiKit.PAPER, 12, UiKit.LINE, 1, this);
        gear.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1A2E2A27), gearBg, null));
        gear.setClickable(true);
        gear.setOnClickListener(v -> SettingsDialog.show(this));
        FrameLayout.LayoutParams gearLp = new FrameLayout.LayoutParams(
                UiKit.dp(this, 44), UiKit.dp(this, 44));
        gearLp.gravity = Gravity.TOP | Gravity.END;
        gearLp.topMargin = UiKit.dp(this, 42);
        gearLp.rightMargin = UiKit.dp(this, 18);
        root.addView(gear, gearLp);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(UiKit.dp(this, 28), UiKit.dp(this, 56),
                UiKit.dp(this, 28), UiKit.dp(this, 22));
        root.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView overline = UiKit.text(this, "SOKOBAN · 12 LEVELS", 11, UiKit.MUTED);
        overline.setLetterSpacing(0.22f);
        content.addView(overline);

        TextView title = UiKit.text(this, "归仓", 46, UiKit.INK);
        title.setLetterSpacing(0.06f);
        title.setPadding(0, UiKit.dp(this, 10), 0, 0);
        content.addView(title);

        View rule = new View(this);
        rule.setBackgroundColor(UiKit.ACCENT);
        LinearLayout.LayoutParams ruleLp = new LinearLayout.LayoutParams(
                UiKit.dp(this, 40), UiKit.dp(this, 3));
        ruleLp.topMargin = UiKit.dp(this, 14);
        content.addView(rule, ruleLp);

        TextView sub = UiKit.text(this, "把散落的箱子送回仓库位，\n安静地整理，然后安心地离开。",
                13, UiKit.MUTED);
        sub.setLineSpacing(UiKit.dp(this, 5), 1f);
        sub.setPadding(0, UiKit.dp(this, 16), 0, 0);
        content.addView(sub);

        // 中段留白，让标题与按钮各占一块，避免"上下两张皮"
        View flex = new View(this);
        content.addView(flex, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView enter = UiKit.text(this, "进入关卡", 17, Color.WHITE);
        enter.setGravity(Gravity.CENTER);
        enter.setPadding(0, UiKit.dp(this, 18), 0, UiKit.dp(this, 18));
        GradientDrawable cta = UiKit.rounded(UiKit.PRIMARY, 16, 0, 0, this);
        enter.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), cta, null));
        enter.setElevation(UiKit.dp(this, 6));
        enter.setClickable(true);
        enter.setFocusable(true);
        enter.setOnClickListener(v -> startActivity(new Intent(this, LevelSelectActivity.class)));
        content.addView(enter, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // v1.3：开发者看板入口回到首页，与「进入关卡」并列
        TextView dash = UiKit.button(this, "开发者看板", false,
                v -> startActivity(new Intent(this, DashboardActivity.class)));
        LinearLayout.LayoutParams dashLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dashLp.topMargin = UiKit.dp(this, 10);
        content.addView(dash, dashLp);

        TextView tip = UiKit.text(this, "12 关 · 3 章 · 一步一归仓", 11, UiKit.MUTED);
        tip.setGravity(Gravity.CENTER);
        tip.setPadding(0, UiKit.dp(this, 12), 0, 0);
        content.addView(tip);

        View footerGap = new View(this);
        content.addView(footerGap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.28f));

        TextView version = UiKit.text(this, "归仓 v" + versionName() + " · HZNU", 10, 0xFFA79E92);
        version.setGravity(Gravity.CENTER);
        content.addView(version);

        setContentView(Backdrop.wrap(this, root, R.drawable.bg_home, 0));
    }

    /** 版本号从安装包读取，升版只改 build.gradle 一处 */
    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "1.2";
        }
    }
}
