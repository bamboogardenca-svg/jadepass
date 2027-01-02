package app.jadepass.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.BridgePreview
import app.jadepass.data.ChatEpisode
import app.jadepass.data.ChatHistoryItem
import app.jadepass.data.ChatLessonData
import app.jadepass.data.ChatReplyOption
import app.jadepass.data.ContentRegistry
import app.jadepass.data.DidYouKnowPill
import app.jadepass.data.StudyTrack
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.RubySentenceFlow
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState

/**
 * Full-screen 2-turn WhatsApp-style branching chat with:
 * - gentle inline hint on wrong picks (never pollutes the thread)
 * - typing indicator beat between Turn 1 & Turn 2
 * - guarded 400ms auto-play for incoming turns (VM deduplicates across rotation)
 * - inline "Did You Know?" curiosity card + City Line Complete banner at turn 3
 * - persistent-until-used gesture hint + CustomAccessibilityActions for TalkBack
 * - non-destructive bottom thumb-zone Switchboard (peekLens != primaryTrack!)
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun LessonChatScreen(
    state: JadePassUiState,
    onBack: () -> Unit,
    onToggleSlow: () -> Unit,
    onOpenAa: () -> Unit,
    onWordTap: (String) -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String, clipId: String?, speakerId: String?) -> Unit,
    onPlaySlow: (id: String, text: String, langTag: String, clipId: String?, speakerId: String?) -> Unit = onPlayAudio,
    onMaybeAutoPlayIncomingTurn: (turnKey: String, id: String, text: String, langTag: String, clipId: String?, speakerId: String?) -> Unit = { _, _, _, _, _, _ -> },
    onDictLongPress: () -> Unit = {},
    onSlowLongPress: () -> Unit = {},
    onChooseReply: (String) -> Unit,
    onResetChat: () -> Unit,
    onSetPeekLens: (StudyTrack) -> Unit,
    onNextEpisode: (String) -> Unit,
    onGoReview: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val haptics = LocalHapticFeedback.current
    val episodeList = ContentRegistry.activeEpisodes
    val episode = ContentRegistry.allEpisodesById[state.activeEpisodeId] ?: episodeList.first()
    val episodeIdx = episodeList.indexOfFirst { it.episodeId == episode.episodeId }
    val nextEpisode = if (episodeIdx >= 0) episodeList.getOrNull(episodeIdx + 1) else null
    val currentLine = ContentRegistry.lineById(episode.lineId)
    val lineCompleted = state.chatTurn == 3 && (nextEpisode == null || nextEpisode.lineId != episode.lineId)

    val isMandoLens = state.peekLens == StudyTrack.MANDO
    val isBridgeLens = state.peekLens == StudyTrack.BRIDGE
    val data = if (isMandoLens) episode.mando else episode.canto
    val t1Speaker = data.turn1SpeakerId ?: episode.speakerId
    val t2Speaker = data.turn2SpeakerId ?: episode.speakerId
    val progress = when (state.chatTurn) { 1 -> 0.35f; 2 -> 0.72f; else -> 1.0f }
    val options = when (state.chatTurn) { 1 -> data.turn1Options; 2 -> data.turn2Options; else -> emptyList() }
    val scrollState = rememberScrollState()
    var showEnglish by rememberSaveable { mutableStateOf(true) }
    var showRestartConfirm by rememberSaveable { mutableStateOf(false) }
    val showGestureHint = !state.hasUsedDictLongPress || !state.hasUsedSlowLongPress

    LaunchedEffect(state.chatHistory.size, state.chatTyping, state.chatTurn) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    // Guarded 400ms auto-play for incoming turn 1 / turn 2 (VM tracks lastAutoPlayedTurnKey)
    LaunchedEffect(episode.episodeId, state.chatTurn, state.peekLens, state.display.autoPlayAudio, state.display.quietMode) {
        if (state.chatTurn == 1) {
            onMaybeAutoPlayIncomingTurn(
                "${episode.episodeId}_t1_${state.peekLens}",
                "t1",
                data.turn1Tts,
                data.langTag,
                data.turn1ClipId,
                t1Speaker
            )
        } else if (state.chatTurn == 2) {
            onMaybeAutoPlayIncomingTurn(
                "${episode.episodeId}_t2_${state.peekLens}",
                "t2",
                data.turn2Tts,
                data.langTag,
                data.turn2ClipId,
                t2Speaker
            )
        }
    }

    if (showRestartConfirm) {
        AlertDialog(
            onDismissRequest = { showRestartConfirm = false },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Restart chat?", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = { Text("This clears your replies and replays from Turn 1.", fontSize = 13.sp) },
            confirmButton = {
                TextButton(onClick = {
                    showRestartConfirm = false
                    onResetChat()
                }) {
                    Text("Restart", color = colors.coral, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirm = false }) {
                    Text("Cancel", color = colors.muted)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimal top bar (48dp touch targets)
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

        // Scrollable conversation thread
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(episode.sceneHeader, color = colors.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showEnglish = !showEnglish }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (showEnglish) "Hide translations" else "Show translations",
                        color = colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (state.chatTurn > 1) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showRestartConfirm = true }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Restart",
                            color = colors.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Turn 1 Incoming Bubble
            IncomingMessageBubble(
                senderLabel = when {
                    isMandoLens -> "${episode.senderName} · Mandarin"
                    isBridgeLens -> "${episode.senderName} · Bridge"
                    else -> "${episode.senderName} · Cantonese"
                },
                groups = data.turn1Groups,
                english = if (showEnglish) data.turn1English else "",
                display = state.display,
                selectedEntryUid = state.selectedWordUid,
                isPlaying = state.playingId == "t1",
                onWordTap = { uid ->
                    onDictLongPress()
                    onWordTap(uid)
                },
                onPlay = { onPlayAudio("t1", data.turn1Tts, data.langTag, data.turn1ClipId, t1Speaker) },
                onPlaySlow = {
                    onSlowLongPress()
                    onPlaySlow("t1", data.turn1Tts, data.langTag, data.turn1ClipId, t1Speaker)
                },
                showGestureHint = showGestureHint && state.chatTurn == 1,
                bridge = if (isBridgeLens) data.bridgeTurn1 else null,
                isBridgePlaying = state.playingId == "b1",
                onPlayBridge = { onPlayAudio("b1", data.bridgeTurn1.text, data.bridgeTurn1.langTag, data.bridgeTurn1ClipId, null) },
                onPlayBridgeSlow = {
                    onSlowLongPress()
                    onPlaySlow("b1", data.bridgeTurn1.text, data.bridgeTurn1.langTag, data.bridgeTurn1ClipId, null)
                }
            )

            // Subsequent turns
            var outgoingTurnCount = 0
            state.chatHistory.forEachIndexed { idx, storedItem ->
                if (storedItem.isOutgoing) {
                    val turn = if (outgoingTurnCount == 0) 1 else 2
                    outgoingTurnCount += 1
                    // Re-resolve the chosen reply against the current lens/script so outgoing
                    // bubbles stay consistent with incoming turns after a mid-chat lens switch.
                    val resolvedOption = resolveChatHistoryOption(
                        item = storedItem,
                        turn = turn,
                        episode = episode,
                        targetData = data
                    )
                    val item = if (resolvedOption != null) {
                        storedItem.copy(
                            text = resolvedOption.resolveText(state.display.script),
                            reading = resolvedOption.reading,
                            ttsText = resolvedOption.ttsText,
                            langTag = data.langTag,
                            note = resolvedOption.feedbackOrHint,
                            english = resolvedOption.english
                        )
                    } else {
                        storedItem
                    }
                    val outPlaying = state.playingId == "m_$idx"
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                .background(colors.jadeSoft)
                                .border(if (outPlaying) 1.5.dp else 1.dp, colors.jade, RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                .combinedClickable(
                                    onClickLabel = "Play audio",
                                    onLongClickLabel = "Play slowly",
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onSlowLongPress()
                                        onPlaySlow("m_$idx", item.ttsText, item.langTag, null, null)
                                    },
                                    onClick = { onPlayAudio("m_$idx", item.ttsText, item.langTag, null, null) }
                                )
                                .semantics { stateDescription = if (outPlaying) "Playing" else "Not playing" }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(item.text, color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                AudioWaveIcon(isPlaying = outPlaying, color = colors.jade)
                            }
                            if (item.reading.isNotBlank()) {
                                Text(
                                    item.reading,
                                    color = colors.muted,
                                    fontSize = state.display.readingFontSp.sp,
                                    lineHeight = (state.display.readingFontSp * 1.25f).sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            if (showEnglish && item.english.isNotBlank()) {
                                Text(item.english, color = colors.muted, fontSize = state.display.translationFontSp.sp)
                            }
                            if (item.note.isNotBlank()) {
                                Text(item.note, color = colors.muted, fontSize = state.display.translationFontSp.sp, lineHeight = (state.display.translationFontSp * 1.3f).sp)
                            }
                        }
                    }
                } else {
                    IncomingMessageBubble(
                        senderLabel = episode.senderName,
                        groups = data.turn2Groups,
                        english = if (showEnglish) data.turn2English else "",
                        display = state.display,
                        selectedEntryUid = state.selectedWordUid,
                        isPlaying = state.playingId == "t2",
                        onWordTap = { uid ->
                            onDictLongPress()
                            onWordTap(uid)
                        },
                        onPlay = { onPlayAudio("t2", data.turn2Tts, data.langTag, data.turn2ClipId, t2Speaker) },
                        onPlaySlow = {
                            onSlowLongPress()
                            onPlaySlow("t2", data.turn2Tts, data.langTag, data.turn2ClipId, t2Speaker)
                        },
                        bridge = if (isBridgeLens) data.bridgeTurn2 else null,
                        isBridgePlaying = state.playingId == "b2",
                        onPlayBridge = { onPlayAudio("b2", data.bridgeTurn2.text, data.bridgeTurn2.langTag, data.bridgeTurn2ClipId, null) },
                        onPlayBridgeSlow = {
                            onSlowLongPress()
                            onPlaySlow("b2", data.bridgeTurn2.text, data.bridgeTurn2.langTag, data.bridgeTurn2ClipId, null)
                        }
                    )
                }
            }

            if (state.chatTyping) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("${episode.senderName} is typing…", color = colors.muted, fontSize = 12.sp)
                }
            }

            if (state.chatTurn == 3) {
                episode.didYouKnow?.let { pill ->
                    DidYouKnowCard(pill)
                }

                if (lineCompleted) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.amberSoft)
                            .border(1.dp, colors.amber, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "${currentLine.masterStampGlyph}  ${currentLine.cityEn} Line Complete!",
                            color = colors.amber,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Passport stamp unlocked · ${currentLine.subtitle}",
                            color = colors.muted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.jadeSoft)
                        .border(1.dp, colors.jade, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Episode ${episode.num} complete · ${episode.stampLabel}", color = colors.jade, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    Text(
                        "${state.dueCardKeys.size.coerceAtLeast(0)} card${if (state.dueCardKeys.size == 1) "" else "s"} due in your ${if (state.primaryTrack == StudyTrack.MANDO) "Mandarin" else "Cantonese"} review deck.",
                        color = colors.muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    if (nextEpisode != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.jade)
                                .clickable { onNextEpisode(nextEpisode.episodeId) }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val ctaLabel = if (lineCompleted) {
                                val nextLine = ContentRegistry.lineById(nextEpisode.lineId)
                                "Continue to Line ${nextLine.lineNumber} · ${nextLine.cityEn} (Ep. ${nextEpisode.num}) →"
                            } else {
                                "Continue to Episode ${nextEpisode.num}: ${nextEpisode.title} →"
                            }
                            Text(
                                ctaLabel,
                                color = colors.inkOnAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (nextEpisode != null) colors.surface else colors.jade)
                            .border(
                                1.dp,
                                if (nextEpisode != null) colors.border else Color.Transparent,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(onClick = onGoReview)
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Open Review Deck →",
                            color = if (nextEpisode != null) colors.text else colors.inkOnAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        // Bottom reply dock + thumb-zone non-destructive Switchboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalDivider(color = colors.border)

            AnimatedVisibility(visible = state.chatWrongHint != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.coralSoft)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(state.chatWrongHint.orEmpty(), color = colors.coral, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            if (!state.chatTyping && options.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(16.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onChooseReply(opt.id) }
                                    .heightIn(min = 50.dp)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(opt.resolveText(state.display.script), color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        opt.reading,
                                        color = colors.muted,
                                        fontSize = state.display.readingFontSp.sp,
                                        lineHeight = (state.display.readingFontSp * 1.25f).sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                if (showEnglish) {
                                    Text(opt.english, color = colors.muted, fontSize = state.display.translationFontSp.sp)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .heightIn(min = 50.dp)
                                    .clickable(
                                        role = Role.Button,
                                        onClickLabel = "Play audio"
                                    ) { onPlayAudio("opt_${opt.id}", opt.ttsText, data.langTag, null, null) }
                                    .semantics {
                                        contentDescription = "Play ${opt.english} audio"
                                        role = Role.Button
                                        stateDescription = if (state.playingId == "opt_${opt.id}") "Playing" else "Not playing"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AudioWaveIcon(isPlaying = state.playingId == "opt_${opt.id}", color = colors.jade)
                            }
                        }
                    }
                }
            }

            // Switchboard (strictly ephemeral peekLens, 48dp targets!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .selectableGroup()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(StudyTrack.CANTO to "Cantonese", StudyTrack.MANDO to "Mandarin", StudyTrack.BRIDGE to "Bridge").forEach { (lens, label) ->
                    val active = state.peekLens == lens
                    val activeColor = if (lens == StudyTrack.BRIDGE) colors.amber else colors.jade
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) activeColor else Color.Transparent)
                            .selectable(selected = active, role = Role.Tab) { onSetPeekLens(lens) }
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (active) colors.inkOnAccent else colors.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DidYouKnowCard(pill: DidYouKnowPill) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.amber.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Did you know?",
                color = colors.amber,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                pill.tag,
                color = colors.muted,
                fontSize = 10.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface2)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Text(pill.title, color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(pill.body, color = colors.muted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IncomingMessageBubble(
    senderLabel: String,
    groups: List<app.jadepass.data.WordGroup>,
    english: String = "",
    display: app.jadepass.data.DisplaySettings,
    selectedEntryUid: String?,
    isPlaying: Boolean,
    onWordTap: (String) -> Unit,
    onPlay: () -> Unit,
    onPlaySlow: () -> Unit = onPlay,
    showGestureHint: Boolean = false,
    bridge: BridgePreview?,
    isBridgePlaying: Boolean,
    onPlayBridge: () -> Unit,
    onPlayBridgeSlow: () -> Unit = onPlayBridge
) {
    val colors = LocalJadePassColors.current
    val haptics = LocalHapticFeedback.current
    val bubbleShape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    val firstWordUid = groups.firstOrNull { it.entryUid != null }?.entryUid

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bubbleShape)
            .background(colors.surface)
            .border(
                width = if (isPlaying) 1.5.dp else 1.dp,
                color = if (isPlaying) colors.jade else colors.border,
                shape = bubbleShape
            )
            .combinedClickable(
                onClickLabel = "Play audio",
                onLongClickLabel = "Play slowly",
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPlaySlow()
                },
                onClick = onPlay
            )
            .semantics {
                val actions = mutableListOf(
                    CustomAccessibilityAction("Play slowly") {
                        onPlaySlow()
                        true
                    }
                )
                if (firstWordUid != null) {
                    actions.add(
                        CustomAccessibilityAction("Show gloss") {
                            onWordTap(firstWordUid)
                            true
                        }
                    )
                }
                customActions = actions
                stateDescription = if (isPlaying) "Playing" else "Not playing"
            }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(senderLabel, color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AudioWaveIcon(isPlaying = isPlaying, color = colors.jade)
                if (isPlaying) {
                    Text("Playing", color = colors.jade, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Audio-first: tap word plays line; long-press word opens dictionary gloss
        RubySentenceFlow(
            groups = groups,
            display = display,
            selectedEntryUid = selectedEntryUid,
            wordClickLabel = "Play line audio",
            onWordLongPress = onWordTap,
            onWordTap = { onPlay() }
        )

        if (english.isNotBlank()) {
            Text(
                english,
                color = colors.muted,
                fontSize = display.translationFontSp.sp,
                lineHeight = (display.translationFontSp * 1.35f).sp
            )
        }

        if (showGestureHint) {
            Text(
                "Tap = hear · Hold word = dictionary · Hold bubble = slow",
                color = colors.muted.copy(alpha = 0.85f),
                fontSize = 11.sp
            )
        }

        if (bridge != null) {
            HorizontalDivider(color = colors.border)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isBridgePlaying) colors.amberSoft else Color.Transparent)
                    .combinedClickable(
                        onClickLabel = "Play bridge audio",
                        onLongClickLabel = "Play bridge slowly",
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPlayBridgeSlow()
                        },
                        onClick = onPlayBridge
                    )
                    .semantics { stateDescription = if (isBridgePlaying) "Playing" else "Not playing" }
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(bridge.text, color = colors.amber, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    AudioWaveIcon(isPlaying = isBridgePlaying, color = colors.amber)
                }
                Text(
                    bridge.reading,
                    color = colors.muted,
                    fontSize = display.readingFontSp.sp,
                    lineHeight = (display.readingFontSp * 1.25f).sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    bridge.shiftSummary,
                    color = colors.muted,
                    fontSize = display.translationFontSp.sp,
                    lineHeight = (display.translationFontSp * 1.35f).sp
                )
            }
        }
    }
}

/**
 * Re-resolves a stored outgoing chat-history item against the currently selected lens
 * (Cantonese / Mandarin data) so mid-chat lens switches keep outgoing bubbles consistent
 * with incoming turns. Matching is based on the stored TTS text and language tag; when
 * option ids differ across lenses (e.g. ep_03 / ep_05), a deterministic id-normalized and
 * remaining-position mapping is used. Returns null when no counterpart can be found.
 */
