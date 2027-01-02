package app.jadepass.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.AcousticTone
import app.jadepass.data.DisplaySettings
import app.jadepass.data.RubyDisplayMode
import app.jadepass.data.RubySyllable
import app.jadepass.data.ToneDisplayMode
import app.jadepass.data.WordGroup
import app.jadepass.ui.theme.LocalJadePassColors

/**
 * Word-grouped ruby sentence renderer using syllable-level acoustic tone colors,
 * all 6 non-color pitch contour shapes drawn cleanly BELOW Hanzi (no descender collision),
 * GPU-only alpha fading (zero relayout jump & hidden from TalkBack),
 * and bound trailing punctuation so '？'/'，' never orphan-wrap.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun RubySentenceFlow(
    groups: List<WordGroup>,
    display: DisplaySettings,
    modifier: Modifier = Modifier,
    hanziFontSize: TextUnit = 22.sp,
    /** Override only for special contexts; default follows the Aa "Reading & translation size" setting (14sp min). */
    readingFontSize: TextUnit? = null,
    selectedEntryUid: String? = null,
    centered: Boolean = false,
    wordClickLabel: String = "Show gloss",
    onWordLongPress: ((String) -> Unit)? = null,
    onWordTap: ((String) -> Unit)? = null
) {
    val colors = LocalJadePassColors.current
    val localeList = LocaleList(display.script.localeTag)
    val haptics = LocalHapticFeedback.current
    val effectiveReadingFontSize = readingFontSize ?: display.readingFontSp.sp

    FlowRow(
        modifier = modifier,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
        verticalArrangement = Arrangement.Bottom
    ) {
        groups.forEach { group ->
            val key = group.entryUid
            val interactive = onWordTap != null && key != null
            val isSelected = interactive && key == selectedEntryUid
            val wordText = group.syllables.joinToString("") { it.resolveHanzi(display.script) }
            val visibleReading = group.syllables
                .filter { syl ->
                    display.rubyMode != RubyDisplayMode.HIDDEN &&
                        !(display.rubyMode == RubyDisplayMode.FSRS_FADE && syl.isMasteredDemo)
                }
                .joinToString(" ") { it.surfaceReading }
            val semanticText = if (display.rubyMode == RubyDisplayMode.ROMANIZATION_ONLY) {
                visibleReading
            } else if (visibleReading.isBlank()) wordText else "$wordText, $visibleReading"
            val punctBottomPad = if (display.toneMode != ToneDisplayMode.OFF) 12.dp else 6.dp

            Row(verticalAlignment = Alignment.Bottom) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(end = 2.dp, bottom = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) colors.jadeSoft else Color.Transparent)
                        .then(
                            if (interactive && onWordLongPress != null) {
                                Modifier.combinedClickable(
                                    role = Role.Button,
                                    onClickLabel = wordClickLabel,
                                    onLongClickLabel = "Show gloss",
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onWordLongPress.invoke(key!!)
                                    },
                                    onClick = { onWordTap?.invoke(key!!) }
                                )
                            } else if (interactive) {
                                Modifier.clickable(
                                    role = Role.Button,
                                    onClickLabel = wordClickLabel
                                ) { onWordTap?.invoke(key!!) }
                            } else Modifier
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = semanticText
                            if (interactive) role = Role.Button
                        }
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    group.syllables.forEach { syl ->
                        SyllableStack(
                            syllable = syl,
                            display = display,
                            localeList = localeList,
                            hanziFontSize = hanziFontSize,
                            readingFontSize = effectiveReadingFontSize,
                            showTappableHint = interactive
                        )
                    }
                }
                if (group.trailingPunctuation != null) {
                    Text(
                        text = group.trailingPunctuation,
                        color = colors.text.copy(alpha = 0.78f),
                        fontSize = hanziFontSize,
                        modifier = Modifier
                            .padding(end = 3.dp, bottom = punctBottomPad)
                            .clearAndSetSemantics {}
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SyllableStack(
    syllable: RubySyllable,
    display: DisplaySettings,
    localeList: LocaleList,
    hanziFontSize: TextUnit,
    readingFontSize: TextUnit,
    showTappableHint: Boolean
) {
    val colors = LocalJadePassColors.current
    val romanizationOnly = display.rubyMode == RubyDisplayMode.ROMANIZATION_ONLY
    val isFaded = display.rubyMode == RubyDisplayMode.HIDDEN ||
        (display.rubyMode == RubyDisplayMode.FSRS_FADE && syllable.isMasteredDemo)
    val toneColor = if (display.toneMode != ToneDisplayMode.OFF) {
        colors.colorForTone(syllable.tone)
    } else {
        colors.muted
    }
    val tappableHintModifier = if (showTappableHint) {
        val hintColor = colors.muted.copy(alpha = 0.65f)
        Modifier.drawBehind {
            val y = size.height - 0.5.dp.toPx()
            drawLine(
                color = hintColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
            )
        }
    } else Modifier

    Column(
        modifier = Modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (romanizationOnly) {
            Text(
                text = syllable.surfaceReading,
                color = if (display.toneMode != ToneDisplayMode.OFF) toneColor else colors.text,
                fontSize = hanziFontSize,
                fontWeight = FontWeight.Medium,
                lineHeight = hanziFontSize * 1.28f,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = tappableHintModifier
            )
        } else {
            Text(
                text = syllable.surfaceReading,
                color = toneColor,
                fontSize = readingFontSize,
                lineHeight = readingFontSize * 1.25f,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier
                    .graphicsLayer { alpha = if (isFaded) 0f else 1f }
                    .semantics { if (isFaded) invisibleToUser() }
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = syllable.resolveHanzi(display.script),
                color = colors.text,
                fontSize = hanziFontSize,
                fontWeight = FontWeight.Medium,
                lineHeight = hanziFontSize * 1.28f,
                style = TextStyle(localeList = localeList),
                modifier = tappableHintModifier
            )
        }
        if (display.toneMode != ToneDisplayMode.OFF) {
            PitchContourMicroGlyph(
                tone = syllable.tone,
                color = toneColor,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(width = 16.dp, height = 5.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

/**
 * Draws all 6 acoustic pitch contour cues (colorblind-safe!).
 */
@Composable
private fun PitchContourMicroGlyph(
    tone: AcousticTone,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        when (tone) {
            AcousticTone.HIGH -> drawLine(color, Offset(2f, h * 0.25f), Offset(w - 2f, h * 0.25f), stroke.width, StrokeCap.Round)
            AcousticTone.RISE -> drawLine(color, Offset(3f, h * 0.85f), Offset(w - 3f, h * 0.15f), stroke.width, StrokeCap.Round)
            AcousticTone.MID -> drawLine(color, Offset(3f, h * 0.5f), Offset(w - 3f, h * 0.5f), stroke.width, StrokeCap.Round)
            AcousticTone.LOW -> {
                val path = Path().apply {
                    moveTo(2f, h * 0.35f)
                    lineTo(w * 0.5f, h * 0.9f)
                    lineTo(w - 2f, h * 0.35f)
                }
                drawPath(path, color, style = stroke)
            }
            AcousticTone.FALL -> drawLine(color, Offset(3f, h * 0.15f), Offset(w - 3f, h * 0.85f), stroke.width, StrokeCap.Round)
            AcousticTone.NEUTRAL -> drawCircle(color, radius = 1.6.dp.toPx(), center = Offset(w / 2f, h / 2f))
        }
    }
}
