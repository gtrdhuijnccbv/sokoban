package com.hznu.sokoban;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** 关卡页图例：小球 / 箱子 / 仓库位 / 墙，图形与棋盘上的画法完全一致，避免"看不懂符号"。 */
public class LegendView extends View {

    private static final String[] LABELS = {"小球", "箱子", "仓库位", "墙", "障碍"};

    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path diamond = new Path();

    public LegendView(Context c) {
        super(c);
        label.setTextSize(UiKit.dp(c, 11));
        label.setColor(UiKit.MUTED);
        label.setTextAlign(Paint.Align.LEFT);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        super.onMeasure(widthSpec, heightSpec);
        setMeasuredDimension(getMeasuredWidth(), UiKit.dp(getContext(), 26));
    }

    @Override
    protected void onDraw(Canvas c) {
        float slot = getWidth() / (float) LABELS.length;
        float s = UiKit.dp(getContext(), 15);
        float cy = getHeight() / 2f;
        for (int i = 0; i < LABELS.length; i++) {
            float textW = label.measureText(LABELS[i]);
            float gap = UiKit.dp(getContext(), 6);
            float group = s + gap + textW;
            float left = slot * i + (slot - group) / 2f;
            float cx = left + s / 2f;
            drawIcon(c, i, cx, cy, s, slot * i + (slot - group) / 2f + s + gap);
            c.drawText(LABELS[i], left + s + gap, cy + UiKit.dp(getContext(), 4), label);
        }
    }

    private void drawIcon(Canvas c, int which, float cx, float cy, float s, float textX) {
        switch (which) {
            case 0:
                icon.setColor(UiKit.PRIMARY);
                icon.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy, s * 0.42f, icon);
                break;
            case 1:
                icon.setColor(UiKit.BOX);
                icon.setStyle(Paint.Style.FILL);
                c.drawRoundRect(new RectF(cx - s * 0.42f, cy - s * 0.42f,
                        cx + s * 0.42f, cy + s * 0.42f), s * 0.12f, s * 0.12f, icon);
                break;
            case 2:
                icon.setColor(UiKit.GOAL);
                icon.setStyle(Paint.Style.STROKE);
                icon.setStrokeWidth(UiKit.dp(getContext(), 1.5f));
                diamond.reset();
                float r = s * 0.46f;
                diamond.moveTo(cx, cy - r);
                diamond.lineTo(cx + r, cy);
                diamond.lineTo(cx, cy + r);
                diamond.lineTo(cx - r, cy);
                diamond.close();
                c.drawPath(diamond, icon);
                icon.setStyle(Paint.Style.FILL);
                break;
            case 3:
                icon.setColor(UiKit.WALL);
                icon.setStyle(Paint.Style.FILL);
                c.drawRect(cx - s * 0.5f, cy - s * 0.5f, cx + s * 0.5f, cy + s * 0.5f, icon);
                break;
            default:
                // 障碍：深墨蓝圆角块（与 GameView 一致）
                icon.setColor(UiKit.PRIMARY);
                icon.setStyle(Paint.Style.FILL);
                c.drawRoundRect(new RectF(cx - s * 0.44f, cy - s * 0.44f,
                        cx + s * 0.44f, cy + s * 0.44f), s * 0.14f, s * 0.14f, icon);
                break;
        }
    }
}
