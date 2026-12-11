"""Tiny numpy synthesis kit for Fantasy Dimensions' original sounds and music.

Everything here is generated from oscillators, noise and filters; no samples are used.
"""
import os
import subprocess
import tempfile
import wave

import numpy as np

SR = 44100


def n_of(dur):
    return max(1, int(dur * SR))


def times(dur):
    return np.arange(n_of(dur)) / SR


def rng(seed):
    return np.random.default_rng(seed)


def curve(dur, points):
    """Piecewise-linear control curve; points = [(time, value), ...]."""
    t = times(dur)
    pts = sorted(points)
    return np.interp(t, [p[0] for p in pts], [p[1] for p in pts])


def smooth_noise(dur, rate, seed, amount=1.0):
    """Slowly wandering noise in [-amount, amount] (rate = changes per second)."""
    n = n_of(dur)
    k = max(2, int(dur * rate) + 2)
    pts = rng(seed).uniform(-1, 1, k)
    x = np.linspace(0, k - 1, n)
    i = np.floor(x).astype(int)
    f = x - i
    f = f * f * (3 - 2 * f)
    i2 = np.minimum(i + 1, k - 1)
    return (pts[i] * (1 - f) + pts[i2] * f) * amount


def phase_of(freq, n=None):
    if np.isscalar(freq):
        return 2 * np.pi * freq * np.arange(n) / SR
    return np.cumsum(2 * np.pi * np.asarray(freq) / SR)


def harmonic(freq, n=None, harmonics=None, tilt=1.0, odd_only=False, max_k=60):
    """Band-limited harmonic tone. harmonics: optional fn(k, freq_array)->amplitude array."""
    ph = phase_of(freq, n)
    f = np.full(len(ph), freq) if np.isscalar(freq) else np.asarray(freq)
    out = np.zeros(len(ph))
    fmax = float(np.max(f))
    for k in range(1, max_k + 1):
        if odd_only and k % 2 == 0:
            continue
        if k * fmax > SR / 2 - 500:
            break
        amp = harmonics(k, f) if harmonics else 1.0 / k ** tilt
        out += amp * np.sin(k * ph) * (k * f < SR / 2 - 500)
    return out


def sine(freq, n=None):
    return np.sin(phase_of(freq, n))


def noise(dur, seed):
    return rng(seed).uniform(-1, 1, n_of(dur))


def spectrum_filter(x, fn):
    """Static filter in the frequency domain: fn(freqs) -> gain."""
    X = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    return np.fft.irfft(X * fn(f), len(x))


def band(lo, hi, soft=1.0):
    def g(f):
        a = 1 / (1 + (lo / np.maximum(f, 1)) ** (2 * soft)) if lo > 0 else 1
        b = 1 / (1 + (f / hi) ** (2 * soft)) if hi else 1
        return a * b
    return g


def lowpass(x, hi, soft=1.0):
    return spectrum_filter(x, band(0, hi, soft))


def highpass(x, lo, soft=1.0):
    return spectrum_filter(x, band(lo, None, soft))


def bandpass(x, lo, hi, soft=1.0):
    return spectrum_filter(x, band(lo, hi, soft))


def stft_filter(x, gain_fn, win=2048, hop=512):
    """Time-varying filter: gain_fn(t_seconds, freqs) -> gain array, applied frame by frame (overlap-add)."""
    n = len(x)
    pad = np.concatenate([np.zeros(win), x, np.zeros(win)])
    w = np.hanning(win)
    out = np.zeros(len(pad))
    norm = np.zeros(len(pad))
    freqs = np.fft.rfftfreq(win, 1 / SR)
    for start in range(0, len(pad) - win, hop):
        frame = pad[start:start + win] * w
        t = (start + win / 2 - win) / SR
        F = np.fft.rfft(frame) * gain_fn(max(0.0, t), freqs)
        out[start:start + win] += np.fft.irfft(F, win) * w
        norm[start:start + win] += w * w
    out = out / np.maximum(norm, 1e-6)
    return out[win:win + n]


def formants(peaks):
    """Gain function from [(centre, width, gain), ...] (gaussian bumps on a small floor)."""
    def g(f):
        out = np.full(np.shape(f), 0.03)
        for c, w, a in peaks:
            out += a * np.exp(-0.5 * ((f - c) / w) ** 2)
        return out
    return g


def env(dur, attack, release, curve_pow=1.0, hold=None):
    """Attack/hold/release envelope over dur seconds."""
    t = times(dur)
    a = np.clip(t / max(attack, 1e-4), 0, 1)
    r = np.clip((dur - t) / max(release, 1e-4), 0, 1)
    e = np.minimum(a, r) ** curve_pow
    return e


def decay(dur, tau, attack=0.002):
    t = times(dur)
    return np.clip(t / attack, 0, 1) * np.exp(-t / tau)


def saturate(x, drive=2.0):
    return np.tanh(x * drive) / np.tanh(drive)


