package com.hznu.sokoban;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/**
 * 首页背景（第二轮自测意见 3「背景过于单调」）。
 *
 * 纯 Canvas 自绘，不依赖任何图片资源：暖纸色渐变 + 左上柔光 + 单点透视的仓库地面线
 * + 右下角三个箱子剪影 + 少量浮尘点。配色全部取自 UiKit 六色规范，透明度压到 6%~12%，
 * 保证只做氛围、不抢标题与按钮。
 */
public class HomeBackdropView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path floor = new Path();

    private Shader baseGradient;
    private Shader glowGradient;
    private int w, h;

    public HomeBackdropView(Context c) {
        super(c);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Math.max(1f, UiKit.dp(c, 0.7f)));
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldw, int oldh) {
        w = width;
        h = height;
        baseGradient = new LinearGradient(0, 0, 0, h,
                0xFFFDF9F1, 0xFFE9DECB, Shader.TileMode.CLAMP);
        glowGradient = new RadialGradient(w * 0.80f, h * 0.14f, Math.max(w, h) * 0.46f,
                new int[]{0x40D98352, 0x14B5651D, 0x00B5651D}, new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP);
        floor.reset();
        floor.moveTo(0, h * 0.86f);
        floor.lineTo(w, h * 0.86f);
        floor.lineTo(w, h);
        floor.lineTo(0, h);
        floor.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (w == 0 || h == 0) return;

        paint.setShader(baseGradient);
        canvas.drawRect(0, 0, w, h, paint);

        paint.setShader(glowGradient);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        drawFloor(canvas);
        drawDiamond(canvas);
        drawCrates(canvas);
        drawDust(canvas);
    }

    /** 画面中段的仓库位菱形纹样，填住标题与按钮之间的大片空白 */
    private void drawDiamond(Canvas canvas) {
        float cx = w * 0.5f;
        float cy = h * 0.44f;
        float r = w * 0.11f;

        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 1.4f)));
        line.setColor(0x338FA79B);
        canvas.drawPath(diamond(cx, cy, r), line);

        line.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 0.8f)));
        line.setColor(0x2A8FA79B);
        canvas.drawPath(diamond(cx, cy, r * 0.62f), line);

        // 中心一点，像被放好的箱子
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x1FD98352);
        canvas.drawCircle(cx, cy, UiKit.dp(getContext(), 5), paint);
    }

    private Path diamond(float cx, float cy, float r) {
        Path p = new Path();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + r * 0.78f, cy);
        p.lineTo(cx, cy + r);
        p.lineTo(cx - r * 0.78f, cy);
        p.close();
        return p;
    }

    /** 单点透视的仓库地面：所有线都指向地平线上的灭点 */
    private void drawFloor(Canvas canvas) {
        float horizon = h * 0.86f;
        float vpx = w * 0.5f;

        canvas.save();
        canvas.clipPath(floor);

        // 纵向线：灭点放射到画面底边
        line.setColor(0x168A837B);
        int cols = 9;
        for (int i = 0; i <= cols; i++) {
            float bx = w * (i / (float) cols);
            canvas.drawLine(vpx, horizon, bx, h, line);
        }

        // 横向线：越靠近观者越稀
        for (int i = 1; i <= 5; i++) {
            float t = i / 5f;
            float y = horizon + (h - horizon) * (float) Math.pow(t, 1.7);
            line.setColor(0x148A837B);
            canvas.drawLine(0, y, w, y, line);
        }

        // 地平线本身略深一点
        line.setColor(0x2EDED4C4);
        canvas.drawLine(0, horizon, w, horizon, line);
        canvas.restore();
    }

    /** 右下角三个箱子剪影：两下一上，暗示"归仓" */
    private void drawCrates(Canvas canvas) {
        float s = w * 0.135f;
        float gap = s * 0.18f;
        float right = w - s * 0.45f;
        float bottom = h * 0.935f;

        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x12D98352);

        float[] xs = {right - s * 2 - gap, right - s, right - s * 1.5f - gap * 0.5f};
        float[] ys = {bottom - s, bottom - s, bottom - s * 2 - gap};

        for (int i = 0; i < 3; i++) {
            canvas.drawRoundRect(xs[i], ys[i], xs[i] + s, ys[i] + s,
                    UiKit.dp(getContext(), 3), UiKit.dp(getContext(), 3), paint);
        }

        // 箱面十字线，让剪影读得出是箱子
        line.setStyle(Paint.Style.STROKE);
        line.setColor(0x14C9A17A);
        line.setStrokeWidth(Math.max(1f, UiKit.dp(getContext(), 0.9f)));
        for (int i = 0; i < 3; i++) {
            float cx = xs[i] + s / 2f;
            float cy = ys[i] + s / 2f;
            canvas.drawLine(cx, ys[i] + s * 0.14f, cx, ys[i] + s * 0.86f, line);
            canvas.drawLine(xs[i] + s * 0.14f, cy, xs[i] + s * 0.86f, cy, line);
        }
    }

    /** 少量浮尘点，填满中上部空白 */
    private void drawDust(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        float[][] dots = {
                {0.12f, 0.30f, 3.0f}, {0.26f, 0.18f, 2.0f}, {0.68f, 0.34f, 2.4f},
                {0.88f, 0.52f, 3.2f}, {0.06f, 0.62f, 2.0f}, {0.42f, 0.44f, 1.8f},
        };
        for (float[] d : dots) {
            paint.setColor(0x26B5651D);
            canvas.drawCircle(w * d[0], h * d[1], UiKit.dp(getContext(), d[2]), paint);
        }
    }
}
