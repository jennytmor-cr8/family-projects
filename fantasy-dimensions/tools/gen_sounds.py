#!/usr/bin/env python3
"""Synthesizes every Fantasy Dimensions sound effect (original, no samples), writes sounds.json and subtitles.

Run from the project root:  python3 tools/gen_sounds.py      (music: tools/gen_music.py)
"""
import json
import os
import re
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from audiolib import *  # noqa

ROOT = os.path.join(os.path.dirname(__file__), "..")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "fantasydimensions")
SOUNDS = os.path.join(ASSETS, "sounds")
LANG = os.path.join(ROOT, "src", "client", "java", "com", "family", "fantasydimensions", "client", "datagen", "lang",
                    "ExtraLang.java")


# ---------------------------------------------------------------------------------------------------- voices
def roar(f0=70, dur=1.6, seed=1, rasp=0.5, vowel=("a", "o"), sub=0.4, breath=0.25, rise=0.25, fall=0.35, drive=2.2):
    """Creature roar: rasping harmonic source + breath through moving vowel formants."""
    n = n_of(dur)
    t = times(dur)
    contour = curve(dur, [(0, 1 - rise * 0.6), (dur * 0.25, 1 + rise), (dur * 0.6, 1 + rise * 0.5), (dur, 1 - fall)])
    f = f0 * contour * (1 + smooth_noise(dur, 9, seed, 0.04))
    src = harmonic(f, tilt=0.9, max_k=80)
    # rasp: irregular amplitude flutter
    flutter = 1 + rasp * (np.sin(phase_of(f * 0.5)) * 0.5 + smooth_noise(dur, 60, seed + 1, 0.8))
    src *= flutter
    src += sub * sine(f * 0.5)
    src += breath * bandpass(noise(dur, seed + 2), 300, 4000) * 3
    V = {"a": [(700, 160, 1.0), (1200, 200, 0.7), (2600, 300, 0.3)],
         "o": [(450, 120, 1.0), (850, 160, 0.6), (2400, 300, 0.2)],
         "u": [(320, 100, 1.0), (750, 140, 0.4), (2300, 300, 0.1)],
         "e": [(500, 120, 1.0), (1800, 220, 0.6), (2600, 300, 0.3)],
         "i": [(300, 100, 0.8), (2200, 260, 0.7), (3000, 300, 0.4)]}
    a, b = V[vowel[0]], V[vowel[1]]

    def gain(tt, fr):
        m = min(1.0, tt / dur)
        peaks = [(pa[0] * (1 - m) + pb[0] * m, pa[1], pa[2] * (1 - m) + pb[2] * m) for pa, pb in zip(a, b)]
        g = formants(peaks)(fr)
        return g + 0.5 * np.exp(-fr / 250)  # chest
    out = stft_filter(src, gain)
    out = saturate(out / (np.max(np.abs(out)) + 1e-9), drive)
    out = lowpass(out, min(5000, f0 * 55), soft=1.5)  # big throats are dark
    return out * env(dur, 0.06, dur * 0.45, 1.2)


def chirp(f_start, f_peak, f_end, dur, seed=0, trill=0.0, harm=0.25):
    f = curve(dur, [(0, f_start), (dur * 0.3, f_peak), (dur, f_end)])
    if trill:
        f = f * (1 + 0.06 * np.sin(2 * np.pi * trill * times(dur)))
    x = sine(f) + harm * sine(f * 2) + harm * 0.4 * sine(f * 3)
    return x * env(dur, 0.01, dur * 0.6)


def bleat(f0, dur, seed=0, vib=6.0, wobble=0.04):
    """Soft animal call (lumifawn): voiced tone with vibrato through an 'eh-ah' formant."""
    t = times(dur)
    f = curve(dur, [(0, f0 * 0.92), (dur * 0.2, f0 * 1.08), (dur, f0 * 0.95)])
    f = f * (1 + wobble * np.sin(2 * np.pi * vib * t))
    src = harmonic(f, tilt=1.4, max_k=30)
    out = stft_filter(src, lambda tt, fr: formants([(900, 250, 1.0), (1900, 300, 0.6), (3100, 400, 0.25)])(fr))
    return out / np.max(np.abs(out)) * env(dur, 0.03, dur * 0.5)


