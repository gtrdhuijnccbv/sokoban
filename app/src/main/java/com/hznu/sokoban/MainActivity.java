package com.hznu.sokoban;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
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
    private android.widget.FrameLayout backdrop;
    private GameEngine engine;
    private EventLogger logger;
    private TextView tvStep;
    private TextView tvTitle, tvChapter;
    private int currentIndex = 0;
    private boolean won = false;
    private android.app.Dialog winDialog;
    // v1.6 限时机制
    private TextView rule;
    private CountDownTimer timer;
    private boolean timedOut = false;
    private int remainSeconds = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger = new EventLogger(this);
        logger.log("session", "-", "app_open");

        currentIndex = getIntent().getIntExtra(EXTRA_LEVEL_INDEX, 0);
        if (currentIndex < 0 || currentIndex >= Levels.size()) currentIndex = 0;
        // v1.4：普通模式下拦截未解锁关卡（防止外部 Intent 绕过选关页的锁定）
        if (!Progress.isUnlocked(this, currentIndex)) {
            currentIndex = firstUnlockedIndex();
            android.widget.Toast.makeText(this,
                    "该关卡尚未解锁，请先通关前一关", android.widget.Toast.LENGTH_SHORT).show();
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        // v1.3: 背景透明，露出 Backdrop 主题图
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

        // v1.4：方向键移到「游戏界面下方、图例上方」（点击四角移动已移除，滑动继续保留）
        DPadView dpad = new DPadView(this);
        dpad.setOnDirectionListener((dx, dy) -> {
            if (!won && !timedOut) engine.move(dx, dy);
        });
        int dpadSize = UiKit.dp(this, 104);
        LinearLayout dpadRow = new LinearLayout(this);
        dpadRow.setGravity(Gravity.CENTER_HORIZONTAL);
        dpadRow.addView(dpad, new LinearLayout.LayoutParams(dpadSize, dpadSize));
        root.addView(dpadRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(new LegendView(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        rule = UiKit.text(this,
                "用方向键或滑动屏幕移动小球，把箱子推到菱形仓库位上；已归仓的箱子不能再被推动。",
                11, UiKit.MUTED);
        rule.setGravity(Gravity.CENTER);
        rule.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 4),
                UiKit.dp(this, 6), UiKit.dp(this, 6));
        root.addView(rule);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.addView(UiKit.button(this, "撤销", true, v -> engine.undo()), btnLp(0));
        bar.addView(UiKit.button(this, "重开", true, v -> engine.restart()), btnLp(8));
        bar.addView(UiKit.button(this, "返回", false, v -> leave()), btnLp(8));
        root.addView(bar);

        backdrop = Backdrop.wrap(this, root,
                Backdrop.chapterDrawable(Levels.displayNumber(Levels.LEVELS.get(currentIndex))), 0x4DF4EFE6);
        setContentView(backdrop);

        engine = new GameEngine(logger, this);
        gameView.setEngine(engine);
        gameView.setOnDirectionListener(new GameView.OnDirectionListener() {
            @Override public void onDirection(int dx, int dy) {
                if (!won && !timedOut) engine.move(dx, dy);
            }
            @Override public void onUndo() { engine.undo(); }
        });
        loadLevel(currentIndex);
    }

    /** 普通模式下首个未通关的关卡索引（至少第 1 关） */
    private int firstUnlockedIndex() {
        for (int i = 0; i < Levels.size(); i++) {
            if (Progress.bestStars(this, Levels.LEVELS.get(i).id) == 0) return i;
        }
        return 0;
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
        timedOut = false;
        cancelTimer();
        engine.load(Levels.LEVELS.get(index));
        engine.markStart();
        Levels.Level lv = engine.getLevel();
        // v1.4：每章从 1 开始编号，标题显示章节内位置（如 2-3）；L 编号只进埋点/存档，不显示
        tvTitle.setText(lv.label());
        tvChapter.setText(Levels.chapterName(Levels.displayNumber(lv)));
        updateRule(lv);
        if (backdrop != null) {
            Backdrop.switchImage(this, backdrop, Backdrop.chapterDrawable(Levels.displayNumber(lv)));
        }
        refreshInfo();
        gameView.requestLayout();
        // v1.6 限时关：启动倒计时
        if (lv.timeLimitSeconds > 0) {
            remainSeconds = lv.timeLimitSeconds;
            timer = new CountDownTimer(lv.timeLimitSeconds * 1000L, 1000) {
                @Override public void onTick(long ms) {
                    remainSeconds = (int) Math.ceil(ms / 1000.0);
                    refreshInfo();
                }
                @Override public void onFinish() {
                    remainSeconds = 0;
                    refreshInfo();
                    onTimeout();
                }
            }.start();
        }
    }

    private void updateRule(Levels.Level lv) {
        String s = "用方向键或滑动屏幕移动小球，把箱子推到菱形仓库位上；已归仓的箱子不能再被推动。";
        if (lv.railAxis == 'H') s += "本关箱子只能左右移动（水平轨道）。";
        if (lv.railAxis == 'V') s += "本关箱子只能上下移动（垂直轨道）。";
        if (lv.timeLimitSeconds > 0) s += "本关限时 " + lv.timeLimitSeconds + " 秒，超时只能重玩。";
        rule.setText(s);
    }

    private void cancelTimer() {
        if (timer != null) { timer.cancel(); timer = null; }
    }

    private void onTimeout() {
        if (won || timedOut) return;
        timedOut = true;
        logger.log("level_timeout", engine.getLevel().id,
                "timeLimit=" + engine.getLevel().timeLimitSeconds);
        showTimeoutDialog();
    }

    private void showTimeoutDialog() {
        Levels.Level lv = engine.getLevel();
        LinearLayout card = UiKit.card(this);
        card.setPadding(UiKit.dp(this, 22), UiKit.dp(this, 24),
                UiKit.dp(this, 22), UiKit.dp(this, 18));

        TextView head = UiKit.text(this, "时间到", 19, UiKit.INK);
        head.setGravity(Gravity.CENTER);
        card.addView(head);

        TextView line = UiKit.text(this,
                "本关限时 " + lv.timeLimitSeconds + " 秒，超时只能重玩。", 13, UiKit.MUTED);
        line.setGravity(Gravity.CENTER);
        line.setPadding(0, UiKit.dp(this, 12), 0, UiKit.dp(this, 4));
        card.addView(line);

        card.addView(UiKit.spacer(this, 14));
        card.addView(UiKit.divider(this));
        card.addView(UiKit.spacer(this, 14));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.addView(UiKit.button(this, "重玩", true, v -> {
            dismissWin();
            loadLevel(currentIndex);
        }), btnLp(0));
        card.addView(actions);

        winDialog = UiKit.dialog(this, card);
        winDialog.show();
    }

    private void refreshInfo() {
        if (engine.getLevel() == null) return;
        // 第二轮意见 1：步数行只报当前步数，不再显示三星/二星的步数门槛
        Levels.Level lv = engine.getLevel();
        if (lv.timeLimitSeconds > 0) {
            tvStep.setText("步数 " + engine.getSteps() + "　·　剩余 " + remainSeconds + " 秒");
        } else {
            tvStep.setText("步数 " + engine.getSteps());
        }
    }

    /** 返回关卡选择页：先记一条退出埋点，再关闭本页 */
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
        // v1.4：震动/音效受设置面板控制
        if (Settings.vibrate(this)) {
            Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                try { vib.vibrate(30); } catch (Exception ignored) {}
            }
        }
        Sound.chime(this);
    }

    @Override
    public void onWin(int steps, int pushes, int undos, long timeMs) {
        won = true;
        cancelTimer();
        int stars = engine.stars();
        Progress.record(this, engine.getLevel().id, stars);
        Sound.chime(this);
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

        TextView starView = UiKit.text(this, UiKit.stars(stars), 34, UiKit.ACCENT);
        starView.setGravity(Gravity.CENTER);
        starView.setPadding(0, UiKit.dp(this, 12), 0, UiKit.dp(this, 10));
        card.addView(starView);

        TextView line1 = UiKit.text(this, "第 " + Levels.displayNumber(lv) + " 关　步数 " + steps, 14, UiKit.INK);
        line1.setGravity(Gravity.CENTER);
        card.addView(line1);

        // 第二轮意见 1：不暴露星级步数门槛，只给方向性提示
        String hint = stars == 3 ? "完美归仓，一步没多走"
                : stars == 2 ? "再省几步，三星就是你的"
                : "路线还能更短，重玩一次试试";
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
        actions.addView(UiKit.button(this, last ? "返回选关" : "下一关", true, v -> {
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
    protected void onResume() {
        super.onResume();
        Sound.startMusic(this);
    }

    @Override
    protected void onPause() {
        Sound.stopMusic();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        dismissWin();
        cancelTimer();
        Sound.stopMusic();
        logger.log("session", "-", "app_close");
        super.onDestroy();
    }
}
