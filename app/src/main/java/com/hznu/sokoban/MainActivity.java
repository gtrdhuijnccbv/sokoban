package com.hznu.sokoban;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** 主界面：游戏区 + 步数/星级信息 + 撤销/重开/选关/看板 按钮 */
public class MainActivity extends AppCompatActivity implements GameEngine.OnEventListener {

    private GameView gameView;
    private GameEngine engine;
    private EventLogger logger;
    private TextView tvInfo;
    private int currentIndex = 0;
    private boolean won = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger = new EventLogger(this);
        logger.log("session", "-", "app_open");

        // 代码构建 UI（无需 XML 布局，减少文件与构建风险）
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF4EFE6);

        tvInfo = new TextView(this);
        tvInfo.setTextColor(0xFF2E2A27);
        tvInfo.setTextSize(16);
        tvInfo.setGravity(Gravity.CENTER);
        tvInfo.setPadding(0, 24, 0, 12);
        root.addView(tvInfo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        gameView = new GameView(this);
        LinearLayout.LayoutParams gvp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        gameView.setLayoutParams(gvp);
        root.addView(gameView);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(0, 12, 0, 24);
        bar.addView(button("撤销", v -> engine.undo()));
        bar.addView(button("重开", v -> engine.restart()));
        bar.addView(button("选关", v -> showLevelSelect()));
        bar.addView(button("看板", v -> startActivity(new Intent(this, DashboardActivity.class))));
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);

        engine = new GameEngine(logger, this);
        gameView.setEngine(engine);
        gameView.setOnDirectionListener(new GameView.OnDirectionListener() {
            @Override public void onDirection(int dx, int dy) {
                if (!won) engine.move(dx, dy);
            }
            @Override public void onUndo() { engine.undo(); }
        });
        loadLevel(0);
    }

    private Button button(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundColor(0xFF3B4A4F);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(8, 0, 8, 0);
        b.setLayoutParams(p);
        b.setOnClickListener(l);
        return b;
    }

    private void loadLevel(int index) {
        if (index < 0 || index >= Levels.size()) return;
        if (engine != null && engine.getLevel() != null && !won) {
            logger.log("level_exit", engine.getLevel().id,
                    "steps=" + engine.getSteps() + ",reason=switch");
        }
        currentIndex = index;
        won = false;
        engine.load(Levels.LEVELS.get(index));
        engine.markStart();
        refreshInfo();
    }

    private void refreshInfo() {
        if (engine.getLevel() == null) return;
        Levels.Level lv = engine.getLevel();
        tvInfo.setText("第 " + Levels.displayNumber(lv) + " 关 · " + lv.id
                + "    步数 " + engine.getSteps() + "/" + lv.optimalSteps);
    }

    @Override
    public void onChange() {
        gameView.invalidate();
        refreshInfo();
    }

    @Override
    public void onBoxOnGoal() {
        gameView.celebrateBoxOnGoal();
        Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vib != null && vib.hasVibrator()) {
            try { vib.vibrate(30); } catch (Exception ignored) {}
        }
    }

    @Override
    public void onWin(int steps, int pushes, int undos, long timeMs) {
        won = true;
        int stars = engine.stars();
        String starStr = new String(new char[stars]).replace("\0", "★")
                + new String(new char[3 - stars]).replace("\0", "☆");
        String msg = "步数 " + steps + "（最优 " + engine.getLevel().optimalSteps + "）\n"
                + "推动 " + pushes + " · 撤销 " + undos + "\n"
                + "用时 " + (timeMs / 1000) + " 秒\n\n" + starStr;
        new AlertDialog.Builder(this)
                .setTitle("归仓成功")
                .setMessage(msg)
                .setPositiveButton(currentIndex + 1 < Levels.size() ? "下一关" : "完成",
                        (d, w) -> {
                            if (currentIndex + 1 < Levels.size()) loadLevel(currentIndex + 1);
                            else Toast.makeText(this, "全部通关，恭喜！", Toast.LENGTH_SHORT).show();
                        })
                .setNeutralButton("重玩", (d, w) -> loadLevel(currentIndex))
                .setCancelable(false)
                .show();
    }

    private void showLevelSelect() {
        String[] names = new String[Levels.size()];
        for (int i = 0; i < Levels.size(); i++)
            names[i] = "第 " + (i + 1) + " 关 · " + Levels.LEVELS.get(i).id;
        new AlertDialog.Builder(this)
                .setTitle("选择关卡")
                .setItems(names, (d, which) -> loadLevel(which))
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        logger.log("session", "-", "app_close");
        super.onDestroy();
    }
}
