#!/usr/bin/env python3
"""Verify the signed JadePass release AAB (read-only, Python stdlib only).

Checks (A3.3 + B1.0 rc9 + B4.1):
  1. app/build.gradle.kts reports versionCode 11 / versionName 1.0.0-rc11 (reported in summary).
  2. Merged release manifest (app/build/intermediates/merged_manifest*/release/**/AndroidManifest.xml):
     must exist; must declare NO ACCESS_NETWORK_STATE and NO INTERNET; no runtime/dangerous
     permission at all -- the ONLY <uses-permission> allowed is the signature-protected
     self-permission app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION added by androidx.core
     (expected to remain; printed in the check detail). Its versionCode/versionName must equal
     11 / 1.0.0-rc11. Any other permission, or a missing manifest, fails.
  3. app/build/outputs/bundle/release/app-release.aab exists.
  4. base/assets/audio/*.ogg count == 286 and total uncompressed bytes == 3,528,372.
  5. SHA-256 of base/assets/audio/cmn_ep11_t2_cmn.ogg matches docs/provenance/audio_build_manifest.json.
  6. base/assets/audio/audio_manifest.json exists in the AAB.
  7. Signer block in META-INF is JADEPASS (not debug).
  8. jarsigner -verify (JAVA_HOME/bin/jarsigner, fallback PATH jarsigner) exits 0, reports a
     verified jar, names the JADEPASS signer and shows no debug signer.

Never prints secrets; jarsigner -verify needs no keystore password.
Exit code 0 only if every check passes. No network, no writes, no extraction to disk.
"""

from __future__ import annotations

import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
AAB_REL = "app/build/outputs/bundle/release/app-release.aab"
AAB_PATH = ROOT / AAB_REL
PROVENANCE_PATH = ROOT / "docs" / "provenance" / "audio_build_manifest.json"
GRADLE_PATH = ROOT / "app" / "build.gradle.kts"

EXPECTED_OGG_COUNT = 286
EXPECTED_OGG_BYTES = 3528372
SAMPLE_CLIP = "cmn_ep11_t2_cmn.ogg"
SAMPLE_CLIP_ZIP_PATH = "base/assets/audio/" + SAMPLE_CLIP
AUDIO_MANIFEST_ZIP_PATH = "base/assets/audio/audio_manifest.json"
EXPECTED_VERSION_CODE = 11
EXPECTED_VERSION_NAME = "1.0.0-rc11"
EXPECTED_SIGNER = "JADEPASS"
DEBUG_SIGNER_MARKERS = ("androidd", "android debug", "androiddebugkey", "cn=android debug")

# B4.1: permissions that must never appear in the merged release manifest.
FORBIDDEN_PERMISSIONS = {
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.INTERNET",
}
# The only <uses-permission> allowed in the merged release manifest: androidx.core adds this
# signature-protected self-permission for dynamic receivers. It is NOT a network or runtime
# (dangerous) permission and grants no capability to other apps.
EXPECTED_SELF_PERMISSION = "app.jadepass.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
ALLOWED_MERGED_PERMISSIONS = {EXPECTED_SELF_PERMISSION}
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
MERGED_MANIFEST_GLOB = "app/build/intermediates/merged_manifest*/release/**/AndroidManifest.xml"


class Report:
    def __init__(self) -> None:
        self.results: list[tuple[bool, str, str]] = []

    def check(self, ok: bool, name: str, detail: str = "") -> bool:
        self.results.append((bool(ok), name, detail))
        status = "PASS" if ok else "FAIL"
        line = f"[{status}] {name}"
        if detail:
            line += f" -- {detail}"
        print(line)
        return bool(ok)

    @property
    def passed(self) -> int:
        return sum(1 for ok, _, _ in self.results if ok)

    @property
    def failed(self) -> int:
        return sum(1 for ok, _, _ in self.results if not ok)

    @property
    def ok(self) -> bool:
        return self.failed == 0 and self.passed > 0


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def read_gradle_version() -> tuple[str | None, str | None]:
    try:
        text = GRADLE_PATH.read_text(encoding="utf-8", errors="replace")
    except OSError:
        return None, None
    code_match = re.search(r"^\s*versionCode\s*=\s*(\d+)\s*$", text, re.MULTILINE)
    name_match = re.search(r'^\s*versionName\s*=\s*"([^"]+)"\s*$', text, re.MULTILINE)
    return (
        code_match.group(1) if code_match else None,
        name_match.group(1) if name_match else None,
    )


