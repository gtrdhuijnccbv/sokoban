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

        // v1.4：看板入口移除，只保留首页的；弹性留白把说明压到底部
        View fill = new View(this);
        root.addView(fill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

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
                + "　·　★ " + Progress.totalStars(this) + "/" + (Levels.size() * 3)
                + (Settings.devMode(this) ? "　·　开发者模式（全解锁）" : ""));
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

    /** 关卡卡片：章节内编号 + 星数 + 锁定态。L 编号只在埋点/存档里保留 */
    private View levelCard(int index) {
        final Levels.Level lv = Levels.LEVELS.get(index);
        int best = Progress.bestStars(this, lv.id);
        boolean unlocked = Progress.isUnlocked(this, index);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setMinimumHeight(UiKit.dp(this, 92));
        card.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 18),
                UiKit.dp(this, 8), UiKit.dp(this, 16));

        int fill = unlocked ? (best > 0 ? 0xFFF7F0E2 : UiKit.PAPER) : 0xFFEDE7DC;
        int stroke = unlocked ? (best > 0 ? UiKit.GOAL : UiKit.LINE) : 0xFFD5CCBE;
        GradientDrawable base = UiKit.rounded(fill, 12, stroke, 1, this);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1A2E2A27), base, null));
        card.setClickable(unlocked);
        if (unlocked) {
            card.setOnClickListener(v -> {
                Intent it = new Intent(this, MainActivity.class);
                it.putExtra(MainActivity.EXTRA_LEVEL_INDEX, index);
                startActivity(it);
            });
        } else {
            // 未解锁：点击给提示，不进关卡
            card.setOnClickListener(v -> android.widget.Toast.makeText(this,
                    "请先通关前一关，或在首页设置里打开开发者模式", android.widget.Toast.LENGTH_SHORT).show());
        }

        TextView no = UiKit.text(this, lv.label(),
                24, unlocked ? UiKit.INK : 0xFFB0A79A);
        no.setGravity(Gravity.CENTER);
        card.addView(no);

        TextView stars = UiKit.text(this, unlocked ? UiKit.stars(best) : "— — —", 12,
                best > 0 ? UiKit.ACCENT : 0xFFC9C0B4);
        stars.setGravity(Gravity.CENTER);
        stars.setPadding(0, UiKit.dp(this, 6), 0, 0);
        card.addView(stars);

        return card;
    }
}
