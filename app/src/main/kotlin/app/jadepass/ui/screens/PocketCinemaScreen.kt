package app.jadepass.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ContentRegistry
import app.jadepass.data.DisplaySettings
import app.jadepass.data.PlaybackEndedEvent
import app.jadepass.data.PocketStory
import app.jadepass.data.StoryLevel
import app.jadepass.data.StudyTrack
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.RubySentenceFlow
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import kotlinx.coroutines.flow.SharedFlow

/**
 * Pocket Cinema Shelf (inside main bottom nav):
 * - Level filter (All | L1 | L2 | L3) + City filter (when multiple lines are active)
 * - Entry card to X-Ray Character Lab
 * - Teen/adult-friendly pre-segmented graded micro-stories
 */
@Composable
fun PocketCinemaShelfScreen(
    state: JadePassUiState,
    onOpenAa: () -> Unit,
    onOpenStory: (String) -> Unit,
    onOpenXRayLab: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val allStories = ContentRegistry.activeStories
    val activeLines = ContentRegistry.activeLines
    var levelFilter by rememberSaveable { mutableStateOf(StoryLevel.ALL) }
    var cityFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val filtered = allStories.filter { story ->
        (levelFilter == StoryLevel.ALL || story.level == levelFilter) &&
            (cityFilter == null || story.lineId == cityFilter)
    }
    val completedStories = allStories.count { it.storyId in state.completedEpisodeIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Pocket Cinema", color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "$completedStories of ${allStories.size} stories read · tap any word",
                    color = colors.muted,
                    fontSize = 12.sp
                )
            }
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
                Text("Aa", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // X-Ray Character Lab banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.amberSoft)
                .border(1.dp, colors.amber, RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenXRayLab)
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text("湖", color = colors.amber, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("X-Ray Character Lab", color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Sound families · origin · trace pad", color = colors.muted, fontSize = 12.sp)
                }
            }
            Text("Open →", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        // Difficulty + City filter chips (48dp touch height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StoryLevel.entries.forEach { lvl ->
                val active = levelFilter == lvl
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) colors.jade else colors.surface)
                        .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(999.dp))
                        .selectable(selected = active, role = Role.Tab) { levelFilter = lvl }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        lvl.label,
                        color = if (active) colors.inkOnAccent else colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            if (activeLines.size > 1) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(colors.border)
                )
                activeLines.forEach { line ->
                    val active = cityFilter == line.lineId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) colors.amber else colors.surface)
                            .border(1.dp, if (active) colors.amber else colors.border, RoundedCornerShape(999.dp))
                            .selectable(selected = active, role = Role.Tab) { cityFilter = if (active) null else line.lineId }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            line.cityShort,
                            color = if (active) colors.inkOnAccent else colors.muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("No stories match this filter", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Try clearing the level or city filter.", color = colors.muted, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.jade)
                                .clickable {
                                    levelFilter = StoryLevel.ALL
                                    cityFilter = null
                                }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Clear filters", color = colors.inkOnAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.storyId }) { story ->
                    val isDone = story.storyId in state.completedEpisodeIds
                    StoryShelfCard(story = story, display = state.display, isDone = isDone, onClick = { onOpenStory(story.storyId) })
                }
            }
            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

/** Full city name for a story chip/header (story.cityTag uses short codes such as HK/GZ/BJ/TW). */
private fun storyCityDisplay(story: PocketStory): String = when (story.cityTag) {
    "HK" -> "Hong Kong"
    "GZ" -> "Guangzhou"
    "BJ" -> "Beijing"
    "TW" -> "Taipei"
    "SZ/HK" -> "Hong Kong ↔ Shenzhen"
    "ALL" -> "All cities"
    else -> ContentRegistry.lineById(story.lineId).cityEn
}

