<#
.SYNOPSIS
    Batch-encode WAV/M4A/FLAC/MP3 recordings matching tools/build_audio/audio_manifest.json
    into mono Ogg/Opus clips (48 kHz, 48 kbps VBR, speaker-level ITU-R BS.1770 -16 to -18 LUFS / -1 dBTP,
    NEVER per-clip LUFS on short entering-tone clips) inside app/src/main/assets/audio/.

.EXAMPLE
    .\tools\build_audio\encode_audio_pack.ps1 -InputDir "D:\Recordings\JadePass"
    .\tools\build_audio\encode_audio_pack.ps1 -InputDir "D:\Recordings\JadePass" -OnlyPilot
    .\tools\build_audio\encode_audio_pack.ps1 -InputDir "D:\Recordings\JadePass" -DryRun
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$InputDir,

    [switch]$OnlyPilot,
    [switch]$DryRun
)

$ErrorActionPreference = "Stop"

$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
$ManifestPath = Join-Path $PSScriptRoot "audio_manifest.json"
$OutDir = Join-Path $RepoRoot "app\src\main\assets\audio"
$PilotFiles = @(
    "yue_ep01_tea.ogg",
    "cmn_ep01_tea.ogg",
    "yue_l0_baat3.ogg",
    "yue_l0_sik6.ogg",
    "yue_l0_dip2.ogg",
    "yue_l0_nei5.ogg"
)
$SupportedExts = @(".wav", ".m4a", ".flac", ".mp3", ".ogg", ".opus")

if (-not (Test-Path $InputDir -PathType Container)) {
    throw "InputDir not found: $InputDir"
}

if (-not $DryRun -and -not (Get-Command ffmpeg -ErrorAction SilentlyContinue)) {
    throw "ffmpeg not found on PATH. Install via: winget install Gyan.FFmpeg"
}

$Manifest = Get-Content -Path $ManifestPath -Raw -Encoding UTF8 | ConvertFrom-Json
New-Item -ItemType Directory -Path $OutDir -Force | Out-Null

# Index input files recursively by base stem (case-insensitive)
$InputMap = @{}
Get-ChildItem -Path $InputDir -File -Recurse | ForEach-Object {
    if ($SupportedExts -contains $_.Extension.ToLowerInvariant()) {
        $stem = [System.IO.Path]::GetFileNameWithoutExtension($_.Name).ToLowerInvariant()
        if (-not $InputMap.ContainsKey($stem)) {
            $InputMap[$stem] = $_.FullName
        }
    }
}

$Encoded = 0
$Skipped = 0

foreach ($clip in $Manifest.clips) {
    $outFileName = [string]$clip.file
    if ($OnlyPilot -and ($PilotFiles -notcontains $outFileName)) {
        continue
    }

    $stem = [System.IO.Path]::GetFileNameWithoutExtension($outFileName).ToLowerInvariant()
    if (-not $InputMap.ContainsKey($stem)) {
        $Skipped++
        continue
    }

    $srcPath = $InputMap[$stem]
    $dstPath = Join-Path $OutDir $outFileName

    if ($DryRun) {
        Write-Host "[DRY-RUN] $srcPath -> $dstPath"
        $Encoded++
        continue
    }

    Write-Host "Encoding $outFileName from $(Split-Path $srcPath -Leaf) (raw 48 kbps VBR Opus — run speaker-level BS.1770 LUFS gain in voxcpm2_factory_run.ipynb Cell 5, NEVER per-clip loudnorm!) ..."
    & ffmpeg -y -hide_banner -loglevel error -i $srcPath `
        -ac 1 -ar 48000 -c:a libopus -b:a 48k -vbr on `
        $dstPath

    if ($LASTEXITCODE -ne 0) {
        throw "ffmpeg failed for $srcPath (exit $LASTEXITCODE)"
    }
    $Encoded++
}

Write-Host "`nDone: $Encoded encoded, $Skipped not found in $InputDir."

if (-not $DryRun) {
    $PythonCmd = if (Get-Command python -ErrorAction SilentlyContinue) { "python" }
                 elseif (Get-Command python3 -ErrorAction SilentlyContinue) { "python3" }
                 else { $null }
    if ($PythonCmd) {
        & $PythonCmd (Join-Path $PSScriptRoot "check_audio_pack.py")
    } else {
        Write-Warning "Python not found on PATH; run check_audio_pack.py manually."
    }
}