def whisper(dur, seed, f_lo=500, f_hi=3500):
    """Breathy whisper: noise through wandering vowel formants."""
    src = noise(dur, seed)
    w1 = smooth_noise(dur, 3, seed + 3)
    w2 = smooth_noise(dur, 4, seed + 4)

    def gain(tt, fr):
        i = min(len(w1) - 1, int(tt * SR))
        c1 = 500 + 300 * w1[i]
        c2 = 1500 + 600 * w2[i]
        return formants([(c1, 150, 1.0), (c2, 250, 0.8), (2800, 400, 0.4)])(fr) * band(f_lo, f_hi)(fr)
    return stft_filter(src, gain)


def whoosh(dur, seed, lo=200, hi=3000, up=True):
    src = noise(dur, seed)

    def gain(tt, fr):
        m = tt / dur
        c = lo * (hi / lo) ** (m if up else 1 - m)
        return np.exp(-0.5 * (np.log(np.maximum(fr, 20) / c) / 0.5) ** 2)
    return stft_filter(src, gain) * np.sin(np.pi * np.clip(times(dur) / dur, 0, 1)) ** 1.5


def thud(f_start=110, f_end=45, dur=0.6, click=0.3, seed=0):
    f = curve(dur, [(0, f_start), (0.08, f_end * 1.3), (dur, f_end)])
    body = sine(f) * decay(dur, dur * 0.3)
    hit = lowpass(noise(0.05, seed), 2500) * decay(0.05, 0.012)
    out = body.copy()
    out[: len(hit)] += click * hit
    return out


def shatter(dur, seed, base=1400, count=26):
    r = rng(seed)
    out = np.zeros(n_of(dur))
    for i in range(count):
        at = int(r.uniform(0, 0.55) ** 1.6 * dur * SR)
        f = base * r.uniform(0.7, 3.2)
        b = bell(f, r.uniform(0.15, 0.5), seed=i, decays=(0.6, 0.4, 0.25, 0.15)) * r.uniform(0.2, 1)
        place(out, b, at)
    burst = highpass(noise(0.25, seed + 9), 1500) * decay(0.25, 0.05)
    place(out, burst, 0, 0.8)
    return out


def stone_grind(dur, seed):
    src = lowpass(noise(dur, seed), 900)
    am = 0.5 + 0.5 * np.abs(smooth_noise(dur, 25, seed + 1))
    return src * am * env(dur, 0.1, 0.3)


def crystal_hum(dur, seed, f0=220):
    t = times(dur)
    out = np.zeros(len(t))
    for i, (r, a) in enumerate([(1, 1), (2.01, 0.5), (2.76, 0.35), (4.07, 0.2), (5.4, 0.12)]):
        beat = 1 + 0.3 * np.sin(2 * np.pi * (0.7 + i * 0.4) * t)
        out += a * beat * np.sin(2 * np.pi * f0 * r * t + i)
    return out * env(dur, dur * 0.3, dur * 0.4)


def choir(freqs, dur, vowel="a", seed=0, vib=5.0):
    """Synthetic 'aah' voices: additive harmonics shaped by vowel formants, gently detuned."""
    V = {"a": [(750, 130, 1.0), (1150, 160, 0.6), (2700, 300, 0.2)],
         "o": [(450, 110, 1.0), (800, 140, 0.5), (2600, 300, 0.1)],
         "u": [(330, 90, 1.0), (700, 120, 0.3), (2400, 300, 0.05)]}
    shape = formants(V[vowel])
    t = times(dur)
    out = np.zeros(len(t))
    r = rng(seed)
    for f0 in freqs:
        for v in range(3):
            det = 1 + r.uniform(-0.006, 0.006)
            f = f0 * det * (1 + 0.008 * np.sin(2 * np.pi * (vib + r.uniform(-0.6, 0.6)) * t + r.uniform(0, 6)))
            ph = phase_of(f)
            for k in range(1, 40):
                fk = f0 * k
                if fk > 8000:
                    break
                out += shape(np.array([fk]))[0] / k ** 0.6 * np.sin(k * ph + r.uniform(0, 6))
    return out * env(dur, min(0.4, dur * 0.3), dur * 0.4)


