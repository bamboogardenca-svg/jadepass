#!/usr/bin/env python3
"""Acoustic audit for the zh-CN/zh-TW VoxCPM2 retake candidates vs bundled old clips.

ARCHIVAL REFERENCE (copied into repo 2027-01-01): raw retake WAVs/anchors live in
external `_staging/` scratch; this script is not end-to-end runnable from a clean checkout.

Decodes every WAV/OGG to 24 kHz mono float32 via ffmpeg (no numpy needed locally).
Metrics: full duration, onset-trimmed active duration, peak, clipped, RMS, lead/trail,
internal gaps, spectral centroid, median voiced f0 (autocorrelation on 8 kHz frames).
"""
import array
import json
import math
import statistics
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]
OUT = ROOT / "_staging/zh_retake_out"
WAV = OUT / "wav"
ASSETS = ROOT / "app/src/main/assets/audio"
PACK = json.loads((ROOT / "tools/build_audio/zh_retake_2027-01-01/zh_retake_2027-01-01.json").read_text(encoding="utf-8"))
PROV = json.loads((ROOT / "docs/provenance/audio_build_manifest.json").read_text(encoding="utf-8"))["clips"]
ANCHORS_DIR = ROOT / "_staging/zh_retake_bundle/anchors"
ANCHOR_META = {a["speaker_id"]: a for a in json.loads((ANCHORS_DIR / "anchors.json").read_text(encoding="utf-8"))["anchors"]}
SR = 24000
SR8 = 8000


def decode(path, sr=SR):
    raw = subprocess.run(
        ["ffmpeg", "-hide_banner", "-loglevel", "error", "-i", str(path), "-f", "f32le", "-ac", "1", "-ar", str(sr), "-"],
        capture_output=True, check=True).stdout
    a = array.array("f"); a.frombytes(raw); return a


def db(x):
    return 20 * math.log10(x) if x > 0 else -120.0


def fft(a):
    n = len(a); a = list(a); j = 0
    for i in range(1, n):
        bit = n >> 1
        while j & bit:
            j ^= bit; bit >>= 1
        j ^= bit
        if i < j:
            a[i], a[j] = a[j], a[i]
    length = 2
    while length <= n:
        ang = -2 * math.pi / length
        wl = complex(math.cos(ang), math.sin(ang))
        half = length // 2
        for i in range(0, n, length):
            w = 1 + 0j
            for k in range(half):
                u = a[i + k]; v = a[i + k + half] * w
                a[i + k] = u + v; a[i + k + half] = u - v
                w *= wl
        length <<= 1
    return a


