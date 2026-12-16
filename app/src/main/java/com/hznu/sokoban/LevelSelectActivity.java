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
 * 关卡选择页（第二轮自测意见 2：首页只留一个入口，选关独立成页）。
 * 关卡网格、进度总览、看板入口都从 HomeActivity 搬到这里，按章节分组。
 */
public class LevelSelectActivity extends AppCompatActivity {

    private LinearLayout grid;
    private TextView summary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView sv = new ScrollView(this);
        // v1.3: 背景透明，露出 Backdrop 主题图
        sv.setFillViewport(true);
        sv.setClipToPadding(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 18), UiKit.dp(this, 16),
                UiKit.dp(this, 18), UiKit.dp(this, 28));
        sv.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 顶栏：返回 + 标题
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = UiKit.text(this, "←", 18, UiKit.INK);
        back.setGravity(Gravity.CENTER);
        GradientDrawable backBg = UiKit.rounded(UiKit.PAPER, 10, UiKit.LINE, 1, this);
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1A2E2A27), backBg, null));
        back.setClickable(true);
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                UiKit.dp(this, 40), UiKit.dp(this, 40));
        top.addView(back, backLp);

        TextView title = UiKit.text(this, "选择关卡", 20, UiKit.INK);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.leftMargin = UiKit.dp(this, 12);
        top.addView(title, titleLp);

        TextView count = UiKit.text(this, Levels.size() + " 关", 12, UiKit.MUTED);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        countLp.leftMargin = UiKit.dp(this, 8);
        top.addView(count, countLp);

        root.addView(top);

        summary = UiKit.text(this, "", 12, UiKit.ACCENT);
        summary.setPadding(UiKit.dp(this, 2), UiKit.dp(this, 12), 0, 0);
        root.addView(summary);

        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        root.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 内容不满一屏时，把看板入口与说明压到页面底部，避免下方大片空白
        View fill = new View(this);
        root.addView(fill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView dash = UiKit.button(this, "开发者看板", false,
                v -> startActivity(new Intent(this, DashboardActivity.class)));
        root.addView(dash, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView note = UiKit.text(this, "埋点数据实时重放自 events.csv，无联网上报", 11, UiKit.MUTED);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, UiKit.dp(this, 10), 0, 0);
        root.addView(note);

        setContentView(Backdrop.wrap(this, sv, R.drawable.bg_select, 0x3CF4EFE6));
    }

    @Override
    protected void onResume() {
        super.onResume();
        fillGrid();
        summary.setText("已通关 " + Progress.clearedCount(this) + "/" + Levels.size()
                + "　·　★ " + Progress.totalStars(this) + "/" + (Levels.size() * 3));
    }

    /** 按章节分组：每 4 关一段，段前加章节标题 */
    private void fillGrid() {
        grid.removeAllViews();
        int perChapter = 4;
        int perRow = 4;

        for (int start = 0; start < Levels.size(); start += perChapter) {
            int end = Math.min(start + perChapter, Levels.size());
            TextView label = UiKit.text(this, Levels.chapterName(start + 1), 12, UiKit.MUTED);
            label.setPadding(UiKit.dp(this, 4), UiKit.dp(this, 16), 0, UiKit.dp(this, 8));
            grid.addView(label);

            LinearLayout row = null;
            for (int i = start; i < end; i++) {
                int col = (i - start) % perRow;
                if (col == 0) {
                    row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    grid.addView(row);
                }
                row.addView(levelCard(i), cardParams(i));
            }
            // 补空位，保持最后一行卡片宽度与上面一致
            if (row != null) {
                int filled = (end - start) % perRow;
                if (filled != 0) {
                    for (int k = 0; k < perRow - filled; k++) {
                        row.addView(new View(this), cardParams(k));
                    }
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

    /** 关卡卡片：序号 + 章节 + 星数。不再显示星级步数门槛（第二轮意见 1） */
    private View levelCard(int index) {
        final Levels.Level lv = Levels.LEVELS.get(index);
        int best = Progress.bestStars(this, lv.id);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setMinimumHeight(UiKit.dp(this, 92));
        card.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 18),
                UiKit.dp(this, 8), UiKit.dp(this, 16));
        GradientDrawable base = UiKit.rounded(best > 0 ? 0xFFF7F0E2 : UiKit.PAPER,
                12, best > 0 ? UiKit.GOAL : UiKit.LINE, 1, this);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1A2E2A27), base, null));
        card.setClickable(true);
        card.setOnClickListener(v -> {
            Intent it = new Intent(this, MainActivity.class);
            it.putExtra(MainActivity.EXTRA_LEVEL_INDEX, index);
            startActivity(it);
        });

        TextView no = UiKit.text(this, String.valueOf(index + 1), 24, UiKit.INK);
        no.setGravity(Gravity.CENTER);
        card.addView(no);

        TextView stars = UiKit.text(this, UiKit.stars(best), 12,
                best > 0 ? UiKit.ACCENT : 0xFFC9C0B4);
        stars.setGravity(Gravity.CENTER);
        stars.setPadding(0, UiKit.dp(this, 6), 0, 0);
        card.addView(stars);

        return card;
    }
}