def crackle(dur, density, seed, decay_s=0.004):
    """Sparse random clicks (fire crackle, sparks)."""
    r = rng(seed)
    n = n_of(dur)
    out = np.zeros(n)
    count = int(dur * density)
    for _ in range(count):
        p = r.integers(0, n)
        L = min(n - p, int(SR * decay_s * 6))
        tt = np.arange(L) / SR
        out[p:p + L] += r.uniform(0.3, 1) * r.choice([-1, 1]) * np.exp(-tt / decay_s) * r.uniform(-1, 1, L)
    return out


def bell(freq, dur, seed=0, ratios=(1, 2.76, 5.4, 8.93), decays=(1.0, 0.6, 0.35, 0.2), amps=(1, 0.5, 0.3, 0.15)):
    """Inharmonic struck bell / crystal tone."""
    t = times(dur)
    out = np.zeros(len(t))
    det = rng(seed).uniform(-0.002, 0.002, len(ratios))
    for r, d, a, dd in zip(ratios, decays, amps, det):
        f = freq * r * (1 + dd)
        if f < SR / 2 - 200:
            out += a * np.sin(2 * np.pi * f * t) * np.exp(-t / (d * dur / 2))
    return out * np.clip(t / 0.002, 0, 1)


def fm(freq, dur, ratio=3.5, index=2.0, index_decay=0.3, amp_decay=0.8):
    t = times(dur)
    mod = index * np.exp(-t / index_decay) * np.sin(2 * np.pi * freq * ratio * t)
    return np.sin(2 * np.pi * freq * t + mod) * np.exp(-t / amp_decay) * np.clip(t / 0.003, 0, 1)


def place(buf, x, at, gain=1.0):
    """Mix x into buf starting at sample index `at` (mono or stereo, clipped to the buffer)."""
    if at >= len(buf):
        return
    L = min(len(x), len(buf) - at)
    buf[at:at + L] += x[:L] * gain


def pan(x, p):
    """Mono -> stereo with constant-power pan p in [-1, 1]."""
    a = (p + 1) * np.pi / 4
    return np.stack([x * np.cos(a), x * np.sin(a)], axis=1)


def convolve(x, ir):
    n = len(x) + len(ir) - 1
    size = 1 << (n - 1).bit_length()
    return np.fft.irfft(np.fft.rfft(x, size) * np.fft.rfft(ir, size), size)[:n]


def reverb_ir(seconds, seed, damp=4000, predelay=0.012):
    t = times(seconds)
    ir = rng(seed).standard_normal(len(t)) * np.exp(-t * 6.9 / seconds)
    # darker tail: progressively lowpass by mixing with a filtered copy
    dark = lowpass(ir, damp * 0.4)
    mixw = np.clip(t / seconds, 0, 1)
    ir = ir * (1 - mixw) + dark * mixw
    ir = lowpass(ir, damp)
    ir[: int(predelay * SR)] = 0
    return ir / np.sqrt(np.sum(ir ** 2))


def reverb(x, seconds=1.5, wet=0.3, seed=7, damp=5000):
    """Mono or stereo reverb (decorrelated per channel)."""
    if x.ndim == 1:
        wetsig = convolve(x, reverb_ir(seconds, seed, damp))
        out = np.zeros(len(wetsig))
        out[: len(x)] += x * (1 - wet)
        return out + wetsig * wet
    chans = [reverb(x[:, c], seconds, wet, seed + c * 101, damp) for c in range(x.shape[1])]
    L = max(len(c) for c in chans)
    return np.stack([np.pad(c, (0, L - len(c))) for c in chans], axis=1)


def trim_tail(x, thresh=1e-3):
    a = np.abs(x) if x.ndim == 1 else np.max(np.abs(x), axis=1)
    idx = np.nonzero(a > thresh * np.max(a))[0]
    end = idx[-1] + 1 if len(idx) else len(x)
    return x[:end]


def finish(x, peak=0.89, fade=0.01, trim=True, max_rms=None):
    if trim:
        x = trim_tail(x)
    x = x - (np.mean(x, axis=0) if x.ndim > 1 else np.mean(x))
    m = np.max(np.abs(x))
    if m > 0:
        x = x / m * peak
    if max_rms:
        rms = np.sqrt(np.mean(x ** 2))
        if rms > max_rms:
            x = x * (max_rms / rms)
    f = min(len(x) // 4, int(fade * SR))
    if f > 0:
        ramp = np.linspace(0, 1, f)
        if x.ndim == 1:
            x[:f] *= ramp[: f]
            x[-f:] *= ramp[::-1]
        else:
            x[:f] *= ramp[:, None]
            x[-f:] *= ramp[::-1, None]
    return x


def write_ogg(path, x, quality=4):
    """Encode to Ogg Vorbis with ffmpeg (mono for positional sounds, stereo for music)."""
    os.makedirs(os.path.dirname(path), exist_ok=True)
    data = np.clip(x, -1, 1)
    chans = 1 if data.ndim == 1 else data.shape[1]
    pcm = (data * 32767).astype("<i2")
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        name = tmp.name
    with wave.open(name, "wb") as w:
        w.setnchannels(chans)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", name, "-c:a", "libvorbis", "-q:a", str(quality),
                    "-map_metadata", "-1", path], check=True)
    os.unlink(name)