def sparkle(dur, seed, notes=(1568, 1760, 2093, 2349, 2637, 3136), count=8, spread=0.5):
    r = rng(seed)
    out = np.zeros(n_of(dur))
    for i in range(count):
        at = int((i / count) * spread * dur * SR + r.uniform(0, 0.02) * SR)
        place(out, fm(r.choice(notes), min(0.6, dur), ratio=r.choice([2.0, 3.0, 3.5]), index=1.2,
                      index_decay=0.05, amp_decay=0.18), at, r.uniform(0.4, 0.9))
    return out


def seq(dur, items):
    """items: [(array, start_seconds, gain)] placed on a timeline dur seconds long."""
    out = np.zeros(n_of(dur))
    for x, start, g in items:
        place(out, x, int(start * SR), g)
    return out


def mix(*parts):
    L = max(len(p) for p, _ in parts)
    out = np.zeros(L)
    for p, g in parts:
        out[: len(p)] += p * g
    return out


# ---------------------------------------------------------------------------------------------------- catalogue
# event -> (subtitle, [generator thunks]); each thunk returns a mono array.
CATALOGUE = {}


def sound(event, subtitle, *variants):
    CATALOGUE[event] = (subtitle, variants)


# dragons -----------------------------------------------------------------------------------------------
sound("dragon.ambient", "Dragon growls",
      lambda: reverb(roar(52, 1.3, 11, rasp=0.9, vowel=("o", "u"), rise=0.1, fall=0.1, drive=1.6), 0.8, 0.15),
      lambda: reverb(roar(60, 1.0, 12, rasp=0.8, vowel=("u", "o"), rise=0.15, fall=0.2, drive=1.6), 0.8, 0.15),
      lambda: reverb(mix((roar(48, 1.6, 13, rasp=1.0, vowel=("o", "o"), rise=0.05, fall=0.05, drive=1.4), 1),
                         (bandpass(noise(1.6, 14), 200, 900) * env(1.6, 0.4, 0.8), 0.3)), 0.8, 0.15))
sound("dragon.hatchling", "Baby dragon chirps",
      lambda: mix((chirp(900, 1500, 1200, 0.18, trill=28), 1), (np.pad(chirp(1000, 1700, 1300, 0.16, trill=30), (n_of(0.2), 0)), 0.8)),
      lambda: chirp(800, 1400, 900, 0.32, trill=22),
      lambda: mix((chirp(1100, 1800, 1600, 0.12), 1), (np.pad(chirp(1200, 1900, 1500, 0.12), (n_of(0.14), 0)), 0.9),
                  (np.pad(chirp(1300, 2000, 1400, 0.18, trill=26), (n_of(0.28), 0)), 0.8)))
sound("dragon.hurt", "Dragon hurts",
      lambda: roar(95, 0.5, 21, rasp=0.6, vowel=("a", "e"), rise=0.5, fall=0.3, drive=3.0),
      lambda: roar(85, 0.45, 22, rasp=0.7, vowel=("e", "a"), rise=0.6, fall=0.4, drive=3.0))
sound("dragon.death", "Dragon dies",
      lambda: reverb(roar(75, 2.6, 31, rasp=0.7, vowel=("a", "u"), rise=0.3, fall=0.6, drive=2.4), 2.0, 0.3))
