package com.hznu.sokoban;

import android.content.Context;
import android.media.MediaPlayer;

/**
 * 音效与背景音乐（自测意见 3.0）：受设置面板的「音效 / 音乐」开关控制。
 * 音效为一次性短提示（归仓/通关），音乐为循环 BGM（进关卡页播放、离开暂停）。
 */
public final class Sound {

    private static MediaPlayer musicPlayer;

    private Sound() {}

    /** 短提示音：箱子归仓或通关时播放 */
    public static void chime(Context c) {
        if (!Settings.sfx(c)) return;
        try {
            MediaPlayer p = MediaPlayer.create(c, R.raw.sfx_chime);
            if (p == null) return;
            p.setVolume(0.5f, 0.5f);
            p.setOnCompletionListener(mp -> { mp.release(); });
            p.start();
        } catch (Exception ignored) {
        }
    }

    /** 关卡页进入时启动循环 BGM；音乐开关关闭则不播 */
    public static void startMusic(Context c) {
        stopMusic();
        if (!Settings.music(c)) return;
        try {
            musicPlayer = MediaPlayer.create(c, R.raw.music_loop);
            if (musicPlayer == null) return;
            musicPlayer.setLooping(true);
            musicPlayer.setVolume(0.28f, 0.28f);
            musicPlayer.start();
        } catch (Exception ignored) {
        }
    }

    public static void stopMusic() {
        if (musicPlayer != null) {
            try { if (musicPlayer.isPlaying()) musicPlayer.stop(); } catch (Exception ignored) {}
            musicPlayer.release();
            musicPlayer = null;
        }
    }
}
