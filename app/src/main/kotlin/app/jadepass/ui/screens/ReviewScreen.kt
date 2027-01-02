package app.jadepass.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ContentRegistry
import app.jadepass.data.StudyTrack
import app.jadepass.srs.FsrsRating
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.RubySentenceFlow
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ReviewScreen(
    state: JadePassUiState,
    onToggleSlow: () -> Unit,
    onOpenAa: () -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String, clipId: String?) -> Unit,
    onPlaySlow: (id: String, text: String, langTag: String, clipId: String?) -> Unit = onPlayAudio,
    onFlip: () -> Unit,
    onToggleBridge: () -> Unit,
    onGrade: (FsrsRating) -> Unit,
    onSetLineFilter: (String?) -> Unit = {},
    onGrantExtraNewCards: (Int) -> Unit = {},
    onStartPracticeAhead: () -> Unit,
    onReset: () -> Unit,
    onBackHome: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val useMando = state.primaryTrack == StudyTrack.MANDO
    val cards = state.sessionCards()
    val activeLines = ContentRegistry.activeLines

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun CityFilterStrip(modifier: Modifier = Modifier) {
        if (activeLines.size > 1) {
            // Wrap all city chips so none is clipped off the right edge at 360dp + 1.5x/XL.
            FlowRow(
                modifier = modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReviewFilterChip("All due", state.reviewLineFilter == null) { onSetLineFilter(null) }
                activeLines.forEach { line ->
                    ReviewFilterChip(line.cityShort, state.reviewLineFilter == line.lineId) {
                        onSetLineFilter(line.lineId)
                    }
                }
            }
        }
    }

    if (cards.isEmpty() || state.reviewDone) {
        val caughtUpOnly = cards.isEmpty() && !state.reviewDone
        val filteredLine = state.reviewLineFilter?.let { ContentRegistry.lineById(it) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CityFilterStrip(modifier = Modifier.padding(bottom = 12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.jadeSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", color = colors.jade, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    if (caughtUpOnly) {
                        if (filteredLine != null) "No ${filteredLine.cityShort} cards due" else "All caught up!"
                    } else "Session complete",
                    color = colors.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (caughtUpOnly) {
                        if (filteredLine != null && state.unlockedReviewCount == 0) {
                            "Complete an episode in ${filteredLine.cityEn} to unlock its review cards."
                        } else {
                            "No due review cards right now in your ${if (useMando) "Mandarin" else "Cantonese"} deck — spaced repetition will bring them back on schedule."
                        }
                    } else {
                        "Smart spaced repetition scheduled your next review automatically."
                    },
                    color = colors.muted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                if (!caughtUpOnly) {
                    Spacer(Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Again", state.reviewCounts[FsrsRating.AGAIN] ?: 0, colors.coral, Modifier.weight(1f))
                        StatTile("Hard", state.reviewCounts[FsrsRating.HARD] ?: 0, colors.amber, Modifier.weight(1f))
                        StatTile("Good", state.reviewCounts[FsrsRating.GOOD] ?: 0, colors.jade, Modifier.weight(1f))
                        StatTile("Easy", state.reviewCounts[FsrsRating.EASY] ?: 0, colors.text, Modifier.weight(1f))
                    }
                }
                if (state.newCardsWaitingToday > 0) {
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.amberSoft)
                            .border(1.dp, colors.amber, RoundedCornerShape(14.dp))
                            .clickable { onGrantExtraNewCards(5) }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Study ${minOf(5, state.newCardsWaitingToday)} more new (${state.newCardsWaitingToday} waiting)",
                            color = colors.amber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                if (filteredLine != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.jade)
                            .clickable { onSetLineFilter(null) }
                            .heightIn(min = 50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Show all cities", color = colors.inkOnAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (filteredLine != null) colors.surface else colors.jade)
                        .border(1.dp, if (filteredLine != null) colors.border else Color.Transparent, RoundedCornerShape(16.dp))
                        .clickable(onClick = onBackHome)
                        .heightIn(min = 50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Back to Home",
                        color = if (filteredLine != null) colors.text else colors.inkOnAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (state.unlockedReviewCount > 0 || state.dueCardKeys.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .clickable(onClick = if (caughtUpOnly || state.dueCardKeys.isEmpty()) onStartPracticeAhead else onReset)
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (caughtUpOnly || state.dueCardKeys.isEmpty()) "Practice ahead (${state.unlockedReviewCount} cards)"
                            else "Review ${state.dueCardKeys.size} due card${if (state.dueCardKeys.size == 1) "" else "s"}",
                            color = colors.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        return
    }

    val safeIndex = state.reviewIndex.coerceIn(0, cards.lastIndex)
    val card = cards[safeIndex]
    val side = if (useMando) card.mando else card.canto
    val nuance = if (useMando) card.nuanceMando else card.nuanceCanto
    val bridgeText = if (useMando) card.bridgeToCanto else card.bridgeToMando
    val bridgeTtsText = sanitizeTtsFallbackText(bridgeText)
    val bridgeLang = if (useMando) card.canto.langTag else card.mando.langTag
    val progress = safeIndex.toFloat() / cards.size.toFloat()
    val preview = state.currentPreview
    val density = LocalDensity.current
    val fontScale = density.fontScale
    val swipeHintPx = with(density) { 48.dp.toPx() }
    val swipeCommitPx = with(density) { 96.dp.toPx() }
    val revealTopMarginPx = with(density) { 4.dp.toPx() }
    val reviewScrollState = rememberScrollState()

    var dragX by remember(safeIndex) { mutableFloatStateOf(0f) }
    val animatedDragX by animateFloatAsState(targetValue = dragX, label = "review_drag")
    val haptics = LocalHapticFeedback.current
    var hapticFired by remember(safeIndex) { mutableStateOf(false) }
    val isRevPlaying = state.playingId == "rev"
    val isBridgePlaying = state.playingId == "rev_bridge"
    var viewportTopInRoot by remember { mutableFloatStateOf(0f) }
    var viewportHeightPx by remember { mutableFloatStateOf(0f) }
    var answerBlockTopInRoot by remember { mutableFloatStateOf(Float.NaN) }
    var answerBlockHeightPx by remember { mutableFloatStateOf(0f) }
    var nuanceTopInRoot by remember { mutableFloatStateOf(Float.NaN) }
    var nuanceLineBottoms by remember { mutableStateOf(FloatArray(0)) }

    LaunchedEffect(card.cardKey, state.primaryTrack, state.display.autoPlayAudio, state.display.quietMode) {
        if (state.display.autoPlayAudio && !state.display.quietMode) {
            onPlayAudio("rev", side.ttsText, side.langTag, side.clipId)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = fontScale >= 1.3f || maxWidth < 360.dp
        val cardPadding = if (compact) 16.dp else 22.dp
        val cardVerticalPadding = if (compact) 12.dp else 22.dp
        val cardSpacing = if (compact) 8.dp else 18.dp
        val cardSectionVerticalPadding = if (compact) 2.dp else 18.dp

        // Start each new card at the top; undo may restore a card that was scrolled earlier.
        LaunchedEffect(card.cardKey, useMando) {
            answerBlockTopInRoot = Float.NaN
            answerBlockHeightPx = 0f
            nuanceTopInRoot = Float.NaN
            nuanceLineBottoms = FloatArray(0)
            reviewScrollState.scrollTo(0)
        }

        // After reveal, make sure the full English answer and the first meaning line are on screen.
        // At 360dp + 1.5x + Extra large the revealed block is taller than the viewport, so pin its
        // top; the remaining content (peek/bridge) stays reachable by scrolling.
        LaunchedEffect(
            state.reviewFlipped,
            card.cardKey,
            safeIndex,
            useMando,
            compact,
            fontScale,
            state.display.readingTextSize
        ) {
            if (!state.reviewFlipped) return@LaunchedEffect
            withFrameNanos { }
            withFrameNanos { }
            if (answerBlockTopInRoot.isNaN() || viewportHeightPx <= 0f || answerBlockHeightPx <= 0f) {
                return@LaunchedEffect
            }
            val delta = if (answerBlockHeightPx <= viewportHeightPx - revealTopMarginPx * 2f) {
                // Align the revealed block top with the viewport top: the preceding sentence and the
                // following peek toggle then sit entirely outside or inside clean boundaries (no
                // mid-glyph clipping at either viewport edge).
                answerBlockTopInRoot - viewportTopInRoot
            } else {
                answerBlockTopInRoot - (viewportTopInRoot + revealTopMarginPx)
            }
            // When the revealed block is taller than the viewport, the meaning text is cut by the
            // viewport edge. Land the bottom edge in the gap after a complete meaning line instead
            // of mid-glyph, keeping the full English answer and at least the first meaning line visible.
            var adjustedDelta = delta
            if (answerBlockHeightPx > viewportHeightPx - revealTopMarginPx * 2f &&
                !nuanceTopInRoot.isNaN() &&
                nuanceLineBottoms.isNotEmpty()
            ) {
                val nuanceOffset = nuanceTopInRoot - answerBlockTopInRoot
                if (nuanceOffset.isFinite() && nuanceOffset > 0f) {
                    val available = viewportHeightPx - revealTopMarginPx - nuanceOffset
                    val lastFullBottom = nuanceLineBottoms.lastOrNull { it <= available }
                    val shift = lastFullBottom?.let { available - it } ?: 0f
                    // Only shift the content down if the preceding card spacing keeps the sentence
                    // above the viewport edge (avoids clipping a glyph at the top boundary).
                    val safeShift = (with(density) { cardSpacing.toPx() } - revealTopMarginPx).coerceAtLeast(0f)
                    if (lastFullBottom != null && shift > 0.5f && shift <= safeShift) {
                        adjustedDelta -= shift
                    }
                }
            }
            if (adjustedDelta > 0.5f || adjustedDelta < -0.5f) {
                val target = (reviewScrollState.value + adjustedDelta).roundToInt()
                    .coerceIn(0, reviewScrollState.maxValue)
                reviewScrollState.scrollTo(target)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = if (compact) 4.dp else 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { coordinates ->
                        viewportTopInRoot = coordinates.positionInRoot().y
                        viewportHeightPx = coordinates.size.height.toFloat()
                    }
                    .verticalScroll(reviewScrollState),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                when (state.primaryTrack) {
                                    StudyTrack.MANDO -> "Mandarin Deck"
                                    StudyTrack.BRIDGE -> "Bridge Deck (Cantonese base)"
                                    StudyTrack.CANTO -> "Cantonese Deck"
                                },
                                color = colors.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (state.practiceAhead) {
                                Text("Practice Ahead", color = colors.amber, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            SpeedChip(slow = state.display.slowAudio, onClick = onToggleSlow)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenAa)
                                    .semantics { contentDescription = "Reading display settings" },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Aa", color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Dynamic city filter chips (shown when multiple active lines exist)
                    CityFilterStrip()

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.surface2)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.jade)
                            )
                        }
                        Text("${safeIndex + 1}/${cards.size}", color = colors.muted, fontSize = 12.sp)
                    }
                }

                // Swipeable recall card (kept inset 20dp + 4dp from screen edges so Android back gesture works cleanly)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = cardSectionVerticalPadding)) {
                    val borderColor = when {
                        dragX > swipeHintPx -> colors.jade
                        dragX < -swipeHintPx -> colors.coral
                        isRevPlaying -> colors.jade
                        else -> colors.border
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                            .graphicsLayer {
                                translationX = animatedDragX
                                rotationZ = (animatedDragX * 0.025f).coerceIn(-8f, 8f)
                            }
                            .systemGestureExclusion()
                            .pointerInput(safeIndex, state.reviewFlipped) {
                                if (!state.reviewFlipped) return@pointerInput
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        when {
                                            dragX > swipeCommitPx -> onGrade(FsrsRating.GOOD)
                                            dragX < -swipeCommitPx -> onGrade(FsrsRating.AGAIN)
                                        }
                                        dragX = 0f
                                        hapticFired = false
                                    },
                                    onDragCancel = {
                                        dragX = 0f
                                        hapticFired = false
                                    },
                                    onHorizontalDrag = { _, delta ->
                                        dragX = (dragX + delta).coerceIn(-swipeCommitPx * 1.6f, swipeCommitPx * 1.6f)
                                        val crossed = kotlin.math.abs(dragX) >= swipeCommitPx
                                        if (crossed && !hapticFired) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            hapticFired = true
                                        } else if (!crossed) {
                                            hapticFired = false
                                        }
                                    }
                                )
                            }
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.surface)
                            .border(if (isRevPlaying) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(24.dp))
                            .clickable(
                                enabled = !state.reviewFlipped,
                                onClickLabel = "Reveal answer",
                                onClick = onFlip
                            )
                            .padding(horizontal = cardPadding, vertical = cardVerticalPadding),
                        verticalArrangement = Arrangement.spacedBy(cardSpacing)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    card.tag,
                                    color = colors.amber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.amberSoft)
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                                card.regionalBadge?.let { badge ->
                                    Text(
                                        badge,
                                        color = colors.jade,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.jadeSoft)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        onClickLabel = "Play audio",
                                        onLongClickLabel = "Play slowly",
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onPlaySlow("rev", side.ttsText, side.langTag, side.clipId)
                                        },
                                        onClick = { onPlayAudio("rev", side.ttsText, side.langTag, side.clipId) }
                                    )
                                    .semantics { stateDescription = if (isRevPlaying) "Playing" else "Not playing" }
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 8.dp, vertical = if (compact) 4.dp else 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AudioWaveIcon(isPlaying = isRevPlaying, color = colors.jade)
                                Text("Audio", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClickLabel = "Play audio",
                                    onLongClickLabel = "Play slowly",
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlaySlow("rev", side.ttsText, side.langTag, side.clipId)
                                    },
                                    onClick = { onPlayAudio("rev", side.ttsText, side.langTag, side.clipId) }
                                )
                                .semantics { stateDescription = if (isRevPlaying) "Playing" else "Not playing" }
                                .padding(vertical = if (compact) 2.dp else 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            RubySentenceFlow(groups = side.groups, display = state.display, hanziFontSize = 28.sp, centered = true)
                        }

                        if (state.reviewFlipped) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { coordinates ->
                                            answerBlockTopInRoot = coordinates.positionInRoot().y
                                            answerBlockHeightPx = coordinates.size.height.toFloat()
                                        },
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = colors.border)
                                    Text(
                                        card.english,
                                        color = colors.text,
                                        fontSize = (15f * state.display.readingTextSize.scale).sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        nuance,
                                        color = colors.muted,
                                        fontSize = state.display.translationFontSp.sp,
                                        lineHeight = (state.display.translationFontSp * 1.4f).sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { coordinates ->
                                                nuanceTopInRoot = coordinates.positionInRoot().y
                                            },
                                        onTextLayout = { layout ->
                                            val bottoms = FloatArray(layout.lineCount) { layout.getLineBottom(it) }
                                            if (!bottoms.contentEquals(nuanceLineBottoms)) {
                                                nuanceLineBottoms = bottoms
                                            }
                                        }
                                    )
                                }
                                Text(
                                    if (state.reviewBridgePeek) "Hide bridge −" else if (useMando) "Peek Cantonese +" else "Peek Mandarin +",
                                    color = colors.jade,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clickable(onClick = onToggleBridge)
                                        .heightIn(min = 48.dp)
                                        .padding(vertical = 10.dp)
                                )
                                if (state.reviewBridgePeek) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isBridgePlaying) colors.amberSoft else colors.surface2)
                                            .combinedClickable(
                                                onClickLabel = "Play bridge audio",
                                                onLongClickLabel = "Play bridge slowly",
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onPlaySlow("rev_bridge", bridgeTtsText, bridgeLang, null)
                                                },
                                                onClick = { onPlayAudio("rev_bridge", bridgeTtsText, bridgeLang, null) }
                                            )
                                            .semantics { stateDescription = if (isBridgePlaying) "Playing" else "Not playing" }
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(bridgeText, color = colors.text, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        AudioWaveIcon(isPlaying = isBridgePlaying, color = colors.amber)
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surface2)
                                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                                        .clickable(onClick = onFlip)
                                        .heightIn(min = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Tap to reveal", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    "Tap sentence = hear · Tap button to reveal · Hold = slow",
                                    color = colors.muted.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Text(
                        if (state.reviewFlipped) "Swipe left (Again) or right (Good)" else "Recall tone & meaning first",
                        color = colors.muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 4.dp else 10.dp))

            // Pinned spaced-repetition rating row (stays in thumb zone; wraps cleanly to 2x2 at fontScale >= 1.4f!)
            if (state.reviewFlipped) {
                val buttons = listOf(
                    Triple(FsrsRating.AGAIN, "Again", preview?.again?.intervalLabel ?: "10m") to Pair(colors.coral, colors.coralSoft),
                    Triple(FsrsRating.HARD, "Hard", preview?.hard?.intervalLabel ?: "12m") to Pair(colors.amber, colors.amberSoft),
                    Triple(FsrsRating.GOOD, "Good", preview?.good?.intervalLabel ?: "2d") to Pair(colors.jade, colors.jadeSoft),
                    Triple(FsrsRating.EASY, "Easy", preview?.easy?.intervalLabel ?: "8d") to Pair(colors.text, colors.surface2)
                )
                if (fontScale >= 1.4f || compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            buttons.take(2).forEach { (meta, style) -> RatingButton(meta, style, onGrade, Modifier.weight(1f)) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            buttons.drop(2).forEach { (meta, style) -> RatingButton(meta, style, onGrade, Modifier.weight(1f)) }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        buttons.forEach { (meta, style) -> RatingButton(meta, style, onGrade, Modifier.weight(1f)) }
                    }
                }
            } else {
                Spacer(Modifier.height(54.dp))
            }
        }
    }
}

