"""生成《归仓》背景音乐循环（轻柔舒缓版，v1.5 起替代旧 BGM）。

纯 Python `wave` 代码生成，无任何第三方依赖，可复现：
    16 kHz / 单声道 / 16-bit PCM / 8 秒，与 Sound.java 里 MediaPlayer 的循环播放参数一致。

风格设计（对比 v1.4 旧版：明亮、音符密集、有节拍感）：
  - 慢速稀疏琶音：每 2 秒一个乐句，句内仅 3 个音，间隔 0.6 s，留白多；
  - 竖琴/钢片琴音色：正弦基频 + 少量泛音 + 指数衰减包络，无打击乐；
  - 低音 pad 铺底：根音正弦 + 轻微 detune 形成温暖合唱，句内淡入淡出；
  - 轻回声（0.13 s / 0.16 幅度）增加空间感，避免干涩；
  - 首尾同为 Cmaj7 和弦，全局淡入 0.25 s / 淡出 0.7 s，循环点平滑无爆音。

改风格只动下面 STYLE 常量与 PHRASES，重跑本脚本即可覆盖 res/raw/music_loop.wav。
"""
import math
import struct
import wave
from pathlib import Path

RATE = 16000
DURATION = 8.0
N = int(RATE * DURATION)
OUT = Path(__file__).with_name("app") / "src/main/res/raw/music_loop.wav"

STYLE = {
    "pluck_amp": 0.20,       # 琶音幅度刻意压低（旧版实测峰值仅 0.176，不能盖过它）
    "attack": 0.06,         # 慢起振，去掉拨弦音头的冲击感
    "pluck_decay": 0.95,     # 长余音，连绵不突兀
    "pluck_len": 2.4,        # 单音时长，允许跨乐句重叠
    "pad_amp": 0.10,         # 铺底音量，刻意压低
    "echo_delay": 0.13,      # 回声延迟（秒）
    "echo_amp": 0.10,
    "fade_in": 0.60,
    "fade_out": 0.90,
    "peak": 0.24,            # 归一化峰值，配合 Sound.setVolume(0.28) 得到轻柔听感
    "note_gap": 0.65,
}

# MIDI 音高 -> 频率（A4 = 440 Hz）
def hz(midi):
    return 440.0 * 2 ** ((midi - 69) / 12.0)


# 四个 2 秒乐句：(低音根音 midi, 琶音音高 midi 列表)
# 和声 Cmaj7 -> Am7 -> Fmaj7 -> Cmaj7，首尾同和弦便于无缝循环
PHRASES = [
    (48, [60, 64, 67]),   # C3 / C4 E4 G4
    (45, [57, 60, 64]),   # A2 / A3 C4 E4
    (41, [53, 57, 60]),   # F2 / F3 A3 C4
    (48, [64, 67, 71]),   # C3 / E4 G4 B4
]
PHRASE_LEN = DURATION / len(PHRASES)

buf = [0.0] * N
TAU = 2 * math.pi


def pluck(start, freq, amp):
    """竖琴式拨弦：快速起振 + 指数衰减，基频为主、泛音为辅。"""
    s0 = int(start * RATE)
    n = int(STYLE["pluck_len"] * RATE)
    for i in range(n):
        k = s0 + i
        if k >= N:
            break
        t = i / RATE
        env = (1 - math.exp(-t / STYLE["attack"])) * math.exp(-t / STYLE["pluck_decay"])
        tone = (0.85 * math.sin(TAU * freq * t)
                + 0.12 * math.sin(TAU * 2 * freq * t)
                + 0.03 * math.sin(TAU * 3 * freq * t))
        buf[k] += amp * env * tone


def pad(start, freq, amp):
    """低音铺底：轻微 detune 双正弦，句内淡入淡出，不抢旋律。"""
    s0 = int(start * RATE)
    n = int(PHRASE_LEN * RATE)
    for i in range(n):
        k = s0 + i
        if k >= N:
            break
        t = i / RATE
        env = min(1.0, t / 0.35) * min(1.0, (PHRASE_LEN - t) / 0.50)
        tone = 0.6 * math.sin(TAU * freq * t) + 0.4 * math.sin(TAU * freq * 1.004 * t)
        buf[k] += amp * env * tone


for idx, (root, notes) in enumerate(PHRASES):
    base = idx * PHRASE_LEN
    pad(base, hz(root), STYLE["pad_amp"])
    for j, midi in enumerate(notes):
        pluck(base + j * STYLE["note_gap"], hz(midi), STYLE["pluck_amp"])

# 轻回声（在干信号副本上叠加，避免自激）
dry = buf[:]
delay = int(STYLE["echo_delay"] * RATE)
for i in range(delay, N):
    buf[i] += STYLE["echo_amp"] * dry[i - delay]

# 全局淡入/淡出，保证 8 秒循环点平滑
fi = int(STYLE["fade_in"] * RATE)
fo = int(STYLE["fade_out"] * RATE)
for i in range(fi):
    buf[i] *= i / fi
for i in range(fo):
    buf[N - 1 - i] *= i / fo

peak = max(abs(v) for v in buf) or 1.0
scale = STYLE["peak"] / peak
pcm = bytearray(2 * N)
for i, v in enumerate(buf):
    s = int(max(-1.0, min(1.0, v * scale)) * 32767)
    struct.pack_into("<h", pcm, 2 * i, s)

OUT.parent.mkdir(parents=True, exist_ok=True)
with wave.open(str(OUT), "wb") as w:
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(RATE)
    w.writeframes(bytes(pcm))

print("wrote", OUT)
print("channels=1 rate=%d width=2 frames=%d sec=%.1f bytes=%d" % (RATE, N, DURATION, OUT.stat().st_size))
print("raw peak=%.3f -> normalized %.2f" % (peak, STYLE["peak"]))
