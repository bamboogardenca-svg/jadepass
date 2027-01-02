package app.jadepass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.AcousticTone
import app.jadepass.data.DisplaySettings
import app.jadepass.data.ReadingTextSize
import app.jadepass.data.RubyDisplayMode
import app.jadepass.data.RubySyllable
import app.jadepass.data.ScriptProfile
import app.jadepass.data.StudyTrack
import app.jadepass.data.ThemeMode
import app.jadepass.data.ToneDisplayMode
import app.jadepass.data.WordEntry
import app.jadepass.data.WordGroup
import app.jadepass.ui.theme.LocalJadePassColors

/**
 * Flat-scrim ModalBottomSheet (safe on minSdk 26 — zero RenderEffect blur)
 * with live Aa preview strip, theme toggle, script profile, tone cues, and Quiet Mode.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AaReadingSettingsSheet(
    display: DisplaySettings,
    peekLens: StudyTrack,
    onUpdate: ((DisplaySettings) -> DisplaySettings) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showHiddenConfirm by remember { mutableStateOf(false) }

    val previewGroups = if (peekLens == StudyTrack.MANDO) {
        listOf(WordGroup(syllables = listOf(
            RubySyllable("今", citationReading = "jīn", tone = AcousticTone.HIGH, isMasteredDemo = true),
            RubySyllable("晚", citationReading = "wǎn", tone = AcousticTone.LOW),
            RubySyllable("有", citationReading = "yǒu", tone = AcousticTone.LOW),
            RubySyllable("空", citationReading = "kòng", tone = AcousticTone.FALL)
        )))
    } else {
        listOf(WordGroup(syllables = listOf(
            RubySyllable("今", citationReading = "gam1", tone = AcousticTone.HIGH, isMasteredDemo = true),
            RubySyllable("晚", citationReading = "maan5", tone = AcousticTone.RISE),
            RubySyllable("得", citationReading = "dak1", tone = AcousticTone.HIGH, isCheckedTone = true),
            RubySyllable("閒", hanziSc = "闲", citationReading = "haan4", tone = AcousticTone.LOW)
        )))
    }

    // Reading-only preview: each syllable becomes its own FlowRow item so the line wraps
    // between syllables instead of ellipsizing the last one at 360dp + font scale 1.5 (P1-4).
    val readingOnlyPreview = display.rubyMode == RubyDisplayMode.ROMANIZATION_ONLY
    val previewRenderGroups = if (readingOnlyPreview) {
        previewGroups.flatMap { group -> group.syllables.map { syl -> WordGroup(syllables = listOf(syl)) } }
    } else {
        previewGroups
    }
    val previewReadingSemantics = previewGroups.flatMap { it.syllables }.joinToString(" ") { it.surfaceReading }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = if (colors.isDark) Color(0x94080A0E) else Color(0x6614161B)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Reading Display", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface2)
                        .clickable(onClick = onDismiss)
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Done", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Live Preview Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.bg)
                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (readingOnlyPreview) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clearAndSetSemantics { contentDescription = previewReadingSemantics },
                            contentAlignment = Alignment.Center
                        ) {
                            RubySentenceFlow(groups = previewRenderGroups, display = display, centered = true)
                        }
                    } else {
                        RubySentenceFlow(groups = previewGroups, display = display, centered = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "“Tonight I'm free.” · translation preview",
                        color = colors.muted,
                        fontSize = display.translationFontSp.sp
                    )
                }
            }

            SegmentedSettingRow(
                title = "Romanization (Jyutping & Pinyin)",
                options = RubyDisplayMode.entries,
                selected = display.rubyMode,
                label = { it.label },
                onSelect = { mode ->
                    if (mode == RubyDisplayMode.HIDDEN && display.rubyMode != RubyDisplayMode.HIDDEN) {
                        showHiddenConfirm = true
                    } else {
                        onUpdate { it.copy(rubyMode = mode) }
                    }
                }
            )
            Text(
                "Shown above each character. “Reading only” hides Chinese characters; “No reading” shows characters only (for self-testing).",
                color = colors.muted,
                fontSize = display.translationFontSp.sp,
                lineHeight = (display.translationFontSp * 1.35f).sp
            )

            SegmentedSettingRow(
                title = "Reading & translation size",
                options = ReadingTextSize.entries,
                selected = display.readingTextSize,
                label = { it.label },
                onSelect = { size -> onUpdate { it.copy(readingTextSize = size) } }
            )
            Text(
                "Controls the Jyutping/Pinyin line above characters and English translations (Standard starts at 14sp — choose Large or Extra large for small screens or low vision).",
                color = colors.muted,
                fontSize = display.translationFontSp.sp,
                lineHeight = (display.translationFontSp * 1.35f).sp
            )

            SegmentedSettingRow(
                title = "Tone Colors & Contour Shapes",
                options = ToneDisplayMode.entries,
                selected = display.toneMode,
                label = { it.label },
                onSelect = { mode -> onUpdate { it.copy(toneMode = mode) } }
            )
            Text(
                "Colored syllables + contour shapes help you see tones; Colorblind safe adds shape patterns.",
                color = colors.muted,
                fontSize = display.translationFontSp.sp,
                lineHeight = (display.translationFontSp * 1.35f).sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SegmentedSettingRow(
                    title = "Characters (script)",
                    options = ScriptProfile.entries,
                    selected = display.script,
                    label = { it.label },
                    onSelect = { script -> onUpdate { it.copy(script = script) } }
                )
                Text(
                    "Hong Kong & Taiwan use Traditional characters; Mainland China uses Simplified.",
                    color = colors.muted,
                    fontSize = display.translationFontSp.sp,
                    lineHeight = (display.translationFontSp * 1.35f).sp
                )
                if (display.script == ScriptProfile.CN_SIMP && peekLens != StudyTrack.MANDO) {
                    Text(
                        "Colloquial HK characters (keoi5 佢, zo2 咗, di1 啲, je5 嘢) stay Traditional.",
                        color = colors.amber,
                        fontSize = display.translationFontSp.sp,
                        lineHeight = (display.translationFontSp * 1.35f).sp
                    )
                }
            }

            SegmentedSettingRow(
                title = "Theme",
                options = ThemeMode.entries,
                selected = display.themeMode,
                label = { it.label },
                onSelect = { theme -> onUpdate { it.copy(themeMode = theme) } }
            )

            HorizontalDivider(color = colors.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-play Audio", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Speak new turns, cards & drills (paused in Quiet Mode)", color = colors.muted, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (display.autoPlayAudio && !display.quietMode) colors.jadeSoft else colors.bg)
                        .border(1.dp, if (display.autoPlayAudio && !display.quietMode) colors.jade else colors.border, RoundedCornerShape(10.dp))
                        .clickable { onUpdate { it.copy(autoPlayAudio = !it.autoPlayAudio) } }
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (display.quietMode) "Paused" else if (display.autoPlayAudio) "On" else "Off",
                        color = if (display.autoPlayAudio && !display.quietMode) colors.jade else colors.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Quiet Mode", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Mute auto-play — tap any card to hear manually", color = colors.muted, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (display.quietMode) colors.amberSoft else colors.bg)
                        .border(1.dp, if (display.quietMode) colors.amber else colors.border, RoundedCornerShape(10.dp))
                        .clickable { onUpdate { it.copy(quietMode = !it.quietMode) } }
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (display.quietMode) "On" else "Off",
                        color = if (display.quietMode) colors.amber else colors.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showHiddenConfirm) {
        AlertDialog(
            onDismissRequest = { showHiddenConfirm = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Hide readings?", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "Hides reading — you can switch back in Aa anytime",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showHiddenConfirm = false
                    onUpdate { it.copy(rubyMode = RubyDisplayMode.HIDDEN) }
                }) {
                    Text("Hide readings", color = colors.amber, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHiddenConfirm = false }) {
                    Text("Cancel", color = colors.muted)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordGlossSheet(
    word: WordEntry,
    display: DisplaySettings,
    isSaved: Boolean,
    playingId: String?,
    onToggleSave: () -> Unit,
    onPlayHk: () -> Unit,
    onPlayMando: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val mainText = word.resolveText(display.script)
    val equiv = word.resolveEquiv(display.script)?.takeIf { it.isNotBlank() }
    val jyutping = word.jyutping.trim()
    val hasCantonese = jyutping.isNotEmpty()
    val hasMandarinEquiv = equiv != null
    val readingLine = buildList {
        if (hasCantonese) add("Cantonese $jyutping")
        if (hasMandarinEquiv && word.pinyin.isNotBlank()) add("Mandarin ${word.pinyin.trim()}")
    }.joinToString(" · ")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = if (colors.isDark) Color(0x94080A0E) else Color(0x6614161B)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mainText, color = colors.text, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    if (readingLine.isNotEmpty()) {
                        Text(
                            readingLine,
                            color = colors.muted,
                            fontSize = display.readingFontSp.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (equiv != null && equiv != mainText) {
                        Text(
                            "Mandarin equivalent: $equiv",
                            color = colors.amber,
                            fontSize = display.translationFontSp.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSaved) colors.jadeSoft else colors.bg)
                        .border(1.dp, if (isSaved) colors.jade else colors.border, RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleSave)
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isSaved) "Saved ✓" else "Save",
                        color = if (isSaved) colors.jade else colors.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${word.english} · ${word.pos}",
                    color = colors.text,
                    fontSize = display.translationFontSp.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (hasCantonese || hasMandarinEquiv) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (hasCantonese) {
                            SmallAudioChip("Cantonese", colors.jade, colors.jadeSoft, playingId == "w_hk", onPlayHk)
                        }
                        if (hasMandarinEquiv) {
                            SmallAudioChip("Mandarin", colors.amber, colors.amberSoft, playingId == "w_cn", onPlayMando)
                        }
                    }
                }
            }

            val xray = word.xray
            if (xray != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.bg)
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(xray.classification, color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.jadeSoft)
                                .padding(10.dp)
                        ) {
                            Text(xray.leftComponent, color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                            Text(xray.leftRole, color = colors.muted, fontSize = display.translationFontSp.sp)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.amberSoft)
                                .padding(10.dp)
                        ) {
                            Text(xray.rightComponent, color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                            Text(xray.rightRole, color = colors.muted, fontSize = display.translationFontSp.sp)
                        }
                    }
                    Text("Sound family: ${xray.soundFamily.joinToString(" · ")}", color = colors.muted, fontSize = display.translationFontSp.sp)
                    Text(
                        xray.deepNote,
                        color = colors.muted,
                        fontSize = display.translationFontSp.sp,
                        lineHeight = (display.translationFontSp * 1.4f).sp
                    )
                }
            } else {
                Text(
                    word.note,
                    color = colors.muted,
                    fontSize = display.translationFontSp.sp,
                    lineHeight = (display.translationFontSp * 1.4f).sp
                )
                if (word.bridgeShift != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.jadeSoft)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(word.bridgeShift, color = colors.jade, fontSize = display.translationFontSp.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface2)
                    .clickable(onClick = onDismiss)
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Done", color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SmallAudioChip(
    label: String,
    color: Color,
    bg: Color,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClickLabel = "Play $label audio", onClick = onClick)
            .semantics { stateDescription = if (isPlaying) "Playing" else "Not playing" }
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AudioWaveIcon(isPlaying = isPlaying, color = color)
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun <T> SegmentedSettingRow(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    val colors = LocalJadePassColors.current
    val fontScale = LocalDensity.current.fontScale
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // 4-option rows fit one line on wide phones; at 360dp (or large system fonts) wrap to a 2×2 grid
            // so labels like "Fade mastered" / "Colorblind safe" never truncate and every target stays >= 48dp.
            val perRow = when {
                options.size <= 2 -> options.size.coerceAtLeast(1)
                options.size == 3 -> if (maxWidth >= 300.dp && fontScale < 1.25f) 3 else 2
                else -> if (maxWidth >= 368.dp && fontScale < 1.25f) options.size else 2
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.bg)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .selectableGroup()
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.chunked(perRow).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        rowOptions.forEach { opt ->
                            val active = opt == selected
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) colors.surface2 else Color.Transparent)
                                    .selectable(
                                        selected = active,
                                        role = Role.RadioButton,
                                        onClick = { onSelect(opt) }
                                    )
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label(opt),
                                    color = if (active) colors.text else colors.muted,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