/** Speed chip wording shared with the top-bar SpeedChip ("Speed 1.0×" / "Slow 0.75×"). */
private fun storySpeedLabel(speed: Float): String = when {
    speed < 0.9f -> "Slow 0.75×"
    speed > 1.1f -> "Fast 1.25×"
    else -> "Speed 1.0×"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryShelfCard(
    story: PocketStory,
    display: DisplaySettings,
    isDone: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(1.dp, if (isDone) colors.jade else colors.border, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    story.level.label,
                    color = colors.jade,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.jadeSoft)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    storyCityDisplay(story),
                    color = colors.amber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.amberSoft)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    story.genre,
                    color = colors.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.surface2)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                if (isDone) "Read ✓" else "${story.readTimeMin} min",
                color = if (isDone) colors.jade else colors.muted,
                fontSize = 12.sp,
                fontWeight = if (isDone) FontWeight.SemiBold else FontWeight.Normal
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(story.titleEn, color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("${story.resolveTitleZh(display.script)}  ·  ${story.setting}", color = colors.muted, fontSize = 12.sp)
            story.titleReading?.let { reading ->
                Text(
                    reading,
                    color = colors.muted,
                    fontSize = display.readingFontSp.sp,
                    lineHeight = (display.readingFontSp * 1.25f).sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
        Text(
            story.hook,
            color = colors.muted,
            fontSize = display.translationFontSp.sp,
            lineHeight = (display.translationFontSp * 1.35f).sp
        )
    }
}

/**
 * Full-screen Pocket Cinema Reader:
 * - Combined sticky two-row dock (Play All queue + Cantonese | Mandarin | Bridge Switchboard, 48dp each)
 * - Token-guarded PlaybackEndedEvent auto-advancement so manual taps never double-advance Play All
 * - Tap paragraph = play at selected speed; hold paragraph = 0.75× slow replay
 * - Tap word = gloss sheet (dictionary.db + SeedContent X-Ray)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StoryReaderScreen(
    story: PocketStory,
    state: JadePassUiState,
    playbackEndedEvents: SharedFlow<PlaybackEndedEvent>,
    onBack: () -> Unit,
    onOpenAa: () -> Unit,
    onWordTap: (String) -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String, speed: Float, clipId: String?) -> Long,
    onStopAudio: () -> Unit = {},
    onSetPeekLens: (StudyTrack) -> Unit,
    onMarkComplete: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val haptics = LocalHapticFeedback.current
    val isMandoLens = state.peekLens == StudyTrack.MANDO
    val isBridgeLens = state.peekLens == StudyTrack.BRIDGE
    val isDone = story.storyId in state.completedEpisodeIds

    val mandoLangTag = if (story.lineId == "line_tw" || story.cityTag == "TW") "zh-TW" else "zh-CN"
    var speed by rememberSaveable { mutableFloatStateOf(1.0f) }
    var showEnglish by rememberSaveable { mutableStateOf(true) }
    var playAllActive by remember(story.storyId) { mutableStateOf(false) }
    var playAllIndex by remember(story.storyId) { mutableIntStateOf(0) }
    var activeQueueToken by remember(story.storyId) { mutableLongStateOf(0L) }

    val latestIsMando by rememberUpdatedState(isMandoLens)
    val latestSpeed by rememberUpdatedState(speed)
    val latestStory by rememberUpdatedState(story)
    val latestOnPlayAudio by rememberUpdatedState(onPlayAudio)

    fun playParagraphAt(idx: Int): Long {
        val para = latestStory.paragraphs[idx]
        val ttsText = if (latestIsMando) para.mandoTts else para.cantoTts
        val langTag = if (latestIsMando) mandoLangTag else "zh-HK"
        val clipId = if (latestIsMando) para.mandoClipId else para.cantoClipId
        return latestOnPlayAudio(para.paragraphId, ttsText, langTag, latestSpeed, clipId)
    }

    LaunchedEffect(playbackEndedEvents, story.storyId) {
        playbackEndedEvents.collect { ev ->
            if (!playAllActive || ev.token != activeQueueToken) return@collect
            val nextIdx = playAllIndex + 1
            if (nextIdx < latestStory.paragraphs.size) {
                playAllIndex = nextIdx
                activeQueueToken = playParagraphAt(nextIdx)
            } else {
                playAllActive = false
                playAllIndex = 0
                activeQueueToken = 0L
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Reader top bar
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
                    .clickable {
                        playAllActive = false
                        activeQueueToken = 0L
                        onBack()
                    }
                    .semantics { contentDescription = "Back" },
                contentAlignment = Alignment.Center
            ) {
                Text("←", color = colors.muted, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    story.titleEn,
                    color = colors.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (story.setting.contains(storyCityDisplay(story)) || story.setting.contains(story.cityTag)) {
                        "${story.level.label} · ${story.setting}"
                    } else {
                        "${story.level.label} · ${storyCityDisplay(story)} · ${story.setting}"
                    },
                    color = colors.muted,
                    fontSize = 11.sp
                )
            }
            // 0.75x / 1.0x / 1.25x speed cycle chip
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (speed != 1.0f) colors.amberSoft else colors.surface)
                    .border(1.dp, if (speed != 1.0f) colors.amber else colors.border, RoundedCornerShape(10.dp))
                    .clickable {
                        speed = when (speed) {
                            0.75f -> 1.0f
                            1.0f -> 1.25f
                            else -> 0.75f
                        }
                    }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    storySpeedLabel(speed),
                    color = if (speed != 1.0f) colors.amber else colors.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
            }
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(story.resolveTitleZh(state.display.script), color = colors.jade, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    story.titleReading?.let { reading ->
                        Text(
                            reading,
                            color = colors.muted,
                            fontSize = state.display.readingFontSp.sp,
                            lineHeight = (state.display.readingFontSp * 1.25f).sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                        .clickable { showEnglish = !showEnglish }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (showEnglish) "Hide translations" else "Show translations",
                        color = colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text(
                "Tap paragraph = play · Hold = slow (0.75×)",
                color = colors.muted,
                fontSize = 11.sp
            )

            story.paragraphs.forEachIndexed { idx, para ->
                val groups = if (isMandoLens) para.mandoGroups else para.cantoGroups
                val ttsText = if (isMandoLens) para.mandoTts else para.cantoTts
                val langTag = if (isMandoLens) mandoLangTag else "zh-HK"
                val clipId = if (isMandoLens) para.mandoClipId else para.cantoClipId
                val isPlaying = state.playingId == para.paragraphId

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(if (isPlaying) 1.5.dp else 1.dp, if (isPlaying) colors.jade else colors.border, RoundedCornerShape(20.dp))
                        .combinedClickable(
                            onClickLabel = "Play paragraph",
                            onLongClickLabel = "Play paragraph slowly",
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                playAllActive = false
                                activeQueueToken = 0L
                                onPlayAudio(para.paragraphId, ttsText, langTag, 0.75f, clipId)
                            },
                            onClick = {
                                playAllActive = false
                                activeQueueToken = 0L
                                playAllIndex = idx
                                onPlayAudio(para.paragraphId, ttsText, langTag, speed, clipId)
                            }
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            para.speaker ?: "Narration",
                            color = colors.muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AudioWaveIcon(isPlaying = isPlaying, color = colors.jade)
                            Text(if (isPlaying) "Playing" else "Listen", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    RubySentenceFlow(
                        groups = groups,
                        display = state.display,
                        selectedEntryUid = state.selectedWordUid,
                        hanziFontSize = 23.sp,
                        onWordTap = onWordTap
                    )

                    if (isBridgeLens) {
                        HorizontalDivider(color = colors.border)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            RubySentenceFlow(
                                groups = para.mandoGroups,
                                display = state.display,
                                selectedEntryUid = state.selectedWordUid,
                                hanziFontSize = 15.sp,
                                readingFontSize = state.display.readingFontSp.sp,
                                onWordTap = onWordTap
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClickLabel = "Play Mandarin audio") {
                                        playAllActive = false
                                        activeQueueToken = 0L
                                        onPlayAudio("${para.paragraphId}_b", para.mandoTts, mandoLangTag, speed, para.mandoClipId)
                                    }
                                    .semantics {
                                        stateDescription = if (state.playingId == "${para.paragraphId}_b") "Playing" else "Not playing"
                                    }
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Play Mandarin", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                AudioWaveIcon(isPlaying = state.playingId == "${para.paragraphId}_b", color = colors.amber)
                            }
                            Text(para.bridgeNote, color = colors.muted, fontSize = state.display.translationFontSp.sp)
                        }
                    }

                    if (showEnglish) {
                        Text(
                            para.english,
                            color = colors.muted,
                            fontSize = state.display.translationFontSp.sp,
                            lineHeight = (state.display.translationFontSp * 1.35f).sp
                        )
                    }
                }
            }

            // Complete story CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDone) colors.jadeSoft else colors.jade)
                    .border(1.dp, colors.jade, RoundedCornerShape(16.dp))
                    .clickable {
                        playAllActive = false
                        activeQueueToken = 0L
                        onMarkComplete(story.storyId)
                        onBack()
                    }
                    .heightIn(min = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isDone) "Completed ✓ · Back to Shelf" else "Mark Story Complete ✓",
                    color = if (isDone) colors.jade else colors.inkOnAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        // Combined sticky two-row dock: Play All bar + non-destructive Switchboard (48dp each)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bg)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalDivider(color = colors.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (playAllActive) colors.jade else colors.surface)
                    .border(1.dp, if (playAllActive) colors.jade else colors.border, RoundedCornerShape(14.dp))
                    .clickable {
                        if (playAllActive) {
                            playAllActive = false
                            activeQueueToken = 0L
                            onStopAudio()
                        } else if (story.paragraphs.isNotEmpty()) {
                            playAllActive = true
                            playAllIndex = 0
                            activeQueueToken = playParagraphAt(0)
                        }
                    }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AudioWaveIcon(
                    isPlaying = playAllActive,
                    color = if (playAllActive) colors.inkOnAccent else colors.jade
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    if (playAllActive) "Stop · Playing ${playAllIndex + 1} of ${story.paragraphs.size}"
                    else "Play All (${story.paragraphs.size} lines · ${storySpeedLabel(speed)})",
                    color = if (playAllActive) colors.inkOnAccent else colors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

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
                            .selectable(selected = active, role = Role.Tab) {
                                playAllActive = false
                                activeQueueToken = 0L
                                onSetPeekLens(lens)
                            }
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
