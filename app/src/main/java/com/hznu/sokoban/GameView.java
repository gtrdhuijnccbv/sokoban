package com.hznu.sokoban;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** 自定义绘制：极简杂志风配色，网格/墙/箱子/目标/玩家，归位回弹反馈。 */
public class GameView extends View {

    // 配色（对齐 docs/art-spec.md）
    private static final int C_BG = Color.parseColor("#F4EFE6");
    private static final int C_WALL = Color.parseColor("#C9C0B4");
    private static final int C_TEXT = Color.parseColor("#2E2A27");
    private static final int C_BOX = Color.parseColor("#D98352");
    private static final int C_BOX_ON = Color.parseColor("#B5651D");
    private static final int C_GOAL = Color.parseColor("#8FA79B");
    private static final int C_PLAYER = Color.parseColor("#3B4A4F");

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private GameEngine engine;
    private int cell;
    private float ox, oy;
    private float boxPulse = 0f; // 归位回弹 0..1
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
        setBackgroundColor(C_BG);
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

    @Override
    protected void onMeasure(int w, int h) {
        super.onMeasure(w, h);
        if (engine == null || engine.getCols() == 0) return;
        int availW = getMeasuredWidth(), availH = getMeasuredHeight();
        cell = Math.min(availW / (engine.getCols() + 2), availH / (engine.getRows() + 2));
        if (cell < 12) cell = 12;
        ox = (availW - cell * engine.getCols()) / 2f;
        oy = (availH - cell * engine.getRows()) / 2f;
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (engine == null) return;
        int rows = engine.getRows(), cols = engine.getCols();
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float px = ox + x * cell, py = oy + y * cell;
                char ch = engine.cellAt(x, y);
                switch (ch) {
                    case GameEngine.WALL:
                        paint.setColor(C_WALL);
                        c.drawRect(px, py, px + cell, py + cell, paint);
                        break;
                    case GameEngine.GOAL:
                        drawGoal(c, px, py);
                        break;
                    case GameEngine.BOX:
                        drawBox(c, px, py, false);
                        break;
                    case GameEngine.BOX_ON_GOAL:
                        drawGoal(c, px, py);
                        drawBox(c, px, py, true);
                        break;
                    case GameEngine.PLAYER:
                        drawPlayer(c, px, py);
                        break;
                    case GameEngine.PLAYER_ON_GOAL:
                        drawGoal(c, px, py);
                        drawPlayer(c, px, py);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void drawGoal(Canvas c, float px, float py) {
        paint.setColor(C_GOAL);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, cell * 0.04f));
        float r = cell * 0.22f;
        c.drawCircle(px + cell / 2f, py + cell / 2f, r, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawBox(Canvas c, float px, float py, boolean onGoal) {
        float grow = 1f + 0.18f * boxPulse;
        float s = cell * 0.76f * grow;
        float left = px + (cell - s) / 2f, top = py + (cell - s) / 2f;
        paint.setColor(onGoal ? C_BOX_ON : C_BOX);
        paint.setStyle(Paint.Style.FILL);
        c.drawRoundRect(new RectF(left, top, left + s, top + s), cell * 0.12f, cell * 0.12f, paint);
        paint.setColor(C_BG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, cell * 0.03f));
        c.drawLine(left + s * 0.25f, top + s * 0.25f, left + s * 0.75f, top + s * 0.25f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawPlayer(Canvas c, float px, float py) {
        paint.setColor(C_PLAYER);
        paint.setStyle(Paint.Style.FILL);
        c.drawCircle(px + cell / 2f, py + cell / 2f, cell * 0.28f, paint);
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
                    // 轻点：按屏幕四分区移动（比滑动更稳，适配新手）
                    int col = e.getX() < getWidth() / 2f ? -1 : 1;
                    int row = e.getY() < getHeight() / 2f ? -1 : 1;
                    if (dirListener != null) dirListener.onDirection(col, 0);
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
