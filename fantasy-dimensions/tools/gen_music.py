#!/usr/bin/env python3
"""Composes and renders the Fantasy Dimensions music (original, procedurally composed and synthesized).

Run from the project root:  python3 tools/gen_music.py [track]
"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from audiolib import *  # noqa

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions", "sounds",
                   "music")

MAJOR = [0, 2, 4, 5, 7, 9, 11]
MINOR = [0, 2, 3, 5, 7, 8, 10]
HARM_MINOR = [0, 2, 3, 5, 7, 8, 11]
LYDIAN = [0, 2, 4, 6, 7, 9, 11]
PENTA_MINOR = [0, 3, 5, 7, 10]


def hz(midi):
    return 440.0 * 2 ** ((midi - 69) / 12)


# ------------------------------------------------------------------------------------------------ instruments
def pad(freq, dur, seed, bright=2200, attack=1.2, release=1.8):
    r = rng(seed)
    total = dur + release
    t = times(total)
    out = np.zeros(len(t))
    for v in range(3):
        det = 1 + (v - 1) * 0.0045 + r.uniform(-0.001, 0.001)
        f = freq * det * (1 + 0.002 * np.sin(2 * np.pi * r.uniform(0.2, 0.5) * t + r.uniform(0, 6)))
        out += harmonic(f, tilt=1.25, max_k=24)
    out = lowpass(out, bright, soft=1.2)
    e = np.clip(t / attack, 0, 1) ** 1.5 * np.clip((total - t) / release, 0, 1) ** 1.5
    return out * e / 3


def harp(freq, dur, seed=0, bright=1.0):
    d = max(dur, 1.6)
    t = times(d)
    out = np.zeros(len(t))
    for k in range(1, 14):
        if freq * k > 9000:
            break
        tau = 1.4 / (1 + 0.55 * k) * (1.2 if freq < 300 else 1.0)
        out += (bright ** (k - 1)) / k ** 1.4 * np.sin(2 * np.pi * freq * k * t * (1 + 0.0004 * k)) * np.exp(-t / tau)
    return out * np.clip(t / 0.003, 0, 1)


def flute(freq, dur, seed=0, breath=0.06):
    rel = 0.18
    total = dur + rel
    t = times(total)
    vib = 1 + 0.006 * np.sin(2 * np.pi * 5.3 * t) * np.clip((t - 0.25) / 0.4, 0, 1)
    f = freq * vib
    tone = sine(f) + 0.22 * sine(2 * f) + 0.07 * sine(3 * f)
    br = bandpass(noise(total, seed), freq * 1.5, freq * 4) * breath * 4
    e = np.clip(t / 0.07, 0, 1) * np.clip((total - t) / rel, 0, 1)
    return (tone + br) * e


def brass(freq, dur, seed=0):
    rel = 0.2
    total = dur + rel
    t = times(total)
    swell = np.clip(t / 0.12, 0, 1)
    f = freq * (1 + 0.004 * np.sin(2 * np.pi * 5 * t))
    tone = harmonic(f, tilt=0.95, max_k=30)
    cutoff = 600 + 2600 * swell.mean()
    tone = lowpass(tone, cutoff, soft=1.3)
    return tone * swell * np.clip((total - t) / rel, 0, 1) * 0.6


def strings_stab(freq, dur, seed=0):
    total = dur + 0.08
    t = times(total)
    r = rng(seed)
    out = np.zeros(len(t))
    for v in range(2):
        out += harmonic(np.full(len(t), freq * (1 + (v - 0.5) * 0.006 + r.uniform(-0.001, 0.001))), tilt=1.0, max_k=24)
    out = lowpass(out, 3000, soft=1.2)
    return out * np.clip(t / 0.015, 0, 1) * np.clip((total - t) / 0.08, 0, 1) * np.exp(-t / 0.5) * 0.5


def bass(freq, dur, seed=0):
    total = dur + 0.1
    t = times(total)
    tone = sine(freq, len(t)) + 0.35 * sine(2 * freq, len(t)) + 0.1 * sine(3 * freq, len(t))
    return tone * np.clip(t / 0.01, 0, 1) * np.exp(-t / max(0.4, dur)) * np.clip((total - t) / 0.1, 0, 1)


def taiko(seed=0, big=True):
    d = 1.2 if big else 0.4
    f0 = 95 if big else 210
    t = times(d)
    f = f0 * (0.65 + 0.35 * np.exp(-t / 0.05))
    body = sine(f) * np.exp(-t / (0.35 if big else 0.1))
    skin = lowpass(noise(d, seed), 1800 if big else 4000) * np.exp(-t / 0.02)
    return body + 0.4 * skin


def shaker(seed=0):
    d = 0.12
    return highpass(noise(d, seed), 5000) * decay(d, 0.03) * 0.5


def glint(freq, seed=0):
    return fm(freq, 2.5, ratio=3.0, index=1.0, index_decay=0.2, amp_decay=0.9)


def choir_note(freqs, dur, vowel, seed):
    from gen_sounds import choir
    return choir(freqs, dur + 1.0, vowel, seed)


# ------------------------------------------------------------------------------------------------ composition
class Track:
    def __init__(self, bpm, beats_per_bar, bars, seed, tail=6.0):
        self.beat = 60.0 / bpm
        self.bpb = beats_per_bar
        self.bars = bars
        self.length = bars * beats_per_bar * self.beat
        self.buf = np.zeros((n_of(self.length + tail), 2))
        self.r = rng(seed)
        self.seed = seed

    def t(self, bar, beat=0.0):
        return (bar * self.bpb + beat) * self.beat

    def add(self, x, at_seconds, gain=1.0, pan_pos=0.0, humanize=0.008):
        at = at_seconds + self.r.uniform(-humanize, humanize) if humanize else at_seconds
        place(self.buf, pan(x, pan_pos), max(0, int(at * SR)), gain)

    def render(self, reverb_s=2.5, wet=0.3, damp=6000):
        x = reverb(self.buf, reverb_s, wet, seed=self.seed, damp=damp)
        x = np.stack([lowpass(x[:, c], 12000) for c in range(2)], axis=1)
        x = np.tanh(x / np.max(np.abs(x)) * 1.2) / np.tanh(1.2)
        end = n_of(self.length + reverb_s * 0.8)
        x = x[:end]
        fade_in = n_of(3.0)
        x[:fade_in] *= np.linspace(0, 1, fade_in)[:, None] ** 2
        fade_out = n_of(min(4.0, reverb_s))
        x[-fade_out:] *= np.linspace(1, 0, fade_out)[:, None] ** 1.5
        return finish(x, peak=0.8, fade=0.02, trim=False)


def chord(root_midi, scale, degree, size=3, octave=0):
    """Diatonic chord (stacked thirds) on a scale degree, as midi notes."""
    notes = []
    for i in range(size):
        d = degree + 2 * i
        notes.append(root_midi + scale[d % len(scale)] + 12 * (d // len(scale)) + 12 * octave)
    return notes


def scale_notes(root, scale, lo, hi):
    out = []
    for o in range(-3, 5):
        for s in scale:
            m = root + s + 12 * o
            if lo <= m <= hi:
                out.append(m)
    return sorted(out)


def motif_melody(track, chords, root, scale, lo, hi, rhythm_bank, seed, phrase_bars=2):
    """Melody built from a short motif that is restated over each chord with small variations.

    chords: list of midi chords per bar. Returns [(start_seconds, dur_seconds, midi)]."""
    r = rng(seed)
    pool = scale_notes(root, scale, lo, hi)
    rhythm = rhythm_bank[r.integers(len(rhythm_bank))]
    steps = [int(r.choice([-2, -1, -1, 1, 1, 2, 0])) for _ in rhythm]
    notes = []
    for bar, ch in enumerate(chords):
        if bar % (phrase_bars * 4) == 0 and bar:
            rhythm = rhythm_bank[r.integers(len(rhythm_bank))]
            steps = [int(r.choice([-2, -1, -1, 1, 1, 2, 0])) for _ in rhythm]
        # start on a chord tone near the middle of the range
        targets = [p for p in pool if p % 12 in [c % 12 for c in ch]]
        mid = (lo + hi) // 2
        cur = min(targets, key=lambda p: abs(p - mid) + r.uniform(0, 4))
        i = pool.index(cur)
        for k, (beat, length) in enumerate(rhythm):
            if k > 0:
                st = steps[k] if r.random() > 0.2 else int(r.choice([-1, 1]))
                i = int(np.clip(i + st, 0, len(pool) - 1))
            m = pool[i]
            # land last note of the bar on a chord tone
            if k == len(rhythm) - 1:
                m = min(targets, key=lambda p: abs(p - m))
                i = pool.index(m)
            notes.append((track.t(bar, beat), length * track.beat, m))
    return notes


# ------------------------------------------------------------------------------------------------ tracks
def skyward():
    tr = Track(bpm=76, beats_per_bar=4, bars=40, seed=1001)
    root = 62  # D
    prog_a = [0, 4, 5, 3]  # I V vi IV
    prog_b = [3, 0, 1, 4]  # IV I ii V
    chords = []
    for bar in range(tr.bars):
        prog = prog_b if (bar // 8) % 2 == 1 else prog_a
        chords.append(chord(root - 12, MAJOR, prog[bar % 4], 3))
    for bar, ch in enumerate(chords):
        for m in ch:
            tr.add(pad(hz(m), tr.beat * 4, seed=bar * 7 + m), tr.t(bar), 0.16, pan_pos=-0.3 + 0.3 * (m % 3))
        tr.add(bass(hz(ch[0] - 12), tr.beat * 4), tr.t(bar), 0.35)
        if 4 <= bar < 36:
            arp = ch + [ch[0] + 12, ch[1] + 12]
            pattern = [0, 1, 2, 3, 4, 3, 2, 1]
            for k, idx in enumerate(pattern):
                tr.add(harp(hz(arp[idx] + 12), tr.beat * 0.5), tr.t(bar, k * 0.5), 0.13, pan_pos=0.35)
    rhythms = [[(0, 1.5), (1.5, 0.5), (2, 2)], [(0, 1), (1, 1), (2, 1.5), (3.5, 0.5)], [(0, 2), (2, 1), (3, 1)]]
    mel = motif_melody(tr, chords[12:36], root + 12, MAJOR, 69, 86, rhythms, seed=5)
    for start, length, m in mel:
        tr.add(flute(hz(m), length * 0.95, seed=int(m)), start + tr.t(12), 0.2, pan_pos=-0.15)
    for bar in range(24, 36, 2):
        tr.add(bell(hz(chords[bar][2] + 24), 3.0, seed=bar) * 0.5, tr.t(bar, 0), 0.12, pan_pos=0.5)
    return tr.render(reverb_s=3.0, wet=0.35)


def glimmerwood_waltz():
    tr = Track(bpm=100, beats_per_bar=3, bars=56, seed=2002)
    root = 65  # F lydian colour
    prog = [0, 1, 4, 0, 5, 3, 1, 4]
    chords = [chord(root - 12, LYDIAN, prog[b % 8], 3) for b in range(tr.bars)]
    for bar, ch in enumerate(chords):
        tr.add(bass(hz(ch[0] - 12), tr.beat), tr.t(bar), 0.4)
        for beat in (1, 2):
            for m in ch:
                tr.add(harp(hz(m + 12), tr.beat * 0.8, bright=0.9), tr.t(bar, beat), 0.07, pan_pos=0.25)
        if bar % 2 == 0:
            for m in ch:
                tr.add(pad(hz(m), tr.beat * 6, seed=bar + m, bright=1600), tr.t(bar), 0.09, pan_pos=-0.35)
    rhythms = [[(0, 2), (2, 1)], [(0, 1), (1, 1), (2, 1)], [(0, 3)], [(0, 1.5), (1.5, 0.5), (2, 1)]]
    mel = motif_melody(tr, chords[8:48], root + 12, LYDIAN, 72, 89, rhythms, seed=9, phrase_bars=2)
    for start, length, m in mel:
        tr.add(fm(hz(m), max(1.2, length * 1.5), ratio=2.0, index=1.6, index_decay=0.15, amp_decay=0.7),
               start + tr.t(8), 0.17, pan_pos=-0.1)
    for bar in range(24, 48, 4):
        for start, length, m in motif_melody(tr, chords[bar:bar + 4], root + 12, LYDIAN, 64, 77, rhythms, seed=bar):
            tr.add(flute(hz(m), length * 0.9, seed=bar), start + tr.t(bar), 0.09, pan_pos=0.3)
    return tr.render(reverb_s=2.6, wet=0.32)


def crystal_echoes():
    tr = Track(bpm=60, beats_per_bar=4, bars=30, seed=3003, tail=8)
    root = 64  # E minor, airy add9 chords
    voicings = [[40, 47, 54, 55, 59], [36, 43, 50, 52, 55], [33, 40, 47, 48, 52], [35, 42, 47, 49, 54]]
    for bar in range(0, tr.bars, 2):
        v = voicings[(bar // 2) % 4]
        for m in v:
            tr.add(pad(hz(m + 12), tr.beat * 8, seed=bar * 11 + m, bright=1500, attack=2.5, release=3.0),
                   tr.t(bar), 0.11, pan_pos=tr.r.uniform(-0.6, 0.6))
    penta = scale_notes(root, PENTA_MINOR, 76, 100)
    r = rng(77)
    for bar in range(2, tr.bars - 2):
        for k in range(r.integers(1, 4)):
            beat = float(r.choice([0, 1, 1.5, 2, 3, 3.5]))
            m = int(r.choice(penta))
            tr.add(bell(hz(m), 4.0, seed=bar * 5 + k, decays=(1.2, 0.7, 0.4, 0.25)), tr.t(bar, beat), 0.13,
                   pan_pos=r.uniform(-0.8, 0.8))
        if bar % 4 == 0:
            tr.add(glint(hz(int(r.choice(penta)) + 12)), tr.t(bar, 2.5), 0.05, pan_pos=r.uniform(-1, 1))
    mel_notes = [76, 79, 81, 83, 81, 79, 76, 74]
    for i, m in enumerate(mel_notes * 2):
        bar = 10 + i
        if bar >= tr.bars - 3:
            break
        tr.add(harp(hz(m), 2.0, bright=0.7), tr.t(bar, 0), 0.12, pan_pos=-0.2)
    return tr.render(reverb_s=4.5, wet=0.45, damp=5000)


def ancient_embers():
    tr = Track(bpm=70, beats_per_bar=4, bars=36, seed=4004)
    root = 50  # D harmonic minor
    prog = [0, 5, 3, 4]  # i VI iv V
    chords = [chord(root, HARM_MINOR, prog[(b // 2) % 4], 3) for b in range(tr.bars)]
    # drone
    for bar in range(0, tr.bars, 4):
        tr.add(pad(hz(root - 24), tr.beat * 16, seed=bar, bright=500, attack=3, release=3), tr.t(bar), 0.3)
    for bar in range(0, tr.bars, 2):
        ch = chords[bar]
        if bar >= 4:
            tr.add(choir_note([hz(m) for m in ch], tr.beat * 8, "o", seed=bar), tr.t(bar), 0.11,
                   pan_pos=-0.2 if bar % 4 else 0.2)
    # drums: slow ceremonial pattern
    for bar in range(8, tr.bars - 2):
        tr.add(taiko(bar), tr.t(bar, 0), 0.5)
        tr.add(taiko(bar + 100, big=False), tr.t(bar, 2.5), 0.25, pan_pos=0.3)
        if bar % 2:
            tr.add(taiko(bar + 200), tr.t(bar, 3), 0.3, pan_pos=-0.2)
    rhythms = [[(0, 3), (3, 1)], [(0, 2), (2, 2)], [(0, 1.5), (1.5, 0.5), (2, 2)]]
    mel = motif_melody(tr, chords[12:32], root + 12, HARM_MINOR, 57, 72, rhythms, seed=13, phrase_bars=2)
    for start, length, m in mel:
        tr.add(flute(hz(m), length * 0.95, seed=m, breath=0.12), start + tr.t(12), 0.2, pan_pos=0.1)
    return tr.render(reverb_s=3.5, wet=0.4, damp=4000)


def wings_of_the_ancients():
    tr = Track(bpm=132, beats_per_bar=4, bars=48, seed=5005)
    root = 48  # C minor
    prog = [0, 5, 6, 4]  # i VI VII V(harmonic)
    chords = [chord(root, HARM_MINOR if prog[(b // 2) % 4] == 4 else MINOR, prog[(b // 2) % 4], 3) for b in range(tr.bars)]
    for bar, ch in enumerate(chords):
        # string ostinato in eighths
        pattern = [0, 0, 2, 0, 1, 0, 2, 1]
        for k, idx in enumerate(pattern):
            tr.add(strings_stab(hz(ch[idx] + 12), tr.beat * 0.45, seed=bar * 8 + k), tr.t(bar, k * 0.5), 0.12,
                   pan_pos=-0.35 if k % 2 else 0.35, humanize=0.004)
        tr.add(bass(hz(ch[0] - 12), tr.beat * 2), tr.t(bar), 0.45)
        tr.add(bass(hz(ch[0] - 12), tr.beat * 2), tr.t(bar, 2), 0.35)
        # drums
        if bar >= 4:
            for b in (0, 1.5, 2, 3.5):
                tr.add(taiko(bar * 10 + int(b * 2), big=b in (0, 2)), tr.t(bar, b), 0.45 if b in (0, 2) else 0.25)
            for k in range(8):
                tr.add(shaker(bar * 8 + k), tr.t(bar, k * 0.5), 0.12, pan_pos=0.5)
        if bar % 4 == 0 and bar >= 8:
            tr.add(choir_note([hz(m + 12) for m in ch], tr.beat * 4, "a", seed=bar), tr.t(bar), 0.12)
    rhythms = [[(0, 1.5), (1.5, 0.5), (2, 2)], [(0, 1), (1, 1), (2, 1), (3, 1)], [(0, 3), (3, 1)]]
    for section in (8, 32):
        mel = motif_melody(tr, chords[section:section + 16], root + 12, HARM_MINOR, 60, 77, rhythms, seed=section)
        for start, length, m in mel:
            tr.add(brass(hz(m), length * 0.9, seed=m), start + tr.t(section), 0.22)
    return tr.render(reverb_s=2.2, wet=0.28)


TRACKS = {
    "skyward": skyward,
    "glimmerwood_waltz": glimmerwood_waltz,
    "crystal_echoes": crystal_echoes,
    "ancient_embers": ancient_embers,
    "wings_of_the_ancients": wings_of_the_ancients,
}

if __name__ == "__main__":
    names = sys.argv[1:] or list(TRACKS)
    for name in names:
        x = TRACKS[name]()
        write_ogg(os.path.join(OUT, name + ".ogg"), x, quality=3)
        print(f"{name}: {len(x) / SR:.0f}s")