sound("dragon.roar", "Dragon roars",
      lambda: reverb(roar(68, 1.9, 41, rasp=0.6, vowel=("a", "o"), rise=0.45, fall=0.35, drive=2.8), 1.6, 0.25),
      lambda: reverb(roar(62, 2.2, 42, rasp=0.7, vowel=("e", "o"), rise=0.5, fall=0.4, drive=2.8), 1.6, 0.25))
sound("dragon.breath.fire", "Dragon breathes fire",
      lambda: mix((lowpass(noise(1.4, 51), 1800) * env(1.4, 0.05, 0.6) * (1 + 0.3 * smooth_noise(1.4, 12, 52)), 1),
                  (crackle(1.4, 90, 53), 0.5), (whoosh(1.4, 54, 150, 900), 0.6)))
sound("dragon.breath.ice", "Dragon breathes frost",
      lambda: mix((highpass(noise(1.4, 61), 3000) * env(1.4, 0.08, 0.6), 0.6),
                  (sparkle(1.4, 62, notes=(2637, 3136, 3520, 4186), count=10, spread=0.8), 0.5),
                  (whoosh(1.4, 63, 800, 4000), 0.6)))
sound("dragon.breath.lightning", "Dragon breathes lightning",
      lambda: mix((crackle(1.2, 260, 71, decay_s=0.0015), 1.0),
                  (harmonic(curve(1.2, [(0, 70), (1.2, 55)]), tilt=0.6, max_k=40) * env(1.2, 0.02, 0.5)
                   * (0.5 + 0.5 * (smooth_noise(1.2, 40, 72) > 0)), 0.35),
                  (lowpass(noise(1.2, 73), 400) * decay(1.2, 0.5), 0.6)))
sound("dragon.breath.water", "Dragon sprays water",
      lambda: mix((bandpass(noise(1.4, 81), 250, 2200) * env(1.4, 0.05, 0.6) * (0.6 + 0.4 * np.abs(smooth_noise(1.4, 30, 82))), 1),
                  (seq(1.4, [(chirp(f, f * 1.6, f * 1.3, 0.05, harm=0), o, 1)
                             for f, o in zip(rng(83).uniform(400, 1200, 18), rng(84).uniform(0, 1.3, 18))]), 0.25)))
sound("dragon.flap", "Dragon wings flap",
      lambda: mix((lowpass(noise(0.35, 91), 700) * np.sin(np.pi * np.clip(times(0.35) / 0.35, 0, 1)) ** 3, 1),
                  (thud(70, 40, 0.3, 0.1), 0.4)))

# creatures ---------------------------------------------------------------------------------------------
sound("lumifawn.ambient", "Lumifawn calls",
      lambda: mix((bleat(620, 0.55, 101), 1), (sparkle(0.9, 102, count=3, spread=0.3), 0.15)),
      lambda: bleat(680, 0.4, 103, vib=7),
      lambda: mix((bleat(560, 0.3, 104), 1), (np.pad(bleat(600, 0.35, 105), (n_of(0.33), 0)), 0.9)))
sound("lumifawn.hurt", "Lumifawn hurts",
      lambda: bleat(820, 0.25, 111, vib=11, wobble=0.08),
      lambda: bleat(760, 0.22, 112, vib=12, wobble=0.09))
sound("lumifawn.death", "Lumifawn dies",
      lambda: mix((bleat(700, 0.7, 121, vib=5) * curve(0.7, [(0, 1), (0.7, 0.3)]), 1),
                  (np.pad(sparkle(1.2, 122, notes=(1568, 1319, 1175, 1047), count=4, spread=0.6), (n_of(0.3), 0)), 0.3)))
sound("sky_ray.ambient", "Sky Ray hums",
      lambda: reverb(mix((harmonic(curve(2.2, [(0, 170), (0.8, 260), (2.2, 200)]) * (1 + 0.01 * np.sin(2 * np.pi * 4 * times(2.2))),
                                   tilt=2.0, max_k=8) * env(2.2, 0.4, 0.9), 1)), 2.5, 0.4),
      lambda: reverb(mix((harmonic(curve(1.8, [(0, 230), (0.9, 190), (1.8, 160)]), tilt=2.0, max_k=8) * env(1.8, 0.3, 0.8), 1)), 2.5, 0.4))
