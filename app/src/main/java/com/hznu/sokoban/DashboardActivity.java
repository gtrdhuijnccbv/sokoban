package com.hznu.sokoban;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

/** 开发者看板：展示埋点核心指标（通过率/撤销率/流失），证据源 → PPT P6-P7 */
public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventLogger logger = new EventLogger(this);
        logger.rebuildFromCsv(); // 从 CSV 重建统计，保证看板与日志一致

        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F4EFE6"));
        int pad = 40;
        root.setPadding(pad, pad, pad, pad);

        root.addView(title("用户体验看板（埋点实时数据）"));
        root.addView(line("指标口径：通过率=通关/开始；撤销均值越低越顺；流失=中途退出次数"));
        root.addView(line("────────────────────────"));

        Map<String, Integer> pass = logger.passRate();
        Map<String, Integer> undos = logger.avgUndos();
        for (Levels.Level lv : Levels.LEVELS) {
            String id = lv.id;
            int p = pass.getOrDefault(id, -1);
            int u = undos.getOrDefault(id, 0);
            int ex = logger.exitsByLevel.getOrDefault(id, 0);
            String pStr = p < 0 ? "未开始" : p + "%";
            root.addView(line(lv.id + "  通过率 " + pStr + "  撤销均值 " + u + "  流失 " + ex));
        }

        root.addView(line("────────────────────────"));
        root.addView(line("会话数：" + logger.sessionCount));
        root.addView(line("提示：CSV 路径 " + logger.getCsvFile().getAbsolutePath()));
        sv.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    private TextView title(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.parseColor("#2E2A27"));
        t.setTextSize(18);
        t.setPadding(0, 0, 0, 24);
        return t;
    }

    private TextView line(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.parseColor("#2E2A27"));
        t.setTextSize(14);
        t.setPadding(0, 8, 0, 8);
        return t;
    }
}
