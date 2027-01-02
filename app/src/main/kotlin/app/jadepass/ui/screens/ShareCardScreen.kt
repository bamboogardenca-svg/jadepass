package app.jadepass.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ContentRegistry
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.JadePassLogoBadge
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ShareCardScreen(
    state: JadePassUiState,
    onPageChanged: (Int) -> Unit,
    onSetCardDark: (Boolean) -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String, clipId: String?) -> Unit,
    onPlaySlow: (id: String, text: String, langTag: String, clipId: String?) -> Unit = onPlayAudio,
    onExportBitmap: (Bitmap) -> Unit
) {
    val colors = LocalJadePassColors.current
    val haptics = LocalHapticFeedback.current
    val activeLines = ContentRegistry.activeLines
    var lineFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val allCards = ContentRegistry.activeShareCards
    val cards = remember(lineFilter, allCards) {
        if (lineFilter == null) allCards else allCards.filter { it.lineId == lineFilter }
    }.ifEmpty { allCards }

    val pagerState = rememberPagerState(
        initialPage = state.shareIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0)),
        pageCount = { cards.size }
    )
    var prevFilter by rememberSaveable { mutableStateOf(lineFilter) }
    LaunchedEffect(lineFilter) {
        if (lineFilter != prevFilter) {
            prevFilter = lineFilter
            pagerState.scrollToPage(0)
            onPageChanged(0)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        val safe = pagerState.currentPage.coerceIn(0, (cards.size - 1).coerceAtLeast(0))
        if (safe < cards.size) onPageChanged(safe)
    }

    val dark = state.shareDarkOverride ?: colors.isDark
    val cardBg = if (dark) Color(0xFF181B22) else Color(0xFFFBF8F2)
    val cardText = if (dark) Color(0xFFECE8E1) else Color(0xFF1B1E23)
    val cardMuted = if (dark) Color(0xFF9BA2B0) else Color(0xFF585F6B)
    val cardBorder = if (dark) Color(0xFF303542) else Color(0xFFDDD5C6)
    val jade = if (dark) Color(0xFF3CB592) else Color(0xFF1B6B55)
    val amber = if (dark) Color(0xFFE5AC58) else Color(0xFF875512)
    val coral = if (dark) Color(0xFFE57F73) else Color(0xFFB33A2E)

    val graphicsLayer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val currentDensity = LocalDensity.current
    var exporting by remember { mutableStateOf(false) }
    val renderDensity = if (exporting) Density(currentDensity.density, fontScale = 1f) else currentDensity
    val progressFraction = if (cards.isEmpty()) 0f else (pagerState.currentPage + 1).toFloat() / cards.size.toFloat()
    val swipeHint = "Swipe left or right · tap phrase = hear · hold = 0.75×"

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = currentDensity.fontScale >= 1.3f || maxWidth < 360.dp
        val sectionSpacing = if (compact) 2.dp else 4.dp
        val cardPadding = if (compact) 20.dp else 24.dp
        val cardVerticalPadding = if (compact) 6.dp else 18.dp
        val cardSpacing = if (compact) 6.dp else 10.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = if (compact) 0.dp else 4.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Share Cards", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Card ${pagerState.currentPage + 1} of ${cards.size}",
                        color = colors.muted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (activeLines.size > 1) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
                        verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 6.dp)
                    ) {
                        ShareFilterChip("All", lineFilter == null, compact = compact) { lineFilter = null }
                        activeLines.forEach { line ->
                            ShareFilterChip(line.cityShort, lineFilter == line.lineId, compact = compact) {
                                lineFilter = line.lineId
                            }
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .then(
                            if (compact) {
                                Modifier.semantics { contentDescription = swipeHint }
                            } else {
                                Modifier
                            }
                        ),
                    pageSpacing = 12.dp
                ) { page ->
                    val payload = cards.getOrNull(page) ?: return@HorizontalPager
                    val mandoText = payload.resolveMando(state.display.script)
                    val cantoText = payload.resolveCantoText(state.display.script)
                    val thirdDisplayText = payload.resolveThirdText(state.display.script).orEmpty()
                    val shifts = payload.resolveShifts(state.display.script)
                    val isCurrentPage = page == pagerState.currentPage
                    val captureModifier = if (isCurrentPage) {
                        Modifier.drawWithContent {
                            graphicsLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(graphicsLayer)
                        }
                    } else {
                        Modifier
                    }

                    // Each page scrolls inside its bounded pager viewport so nothing hides under the pinned controls.
                    // verticalScroll measures the card with unbounded height, so the recorded capture layer still
                    // contains the complete card (header, all language rows, chips, Meaning, jadepass.app pill).
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 8.dp)
                    ) {
                        // Respects live accessibility fontScale on screen; temporarily locks 1f only during PNG capture!
                        CompositionLocalProvider(LocalDensity provides renderDensity) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(captureModifier)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(cardBg)
                                    .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                                    .padding(horizontal = cardPadding, vertical = cardVerticalPadding),
                                verticalArrangement = Arrangement.spacedBy(cardSpacing)
                            ) {
                                if (compact) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            JadePassLogoBadge(backgroundColor = jade, modifier = Modifier.size(28.dp))
                                            Text("JadePass · 玉通", color = cardText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Text(
                                            payload.lineLabel,
                                            color = cardMuted,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            softWrap = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            JadePassLogoBadge(backgroundColor = jade, modifier = Modifier.size(28.dp))
                                            Text("JadePass · 玉通", color = cardText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Text(
                                            payload.lineLabel,
                                            color = cardMuted,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            textAlign = TextAlign.End,
                                            softWrap = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                val hkPlayId = shareCardPlaybackId("hk", payload.cantoClipId, payload.lineId, payload.cantoText)
                                val hkTtsText = sanitizeTtsFallbackText(payload.cantoText)
                                val hkPlaying = state.playingId == hkPlayId
                                CardPhraseRow(
                                    label = "Cantonese",
                                    text = cantoText,
                                    reading = payload.cantoReading,
                                    accent = jade,
                                    cardText = cardText,
                                    cardMuted = cardMuted,
                                    isPlaying = hkPlaying,
                                    onClick = { onPlayAudio(hkPlayId, hkTtsText, "zh-HK", payload.cantoClipId) },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlaySlow(hkPlayId, hkTtsText, "zh-HK", payload.cantoClipId)
                                    }
                                )

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(jade))
                                    Box(Modifier.weight(1f).height(1.dp).background(cardBorder))
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(amber))
                                }

                                val cnPlayId = shareCardPlaybackId("cn", payload.mandoClipId, payload.lineId, payload.mandoTextSc)
                                val cnTtsText = sanitizeTtsFallbackText(mandoText)
                                val cnPlaying = state.playingId == cnPlayId
                                CardPhraseRow(
                                    label = if (payload.isTriBridge) "Mandarin (Mainland)" else "Mandarin",
                                    text = mandoText,
                                    reading = payload.mandoReading,
                                    accent = amber,
                                    cardText = cardText,
                                    cardMuted = cardMuted,
                                    isPlaying = cnPlaying,
                                    onClick = { onPlayAudio(cnPlayId, cnTtsText, payload.mandoLangTag, payload.mandoClipId) },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlaySlow(cnPlayId, cnTtsText, payload.mandoLangTag, payload.mandoClipId)
                                    }
                                )

                                if (payload.isTriBridge) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(amber))
                                        Box(Modifier.weight(1f).height(1.dp).background(cardBorder))
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(coral))
                                    }
                                    val thirdText = payload.thirdText.orEmpty()
                                    val thirdPlayId = shareCardPlaybackId("third", payload.thirdClipId, payload.lineId, thirdText)
                                    val thirdTtsText = sanitizeTtsFallbackText(thirdText)
                                    val thirdPlaying = state.playingId == thirdPlayId
                                    CardPhraseRow(
                                        label = payload.thirdLabel.orEmpty(),
                                        text = thirdDisplayText,
                                        reading = payload.thirdReading.orEmpty(),
                                        accent = coral,
                                        cardText = cardText,
                                        cardMuted = cardMuted,
                                        isPlaying = thirdPlaying,
                                        onClick = {
                                            onPlayAudio(thirdPlayId, thirdTtsText, payload.thirdLangTag ?: "zh-TW", payload.thirdClipId)
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onPlaySlow(thirdPlayId, thirdTtsText, payload.thirdLangTag ?: "zh-TW", payload.thirdClipId)
                                        }
                                    )
                                }

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    shifts.forEachIndexed { idx, shift ->
                                        val chipBg = when (idx) {
                                            0 -> if (dark) Color(0x243CB592) else Color(0x171B6B55)
                                            1 -> if (dark) Color(0x24E5AC58) else Color(0x17875512)
                                            else -> if (dark) Color(0x14FFFFFF) else Color(0x0F000000)
                                        }
                                        val chipColor = when (idx) {
                                            0 -> jade; 1 -> amber; else -> cardMuted
                                        }
                                        Text(
                                            shift,
                                            color = chipColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(chipBg)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Meaning: ${payload.gloss}",
                                        color = cardMuted,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "jadepass.app",
                                            color = jade,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.4.sp,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (dark) Color(0x243CB592) else Color(0x1A1B6B55))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Overflow-safe capsule progress bar (replaces dot list that overflows at 28 cards!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.surface2)
                            .semantics {
                                contentDescription = "Share card ${pagerState.currentPage + 1} of ${cards.size}"
                                progressBarRangeInfo = ProgressBarRangeInfo(progressFraction, 0f..1f)
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.jade)
                        )
                    }
                    if (!compact) {
                        Text(
                            swipeHint,
                            color = colors.muted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = if (compact) 0.dp else 4.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .selectableGroup()
                        .padding(if (compact) 2.dp else 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (dark) colors.surface2 else Color.Transparent)
                            .selectable(selected = dark, role = Role.Tab) { onSetCardDark(true) }
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Card: Dark", color = if (dark) colors.text else colors.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!dark) colors.surface2 else Color.Transparent)
                            .selectable(selected = !dark, role = Role.Tab) { onSetCardDark(false) }
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Card: Light", color = if (!dark) colors.text else colors.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.jade)
                        .clickable {
                            scope.launch {
                                val bmp = try {
                                    exporting = true
                                    delay(60)
                                    graphicsLayer.toImageBitmap().asAndroidBitmap()
                                } finally {
                                    exporting = false
                                }
                                onExportBitmap(bmp)
                            }
                        }
                        .heightIn(min = 50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Share Card (PNG)", color = colors.inkOnAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                if (!compact) {
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CardPhraseRow(
    label: String,
    text: String,
    reading: String,
    accent: Color,
    cardText: Color,
    cardMuted: Color,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(if (isPlaying) 1.5.dp else 0.dp, if (isPlaying) accent else Color.Transparent, RoundedCornerShape(14.dp))
            .combinedClickable(
                onClickLabel = "Play $label audio",
                onLongClickLabel = "Play $label slowly",
                onLongClick = onLongClick,
                onClick = onClick
            )
            .semantics { stateDescription = if (isPlaying) "Playing" else "Not playing" }
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                softWrap = true,
                modifier = Modifier.weight(1f)
            )
            AudioWaveIcon(isPlaying = isPlaying, color = accent)
        }
        Text(text, color = cardText, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, softWrap = true)
        Text(
            reading,
            color = cardMuted,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontFamily = FontFamily.Monospace,
            softWrap = true
        )
    }
}

@Composable
private fun ShareFilterChip(label: String, active: Boolean, compact: Boolean = false, onClick: () -> Unit) {
    val colors = LocalJadePassColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) colors.jade else colors.surface)
            .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(999.dp))
            .selectable(selected = active, role = Role.Tab, onClick = onClick)
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .padding(horizontal = if (compact) 8.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) colors.inkOnAccent else colors.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Stable playback key for a share-card audio arm. Explicit clipIds are used unchanged;
 * fallback keys are derived from the card slot + text (never the pager page index), so
 * filtering or reordering cards cannot alias playback state.
 */
internal fun shareCardPlaybackId(
    slot: String,
    clipId: String?,
    lineId: String,
    text: String
): String {
    val explicit = clipId?.trim().orEmpty()
    if (explicit.isNotEmpty()) return explicit
    return "sc_${slot}_${lineId}_${text.trim()}"
}