sound("glimmer_moth.ambient", "Glimmer Moth shimmers",
      lambda: sparkle(1.0, 131, notes=(3136, 3520, 3951, 4699), count=5, spread=0.7),
      lambda: sparkle(0.8, 132, notes=(2637, 3136, 3951), count=4, spread=0.6))
sound("crystal_golem.ambient", "Crystal Golem resonates",
      lambda: crystal_hum(1.8, 141, 196), lambda: crystal_hum(1.5, 142, 233))
sound("crystal_golem.hurt", "Crystal Golem cracks",
      lambda: mix((bell(880, 0.5, 151), 1), (highpass(noise(0.08, 152), 2000) * decay(0.08, 0.015), 0.6)),
      lambda: mix((bell(990, 0.45, 153), 1), (highpass(noise(0.08, 154), 2000) * decay(0.08, 0.015), 0.6)))
sound("crystal_golem.death", "Crystal Golem shatters", lambda: reverb(shatter(1.6, 161), 1.2, 0.25))
sound("ember_imp.ambient", "Ember Imp cackles",
      lambda: mix((seq(0.7, [(chirp(f, f * 1.4, f * 1.1, 0.07, harm=0.5), i * 0.09, 1)
                             for i, f in enumerate([700, 760, 820, 900, 980])]), 1), (crackle(0.7, 40, 171), 0.4)),
      lambda: mix((chirp(600, 1100, 700, 0.35, trill=18, harm=0.5), 1), (crackle(0.5, 40, 172), 0.4)),
      lambda: mix((chirp(900, 1300, 800, 0.25, trill=25, harm=0.6), 1), (crackle(0.4, 50, 173), 0.4)))
sound("ember_imp.hurt", "Ember Imp hurts",
      lambda: chirp(1300, 1700, 900, 0.18, harm=0.7), lambda: chirp(1200, 1600, 850, 0.2, harm=0.7))
sound("ember_imp.death", "Ember Imp dies",
      lambda: mix((chirp(1200, 1300, 300, 0.6, harm=0.6), 1), (whoosh(0.8, 181, 2000, 200, up=False), 0.6), (crackle(0.8, 60, 182), 0.5)))
sound("ember_imp.shoot", "Ember Imp hurls fire",
      lambda: mix((whoosh(0.5, 191, 300, 2500), 1), (crackle(0.5, 80, 192), 0.4)))
sound("shade_wraith.ambient", "Shade Wraith whispers",
      lambda: reverb(mix((whisper(1.6, 201), 1), (sine(68, n_of(1.6)) * env(1.6, 0.5, 0.6), 0.4)) * env(1.6, 0.3, 0.6), 1.5, 0.35),
      lambda: reverb(mix((whisper(1.3, 202), 1), (sine(61, n_of(1.3)) * env(1.3, 0.4, 0.5), 0.4)) * env(1.3, 0.3, 0.5), 1.5, 0.35))
sound("shade_wraith.hurt", "Shade Wraith shrieks",
      lambda: mix((highpass(noise(0.35, 211), 1500) * env(0.35, 0.01, 0.25), 0.7), (chirp(1800, 2400, 1200, 0.35, harm=0.2), 0.5)),
      lambda: mix((highpass(noise(0.3, 212), 1500) * env(0.3, 0.01, 0.2), 0.7), (chirp(1600, 2200, 1000, 0.3, harm=0.2), 0.5)))
sound("shade_wraith.death", "Shade Wraith fades",
      lambda: reverb(mix((whisper(2.0, 221) * curve(2.0, [(0, 0.2), (0.5, 1), (2.0, 0)]), 1),
                         (chirp(900, 1000, 200, 2.0, harm=0.3), 0.3)), 2.0, 0.4))
