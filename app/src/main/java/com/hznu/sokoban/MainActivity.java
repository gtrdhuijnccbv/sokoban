package com.hznu.sokoban;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 关卡页：顶部「第 X 关」+ 步数条，中间棋盘，底部撤销/重开/返回（自测意见 2、5）。
 * 关卡 ID（L10…）只用于埋点，不在界面上展示。
 */
public class MainActivity extends AppCompatActivity implements GameEngine.OnEventListener {

    public static final String EXTRA_LEVEL_INDEX = "level_index";

    private GameView gameView;
    private GameEngine engine;
    private EventLogger logger;
    private TextView tvStep;
    private TextView tvTitle, tvChapter;
    private int currentIndex = 0;
    private boolean won = false;
    private android.app.Dialog winDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger = new EventLogger(this);
        logger.log("session", "-", "app_open");

        currentIndex = getIntent().getIntExtra(EXTRA_LEVEL_INDEX, 0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(UiKit.BG);
        int side = UiKit.dp(this, 14);
        root.setPadding(side, UiKit.dp(this, 18), side, UiKit.dp(this, 16));

        // 第一行：第 X 关 + 章节名（ID 隐藏）
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tvTitle = UiKit.text(this, "", 20, UiKit.INK);
        tvTitle.setId(View.generateViewId());
        titleRow.addView(tvTitle, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tvChapter = UiKit.text(this, "", 11, UiKit.MUTED);
        titleRow.addView(tvChapter);
        root.addView(titleRow);
        this.tvTitle = tvTitle;
        this.tvChapter = tvChapter;

        // 第二行：步数单独一行，加底色
        tvStep = UiKit.text(this, "", 13, UiKit.INK);
        tvStep.setGravity(Gravity.CENTER);
        tvStep.setPadding(0, UiKit.dp(this, 9), 0, UiKit.dp(this, 9));
        tvStep.setBackground(UiKit.rounded(UiKit.STEP_BG, 10, 0, 0, this));
        LinearLayout.LayoutParams stepLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stepLp.topMargin = UiKit.dp(this, 10);
        root.addView(tvStep, stepLp);

        gameView = new GameView(this);
        LinearLayout.LayoutParams gvp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        gvp.topMargin = UiKit.dp(this, 8);
        root.addView(gameView, gvp);

        root.addView(new LegendView(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView rule = UiKit.text(this,
                "滑动屏幕或点击四角移动小球，把箱子推到菱形仓库位上；已归仓的箱子不能再被推动。",
                11, UiKit.MUTED);
        rule.setGravity(Gravity.CENTER);
        rule.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 4),
                UiKit.dp(this, 6), UiKit.dp(this, 10));
        root.addView(rule);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.addView(UiKit.button(this, "撤销", true, v -> engine.undo()), btnLp(0));
        bar.addView(UiKit.button(this, "重开", true, v -> engine.restart()), btnLp(8));
        bar.addView(UiKit.button(this, "返回", false, v -> leave()), btnLp(8));
        root.addView(bar);

        setContentView(root);

        engine = new GameEngine(logger, this);
        gameView.setEngine(engine);
        gameView.setOnDirectionListener(new GameView.OnDirectionListener() {
            @Override public void onDirection(int dx, int dy) {
                if (!won) engine.move(dx, dy);
            }
            @Override public void onUndo() { engine.undo(); }
        });
        loadLevel(currentIndex);
    }

    private LinearLayout.LayoutParams btnLp(int leftGapDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.leftMargin = UiKit.dp(this, leftGapDp);
        return p;
    }

    private void loadLevel(int index) {
        if (index < 0 || index >= Levels.size()) return;
        if (engine.getLevel() != null && !won) {
            logger.log("level_exit", engine.getLevel().id,
                    "steps=" + engine.getSteps() + ",reason=switch");
        }
        currentIndex = index;
        won = false;
        engine.load(Levels.LEVELS.get(index));
        engine.markStart();
        Levels.Level lv = engine.getLevel();
        tvTitle.setText("第 " + Levels.displayNumber(lv) + " 关");
        tvChapter.setText(Levels.chapterName(Levels.displayNumber(lv)));
        refreshInfo();
        gameView.requestLayout();
    }

    private void refreshInfo() {
        if (engine.getLevel() == null) return;
        Levels.Level lv = engine.getLevel();
        tvStep.setText("步数 " + engine.getSteps()
                + "　·　三星 ≤" + lv.star3Steps + " 步"
                + "　·　二星 ≤" + lv.star2Steps + " 步");
    }

    /** 返回主页面：先记一条退出埋点，再关闭本页 */
    private void leave() {
        if (engine != null && engine.getLevel() != null && !won) {
            logger.log("level_exit", engine.getLevel().id,
                    "steps=" + engine.getSteps() + ",reason=back");
        }
        finish();
    }

    @Override
    public void onBackPressed() {
        leave();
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
        Progress.record(this, engine.getLevel().id, stars);
        showWinDialog(steps, pushes, undos, timeMs, stars);
    }

    private void showWinDialog(int steps, int pushes, int undos, long timeMs, int stars) {
        Levels.Level lv = engine.getLevel();
        boolean last = currentIndex + 1 >= Levels.size();

        LinearLayout card = UiKit.card(this);
        card.setPadding(UiKit.dp(this, 22), UiKit.dp(this, 22),
                UiKit.dp(this, 22), UiKit.dp(this, 18));

        TextView head = UiKit.text(this, "归仓成功", 19, UiKit.INK);
        card.addView(head);

        TextView starView = UiKit.text(this, HomeActivity.stars(stars), 34, UiKit.ACCENT);
        starView.setGravity(Gravity.CENTER);
        starView.setPadding(0, UiKit.dp(this, 12), 0, UiKit.dp(this, 10));
        card.addView(starView);

        TextView line1 = UiKit.text(this, "第 " + Levels.displayNumber(lv) + " 关　步数 " + steps, 14, UiKit.INK);
        line1.setGravity(Gravity.CENTER);
        card.addView(line1);

        String hint = stars == 3 ? "已达三星标准，步数 ≤" + lv.star3Steps
                : "再省 " + Math.max(1, steps - (stars == 2 ? lv.star3Steps : lv.star2Steps))
                  + " 步可升一星（三星 ≤" + lv.star3Steps + " 步）";
        TextView line2 = UiKit.text(this, hint, 12, UiKit.MUTED);
        line2.setGravity(Gravity.CENTER);
        line2.setPadding(0, UiKit.dp(this, 6), 0, UiKit.dp(this, 2));
        card.addView(line2);

        TextView line3 = UiKit.text(this,
                "推动 " + pushes + "　撤销 " + undos + "　用时 " + (timeMs / 1000) + " 秒",
                12, UiKit.MUTED);
        line3.setGravity(Gravity.CENTER);
        card.addView(line3);

        card.addView(UiKit.spacer(this, 14));
        card.addView(UiKit.divider(this));
        card.addView(UiKit.spacer(this, 14));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.addView(UiKit.button(this, "重玩", false, v -> {
            dismissWin();
            loadLevel(currentIndex);
        }), btnLp(0));
        actions.addView(UiKit.button(this, last ? "回主页面" : "下一关", true, v -> {
            dismissWin();
            if (last) finish();
            else loadLevel(currentIndex + 1);
        }), btnLp(10));
        card.addView(actions);

        winDialog = UiKit.dialog(this, card);
        winDialog.show();
    }

    private void dismissWin() {
        if (winDialog != null && winDialog.isShowing()) winDialog.dismiss();
        winDialog = null;
    }

    @Override
    protected void onDestroy() {
        dismissWin();
        logger.log("session", "-", "app_close");
        super.onDestroy();
    }
}