def find_merged_release_manifest() -> Path | None:
    """Newest merged release AndroidManifest.xml under app/build/intermediates/merged_manifest*/."""
    candidates = [p for p in ROOT.glob(MERGED_MANIFEST_GLOB) if p.is_file()]
    if not candidates:
        return None
    return max(candidates, key=lambda p: (p.stat().st_mtime, str(p)))


def check_merged_release_manifest(report: Report) -> None:
    """B4.1: merged release manifest must declare zero network/runtime permissions."""
    manifest_path = find_merged_release_manifest()
    if manifest_path is None:
        report.check(
            False,
            "merged release manifest exists (no network/runtime permissions)",
            f"not found under app/build/intermediates/merged_manifest*/release/**/AndroidManifest.xml "
            f"(build the release bundle first: :app:bundleRelease)",
        )
        return
    rel_path = manifest_path.relative_to(ROOT).as_posix()
    try:
        root = ET.parse(manifest_path).getroot()
    except (ET.ParseError, OSError) as exc:
        report.check(False, "merged release manifest exists (no network/runtime permissions)",
                     f"unreadable {rel_path}: {exc}")
        return

    uses_permissions: list[str] = []
    for elem in root.iter():
        tag = elem.tag.rsplit("}", 1)[-1]
        if tag in ("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m"):
            name = elem.attrib.get(ANDROID_NS + "name") or elem.attrib.get("name") or "<unnamed>"
            uses_permissions.append(name)
    declared_permissions = []
    for elem in root:
        tag = elem.tag.rsplit("}", 1)[-1]
        if tag == "permission":
            declared_permissions.append(elem.attrib.get(ANDROID_NS + "name") or "<unnamed>")

    forbidden_found = sorted(p for p in uses_permissions if p in FORBIDDEN_PERMISSIONS)
    unexpected = sorted(p for p in uses_permissions if p not in ALLOWED_MERGED_PERMISSIONS)
    self_present = EXPECTED_SELF_PERMISSION in uses_permissions
    ok = not forbidden_found and not unexpected
    detail = f"{rel_path}: uses-permission={sorted(uses_permissions) or 'none'}"
    detail += (
        f"; self-permission {EXPECTED_SELF_PERMISSION} "
        f"{'present (expected)' if self_present else 'absent'}"
    )
    if declared_permissions:
        detail += f"; declared <permission>={sorted(declared_permissions)}"
    if forbidden_found:
        detail += f"; FORBIDDEN network permission(s) present: {forbidden_found}"
    if unexpected:
        detail += f"; unexpected/runtime permission(s) present: {unexpected}"
    report.check(ok, "merged release manifest: no network/runtime permissions (only self-permission allowed)", detail)

    # Version stamped into the merged manifest must match the candidate (catches stale intermediates).
    m_code = root.attrib.get(ANDROID_NS + "versionCode")
    m_name = root.attrib.get(ANDROID_NS + "versionName")
    report.check(
        m_code == str(EXPECTED_VERSION_CODE) and m_name == EXPECTED_VERSION_NAME,
        "merged release manifest version",
        f"{rel_path}: versionCode={m_code} versionName={m_name} "
        f"(expected {EXPECTED_VERSION_CODE} / {EXPECTED_VERSION_NAME})",
    )


def find_jarsigner() -> str | None:
    exe = "jarsigner.exe" if os.name == "nt" else "jarsigner"
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / exe
        if candidate.is_file():
            return str(candidate)
    found = shutil.which("jarsigner")
    if found:
        return found
    return None


