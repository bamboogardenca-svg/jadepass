#!/usr/bin/env python3
"""DSP + encode the owner-selected zh-CN/zh-TW VoxCPM2 retake takes.

ARCHIVAL REFERENCE (copied into repo 2027-01-01): raw retake WAVs and anchors live
outside the repo (external `_staging/` scratch); this script is not end-to-end runnable
from a clean checkout. Feedback is read from the committed
`tools/build_audio/zh_retake_2027-01-01/feedback/zh_retake_choice.json`.

Pipeline (canonical DSP v2):
  48 kHz mono float -> 0-15 ms transient guard -> -48 dB trim + 25 ms collar -> 8 ms cosine fade-in
  -> 140 ms post-pad -> speaker-level ITU-R BS.1770 -17.0 LUFS (one uniform gain per speaker batch)
  -> -1 dBTP cap (pre-encode -1.5 dB margin) -> mono Opus 48 kbps VBR (libopus).

Updates:
  - app/src/main/assets/audio/<file> for adopted takes
  - docs/provenance/audio_build_manifest.json
The owner's choice JSON is archived under tools/build_audio/zh_retake_2027-01-01/feedback/.
"""
import array
import datetime as dt
import hashlib
import json
import math
import re
import shutil
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]
RETAKE_OUT = ROOT / "_staging/zh_retake_out/wav"
STAGE_OUT = ROOT / "_staging/zh_retake_merge_out"
ASSETS = ROOT / "app/src/main/assets/audio"
RET_DIR = ROOT / "tools/build_audio/zh_retake_2027-01-01"
# FEEDBACK_SRC removed: reads committed feedback below
FEEDBACK = RET_DIR / "feedback/zh_retake_choice.json"
PROV_PATH = ROOT / "docs/provenance/audio_build_manifest.json"
PACK = json.loads((RET_DIR / "zh_retake_2027-01-01.json").read_text(encoding="utf-8"))
PROV = json.loads(PROV_PATH.read_text(encoding="utf-8"))
VOX_COMMIT = "7936080b41163874f38610f46f438e2c0757f9fd"

TARGET_LUFS = -17.0
TP_CAP = -1.5  # pre-encode margin so decoded Opus stays <= -1.0 dBTP
SR = 48000
THR = 10 ** (-48 / 20)
COLLAR = int(0.025 * SR)
FADE = int(0.008 * SR)
PAD = int(0.140 * SR)
PENDING_FILES = set()  # ep24_t1 resolved 2027-01-01: use C with non-matching first half cut off
# ep24_t1_cmn__c: active speech 0.85-6.19 s = non-matching first half; silence 6.19-6.79 s;
# matching script = 6.79-9.67 s (0.25 / 1.08 / 0.63 s phrases, same rhythm as old/A/B). Cut at 6.45 s.
CUT_START = {"ep24_t1_cmn__c": 6.45}

FEEDBACK.parent.mkdir(parents=True, exist_ok=True)
# feedback already committed in tools/build_audio/zh_retake_2027-01-01/feedback/
choice = json.loads(FEEDBACK.read_text(encoding="utf-8"))
assert choice.get("pack") == "zh_retake_2027-01-01", choice.get("pack")
takes_by_id = {t["take_id"]: t for t in PACK["clips"]}

sel = []
for f, v in choice["choices"].items():
    take = v.get("take")
    if not take or take == "old":
        continue
    if f in PENDING_FILES:
        print("HOLD (pending owner clarification):", f, "->", take, "| note:", repr(v.get("note", "")))
        continue
    t = takes_by_id[take]
    assert t["file"] == f, (f, take, t["file"])
    assert (RETAKE_OUT / f"{take}.wav").exists(), take
    sel.append({"file": f, "take_id": take, "take": t, "note": v.get("note", "")})
print("adopting:", len(sel), "files")

STAGE_OUT.mkdir(parents=True, exist_ok=True)


def resample48(path):
    raw = subprocess.run(
        ["ffmpeg", "-hide_banner", "-loglevel", "error", "-i", str(path), "-ar", str(SR), "-ac", "1", "-f", "f32le", "-"],
        capture_output=True, check=True).stdout
    a = array.array("f"); a.frombytes(raw); return a


def prepare(path, cut_start=None):
    a = resample48(path)
    if cut_start:
        a = array.array("f", a[int(float(cut_start) * SR):])
    n = len(a)
    # 0-15 ms transient guard only (never blind 60 ms cut)
    n15 = int(0.015 * SR)
    if n > n15:
        body = math.sqrt(sum(x * x for x in a[n15:]) / (n - n15))
        pk15 = max((abs(x) for x in a[:n15]), default=0.0)
        if pk15 > max(0.35, body * 8.0):
            a = a[n15:]; n = len(a)
    first = next((i for i, x in enumerate(a) if abs(x) >= THR), n)
    last = next((i for i in range(n - 1, -1, -1) if abs(a[i]) >= THR), -1)
    if last < 0:
        raise ValueError(f"silent clip {path}")
    start = max(0, first - COLLAR)
    end = min(n, last + 1 + COLLAR)
    seg = list(a[start:end])
    for i in range(min(FADE, len(seg))):
        seg[i] *= 0.5 - 0.5 * math.cos(math.pi * i / max(1, FADE - 1))
    seg.extend([0.0] * PAD)
    return array.array("f", seg)


