package app.jadepass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.BuildConfig
import app.jadepass.data.ContentRegistry
import app.jadepass.data.DictionaryMeta
import app.jadepass.data.DidYouKnowPill
import app.jadepass.data.PassportStamp
import app.jadepass.ui.theme.LocalJadePassColors

/**
 * Pass / Companion / Backup / Open-Source & Data Attribution sheet:
 * - Wave 1 Passport Stamps (scrollable & overflow-safe at 360dp / 1.5x fontScale)
 * - Direct link to Wave 5a Jade Companion hub
 * - Zero-permission SAF JSON Backup Export & Import
 * - Complete CC BY-SA 4.0 / 3.0 / CC BY 4.0 / Apache 2.0 attribution notices
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassSettingsSheet(
    // Kept for caller compatibility (MainActivity passes state.stamps()); grouping derives from completedEpisodeIds.
    @Suppress("UNUSED_PARAMETER") stamps: List<PassportStamp>,
    savedCount: Int,
    fileCount: Int,
    clipIdCount: Int,
    dictMeta: DictionaryMeta = DictionaryMeta(),
    completedEpisodeIds: Set<String> = emptySet(),
    onOpenCompanion: () -> Unit = {},
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenTracks: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrim = if (colors.isDark) Color(0x94080A0E) else Color(0x6614161B)
    var selectedLore by remember { mutableStateOf<DidYouKnowPill?>(null) }
    var showBackup by remember { mutableStateOf(false) }
    var showNotices by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val repoUrl = "https://github.com/bamboogardenca-svg/jadepass"
    val privacyUrl = "https://bamboogardenca-svg.github.io/jadepass/privacy-policy.html"
    val audioCountLabel = "$fileCount audio files · $clipIdCount clip IDs"
    val grouped = ContentRegistry.groupedStamps(completedEpisodeIds)
    val totalUnlocked = grouped.sumOf { (_, list) -> list.count { it.unlocked } }
    val totalPossible = grouped.sumOf { it.second.size }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = scrim
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("JadePass · 玉通 (Yuk6 Tung1)", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Passport, Backup & Credits", color = colors.muted, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface2)
                        .clickable(onClick = onDismiss)
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Done", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Wave 5a Jade Companion quick button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.amberSoft)
                    .border(1.dp, colors.amber, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenCompanion)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Jade Companion & Badges", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Badges, cosmetics & progress", color = colors.muted, fontSize = 11.sp)
                }
                Text("Open →", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            // Top-level language track switch (reachable without opening Backup)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface2)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenTracks)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Language track", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Switch between Cantonese, Mandarin or Bridge", color = colors.muted, fontSize = 11.sp)
                }
                Text("Change →", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            // City-grouped Passport Stamps (tap unlocked stamp for Did You Know? lore!)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Passport Stamps ($totalUnlocked/$totalPossible · $savedCount saved words)", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                grouped.forEach { (line, lineStamps) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Line ${line.lineNumber} · ${line.cityEn} (${lineStamps.count { it.unlocked }}/${lineStamps.size})",
                            color = colors.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            lineStamps.forEach { stamp ->
                                Column(
                                    modifier = Modifier
                                        .widthIn(min = 74.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (stamp.unlocked) colors.jadeSoft else colors.bg)
                                        .border(1.dp, if (stamp.unlocked) colors.jade else colors.border, RoundedCornerShape(14.dp))
                                        .clickable(
                                            enabled = stamp.unlocked && stamp.didYouKnow != null,
                                            onClickLabel = "Read cultural note"
                                        ) {
                                            selectedLore = if (selectedLore?.pillId == stamp.didYouKnow?.pillId) null else stamp.didYouKnow
                                        }
                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "${stamp.label}, ${if (stamp.unlocked) "unlocked" else "locked"}"
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (stamp.unlocked) colors.jade else colors.surface2),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            stamp.zhGlyph,
                                            color = if (stamp.unlocked) colors.inkOnAccent else colors.disabled,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        stamp.label,
                                        color = if (stamp.unlocked) colors.text else colors.disabled,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                        val lineLore = selectedLore?.takeIf { lore ->
                            lineStamps.any { it.didYouKnow?.pillId == lore.pillId }
                        }
                        if (lineLore != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.amberSoft)
                                    .border(1.dp, colors.amber, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Did you know? · ${lineLore.title}", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(lineLore.body, color = colors.text, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.border)

            // Expandable Offline Backup accordion
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showBackup = !showBackup }
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Offline Backup", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(if (showBackup) "Hide −" else "Show +", color = colors.muted, fontSize = 12.sp)
                }
                if (showBackup) {
                    Text(
                        "Export your study progress, saved words, settings, and completed episodes as JSON — no account required.",
                        color = colors.muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.jadeSoft)
                                .border(1.dp, colors.jade, RoundedCornerShape(12.dp))
                                .clickable(onClick = onExportBackup)
                                .heightIn(min = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Export JSON", color = colors.jade, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.bg)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .clickable(onClick = onImportBackup)
                                .heightIn(min = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Import JSON", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bg)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenTracks)
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Change Primary Track", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            HorizontalDivider(color = colors.border)

            // About JadePass: brand, version, audio pack counts, attribution & links
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("About JadePass", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(
                    "JadePass · 玉通 (Yuk6 Tung1) — Cantonese & Mandarin in 15-second orders.",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    "Audio Pack · $audioCountLabel",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    "Audio: Cantonese takes synthesized with koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview (Apache 2.0); Mandarin, Taiwanese and retained takes with openbmb/VoxCPM2 (Apache 2.0) — voice-cloned from our own anchor voices.",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    "What's new in this release: updated audio retakes, Reading & translation size options (Standard / Large / Extra large), and clearer audio file counts.",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                AboutLinkRow(
                    title = "Project source code",
                    url = repoUrl,
                    contentDescription = "Project source code on GitHub, opens in browser: $repoUrl",
                    onClick = { runCatching { uriHandler.openUri(repoUrl) } }
                )
                AboutLinkRow(
                    title = "Privacy policy",
                    url = privacyUrl,
                    contentDescription = "Privacy policy, opens in browser: $privacyUrl",
                    onClick = { runCatching { uriHandler.openUri(privacyUrl) } }
                )
            }

            HorizontalDivider(color = colors.border)

            // Expandable Open-Source & Data Attribution Notices
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showNotices = !showNotices }
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Open-Source & Data Notices", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(if (showNotices) "Hide −" else "Show +", color = colors.muted, fontSize = 12.sp)
                }
                if (showNotices) {
                    Text("• AndroidX (Compose, Room, Bundled SQLite, Media3, DataStore, Navigation, Activity, Core KTX), Kotlin Stdlib & Coroutines — Apache 2.0", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                    Text("• FSRS v6 Scheduling Algorithm — open-spaced-repetition (MIT)", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                    Text(
                        buildString {
                            append("• dictionary.db")
                            if (dictMeta.rowCount > 0) append(" v${dictMeta.schemaVersion} (${dictMeta.rowCount} entries, sha256:${dictMeta.sha256Short})")
                            append(": adapted from CC-CEDICT (MDBG, CC BY-SA 4.0), CC-Canto & CC-CEDICT Canto Readings (CC BY-SA 3.0), plus JadePass editorial overrides (CC BY 4.0). Combined adaptation & build script (tools/build_dicts/build_dict.py) distributed under CC BY-SA 4.0.")
                        },
                        color = colors.muted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Text("• Source & build script (CC BY-SA 4.0): github.com/bamboogardenca-svg/jadepass", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                    Text("• Audio Pack ($audioCountLabel): AI-generated offline speech synthesized with koelony/Pica-Qwen3-TTS-1.7B-Cantonese-HK-Preview (Apache 2.0) for Cantonese takes and openbmb/VoxCPM2 (Apache 2.0) for Mandarin, Taiwanese and retained takes — voice-cloned from our own anchor voices (no third-party voice cloning).", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                    Text("• Licenses: creativecommons.org/licenses/by-sa/4.0/ · by-sa/3.0/ · by/4.0/", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                    Text("• Privacy: 100% offline. No accounts, no tracking, zero bundled words.hk data (Non-Commercial excluded). Policy: bamboogardenca-svg.github.io/jadepass/privacy-policy.html", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

/** Tappable link row; shows the full URL as plain-text fallback for TalkBack / copy. */
@Composable
private fun AboutLinkRow(
    title: String,
    url: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.bg)
            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
            .clickable(onClickLabel = "Open in browser", onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            },
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(title, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(url, color = colors.jade, fontSize = 12.sp, lineHeight = 16.sp)
    }
}
