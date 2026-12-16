package com.hznu.sokoban;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

/**
 * 背景图工具（自测意见 2.0）：把页面内容叠到一张 AI 生成的主题背景上。
 *
 * 结构：FrameLayout
 *   ├─ ImageView （主题图，CENTER_CROP）
 *   ├─ View     （米白半透明遮罩，保证文字/控件可读）
 *   └─ 原内容 View
 *
 * 统一走这里，避免四个页面各写一套导致风格漂移。
 */
public final class Backdrop {

    private Backdrop() {}

    /**
     * @param activity 宿主 Activity
     * @param content  页面原有根 View（ScrollView / LinearLayout 等）
     * @param resId    drawable 资源，如 R.drawable.bg_ch1
     * @param alpha    遮罩不透明度，0~255；越大越接近纯米白、图越淡
     * @return 可直接 setContentView 的 FrameLayout
     */
    public static FrameLayout wrap(Activity activity, View content, int resId, int alpha) {
        FrameLayout frame = new FrameLayout(activity);

        ImageView image = new ImageView(activity);
        image.setId(R.id.backdrop_image);
        // FIT_CENTER：完整显示图片主体（箱子/菱形），避免 CENTER_CROP 把左侧内容裁掉
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Drawable d = ContextCompat.getDrawable(activity, resId);
        image.setImageDrawable(d);
        frame.addView(image, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // v1.3：图本身已是低对比度米色调，遮罩过重会让主体消失；
        // 改用很轻的暖白遮罩（调用方传入的 alpha 只有 0x3C 左右），仅保证文字可读。
        if (alpha > 0) {
            View veil = new View(activity);
            veil.setBackgroundColor(withAlpha(UiKit.BG, alpha));
            frame.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        frame.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return frame;
    }

    /** 关卡页按显示序号取章节图：1–4 空仓、5–8 满仓、9–12 夜仓 */
    public static int chapterDrawable(int displayNumber) {
        if (displayNumber <= 4) return R.drawable.bg_ch1;
        if (displayNumber <= 8) return R.drawable.bg_ch2;
        return R.drawable.bg_ch3;
    }

    /** 关卡页切关时动态换背景图 */
    public static void switchImage(Activity activity, FrameLayout frame, int resId) {
        ImageView image = frame.findViewById(R.id.backdrop_image);
        if (image != null) image.setImageDrawable(ContextCompat.getDrawable(activity, resId));
    }

    private static int withAlpha(int rgb, int alpha) {
        return (alpha << 24) | (rgb & 0x00FFFFFF);
    }
}