@Composable
private fun ReviewFilterChip(label: String, active: Boolean, onClick: () -> Unit) {
    val colors = LocalJadePassColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) colors.jade else colors.surface)
            .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(999.dp))
            .selectable(selected = active, role = Role.Tab, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) colors.inkOnAccent else colors.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RatingButton(
    meta: Triple<FsrsRating, String, String>,
    style: Pair<Color, Color>,
    onGrade: (FsrsRating) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(style.second)
            .border(1.dp, if (meta.first == FsrsRating.EASY) colors.border else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable { onGrade(meta.first) }
            .heightIn(min = 54.dp)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(meta.second, color = style.first, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(meta.third, color = style.first, fontSize = 12.sp)
    }
}

@Composable
private fun StatTile(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("$count", color = color, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = colors.muted, fontSize = 12.sp)
    }
}

private val TTS_PREFIX_REGEX = Regex(
    "^(?:(?:TW|CN|HK|Mandarin|Cantonese)\\s*:\\s*)+",
    RegexOption.IGNORE_CASE
)
private val TTS_PAREN_REGEX = Regex("\\s*\\([^()]*\\)")
private val TTS_FULLWIDTH_PAREN_REGEX = Regex("\\s*（[^（）]*）")

/**
 * Cleans display-oriented bridge/share fallback text before handing it to TTS:
 * strips leading language labels ("TW: ", "CN: ", "HK: ", "Mandarin: ", "Cantonese: ")
 * and parenthetical romanization/English/labels such as "(máfan nǐ)" or "(potato)".
 * Pure helper so Review and Share fallback paths share identical behavior.
 */
internal fun sanitizeTtsFallbackText(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    var cleaned = TTS_PREFIX_REGEX.replace(trimmed, "")
    cleaned = TTS_PAREN_REGEX.replace(cleaned, "")
    cleaned = TTS_FULLWIDTH_PAREN_REGEX.replace(cleaned, "")
    cleaned = cleaned.trim()
    return cleaned.ifEmpty { trimmed }
}