def centroid(sig):
    n = 1024
    if len(sig) < n:
        sig = list(sig) + [0.0] * (n - len(sig))
    nframes = min(16, max(1, len(sig) // n))
    starts = [int(i * (len(sig) - n) / max(1, nframes - 1)) for i in range(nframes)] if nframes > 1 else [0]
    vals = []
    win = [0.5 - 0.5 * math.cos(2 * math.pi * k / (n - 1)) for k in range(n)]
    for s in starts:
        sp = fft([complex(x * w, 0.0) for x, w in zip(sig[s:s + n], win)])
        mags = [abs(sp[k]) for k in range(1, n // 2)]
        tot = sum(mags)
        if tot > 0:
            vals.append(sum(k * SR / n * mags[k - 1] for k in range(1, n // 2)) / tot)
    return statistics.median(vals) if vals else 0.0


def trim_onset_safe(x, sr=SR):
    """Same rule as canonical DSP: 0-15 ms transient check, -48 dB trim, 25 ms collar, 140 ms pad."""
    n15 = int(sr * 0.015)
    body = math.sqrt(sum(v * v for v in x[n15:]) / max(1, len(x) - n15)) if len(x) > n15 else 0.0
    if max((abs(v) for v in x[:n15]), default=0.0) > max(0.35, body * 8.0):
        x = x[n15:]
    thr = 10 ** (-48.0 / 20.0)
    idx = [i for i, v in enumerate(x) if abs(v) >= thr]
    if not idx:
        return x
    start = max(0, idx[0] - int(sr * 0.025))
    end = min(len(x), idx[-1] + int(sr * 0.140))
    y = list(x[start:end])
    nf = min(len(y), int(sr * 0.008))
    if nf > 0:
        for i in range(nf):
            y[i] *= 0.5 * (1.0 - math.cos(math.pi * i / max(1, nf - 1)))
    return y


def f0_median(sig, sr=SR):
    """Crude autocorrelation median f0 on active 40 ms frames at 8 kHz (for gender/speaker-drift screening only)."""
    s8 = sig[:: sr // SR8]
    n = int(SR8 * 0.040)
    hop = int(SR8 * 0.020)
    if len(s8) < n + 20:
        return None
    thr = 10 ** (-45.0 / 20.0)
    frames = list(range(0, len(s8) - n, hop))
    if len(frames) > 24:
        frames = [frames[int(i * (len(frames) - 1) / 23)] for i in range(24)]
    vals = []
    for st in frames:
        fr = s8[st:st + n]
        rms = math.sqrt(sum(v * v for v in fr) / n)
        if rms < thr:
            continue
        mean = sum(fr) / n
        fr = [v - mean for v in fr]
        e0 = sum(v * v for v in fr)
        if e0 <= 1e-9:
            continue
        best_lag, best_c = 0, 0.0
        for lag in range(int(SR8 / 350), int(SR8 / 65) + 1):
            c = 0.0
            for i in range(n - lag):
                c += fr[i] * fr[i + lag]
            c /= e0
            if c > best_c:
                best_c, best_lag = c, lag
        if best_c >= 0.45 and best_lag:
            vals.append(SR8 / best_lag)
    return round(statistics.median(vals), 0) if vals else None


def analyze(a, ref_old=False):
    n = len(a)
    peak = max((abs(x) for x in a), default=0.0)
    clipped = sum(1 for x in a if abs(x) >= 0.9995)
    rms = math.sqrt(sum(x * x for x in a) / n) if n else 0.0
    thr = 10 ** (-45 / 20)
    first = next((i for i, x in enumerate(a) if abs(x) > thr), n)
    last = next((i for i in range(n - 1, -1, -1) if abs(a[i]) > thr), -1)
    lead = first / SR * 1000
    trail = (n - 1 - last) / SR * 1000 if last >= 0 else 0
    gaps = []
    if last > first:
        seg = a[first:last + 1]
        arms = math.sqrt(sum(x * x for x in seg) / len(seg))
        hop = SR // 100
        run_start = None
        for i in range(0, len(seg) - hop, hop):
            fr = seg[i:i + hop]
            e = math.sqrt(sum(x * x for x in fr) / hop)
            if e < thr:
                if run_start is None:
                    run_start = i
            else:
                if run_start is not None and (i - run_start) / SR * 1000 >= 150:
                    gaps.append((i - run_start) / SR * 1000)
                run_start = None
        if run_start is not None and (len(seg) - run_start) / SR * 1000 >= 150:
            gaps.append((len(seg) - run_start) / SR * 1000)
        c = centroid(seg)
    else:
        arms = 0.0; c = 0.0
    trimmed = trim_onset_safe(a)
    f0 = f0_median(trimmed)
    return {
        "dur_s": round(n / SR, 3), "peak_db": round(db(peak), 2), "clipped": clipped,
        "rms_db": round(db(rms), 2), "active_rms_db": round(db(arms), 2),
        "lead_ms": round(lead, 1), "trail_ms": round(trail, 1),
        "gap_max_ms": round(max(gaps), 0) if gaps else 0, "gaps_ms": [round(g, 0) for g in gaps],
        "trim_dur_s": round(len(trimmed) / SR, 3),
        "centroid_hz": round(c, 0), "f0_hz": f0,
    }


print("decoding anchors...")
anchor_f0 = {}
for sid, meta in ANCHOR_META.items():
    a = decode(ANCHORS_DIR / meta["file"])
    anchor_f0[sid] = {"f0_hz": f0_median(a), "dur_s": round(len(a) / SR, 2), "file": meta["file"]}
    print("  anchor", sid, anchor_f0[sid])

rows = []
takes = PACK["clips"]
print(f"auditing {len(takes)} takes...")
for i, take in enumerate(takes, 1):
    tid = take["take_id"]
    p = WAV / f"{tid}.wav"
    if not p.exists():
        print("MISSING", tid)
        continue
    a = decode(p)
    m = analyze(a)
    old_p = ASSETS / take["file"]
    olda = decode(old_p) if old_p.exists() else array.array("f")
    oldm = analyze(olda) if olda else None
    old_dur = PROV[take["file"]].get("duration_s") or (oldm["trim_dur_s"] if oldm else None)
    m["ratio_vs_old"] = round(m["trim_dur_s"] / old_dur, 2) if old_dur else None
    ratio_f0 = round(m["f0_hz"] / oldm["f0_hz"], 2) if (m["f0_hz"] and oldm and oldm["f0_hz"]) else None
    ratio_anchor = round(m["f0_hz"] / anchor_f0[take["speaker_id"]]["f0_hz"], 2) if (m["f0_hz"] and anchor_f0[take["speaker_id"]]["f0_hz"]) else None
    row = {
        "take_id": tid, "clip_id": take["clip_id"], "file": take["file"], "lang": take["lang"],
        "speaker_id": take["speaker_id"], "speaker": take["speaker_id"],
        "display_text": take["display_text"], "synth_text": take["synth_text"],
        "variant": take["variant"], "seed": take["seed"], "flag_verdict": take["flag_verdict"], "flag_note": take["flag_note"],
        "old_dur_s": old_dur, "old_f0_hz": oldm["f0_hz"] if oldm else None,
        "old_trim_dur_s": oldm["trim_dur_s"] if oldm else None,
        "old_active_rms_db": oldm["active_rms_db"] if oldm else None,
        "old_gap_max_ms": oldm["gap_max_ms"] if oldm else None,
        "old_peak_db": oldm["peak_db"] if oldm else None, "old_centroid_hz": oldm["centroid_hz"] if oldm else None,
        "f0_ratio_vs_old": ratio_f0, "f0_ratio_vs_anchor": ratio_anchor,
        **m,
    }
    flags = []
    if m["clipped"]:
        flags.append(f"CLIPPED({m['clipped']})")
    if m["gap_max_ms"] >= 300:
        flags.append(f"GAP {int(m['gap_max_ms'])}ms")
    if m["ratio_vs_old"] and (m["ratio_vs_old"] > 1.8 or m["ratio_vs_old"] < 0.55):
        flags.append(f"DUR x{m['ratio_vs_old']}")
    if ratio_anchor and ratio_anchor < 0.72:
        flags.append(f"LOW-F0 x{ratio_anchor} vs anchor")
    if ratio_anchor and ratio_anchor > 1.45:
        flags.append(f"HIGH-F0 x{ratio_anchor} vs anchor")
    if m["peak_db"] < -18:
        flags.append("quiet")
    row["flags"] = flags
    rows.append(row)
    f = (" [" + ", ".join(flags) + "]") if flags else ""
    print(f"{i:2}/{len(takes)} {tid:22} full {m['dur_s']:5.2f}s trim {m['trim_dur_s']:5.2f}s (old {old_dur}) f0 {m['f0_hz']} old_f0 {oldm['f0_hz'] if oldm else None} peak {m['peak_db']:6.1f} cen {m['centroid_hz']:5.0f}{f}")

(OUT / "audit_zh_retake.json").write_text(json.dumps({"anchors": anchor_f0, "takes": rows}, ensure_ascii=False, indent=1), encoding="utf-8")
print("\nwrote", OUT / "audit_zh_retake.json")
