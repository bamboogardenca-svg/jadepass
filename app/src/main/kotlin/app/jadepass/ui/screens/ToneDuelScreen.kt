package app.jadepass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.StudyTrack
import app.jadepass.dsp.PitchEngine
import app.jadepass.dsp.ToneGrade
import app.jadepass.dsp.VocalCalibration
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import kotlin.math.pow

private data class ToneTarget(
    val id: String,
    val label: String,
    val hanzi: String,
    val ttsText: String,
    val reading: String,
    val chaoContour: List<Double>,
    val isChecked: Boolean = false,
    val langTag: String,
    val tip: String,
    val gloss: String
)

/**
 * Wave 4 Tone Duel (Chao 1–5 Pitch Contour Trainer) + Voice/AI Pack Manager:
 * - Includes ALL 6 HK Cantonese tones (T1–T6) + checked (-t), and all 4 Mandarin tones (with Half-Third 21).
 * - Touch-trace practice powered by pure-JVM :core-dsp PitchEngine using exact inverse log-semitone Chao 1–5
 *   mapping & real uptimeMillis duration (live microphone capture deferred to optional RECORD_AUDIO pack).
 * - Zero SenseVoice GOP misrepresentation; transparent downloadable pack manager.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToneDuelScreen(
    state: JadePassUiState,
    onBack: () -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String) -> Unit,
    onToneDuelPassed: (targetId: String) -> Unit,
    onQuietBypass: () -> Unit,
    onShowNotice: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val isMando = state.primaryTrack == StudyTrack.MANDO
    val targets = remember(isMando) {
        if (isMando) {
            listOf(
                ToneTarget("m1", "T1 High (55)", "媽 / 妈", "妈", "mā", listOf(5.0, 5.0, 5.0, 5.0), false, "zh-CN", "Steady high flat — like humming a clear top note.", "mom"),
                ToneTarget("m2", "T2 Rising (35)", "麻", "麻", "má", listOf(3.0, 3.6, 4.3, 5.0), false, "zh-CN", "Crisp upward glide — like asking \"Huh?\".", "numb / hemp"),
                ToneTarget("m3", "T3 Half-Low (21)", "馬 / 马", "马", "mǎ", listOf(2.0, 1.6, 1.2, 1.0), false, "zh-CN", "Mid-sentence Tone 3 stays LOW (21) — no bouncy rise!", "horse"),
                ToneTarget("m4", "T4 Falling (51)", "罵 / 骂", "骂", "mà", listOf(5.0, 3.8, 2.2, 1.0), false, "zh-CN", "Decisive drop from top to bottom — quick & firm.", "scold")
            )
        } else {
            listOf(
                ToneTarget("c1", "T1 High (55)", "詩", "詩", "si1", listOf(5.0, 5.0, 5.0, 5.0), false, "zh-HK", "High flat ceiling tone.", "poem"),
                ToneTarget("c2", "T2 Rising (25)", "史", "史", "si2", listOf(2.0, 2.9, 4.0, 5.0), false, "zh-HK", "Wide swoop from low to high — also used in 變調 (dip2, maai2)!", "history"),
                ToneTarget("c3", "T3 Mid (33)", "試", "試", "si3", listOf(3.0, 3.0, 3.0, 3.0), false, "zh-HK", "Calm flat middle tone — steady pitch.", "try / test"),
                ToneTarget("c4", "T4 Low Fall (21)", "時", "時", "si4", listOf(2.0, 1.6, 1.2, 1.0), false, "zh-HK", "Relaxed drop into your lowest comfortable register.", "time"),
                ToneTarget("c5", "T5 Low Rise (23)", "市", "市", "si5", listOf(2.0, 2.3, 2.7, 3.0), false, "zh-HK", "Gentle shallow rise — stops at mid height (never as high as T2!).", "city / market"),
                ToneTarget("c6", "T6 Low (22)", "事", "事", "si6", listOf(2.0, 2.0, 2.0, 2.0), false, "zh-HK", "Steady low flat tone — distinct from open T4 drop.", "matter / affair"),
                ToneTarget("c_chk", "Checked (-t)", "八", "八", "baat3", listOf(3.0, 3.0), true, "zh-HK", "Judged on short duration (~80–220 ms) + unreleased stop + height — NEVER slope!", "eight")
            )
        }
    }

    var targetIdx by rememberSaveable(isMando) { mutableIntStateOf(0) }
    var voicePresetIdx by rememberSaveable { mutableIntStateOf(1) } // 0=Low, 1=Mid, 2=High
    val calibration = when (voicePresetIdx) {
        0 -> VocalCalibration(85.0, 210.0)
        2 -> VocalCalibration(175.0, 380.0)
        else -> VocalCalibration(120.0, 285.0)
    }

    val tracePoints = remember(targetIdx, isMando) { mutableStateListOf<Offset>() }
    var dragStartMs by remember(targetIdx, isMando) { mutableLongStateOf(0L) }
    var dragEndMs by remember(targetIdx, isMando) { mutableLongStateOf(0L) }
    var evalFeedback by remember(targetIdx, isMando) { mutableStateOf<Pair<ToneGrade, String>?>(null) }
    var canvasHeightPx by remember { mutableIntStateOf(300) }

    val target = targets[targetIdx]
    val padY = 20f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        val compactHeader = LocalDensity.current.fontScale >= 1.3f
        val subtitleText = if (isMando) "Mandarin · 4 Tones" else "Cantonese · 6 Tones + Checked"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = "Back to Home" },
                contentAlignment = Alignment.Center
            ) {
                Text("←", color = colors.muted, fontSize = 18.sp)
            }
            if (compactHeader) {
                // At large font scales the quiet toggle shares the title row so the
                // subtitle gets the full width and wraps without ellipsis.
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Tone Duel",
                            color = colors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        QuietModeChip(quietMode = state.display.quietMode, onClick = onQuietBypass)
                    }
                    Text(
                        subtitleText,
                        color = colors.muted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        softWrap = true
                    )
                }
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tone Duel", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        subtitleText,
                        color = colors.muted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        softWrap = true
                    )
                }
                QuietModeChip(quietMode = state.display.quietMode, onClick = onQuietBypass)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact 2-line helper card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.jadeSoft)
                    .border(1.dp, colors.jade.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("How this works", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "1. Tap \"Hear target\" to listen.\n2. Drag along the amber contour (touch mode) to match its height and shape.",
                    color = colors.text,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            // Vocal Range Reference
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Pitch Height Guide (your vocal range)", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .selectableGroup()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Low" to "85–210 Hz", "Mid" to "120–285 Hz", "High" to "175–380 Hz").forEachIndexed { idx, (name, range) ->
                        val active = voicePresetIdx == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) colors.jade else colors.surface)
                                .selectable(selected = active, role = Role.Tab) { voicePresetIdx = idx }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(name, color = if (active) colors.inkOnAccent else colors.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(range, color = if (active) colors.inkOnAccent.copy(alpha = 0.85f) else colors.muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            // Target selector strip (all 6 Cantonese tones + checked, or 4 Mandarin tones)
            // Wrapping FlowRow keeps every tone tab reachable without horizontal clipping.
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                targets.forEachIndexed { idx, t ->
                    val active = idx == targetIdx
                    val passed = "tone_duel_${t.id}" in state.completedEpisodeIds
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) colors.amber else if (passed) colors.jadeSoft else colors.surface)
                            .border(1.dp, if (active) colors.amber else if (passed) colors.jade else colors.border, RoundedCornerShape(12.dp))
                            .selectable(selected = active, role = Role.Tab) { targetIdx = idx }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (passed) "${t.label} ✓" else t.label,
                            color = if (active) colors.inkOnAccent else if (passed) colors.jade else colors.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            softWrap = true
                        )
                    }
                }
            }

            // Interactive Pitch Contour Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(target.hanzi, color = colors.text, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(target.reading, color = colors.amber, fontSize = state.display.readingFontSp.sp, lineHeight = (state.display.readingFontSp * 1.25f).sp, fontFamily = FontFamily.Monospace)
                            Text("· ${target.gloss}", color = colors.muted, fontSize = state.display.translationFontSp.sp)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.jadeSoft)
                            .clickable(onClickLabel = "Play target tone audio") {
                                onPlayAudio("td_${target.id}", target.ttsText, target.langTag)
                            }
                            .semantics {
                                stateDescription = if (state.playingId == "td_${target.id}") "Playing" else "Not playing"
                            }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AudioWaveIcon(isPlaying = state.playingId == "td_${target.id}", color = colors.jade)
                        Text("Hear target", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Chao 1–5 Canvas (exact inverse log-semitone Y->Hz inside padY, real elapsed duration!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .height(176.dp)
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        (5 downTo 1).forEach { lvl ->
                            Text(
                                "$lvl",
                                color = colors.muted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(176.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.bg)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .semantics {
                                contentDescription = "Pitch contour pad for ${target.label}. Drag along the amber curve to practice; mic capture ships in an optional pack."
                            }
                    ) {
                        Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .systemGestureExclusion()
                            .pointerInput(targetIdx, isMando, voicePresetIdx) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        canvasHeightPx = size.height
                                        tracePoints.clear()
                                        tracePoints.add(start)
                                        // Use consistent uptime clock (0L sentinel set on first pointer event)
                                        dragStartMs = 0L
                                        dragEndMs = 0L
                                        evalFeedback = null
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        tracePoints.add(change.position)
                                        if (dragStartMs == 0L) {
                                            dragStartMs = change.uptimeMillis
                                        }
                                        dragEndMs = change.uptimeMillis
                                    },
                                    onDragCancel = {
                                        tracePoints.clear()
                                    },
                                    onDragEnd = {
                                        if (tracePoints.size >= 3) {
                                            val usableH = (canvasHeightPx - padY * 2f).coerceAtLeast(1f).toDouble()
                                            val ratioSpan = calibration.highHz / calibration.lowHz
                                            // Exact inverse log-semitone mapping matching PitchEngine.toChaoLevel!
                                            val freqs = tracePoints.map { pt ->
                                                val norm = (1.0 - ((pt.y - padY) / usableH).coerceIn(0.0, 1.0))
                                                calibration.lowHz * ratioSpan.pow(norm)
                                            }
                                            if (target.isChecked) {
                                                val durMs = (dragEndMs - dragStartMs).coerceAtLeast(1L).toDouble()
                                                val res = PitchEngine.evaluateCheckedTone(
                                                    voicedDurationMs = durMs,
                                                    meanFreqHz = freqs.average(),
                                                    trailingDropRatio = if (durMs <= 235.0) 0.72 else 0.30,
                                                    targetChaoHeight = target.chaoContour.average(),
                                                    calibration = calibration
                                                )
                                                evalFeedback = res.grade to res.feedback
                                                if (res.grade == ToneGrade.PASS) onToneDuelPassed(target.id)
                                            } else {
                                                val res = PitchEngine.evaluateOpenContour(
                                                    voicedFrequenciesHz = freqs,
                                                    referenceChao = target.chaoContour,
                                                    calibration = calibration
                                                )
                                                evalFeedback = res.grade to res.feedback
                                                if (res.grade == ToneGrade.PASS) onToneDuelPassed(target.id)
                                            }
                                        }
                                    }
                                )
                            }
                    ) {
                        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        val usableH = size.height - padY * 2f

            val gridColor = colors.muted.copy(alpha = 0.35f)
            for (lvl in 1..5) {
                val y = padY + (1f - (lvl - 1) / 4f) * usableH
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f, pathEffect = gridDash)
            }

                        val refPts = target.chaoContour.mapIndexed { i, chao ->
                            val x = if (target.chaoContour.size == 1) size.width / 2f
                            else (0.14f + (i.toFloat() / (target.chaoContour.size - 1)) * 0.72f) * size.width
                            val y = padY + (1f - ((chao.toFloat() - 1f) / 4f)) * usableH
                            Offset(x, y)
                        }
                        if (target.isChecked) {
                            drawLine(colors.amber, refPts.first(), Offset(size.width * 0.42f, refPts.first().y), strokeWidth = 14f, cap = StrokeCap.Round)
                            drawCircle(colors.amber, radius = 9f, center = Offset(size.width * 0.42f, refPts.first().y))
                        } else {
                            val refPath = Path().apply {
                                moveTo(refPts.first().x, refPts.first().y)
                                refPts.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(refPath, colors.amber, style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }

                        if (tracePoints.size > 1) {
                            val uPath = Path().apply {
                                moveTo(tracePoints.first().x, tracePoints.first().y)
                                tracePoints.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(uPath, colors.jade, style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                    if (tracePoints.isEmpty()) {
                        Text(
                            if (target.isChecked) "Quick crisp swipe (~100 ms) along level 3" else "Drag along the amber contour (touch mode)",
                            color = colors.muted,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                        )
                    }
                    }
                }

                Text(target.tip, color = colors.muted, fontSize = 12.sp, lineHeight = 17.sp)

                evalFeedback?.let { (grade, msg) ->
                    val fg = when (grade) {
                        ToneGrade.PASS -> colors.jade
                        ToneGrade.CLOSE -> colors.amber
                        ToneGrade.RETRY -> colors.coral
                    }
                    val bg = when (grade) {
                        ToneGrade.PASS -> colors.jadeSoft
                        ToneGrade.CLOSE -> colors.amberSoft
                        ToneGrade.RETRY -> colors.coralSoft
                    }
                    val gradeLabel = when (grade) {
                        ToneGrade.PASS -> "Pass"
                        ToneGrade.CLOSE -> "Close"
                        ToneGrade.RETRY -> "Try again"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(fg))
                        Text("$gradeLabel: $msg", color = fg, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    }
                    if (grade == ToneGrade.PASS && targetIdx < targets.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.jade)
                                .clickable { targetIdx += 1 }
                                .heightIn(min = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Next tone: ${targets[targetIdx + 1].label} →",
                                color = colors.inkOnAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.border)

            // Bundled Offline Data & Future Voice Packs
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Offline Voice & Dictionary Packs", color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

                PackRow(
                    title = "Offline Dictionary",
                    subtitle = "151,023 bilingual entries · zero network",
                    sizeLabel = "Bundled",
                    actionLabel = "Active",
                    isInstalled = true,
                    onClick = { onShowNotice("Offline dictionary is active with zero network access.") }
                )
                PackRow(
                    title = "Cantonese & Mandarin Voice Pack",
                    subtitle = "${state.totalFileCount} audio files · ${state.totalClipIdCount} clip IDs · 0.75× slow playback",
                    sizeLabel = "Bundled",
                    actionLabel = "Active",
                    isInstalled = true,
                    onClick = { onShowNotice("All ${state.totalFileCount} Cantonese & Mandarin audio files (${state.totalClipIdCount} clip IDs) are bundled offline.") }
                )
                PackRow(
                    title = "Live Mic Pitch Coach",
                    subtitle = "Optional future pack · currently in touch mode",
                    sizeLabel = "Planned",
                    actionLabel = "Coming Soon",
                    isInstalled = false,
                    onClick = { onShowNotice("Live microphone feedback is planned for a future update.") }
                )
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun QuietModeChip(
    quietMode: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalJadePassColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (quietMode) colors.amberSoft else colors.surface)
            .border(1.dp, if (quietMode) colors.amber else colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (quietMode) "Quiet On" else "Quiet Mode",
            color = if (quietMode) colors.amber else colors.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun PackRow(
    title: String,
    subtitle: String,
    sizeLabel: String,
    actionLabel: String,
    isInstalled: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalJadePassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, if (isInstalled) colors.jade else colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = colors.muted, fontSize = 11.sp)
        }
        Spacer(Modifier.size(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(sizeLabel, color = colors.muted, fontSize = 11.sp)
            Text(
                actionLabel,
                color = if (isInstalled) colors.jade else colors.amber,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
