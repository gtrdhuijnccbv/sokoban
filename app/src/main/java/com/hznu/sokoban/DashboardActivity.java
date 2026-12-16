package com.hznu.sokoban;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

/**
 * 开发者看板：埋点核心指标（通过率 / 撤销均值 / 流失）。
 * 自测意见 3：补返回键，并改成与游戏一致的纸色卡片风格。
 */
public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventLogger logger = new EventLogger(this);
        logger.rebuildFromCsv(); // CSV 是唯一事实源

        ScrollView sv = new ScrollView(this);
        // v1.3: 背景透明，露出 Backdrop 主题图
        sv.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(UiKit.dp(this, 20), UiKit.dp(this, 20),
                UiKit.dp(this, 20), UiKit.dp(this, 28));
        sv.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = UiKit.button(this, "← 返回", false, v -> finish());
        top.addView(back, new LinearLayout.LayoutParams(
                UiKit.dp(this, 92), ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView title = UiKit.text(this, "体验看板", 22, UiKit.INK);
        title.setGravity(Gravity.CENTER);
        top.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView holder = new TextView(this);
        top.addView(holder, new LinearLayout.LayoutParams(UiKit.dp(this, 92),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(top);

        TextView cap = UiKit.text(this,
                "通过率 = 通关 / 开始；撤销均值越低越顺；流失 = 中途退出次数", 11, UiKit.MUTED);
        cap.setPadding(0, UiKit.dp(this, 10), 0, 0);
        root.addView(cap);

        // 总览
        UiKit.sectionLabel(this, root, "总览");
        LinearLayout overview = UiKit.card(this);
        overview.setOrientation(LinearLayout.HORIZONTAL);
        int starts = 0, completes = 0;
        for (Levels.Level lv : Levels.LEVELS) {
            starts += logger.startsByLevel.getOrDefault(lv.id, 0);
            completes += logger.completesByLevel.getOrDefault(lv.id, 0);
        }
        overview.addView(metric("会话数", String.valueOf(logger.sessionCount)), weight());
        overview.addView(metric("已通关", completes + " 次"), weight());
        overview.addView(metric("总通过率", (starts == 0 ? 0 : completes * 100 / starts) + "%"), weight());
        root.addView(overview);

        // 分关卡
        UiKit.sectionLabel(this, root, "分关卡数据");
        LinearLayout list = UiKit.card(this);
        list.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 6),
                UiKit.dp(this, 16), UiKit.dp(this, 6));
        Map<String, Integer> pass = logger.passRate();
        Map<String, Integer> undos = logger.avgUndos();
        for (int i = 0; i < Levels.size(); i++) {
            Levels.Level lv = Levels.LEVELS.get(i);
            int p = pass.getOrDefault(lv.id, -1);
            int u = undos.getOrDefault(lv.id, 0);
            int ex = logger.exitsByLevel.getOrDefault(lv.id, 0);
            list.addView(levelRow(i, lv, p, u, ex));
            if (i < Levels.size() - 1) list.addView(UiKit.divider(this));
        }
        root.addView(list);

        TextView foot = UiKit.text(this,
                "数据源：" + logger.getCsvFile().getAbsolutePath(), 10, UiKit.MUTED);
        foot.setPadding(0, UiKit.dp(this, 14), 0, 0);
        root.addView(foot);

        setContentView(Backdrop.wrap(this, sv, R.drawable.bg_dashboard, 0x3CF4EFE6));
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        return p;
    }

    private LinearLayout metric(String label, String value) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        TextView v = UiKit.text(this, value, 20, UiKit.INK);
        v.setGravity(Gravity.CENTER);
        TextView k = UiKit.text(this, label, 11, UiKit.MUTED);
        k.setGravity(Gravity.CENTER);
        k.setPadding(0, UiKit.dp(this, 4), 0, 0);
        l.addView(v);
        l.addView(k);
        return l;
    }

    private LinearLayout levelRow(int index, Levels.Level lv, int pass, int undo, int exit) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, UiKit.dp(this, 10), 0, UiKit.dp(this, 10));

        LinearLayout first = new LinearLayout(this);
        first.setOrientation(LinearLayout.HORIZONTAL);
        first.setGravity(Gravity.CENTER_VERTICAL);
        // v1.4：显示章节内编号（每章从 1 起），右侧仍显示 L 编号防止重号混淆
        TextView name = UiKit.text(this, Levels.chapterLabel(lv.id), 14, UiKit.INK);
        first.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView id = UiKit.text(this, lv.id, 10, UiKit.MUTED);
        id.setPadding(0, 0, UiKit.dp(this, 10), 0);
        first.addView(id);
        TextView rate = UiKit.text(this, pass < 0 ? "未开始" : pass + "%", 14,
                pass < 0 ? UiKit.MUTED : (pass >= 50 ? 0xFF3B6D11 : UiKit.ACCENT));
        first.addView(rate);
        row.addView(first);

        TextView detail = UiKit.text(this, "撤销均值 " + undo + "　·　流失 " + exit, 11, UiKit.MUTED);
        detail.setPadding(0, UiKit.dp(this, 3), 0, 0);
        row.addView(detail);
        return row;
    }
}
