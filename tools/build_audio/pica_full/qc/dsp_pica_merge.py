#!/usr/bin/env python3
"""DSP + encode the selected Pica zh-HK takes into production Opus clips.

ARCHIVAL REFERENCE (copied into repo 2027-01-01): raw Pica WAVs live in external
`_staging/` scratch; this script is not end-to-end runnable from a clean checkout.
Feedback is read from the committed `tools/build_audio/pica_full/feedback/`.

Selection (from owner feedback 2026-12-31):
  - pica/tie/unflagged -> full-run Pica take
  - vox winner -> keep old VoxCPM2 file (no replacement)
  - retake choices (rev_haagaau, rev_daaptoi, ep07_t1, ep10_t2, ep19_t1) -> retake take
  - rev_nin_yue (no Pica take chosen) -> keep old VoxCPM2
  - rev_siumaai_yue -> Pica tag_b take
Pipeline per handoff canonical DSP v2:
  resample 48 kHz -> -48 dB trim + 25 ms collar -> 8 ms cosine fade-in -> 140 ms post-pad
  -> speaker-level BS.1770 -17.0 LUFS (one gain per speaker, never per-clip) -> -1 dBTP cap
  -> mono Opus 48 kbps VBR (libopus).
"""
import array, hashlib, json, math, re, subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]
FULL_OUT = ROOT / "_staging/pica_full_out/wav"
RETAKE = ROOT / "_staging/pica_retake_out/wav"
FEEDBACK = ROOT / "tools/build_audio/pica_full/feedback"
OUT = ROOT / "_staging/pica_merge_out"
PACK = json.loads((ROOT / "tools/build_audio/pica_full/pica_full_2026-12-31.json").read_text(encoding="utf-8"))
TARGET_LUFS = -17.0
TP_CAP = -1.5  # pre-encode cap (0.5 dB margin so decoded Opus stays <= -1.0 dBTP)
SR = 48000
THR = 10 ** (-48 / 20)
COLLAR = int(0.025 * SR)
FADE = int(0.008 * SR)
PAD = int(0.140 * SR)

winners = {}
for n in ["A1_male_clear", "A2_female_news", "G1_uncle_bo"]:
    d = json.loads((FEEDBACK / f"pica_full_flags_{n}.json").read_text(encoding="utf-8"))
    for f in d["flags"]:
        winners[f["clip_id"]] = f["winner"] or "tie"
choice = json.loads((FEEDBACK / "pica_retake_choice.json").read_text(encoding="utf-8"))["choices"]
retake_pick = {src: (v.get("take") or None) for src, v in choice.items()}

plan = []
for c in PACK["clips"]:
    if c["variant"] != "plain":
        continue
    cid = c["clip_id"]
    take = None
    kind = None
    if cid == "rev_siumaai_yue":
        take = FULL_OUT / "rev_siumaai_yue_tag_b.wav"; kind = "pica_tag_b"
    elif cid in retake_pick and retake_pick[cid]:
        take = RETAKE / f"{retake_pick[cid]}.wav"; kind = "retake"
    elif cid in retake_pick and not retake_pick[cid]:
        kind = "old_vox"
    elif winners.get(cid) == "vox":
        kind = "old_vox"
    else:
        take = FULL_OUT / f"{cid}.wav"; kind = "pica_full"
    if kind != "old_vox":
        assert take is not None and take.exists(), (cid, take)
    plan.append({"clip_id": cid, "file": c["file"], "speaker": c["speaker_id"], "kind": kind, "src": str(take) if take else None})

print("plan:", {k: sum(1 for p in plan if p["kind"] == k) for k in sorted({p["kind"] for p in plan})}, "| total", len(plan))


def resample48(path: Path) -> array.array:
    raw = subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-i", str(path), "-ar", str(SR), "-ac", "1", "-f", "f32le", "-"],
                         capture_output=True, check=True).stdout
    a = array.array("f"); a.frombytes(raw); return a