sound("frost_wolf.ambient", "Frost Wolf growls",
      lambda: roar(95, 0.9, 231, rasp=1.0, vowel=("u", "o"), rise=0.05, fall=0.05, drive=1.8),
      lambda: reverb(mix((harmonic(curve(2.2, [(0, 380), (0.5, 560), (1.6, 600), (2.2, 430)])
                                   * (1 + 0.012 * np.sin(2 * np.pi * 5 * times(2.2))), tilt=1.6, max_k=12)
                          * env(2.2, 0.25, 0.7), 1)), 2.5, 0.4))
sound("frost_wolf.hurt", "Frost Wolf yelps",
      lambda: harmonic(curve(0.22, [(0, 950), (0.22, 520)]), tilt=1.3, max_k=10) * env(0.22, 0.005, 0.15),
      lambda: harmonic(curve(0.2, [(0, 1050), (0.2, 600)]), tilt=1.3, max_k=10) * env(0.2, 0.005, 0.14))
sound("frost_wolf.death", "Frost Wolf dies",
      lambda: harmonic(curve(1.0, [(0, 700), (0.3, 760), (1.0, 300)]) * (1 + 0.02 * np.sin(2 * np.pi * 7 * times(1.0))),
                       tilt=1.5, max_k=10) * env(1.0, 0.02, 0.6))
sound("ruin_sentinel.ambient", "Ruin Sentinel grinds",
      lambda: mix((stone_grind(1.2, 241), 1), (thud(90, 40, 0.5), 0.5)), lambda: stone_grind(1.0, 242))
sound("ruin_sentinel.hurt", "Ruin Sentinel cracks",
      lambda: mix((thud(130, 60, 0.35, 0.8, 251), 1), (highpass(noise(0.1, 252), 1200) * decay(0.1, 0.02), 0.5)),
      lambda: mix((thud(120, 55, 0.35, 0.8, 253), 1), (highpass(noise(0.1, 254), 1200) * decay(0.1, 0.02), 0.5)))
sound("ruin_sentinel.death", "Ruin Sentinel crumbles",
      lambda: reverb(mix((stone_grind(1.6, 261) * curve(1.6, [(0, 1), (1.6, 0.2)]), 1),
                         (seq(1.8, [(thud(rng(262 + i).uniform(80, 160), 40, 0.4, 0.8, i), 0.15 * i, 1)
                                    for i in range(8)]), 0.7)), 1.2, 0.2))
sound("ruin_sentinel.slam", "Ground slam",
      lambda: reverb(mix((thud(90, 30, 1.0, 1.0, 271), 1), (lowpass(noise(0.8, 272), 600) * decay(0.8, 0.2), 0.6)), 1.4, 0.25))

# bosses -----------------------------------------------------------------------------------------------
sound("crystal_colossus.ambient", "Crystal Colossus hums", lambda: crystal_hum(2.4, 301, 110))
sound("crystal_colossus.roar", "Crystal Colossus roars",
      lambda: reverb(mix((roar(42, 2.4, 311, rasp=0.5, vowel=("o", "a"), rise=0.3, fall=0.3), 1),
                         (crystal_hum(2.4, 312, 330), 0.35)), 2.2, 0.3))
sound("crystal_colossus.hurt", "Crystal Colossus cracks",
      lambda: mix((bell(440, 0.6, 321), 1), (thud(100, 50, 0.4, 0.6), 0.6)))
sound("crystal_colossus.death", "Crystal Colossus shatters",
      lambda: reverb(mix((shatter(2.5, 331, base=900, count=60), 1), (thud(70, 25, 2.0, 1.0, 332), 1.0)), 2.5, 0.3))
sound("crystal_colossus.slam", "Crystal Colossus slams",
      lambda: reverb(mix((thud(80, 28, 1.2, 1.0, 341), 1.2), (shatter(1.0, 342, base=1200, count=12), 0.4)), 1.8, 0.25))
