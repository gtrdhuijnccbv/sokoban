package com.hznu.sokoban;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * 实体游戏机风格十字方向键（第二轮自测意见 2.0）。
 *
 * 替代旧的"点击屏幕四分区移动"：四个方向各自有明确按钮，暗色圆盘 +
 * 浅色三角箭头，按下有下沉反馈。滑动手势仍由 GameView 保留。
 */
public class DPadView extends View {

    public interface OnDirectionListener {
        void onDirection(int dx, int dy);
    }

    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    private OnDirectionListener listener;
    private int pressed = -1; // 0上 1右 2下 3左

    private static final int[][] DIRS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    public DPadView(Context c) { super(c); init(); }
    public DPadView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        setClickable(true);
        base.setColor(0xFF3B4A5F);
        base.setStyle(Paint.Style.FILL);
        arrow.setColor(0xFFF4EFE6);
        arrow.setStyle(Paint.Style.FILL);
    }

    public void setOnDirectionListener(OnDirectionListener l) { listener = l; }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) / 2f - UiKit.dp(getContext(), 2);

        // 暗色圆盘
        c.drawCircle(cx, cy, r, base);

        // 四个方向的三角箭头；按下方向额外画亮色圆底
        float arm = r * 0.52f;
        float tip = r * 0.86f;
        float half = r * 0.24f;
        for (int i = 0; i < 4; i++) {
            float px = cx + DIRS[i][0] * arm;
            float py = cy + DIRS[i][1] * arm;
            if (pressed == i) {
                int old = base.getColor();
                base.setColor(0xFF5A6E88);
                c.drawCircle(px, py, r * 0.36f, base);
                base.setColor(old);
            }
            float tx = cx + DIRS[i][0] * tip;
            float ty = cy + DIRS[i][1] * tip;
            drawArrow(c, px, py, tx, ty, half);
        }
        // 中心圆点
        c.drawCircle(cx, cy, r * 0.12f, arrow);
    }

    private void drawArrow(Canvas c, float bx, float by, float tx, float ty, float half) {
        float vx = tx - bx, vy = ty - by;
        float len = (float) Math.sqrt(vx * vx + vy * vy);
        float ux = vx / len, uy = vy / len;
        float nx = -uy, ny = ux;
        float baseX = tx - ux * half * 1.2f;
        float baseY = ty - uy * half * 1.2f;
        path.reset();
        path.moveTo(tx, ty);
        path.lineTo(baseX + nx * half, baseY + ny * half);
        path.lineTo(baseX - nx * half, baseY - ny * half);
        path.close();
        c.drawPath(path, arrow);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int x = (int) e.getX(), y = (int) e.getY();
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                int dir = hit(x, y);
                if (dir >= 0 && dir != pressed) {
                    pressed = dir;
                    if (listener != null) listener.onDirection(DIRS[dir][0], DIRS[dir][1]);
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (pressed >= 0) { pressed = -1; invalidate(); }
                return true;
            default:
                return true;
        }
    }

    /** 把圆盘四等分，靠中心 15% 的范围不响应，避免误触 */
    private int hit(int x, int y) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float dx = x - cx, dy = y - cy;
        float r = Math.min(w, h) / 2f;
        if (dx * dx + dy * dy > r * r) return -1;
        if (dx * dx + dy * dy < (r * 0.16f) * (r * 0.16f)) return -1;
        if (Math.abs(dx) > Math.abs(dy)) return dx > 0 ? 1 : 3;
        return dy > 0 ? 2 : 0;
    }
}