def measure(arr):
    r = subprocess.run(
        ["ffmpeg", "-hide_banner", "-nostats", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
         "-af", "ebur128=peak=true", "-f", "null", "-"], input=arr.tobytes(), capture_output=True)
    txt = r.stderr.decode("utf-8", "ignore")
    I = [float(x) for x in re.findall(r"I:\s+(-?[\d.]+) LUFS", txt)]
    pk = [float(x) for x in re.findall(r"Peak:\s+(-?[\d.]+) dBFS", txt)]
    return (I[-1] if I else None), (pk[-1] if pk else None)


def encode(arr, out):
    subprocess.run(
        ["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
         "-c:a", "libopus", "-b:a", "48k", "-vbr", "on", str(out)], input=arr.tobytes(), check=True)


by_spk = {}
for p in sel:
    p["cut_start"] = CUT_START.get(p["take_id"])
    p["arr"] = prepare(RETAKE_OUT / f"{p['take_id']}.wav", p["cut_start"])
    by_spk.setdefault(p["take"]["speaker_id"], []).append(p)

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
for p in sel:
    tp = measure(p["arr"])[1]
    capped = False
    if tp is not None and tp > TP_CAP:
        scale = 10 ** ((TP_CAP - tp) / 20)
        p["arr"] = array.array("f", (x * scale for x in p["arr"]))
        capped = True
    out = STAGE_OUT / p["file"]
    encode(p["arr"], out)
    dur = float(subprocess.run(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(out)],
        capture_output=True, text=True, check=True).stdout.strip())
    dec = resample48(out)
    I2, tp2 = measure(dec)
    # Safety: guarantee decoded true peak <= -1.0 dBTP
    if tp2 is not None and tp2 > -1.0:
        scale = 10 ** ((-1.2 - tp2) / 20)
        p["arr"] = array.array("f", (x * scale for x in p["arr"]))
        capped = True
        encode(p["arr"], out)
        dur = float(subprocess.run(
            ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(out)],
            capture_output=True, text=True, check=True).stdout.strip())
        dec = resample48(out)
        I2, tp2 = measure(dec)
    data = out.read_bytes()
    qc.append({
        "file": p["file"], "clip_id": p["take"]["clip_id"], "clip_ids": p["take"]["aliases"],
        "speaker": p["take"]["speaker_id"], "lang": p["take"]["lang"],
        "take_id": p["take_id"], "variant": p["take"]["variant"], "seed": p["take"]["seed"],
        "dur_s": round(dur, 3), "bytes": len(data), "sha256": hashlib.sha256(data).hexdigest(),
        "lufs": I2, "true_peak_db": tp2, "peak_capped": capped,
        "speaker_gain_db": gains[p["take"]["speaker_id"]]["gain_db"], "note": p["note"],
        "cut_start_s": p.get("cut_start"),
    })

# Copy into assets + update provenance
for row in qc:
    f = row["file"]
    shutil.copy2(STAGE_OUT / f, ASSETS / f)
    e = PROV["clips"][f]
    e.update({
        "engine": "openbmb/VoxCPM2",
        "engine_commit": VOX_COMMIT,
        "bytes": row["bytes"],
        "duration_s": row["dur_s"],
        "sha256": row["sha256"],
        "pack": "zh_retake_2027-01-01.json",
        "retake_take_id": row["take_id"],
        "retake_variant": row["variant"],
        "retake_seed": row["seed"],
        "speaker_gain_db": row["speaker_gain_db"],
        "lufs_integrated": row["lufs"],
        "true_peak_dbfs": row["true_peak_db"],
        "peak_capped": row["peak_capped"],
        "qa_status": "native_ear_reviewed_ok",
        "qa_listener": "User (native)",
        "qa_reviewed_on": "2027-01-01",
        "qa_review_source": "tools/build_audio/zh_retake_2027-01-01/feedback/zh_retake_choice.json",
    })
    for k in ("dur_s", "engine_version", "local_polish", "note", "qa_note"):
        e.pop(k, None)
    if row["cut_start_s"]:
        e["retake_cut_start_s"] = row["cut_start_s"]
        e["retake_edit"] = "non-matching first half removed per owner instruction 2027-01-01"
    if row["note"]:
        e["qa_note"] = row["note"]

# yue_rev_wan_yue.ogg: owner confirmed keep Pica (2027-01-01)
w = PROV["clips"]["yue_rev_wan_yue.ogg"]
w["qa_status"] = "native_ear_reviewed_ok"
w["qa_listener"] = "User (native)"
w["qa_reviewed_on"] = "2027-01-01"
w["qa_note"] = "Owner confirmed keep Pica (2027-01-01)"
w["qa_review_source"] = "yue_rev_wan_check.html A/B listen (owner verdict: keep Pica)"
PROV["updated_utc"] = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
PROV_PATH.write_text(json.dumps(PROV, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

(STAGE_OUT / "qc.json").write_text(
    json.dumps({"pack": "zh_retake_2027-01-01", "target_lufs": TARGET_LUFS, "gains": gains, "clips": qc,
                "pending_files": sorted(PENDING_FILES)}, ensure_ascii=False, indent=1), encoding="utf-8")

print("\n== adopted ==")
for r in qc:
    print(f"{r['file']:26} {r['take_id']:20} {r['dur_s']:5.2f}s  I {r['lufs']:.1f} LUFS  TP {r['true_peak_db']:.1f} dBTP  {r['bytes']} B  capped={r['peak_capped']}")
print("total bytes (10):", sum(r["bytes"] for r in qc))
print("decoded TP max:", max(r["true_peak_db"] for r in qc))
print("pending:", sorted(PENDING_FILES))
