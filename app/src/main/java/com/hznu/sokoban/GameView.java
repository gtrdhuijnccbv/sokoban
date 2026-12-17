package com.hznu.sokoban;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * 自定义绘制：极简杂志风配色，网格/墙/箱子/仓库位/小球，归位回弹反馈。
 *
 * v1.1：
 * - 仓库位由空心圆改为菱形，避免和小球（实心圆）混淆（自测意见 5）；
 * - 格子尺寸改为每帧按当前关卡重算，修复"从第 10 关起画面显示不完整"
 *   （旧版只在 onMeasure 里算一次，换到更宽的关卡后仍用旧格子尺寸）。
 */
public class GameView extends View {

    private static final int C_BG = UiKit.BG;
    private static final int C_WALL = UiKit.WALL;
    private static final int C_BOX = UiKit.BOX;
    private static final int C_BOX_ON = UiKit.ACCENT;
    private static final int C_GOAL = UiKit.GOAL;
    private static final int C_PLAYER = UiKit.PRIMARY;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private GameEngine engine;
    private int cell;
    private float ox, oy;
    private float boxPulse = 0f;
    private long lastSwipe = 0;
    private float downX, downY;

    private static final int SWIPE_THRESHOLD = 24;

    public interface OnDirectionListener {
        void onDirection(int dx, int dy);
        void onUndo();
    }
    private OnDirectionListener dirListener;

    public GameView(Context c) { super(c); init(); }
    public GameView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        // v1.3：背景透明，让 Backdrop 的主题图透出来（墙/箱子仍各自绘制）
        setBackgroundColor(android.graphics.Color.TRANSPARENT);
    }

    public void setEngine(GameEngine e) { this.engine = e; }

    public void setOnDirectionListener(OnDirectionListener l) { this.dirListener = l; }

    public void celebrateBoxOnGoal() {
        boxPulse = 1f;
        ValueAnimator anim = ValueAnimator.ofFloat(1f, 0f);
        anim.setDuration(220);
        anim.addUpdateListener(a -> {
            boxPulse = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    /** 按当前关卡的行列数与控件可用空间重算格子尺寸，居中摆放 */
    private void computeGeometry() {
        if (engine == null) return;
        int cols = engine.getCols(), rows = engine.getRows();
        if (cols <= 0 || rows <= 0) return;
        int availW = getWidth() - getPaddingLeft() - getPaddingRight();
        int availH = getHeight() - getPaddingTop() - getPaddingBottom();
        if (availW <= 0 || availH <= 0) return;
        cell = Math.min(availW / (cols + 1), availH / (rows + 1));
        if (cell < 8) cell = 8;
        ox = getPaddingLeft() + (availW - cell * cols) / 2f;
        oy = getPaddingTop() + (availH - cell * rows) / 2f;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        computeGeometry();
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (engine == null) return;
        computeGeometry();
        int rows = engine.getRows(), cols = engine.getCols();
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float px = ox + x * cell, py = oy + y * cell;
                char ch = engine.cellAt(x, y);
                switch (ch) {
                    case GameEngine.WALL:
                        paint.setColor(C_WALL);
                        paint.setStyle(Paint.Style.FILL);
                        c.drawRect(px, py, px + cell, py + cell, paint);
                        break;
                    case GameEngine.GOAL:
                        drawGoal(c, px, py, C_GOAL);
                        break;
                    case GameEngine.BOX:
                        drawBox(c, px, py, false);
                        break;
                    case GameEngine.BOX_ON_GOAL:
                        drawGoal(c, px, py, C_GOAL);
                        drawBox(c, px, py, true);
                        break;
                    case GameEngine.PLAYER:
                        drawPlayer(c, px, py);
                        break;
                    case GameEngine.PLAYER_ON_GOAL:
                        drawGoal(c, px, py, C_GOAL);
                        drawPlayer(c, px, py);
                        break;
                    case GameEngine.OBSTACLE:
                        // v1.6 障碍：深墨蓝块，与浅灰墙区分
                        float in = cell * 0.10f;
                        paint.setColor(C_PLAYER);
                        paint.setStyle(Paint.Style.FILL);
                        c.drawRoundRect(new RectF(px + in, py + in, px + cell - in, py + cell - in),
                                cell * 0.12f, cell * 0.12f, paint);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    /** 仓库位：空心菱形（与实心圆小球、方形箱子明确区分） */
    private void drawGoal(Canvas c, float px, float py, int color) {
        float cx = px + cell / 2f, cy = py + cell / 2f, r = cell * 0.30f;
        path.reset();
        path.moveTo(cx, cy - r);
        path.lineTo(cx + r, cy);
        path.lineTo(cx, cy + r);
        path.lineTo(cx - r, cy);
        path.close();
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, cell * 0.05f));
        c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawBox(Canvas c, float px, float py, boolean onGoal) {
        float grow = 1f + 0.18f * boxPulse;
        float s = cell * 0.74f * grow;
        float left = px + (cell - s) / 2f, top = py + (cell - s) / 2f;
        paint.setColor(onGoal ? C_BOX_ON : C_BOX);
        paint.setStyle(Paint.Style.FILL);
        c.drawRoundRect(new RectF(left, top, left + s, top + s), cell * 0.12f, cell * 0.12f, paint);
        if (onGoal) {
            // 归仓后的箱子盖一个小菱形，视觉上"卡进凹槽"
            float cx = left + s / 2f, cy = top + s / 2f, r = s * 0.26f;
            path.reset();
            path.moveTo(cx, cy - r);
            path.lineTo(cx + r, cy);
            path.lineTo(cx, cy + r);
            path.lineTo(cx - r, cy);
            path.close();
            paint.setColor(C_BG);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, cell * 0.035f));
            c.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private void drawPlayer(Canvas c, float px, float py) {
        paint.setColor(C_PLAYER);
        paint.setStyle(Paint.Style.FILL);
        c.drawCircle(px + cell / 2f, py + cell / 2f, cell * 0.27f, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = e.getY();
                return true;
            case MotionEvent.ACTION_UP:
                float dx = e.getX() - downX, dy = e.getY() - downY;
                long now = System.currentTimeMillis();
                if (now - lastSwipe < 150) return true; // 防连点
                if (Math.abs(dx) < SWIPE_THRESHOLD && Math.abs(dy) < SWIPE_THRESHOLD) {
                    // v1.3：轻点不再移动，方向改由 DPadView 承担；滑动手势保留
                    lastSwipe = now;
                    return true;
                }
                if (dirListener != null) {
                    if (Math.abs(dx) > Math.abs(dy)) dirListener.onDirection(dx > 0 ? 1 : -1, 0);
                    else dirListener.onDirection(0, dy > 0 ? 1 : -1);
                }
                lastSwipe = now;
                return true;
            default:
                return true;
        }
    }
}