sound("archmage.ambient", "Archmage Veyl chants",
      lambda: reverb(choir([110, 165], 2.2, "o", 351) * curve(2.2, [(0, 0), (0.6, 1), (1.6, 0.8), (2.2, 0)]), 2.5, 0.4),
      lambda: reverb(choir([98, 147], 2.0, "u", 352), 2.5, 0.4))
sound("archmage.hurt", "Archmage Veyl hurts",
      lambda: roar(150, 0.35, 361, rasp=0.2, vowel=("a", "e"), rise=0.3, fall=0.3, sub=0, breath=0.4, drive=1.5))
sound("archmage.death", "Archmage Veyl falls",
      lambda: reverb(mix((roar(160, 1.6, 371, rasp=0.2, vowel=("a", "u"), rise=0.1, fall=0.6, sub=0, drive=1.5), 1),
                         (whoosh(2.5, 372, 3000, 150, up=False), 0.6), (sparkle(2.5, 373, count=10, spread=0.8), 0.3)), 2.5, 0.4))
sound("archmage.cast", "Archmage Veyl casts a spell",
      lambda: reverb(mix((whoosh(1.0, 381, 300, 5000), 0.8), (sparkle(1.0, 382, count=8, spread=0.7), 0.6),
                         (choir([220, 330], 1.0, "a", 383), 0.3)), 1.5, 0.3))
sound("magic.teleport", "Teleport",
      lambda: mix((whoosh(0.5, 391, 400, 6000), 1), (chirp(400, 1600, 2400, 0.5, harm=0.1), 0.25)))
sound("boss.phase", "The boss grows furious",
      lambda: reverb(mix((thud(60, 25, 2.0, 1.0, 401), 1.2), (choir([73.4, 110, 146.8, 174.6], 2.6, "a", 402), 0.6)), 2.8, 0.35))
sound("ancient_dragon.roar", "Ancient Dragon roars",
      lambda: reverb(mix((roar(40, 3.0, 411, rasp=0.7, vowel=("a", "o"), rise=0.4, fall=0.4, sub=0.7, drive=3.0), 1),
                         (thud(50, 25, 2.0, 0.2), 0.4)), 2.8, 0.3),
      lambda: reverb(roar(36, 3.4, 412, rasp=0.8, vowel=("e", "u"), rise=0.45, fall=0.5, sub=0.7, drive=3.0), 2.8, 0.3))
sound("ancient_dragon.storm", "Ancient Dragon calls a storm",
      lambda: reverb(mix((crackle(2.0, 120, 421, decay_s=0.003), 0.8), (lowpass(noise(2.0, 422), 300) * env(2.0, 0.3, 1.0), 1.0),
                         (whoosh(2.0, 423, 150, 1200), 0.6)), 2.5, 0.35))

# magic, blocks ----------------------------------------------------------------------------------------
sound("staff.cast", "Staff casts",
      lambda: mix((sparkle(0.7, 501, count=5, spread=0.35), 1), (whoosh(0.5, 502, 600, 5000), 0.5)),
      lambda: mix((sparkle(0.7, 503, notes=(1319, 1568, 1976, 2637), count=5, spread=0.35), 1), (whoosh(0.5, 504, 600, 5000), 0.5)))
sound("staff.summon", "Spirits are summoned",
      lambda: reverb(mix((choir([196, 294], 1.4, "o", 511), 0.6), (sparkle(1.4, 512, count=6, spread=0.6), 0.5),
                         (whoosh(1.4, 513, 200, 2000), 0.4)), 1.8, 0.35))
sound("staff.shield", "Magic shield hums",
      lambda: reverb(mix((crystal_hum(1.2, 521, 392), 0.7), (sparkle(1.2, 522, count=4, spread=0.2), 0.4)), 1.2, 0.3))
sound("spell.impact", "Spell bursts",
      lambda: mix((bell(1320, 0.4, 531), 0.6), (highpass(noise(0.2, 532), 1000) * decay(0.2, 0.04), 0.8), (thud(200, 80, 0.2, 0.3), 0.4)))
