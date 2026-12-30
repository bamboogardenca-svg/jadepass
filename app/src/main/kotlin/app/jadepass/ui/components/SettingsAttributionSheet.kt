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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.DictionaryMeta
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
    stamps: List<PassportStamp>,
    savedCount: Int,
    dictMeta: DictionaryMeta = DictionaryMeta(),
    onOpenCompanion: () -> Unit = {},
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenTracks: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrim = if (colors.isDark) Color(0x94080A0E) else Color(0x6614161B)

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
                    Text("JadePass · 玉通", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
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
                    Text("Evolution · Style Locker · Pace Board", color = colors.muted, fontSize = 11.sp)
                }
                Text("Open →", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            // Passport Stamps (horizontally scrollable so 1.5x fontScale never clips!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Line 1 Passport Stamps ($savedCount saved words)", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stamps.forEach { stamp ->
                        Column(
                            modifier = Modifier
                                .widthIn(min = 74.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (stamp.unlocked) colors.jadeSoft else colors.bg)
                                .border(1.dp, if (stamp.unlocked) colors.jade else colors.border, RoundedCornerShape(14.dp))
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
            }

            HorizontalDivider(color = colors.border)

            // SAF JSON Backup
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Offline Backup", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text(
                    "Export your FSRS-6 progress, saved words, settings, and completed episodes as JSON — no account required.",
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

            HorizontalDivider(color = colors.border)

            // Complete Open-Source & ShareAlike Attribution Notices
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Open-Source & Data Notices", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
                Text("• Audio Pack (32 clips): AI-generated offline speech synthesized with openbmb/VoxCPM2 (Apache 2.0) using synthetic Voice Design anchors (no third-party voice cloning).", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                Text("• Licenses: creativecommons.org/licenses/by-sa/4.0/ · by-sa/3.0/ · by/4.0/", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
                Text("• Privacy: 100% offline. No accounts, no tracking, zero bundled words.hk data (Non-Commercial excluded). Policy: bamboogardenca-svg.github.io/jadepass/privacy-policy.html", color = colors.muted, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}