internal fun resolveChatHistoryOption(
    item: ChatHistoryItem,
    turn: Int,
    episode: ChatEpisode,
    targetData: ChatLessonData
): ChatReplyOption? {
    if (!item.isOutgoing) return null
    val lenses = listOf(episode.canto, episode.mando)
    val preferredLenses = lenses.filter { it.langTag == item.langTag } + lenses.filter { it.langTag != item.langTag }
    val sourceData = preferredLenses.firstOrNull { lens ->
        optionsForTurn(lens, turn).any { option -> optionMatchesHistoryItem(option, item) }
    } ?: return null
    val sourceOptions = optionsForTurn(sourceData, turn)
    val sourceIndex = sourceOptions.indexOfFirst { option -> optionMatchesHistoryItem(option, item) }
    if (sourceIndex < 0) return null
    val mappedOptions = mapChatHistoryOptions(sourceOptions, optionsForTurn(targetData, turn))
    return mappedOptions.getOrNull(sourceIndex)
}

private fun optionsForTurn(data: ChatLessonData, turn: Int): List<ChatReplyOption> =
    if (turn == 1) data.turn1Options else data.turn2Options

private fun optionMatchesHistoryItem(option: ChatReplyOption, item: ChatHistoryItem): Boolean =
    option.ttsText == item.ttsText && option.english == item.english ||
        (item.ttsText.isBlank() && option.reading == item.reading && option.english == item.english)