sound("altar.summon", "The altar awakens a guardian",
      lambda: reverb(mix((thud(55, 22, 2.5, 1.0, 541), 1), (choir([55, 82.4, 110, 130.8], 3.0, "a", 542), 0.6),
                         (bell(220, 3.0, 543), 0.5), (whoosh(3.0, 544, 80, 1500), 0.5)), 3.0, 0.35))
sound("gateway.travel", "Sky Gateway hums",
      lambda: reverb(mix((whoosh(1.4, 551, 200, 6000), 0.6), (sparkle(1.4, 552, count=10, spread=0.9), 0.5),
                         (choir([262, 392, 523], 1.4, "a", 553), 0.25)), 2.0, 0.35))
sound("infuser.finish", "Infusion completes",
      lambda: reverb(mix((bell(1047, 0.9, 561), 0.6), (np.pad(bell(1319, 0.9, 562), (n_of(0.09), 0)), 0.5),
                         (np.pad(bell(1568, 1.0, 563), (n_of(0.18), 0)), 0.5)), 1.2, 0.3))
sound("dragon_egg.crack", "Dragon egg cracks",
      lambda: mix((highpass(noise(0.06, 571), 1500) * decay(0.06, 0.01), 1), (bell(2200, 0.15, 572), 0.15)),
      lambda: mix((highpass(noise(0.08, 573), 1300) * decay(0.08, 0.012), 1), (np.pad(highpass(noise(0.05, 574), 1500) * decay(0.05, 0.008), (n_of(0.07), 0)), 0.6)))

# music events (files written by gen_music.py) ----------------------------------------------------------
MUSIC = {
    "music.realm_calm": ["skyward", "glimmerwood_waltz"],
    "music.realm_crystal": ["crystal_echoes"],
    "music.realm_dark": ["ancient_embers"],
    "music.boss": ["wings_of_the_ancients"],
}


def write_all(only=None):
    defs = {}
    subtitles = {}
    for event, (subtitle, variants) in CATALOGUE.items():
        folder, _, name = event.rpartition(".") if event.count(".") >= 1 else ("", "", event)
        files = []
        for i, gen in enumerate(variants, 1):
            rel = event.replace(".", "/") + (str(i) if len(variants) > 1 else "")
            files.append(f"fantasydimensions:{rel}")
            if only is None or event.startswith(only):
                x = finish(np.asarray(gen(), dtype=float), peak=0.85, max_rms=0.17)
                write_ogg(os.path.join(SOUNDS, rel + ".ogg"), x, quality=4)
        key = f"subtitles.fantasydimensions.{event}"
        defs[event] = {"sounds": files, "subtitle": key}
        subtitles[key] = subtitle
    for event, tracks in MUSIC.items():
        defs[event] = {"sounds": [{"name": f"fantasydimensions:music/{t}", "stream": True} for t in tracks]}
    with open(os.path.join(ASSETS, "sounds.json"), "w") as f:
        json.dump(defs, f, indent=2)
    src = open(LANG).read()
    block = "\t\t// BEGIN SUBTITLES (tools/gen_sounds.py)\n" + "".join(
        f'\t\tout.accept("{k}", "{v}");\n' for k, v in subtitles.items()) + "\t\t// END SUBTITLES\n"
    if "// BEGIN SUBTITLES" in src:
        src = re.sub(r"\t\t// BEGIN SUBTITLES.*?// END SUBTITLES\n", lambda m: block, src, flags=re.S)
    else:
        anchor = "\t\t// BEGIN ADVANCEMENTS"
        src = src.replace(anchor, block + anchor, 1)
    open(LANG, "w").write(src)
    print(f"{len(CATALOGUE)} sound events, {sum(len(v[1]) for v in CATALOGUE.values())} files")


if __name__ == "__main__":
    write_all(sys.argv[1] if len(sys.argv) > 1 else None)
