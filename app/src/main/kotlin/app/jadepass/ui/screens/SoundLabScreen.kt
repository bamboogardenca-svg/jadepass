package app.jadepass.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.SeedContent
import app.jadepass.data.StudyTrack
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState

/**
 * L0 Sound Lab: focused ear-training drills for Cantonese checked tones (-p/-t/-k),
 * changed tones (變調), HK 懶音 awareness, and Mandarin sandhi (3+3, 不, 一, half-third).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SoundLabScreen(
    state: JadePassUiState,
    onBack: () -> Unit,
    onToggleSlow: () -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String, clipId: String?, speakerId: String?) -> Unit,
    onPlaySlow: (id: String, text: String, langTag: String, clipId: String?, speakerId: String?) -> Unit = onPlayAudio,
    onCompleteLab: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val haptics = LocalHapticFeedback.current
    val isMando = state.primaryTrack == StudyTrack.MANDO
    val drills = if (isMando) SeedContent.soundDrillsMando else SeedContent.soundDrillsCanto

    var index by rememberSaveable(isMando) { mutableIntStateOf(0) }
    var pickedId by rememberSaveable(index, isMando) { mutableStateOf<String?>(null) }
    var score by rememberSaveable(isMando) { mutableIntStateOf(0) }
    var finished by rememberSaveable(isMando) { mutableStateOf(false) }

    // Ensure completion persists even if user taps the top-left Back arrow or hardware Back
    LaunchedEffect(finished) {
        if (finished) onCompleteLab()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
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
                    .semantics { contentDescription = "Back" },
                contentAlignment = Alignment.Center
            ) {
                Text("←", color = colors.muted, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Sound Lab", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(if (isMando) "Mandarin Sandhi & Tones" else "HK checked stops, changed tones & lazy sounds", color = colors.muted, fontSize = 12.sp)
            }
            SpeedChip(slow = state.display.slowAudio, onClick = onToggleSlow)
        }

        if (finished) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(colors.amberSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$score/${drills.size}", color = colors.amber, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(16.dp))
                Text("Ear check complete", color = colors.text, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Training real surface speech (not just dictionary tones) makes street conversations click faster.",
                    color = colors.muted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.jade)
                        .clickable(onClick = onBack)
                        .heightIn(min = 50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Back to Home", color = colors.inkOnAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            return@Column
        }

        val drill = drills[index]
        val picked = drill.options.firstOrNull { it.id == pickedId }
        val isPromptPlaying = state.playingId == "sl_${drill.drillId}"
        // Both options of a drill share the manifest prompt-audio clip (`l0_*`, same text as promptTts).
        val promptClipId = drill.options.firstOrNull()?.clipId

        LaunchedEffect(drill.drillId, state.display.quietMode) {
            if (!state.display.quietMode) {
                onPlayAudio("sl_${drill.drillId}", drill.promptTts, drill.langTag, promptClipId, null)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Progress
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
                            .fillMaxWidth((index.toFloat() / drills.size.toFloat()).coerceAtLeast(0.08f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.amber)
                    )
                }
                Text("${index + 1}/${drills.size}", color = colors.muted, fontSize = 12.sp)
            }

            // Prompt Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .border(if (isPromptPlaying) 1.5.dp else 1.dp, if (isPromptPlaying) colors.jade else colors.border, RoundedCornerShape(24.dp))
                    .combinedClickable(
                        onClickLabel = "Play prompt",
                        onLongClickLabel = "Play prompt slowly",
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPlaySlow("sl_${drill.drillId}", drill.promptTts, drill.langTag, promptClipId, null)
                        },
                        onClick = { onPlayAudio("sl_${drill.drillId}", drill.promptTts, drill.langTag, promptClipId, null) }
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    drill.category,
                    color = colors.amber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.amberSoft)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )
                Text(drill.promptText, color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.jadeSoft)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AudioWaveIcon(isPlaying = isPromptPlaying, color = colors.jade)
                    Text("Tap = hear · Hold = slow", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Options (reveal correct answer in jade if wrong pick chosen!)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                drill.options.forEach { opt ->
                    val isPicked = pickedId == opt.id
                    val revealCorrect = pickedId != null && opt.isCorrect
                    val bg = when {
                        revealCorrect -> colors.jadeSoft
                        isPicked && !opt.isCorrect -> colors.coralSoft
                        else -> colors.surface
                    }
                    val border = when {
                        revealCorrect -> colors.jade
                        isPicked && !opt.isCorrect -> colors.coral
                        else -> colors.border
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(18.dp))
                            .clickable {
                                if (pickedId == null) {
                                    pickedId = opt.id
                                    if (opt.isCorrect) score += 1
                                }
                                onPlayAudio(opt.clipId, opt.ttsText ?: opt.hanzi, drill.langTag, opt.clipId, null)
                            }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(opt.hanzi, color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                opt.reading,
                                color = colors.muted,
                                fontSize = state.display.readingFontSp.sp,
                                lineHeight = (state.display.readingFontSp * 1.25f).sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(opt.toneTag, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(
                                opt.gloss,
                                color = colors.muted,
                                fontSize = state.display.translationFontSp.sp,
                                lineHeight = (state.display.translationFontSp * 1.3f).sp
                            )
                        }
                    }
                }
            }

            if (picked != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (picked.isCorrect) colors.jadeSoft else colors.amberSoft)
                        .padding(14.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        if (picked.isCorrect) "Nice ear!" else "Good catch — listen again:",
                        color = if (picked.isCorrect) colors.jade else colors.amber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(drill.tip, color = colors.text, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }

        if (picked != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.jade)
                    .clickable {
                        if (index + 1 >= drills.size) finished = true
                        else index += 1
                    }
                    .heightIn(min = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (index + 1 >= drills.size) "Finish Sound Lab →" else "Next drill →",
                    color = colors.inkOnAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