private fun mapChatHistoryOptions(
    source: List<ChatReplyOption>,
    target: List<ChatReplyOption>
): List<ChatReplyOption?> {
    val result = arrayOfNulls<ChatReplyOption>(source.size)
    val usedTargets = BooleanArray(target.size)

    fun assign(matches: (ChatReplyOption, ChatReplyOption) -> Boolean) {
        source.forEachIndexed { sourceIndex, sourceOption ->
            if (result[sourceIndex] != null) return@forEachIndexed
            val targetIndex = target.indices.firstOrNull { index ->
                !usedTargets[index] &&
                    target[index].isCorrect == sourceOption.isCorrect &&
                    matches(sourceOption, target[index])
            }
            if (targetIndex != null) {
                result[sourceIndex] = target[targetIndex]
                usedTargets[targetIndex] = true
            }
        }
    }

    // 1) Exact option id match (also covers same-lens re-resolution).
    assign { sourceOption, targetOption -> sourceOption.id == targetOption.id }
    // 2) Ids that differ only by trailing digits (e.g. "aa" <-> "aa2").
    assign { sourceOption, targetOption ->
        val sourceStem = sourceOption.id.trimEnd { it.isDigit() }
        val targetStem = targetOption.id.trimEnd { it.isDigit() }
        sourceStem.isNotEmpty() && sourceStem == targetStem
    }
    // 3) Remaining same-correctness options by order (e.g. "ok" <-> "sb", "next" <-> "deal").
    assign { _, _ -> true }
    return result.toList()
}