def prepare(path: Path) -> array.array:
    a = resample48(path)
    n = len(a)
    first = next((i for i, x in enumerate(a) if abs(x) >= THR), n)
    last = next((i for i in range(n - 1, -1, -1) if abs(a[i]) >= THR), -1)
    if last < 0:
        raise ValueError(f"silent clip {path}")
    start = max(0, first - COLLAR)
    end = min(n, last + 1 + COLLAR)
    seg = list(a[start:end])
    for i in range(min(FADE, len(seg))):
        seg[i] *= 0.5 - 0.5 * math.cos(math.pi * i / (FADE - 1))
    seg.extend([0.0] * PAD)
    return array.array("f", seg)


def measure(arr: array.array):
    r = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
                        "-af", "ebur128=peak=true", "-f", "null", "-"], input=arr.tobytes(), capture_output=True)
    txt = r.stderr.decode("utf-8", "ignore")
    I = [float(x) for x in re.findall(r"I:\s+(-?[\d.]+) LUFS", txt)]
    pk = [float(x) for x in re.findall(r"Peak:\s+(-?[\d.]+) dBFS", txt)]
    return (I[-1] if I else None), (pk[-1] if pk else None)


def encode(arr: array.array, out: Path):
    subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
                    "-c:a", "libopus", "-b:a", "48k", "-vbr", "on", str(out)], input=arr.tobytes(), check=True)


OUT.mkdir(parents=True, exist_ok=True)
by_spk = {}
for p in plan:
    if p["kind"] == "old_vox":
        continue
    p["arr"] = prepare(Path(p["src"]))
    by_spk.setdefault(p["speaker"], []).append(p)

gains = {}
for spk, items in by_spk.items():
    concat = array.array("f")
    for p in items:
        concat.extend(p["arr"])
    I, pk = measure(concat)
    gain_db = TARGET_LUFS - I
    gains[spk] = {"pre_lufs": I, "pre_true_peak": pk, "gain_db": round(gain_db, 2), "clips": len(items)}
    g = 10 ** (gain_db / 20)
    for p in items:
        p["arr"] = array.array("f", (x * g for x in p["arr"]))
    print(f"speaker {spk}: {len(items)} clips | pre {I} LUFS / TP {pk} dBFS | gain {gain_db:+.2f} dB")

qc = []
for p in plan:
    if p["kind"] == "old_vox":
        continue
    tp = measure(p["arr"])[1]
    capped = False
    if tp is not None and tp > TP_CAP:
        scale = 10 ** ((TP_CAP - tp) / 20)
        p["arr"] = array.array("f", (x * scale for x in p["arr"]))
        capped = True
        tp = measure(p["arr"])[1]
    out = OUT / p["file"]
    encode(p["arr"], out)
    dur = float(subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(out)],
                               capture_output=True, text=True, check=True).stdout.strip())
    I2, tp2 = measure(resample48(out))
    data = out.read_bytes()
    qc.append({"clip_id": p["clip_id"], "file": p["file"], "speaker": p["speaker"], "kind": p["kind"],
               "src": Path(p["src"]).name if p["src"] else None, "dur_s": round(dur, 3), "bytes": len(data),
               "sha256": hashlib.sha256(data).hexdigest(), "lufs": I2, "true_peak_db": tp2, "peak_capped": capped})

(OUT / "qc.json").write_text(json.dumps({"target_lufs": TARGET_LUFS, "gains": gains, "clips": qc}, ensure_ascii=False, indent=1), encoding="utf-8")
print("encoded:", len(qc), "| old_vox kept:", sum(1 for p in plan if p["kind"] == "old_vox"), "| total bytes:", sum(r["bytes"] for r in qc))
for spk in sorted(by_spk):
    rs = [r for r in qc if r["speaker"] == spk]
    print(f"{spk}: n={len(rs)} I {min(r['lufs'] for r in rs):.1f}..{max(r['lufs'] for r in rs):.1f} LUFS | TP max {max(r['true_peak_db'] for r in rs):.1f} dBFS | capped {sum(1 for r in rs if r['peak_capped'])} | dur {min(r['dur_s'] for r in rs):.2f}..{max(r['dur_s'] for r in rs):.2f}s")
