package com.hznu.sokoban;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 主页面：关卡选择 + 看板入口（自测意见 1）。
 * 原来的选关是 AlertDialog 列表，现在改成同风格的关卡卡片网格，顺便解决"风格不一致"。
 */
public class HomeActivity extends AppCompatActivity {

    private LinearLayout grid;
    private TextView summary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(UiKit.BG);
        sv.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 22), UiKit.dp(this, 28),
                UiKit.dp(this, 22), UiKit.dp(this, 24));
        sv.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView overline = UiKit.text(this, "SOKOBAN · 12 LEVELS", 11, UiKit.MUTED);
        overline.setLetterSpacing(0.22f);
        root.addView(overline);

        TextView title = UiKit.text(this, "归仓", 32, UiKit.INK);
        title.setPadding(0, UiKit.dp(this, 6), 0, 0);
        root.addView(title);

        TextView sub = UiKit.text(this, "安静地整理，然后安心地离开", 13, UiKit.MUTED);
        sub.setPadding(0, UiKit.dp(this, 6), 0, 0);
        root.addView(sub);

        summary = UiKit.text(this, "", 12, UiKit.ACCENT);
        summary.setPadding(0, UiKit.dp(this, 14), 0, 0);
        root.addView(summary);

        UiKit.sectionLabel(this, root, "选择关卡");
        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        root.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(UiKit.spacer(this, 18));
        TextView dash = UiKit.button(this, "开发者看板", false,
                v -> startActivity(new Intent(this, DashboardActivity.class)));
        root.addView(dash, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView note = UiKit.text(this, "埋点数据实时重放自 events.csv，无联网上报", 11, UiKit.MUTED);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, UiKit.dp(this, 10), 0, 0);
        root.addView(note);

        setContentView(sv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fillGrid();
        summary.setText("已通关 " + Progress.clearedCount(this) + "/" + Levels.size()
                + "　·　★ " + Progress.totalStars(this) + "/" + (Levels.size() * 3));
    }

    private void fillGrid() {
        grid.removeAllViews();
        int perRow = 3;
        LinearLayout row = null;
        for (int i = 0; i < Levels.size(); i++) {
            if (i % perRow == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                grid.addView(row);
            }
            row.addView(levelCard(i), cardParams(i));
        }
        // 末尾补空位，保证最后一行卡片宽度与上面一致
        if (row != null) {
            int rest = perRow - Levels.size() % perRow;
            if (Levels.size() % perRow != 0) {
                for (int k = 0; k < rest; k++) {
                    View pad = new View(this);
                    row.addView(pad, cardParams(k));
                }
            }
        }
    }

    private LinearLayout.LayoutParams cardParams(int index) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(UiKit.dp(this, 4), UiKit.dp(this, 4), UiKit.dp(this, 4), UiKit.dp(this, 4));
        return p;
    }

    private View levelCard(int index) {
        final Levels.Level lv = Levels.LEVELS.get(index);
        int best = Progress.bestStars(this, lv.id);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 12),
                UiKit.dp(this, 12), UiKit.dp(this, 12));
        GradientDrawable base = UiKit.rounded(best > 0 ? 0xFFF7F0E2 : UiKit.PAPER,
                12, best > 0 ? UiKit.GOAL : UiKit.LINE, 1, this);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1A2E2A27), base, null));
        card.setClickable(true);
        card.setOnClickListener(v -> {
            Intent it = new Intent(this, MainActivity.class);
            it.putExtra(MainActivity.EXTRA_LEVEL_INDEX, index);
            startActivity(it);
        });

        TextView no = UiKit.text(this, "第 " + (index + 1) + " 关", 15, UiKit.INK);
        card.addView(no);

        TextView bestStep = UiKit.text(this, "三星 ≤" + lv.star3Steps + " 步", 11, UiKit.MUTED);
        bestStep.setPadding(0, UiKit.dp(this, 3), 0, UiKit.dp(this, 6));
        card.addView(bestStep);

        card.addView(UiKit.text(this, stars(best), 13, best > 0 ? UiKit.ACCENT : 0xFFC9C0B4));
        return card;
    }

    /** 例：★★☆ */
    static String stars(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < n ? "★" : "☆");
        return sb.toString();
    }
}