def main() -> int:
    report = Report()
    print("=== JadePass release AAB verification ===")

    # 0. Gradle version metadata (reported in summary; checked against rc11 expectation).
    gradle_code, gradle_name = read_gradle_version()
    version_detail = f"versionCode={gradle_code} versionName={gradle_name}"
    report.check(
        gradle_code == str(EXPECTED_VERSION_CODE) and gradle_name == EXPECTED_VERSION_NAME,
        "app/build.gradle.kts version",
        version_detail
        + f" (expected {EXPECTED_VERSION_CODE} / {EXPECTED_VERSION_NAME})",
    )

    # 0b. Merged release manifest permissions + version (B4.1).
    check_merged_release_manifest(report)

    # 1. AAB existence.
    if not AAB_PATH.is_file():
        report.check(
            False,
            "AAB exists",
            f"{AAB_REL} not found (build the release bundle first: :app:bundleRelease)",
        )
        return finish(report, aab_sha=None, aab_size=None, gradle_code=gradle_code, gradle_name=gradle_name)

    aab_size = AAB_PATH.stat().st_size
    aab_sha = sha256_file(AAB_PATH)
    report.check(True, "AAB exists", f"{AAB_REL} ({aab_size} bytes, sha256 {aab_sha})")

    try:
        zf = zipfile.ZipFile(AAB_PATH, "r")
    except (zipfile.BadZipFile, OSError) as exc:
        report.check(False, "AAB is a readable zip archive", str(exc))
        return finish(report, aab_sha=aab_sha, aab_size=aab_size, gradle_code=gradle_code, gradle_name=gradle_name)

    with zf:
        infos = zf.infolist()
        names = {info.filename for info in infos}

        # 2. Audio pack count and total uncompressed bytes.
        oggs = [
            info
            for info in infos
            if info.filename.startswith("base/assets/audio/")
            and info.filename.endswith(".ogg")
            and not info.is_dir()
        ]
        ogg_names = [info.filename for info in oggs]
        ogg_count = len(oggs)
        ogg_bytes = sum(info.file_size for info in oggs)
        duplicate_oggs = sorted({n for n in ogg_names if ogg_names.count(n) > 1})
        report.check(
            ogg_count == EXPECTED_OGG_COUNT and ogg_bytes == EXPECTED_OGG_BYTES and not duplicate_oggs,
            "audio pack: base/assets/audio/*.ogg count and uncompressed bytes",
            f"count={ogg_count} (expected {EXPECTED_OGG_COUNT}), "
            f"bytes={ogg_bytes} (expected {EXPECTED_OGG_BYTES}), "
            f"duplicates={len(duplicate_oggs)}",
        )

        # 3. Sample clip SHA-256 vs provenance manifest.
        actual_sample_sha = None
        if SAMPLE_CLIP_ZIP_PATH in names:
            with zf.open(SAMPLE_CLIP_ZIP_PATH) as fh:
                h = hashlib.sha256()
                for chunk in iter(lambda: fh.read(1024 * 1024), b""):
                    h.update(chunk)
                actual_sample_sha = h.hexdigest()
            clip_info = next(i for i in infos if i.filename == SAMPLE_CLIP_ZIP_PATH)
            manifest_sha = None
            manifest_bytes = None
            manifest_error = None
            try:
                manifest = json.loads(PROVENANCE_PATH.read_text(encoding="utf-8"))
                entry = (manifest.get("clips") or {}).get(SAMPLE_CLIP) or {}
                manifest_sha = entry.get("sha256")
                manifest_bytes = entry.get("bytes")
            except (OSError, ValueError) as exc:
                manifest_error = str(exc)
            if manifest_error:
                report.check(False, f"SHA-256 of {SAMPLE_CLIP} matches provenance", f"provenance unreadable: {manifest_error}")
            else:
                match = (
                    isinstance(manifest_sha, str)
                    and actual_sample_sha.lower() == manifest_sha.strip().lower()
                )
                size_match = manifest_bytes is None or manifest_bytes == clip_info.file_size
                report.check(
                    match and size_match,
                    f"SHA-256 of {SAMPLE_CLIP} matches provenance",
                    f"aab={actual_sample_sha} provenance={manifest_sha}"
                    + ("" if size_match else f" (size mismatch: aab={clip_info.file_size} manifest={manifest_bytes})"),
                )
        else:
            report.check(False, f"SHA-256 of {SAMPLE_CLIP} matches provenance", f"{SAMPLE_CLIP_ZIP_PATH} missing from AAB")

        # 4. audio_manifest.json present inside the AAB.
        manifest_present = AUDIO_MANIFEST_ZIP_PATH in names
        manifest_zip_size = None
        if manifest_present:
            manifest_zip_size = next(i for i in infos if i.filename == AUDIO_MANIFEST_ZIP_PATH).file_size
        report.check(
            manifest_present,
            "base/assets/audio/audio_manifest.json exists",
            f"size={manifest_zip_size} bytes" if manifest_present else "missing from AAB",
        )

        # 5. Signer identity from META-INF signature block files (jarsigner truncates alias to 8 chars).
        block_entries = sorted(
            n
            for n in names
            if re.match(r"^META-INF/[^/]+\.(RSA|DSA|EC)$", n, re.IGNORECASE) and n.count("/") == 1
        )
        block_aliases = sorted({Path(n).stem.upper() for n in block_entries})
        debug_aliases = [a for a in block_aliases if any(m in a.lower() for m in DEBUG_SIGNER_MARKERS)]
        alias_ok = EXPECTED_SIGNER in block_aliases and not debug_aliases and len(block_aliases) == 1
        report.check(
            alias_ok,
            "AAB signer block is JADEPASS (not debug)",
            f"META-INF blocks={block_aliases or 'none'}"
            + (f", debug markers={debug_aliases}" if debug_aliases else ""),
        )

    # 6. jarsigner -verify (verify only; no keystore/passwords needed).
    jarsigner = find_jarsigner()
    if not jarsigner:
        report.check(False, "jarsigner -verify", "jarsigner not found (JAVA_HOME/bin/jarsigner and PATH fallback both missing)")
    else:
        cmd = [jarsigner, "-verify", "-verbose", str(AAB_PATH)]
        try:
            proc = subprocess.run(
                cmd,
                stdin=subprocess.DEVNULL,
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                timeout=600,
            )
            raw_out = (proc.stdout or b"") + b"\n" + (proc.stderr or b"")
            output = raw_out.decode("utf-8", errors="replace")
            lower = output.lower()
            exit_ok = proc.returncode == 0
            verified_text = "jar verified" in lower
            mentions_jadepass = EXPECTED_SIGNER in output.upper()
            debug_marker = next((m for m in DEBUG_SIGNER_MARKERS if m in lower), None)
            ok = exit_ok and verified_text and mentions_jadepass and debug_marker is None
            detail_parts = [
                f"jarsigner={jarsigner}",
                f"exit={proc.returncode}",
                f"'jar verified'={'yes' if verified_text else 'no'}",
                f"mentions JADEPASS={'yes' if mentions_jadepass else 'no'}",
            ]
            if debug_marker:
                detail_parts.append(f"debug marker detected: {debug_marker!r}")
            elif not exit_ok:
                tail = " | ".join(line.strip() for line in output.strip().splitlines()[-4:])
                detail_parts.append(f"output tail: {tail[:300]}")
            report.check(ok, "jarsigner -verify: exit 0, verified, signed by JADEPASS (not debug)", "; ".join(detail_parts))
        except (OSError, subprocess.SubprocessError) as exc:
            report.check(False, "jarsigner -verify", f"failed to run jarsigner: {exc}")

    return finish(report, aab_sha=aab_sha, aab_size=aab_size, gradle_code=gradle_code, gradle_name=gradle_name)


def finish(report: Report, aab_sha, aab_size, gradle_code, gradle_name) -> int:
    print("--- summary ---")
    print(f"version (app/build.gradle.kts): versionCode={gradle_code} versionName={gradle_name} "
          f"(expected {EXPECTED_VERSION_CODE} / {EXPECTED_VERSION_NAME})")
    print(f"audio pack: {EXPECTED_OGG_COUNT} ogg files / {EXPECTED_OGG_BYTES} bytes expected")
    if aab_size is not None:
        print(f"aab: {AAB_REL} size={aab_size} sha256={aab_sha}")
    else:
        print(f"aab: {AAB_REL} MISSING")
    print(f"checks: {report.passed} passed, {report.failed} failed")
    verdict = "PASS" if report.ok else "FAIL"
    print(f"RESULT: {verdict}")
    return 0 if report.ok else 1


if __name__ == "__main__":
    sys.exit(main())
