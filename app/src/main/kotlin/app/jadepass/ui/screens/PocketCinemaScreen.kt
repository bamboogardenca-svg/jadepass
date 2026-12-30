package app.jadepass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.PocketStory
import app.jadepass.data.StoryContent
import app.jadepass.data.StoryLevel
import app.jadepass.data.StudyTrack
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.RubySentenceFlow
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState

/**
 * Pocket Cinema Shelf (inside main bottom nav):
 * - Level filter (All | L1 | L2 | L3)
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
    var levelFilter by rememberSaveable { mutableStateOf(StoryLevel.ALL) }
    val filtered = if (levelFilter == StoryLevel.ALL) {
        StoryContent.stories
    } else {
        StoryContent.stories.filter { it.level == levelFilter }
    }
    val completedStories = StoryContent.stories.count { it.storyId in state.completedEpisodeIds }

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
                    "$completedStories of ${StoryContent.stories.size} stories read · tap any word",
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

        // Level filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoryLevel.entries.forEach { lvl ->
                val active = levelFilter == lvl
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) colors.jade else colors.surface)
                        .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(999.dp))
                        .clickable { levelFilter = lvl }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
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
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.storyId }) { story ->
                val isDone = story.storyId in state.completedEpisodeIds
                StoryShelfCard(story = story, isDone = isDone, onClick = { onOpenStory(story.storyId) })
            }
            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun StoryShelfCard(
    story: PocketStory,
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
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
            Text("${story.titleZh}  ·  ${story.setting}", color = colors.muted, fontSize = 12.sp)
        }
        Text(story.hook, color = colors.muted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

/**
 * Full-screen Pocket Cinema Reader:
 * - 0.75× / 1.0× / 1.25× synced sentence playback
 * - Tap-to-gloss word bottom sheets (dictionary.db + SeedContent X-Ray)
 * - Optional English translation toggle for clean immersion
 * - Bottom non-destructive Canto | Mando | Bridge peek lens
 */
@Composable
fun StoryReaderScreen(
    story: PocketStory,
    state: JadePassUiState,
    onBack: () -> Unit,
    onOpenAa: () -> Unit,
    onWordTap: (String) -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String, speed: Float) -> Unit,
    onSetPeekLens: (StudyTrack) -> Unit,
    onMarkComplete: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val isMandoLens = state.peekLens == StudyTrack.MANDO
    val isBridgeLens = state.peekLens == StudyTrack.BRIDGE
    val isDone = story.storyId in state.completedEpisodeIds

    var speed by rememberSaveable { mutableFloatStateOf(1.0f) }
    var showEnglish by rememberSaveable { mutableStateOf(true) }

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
                    .clickable(onClick = onBack)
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
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text("${story.level.label} · ${story.setting}", color = colors.muted, fontSize = 11.sp)
            }
            // 0.75x / 1.0x / 1.25x speed cycle chip
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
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
                    if (speed == 1.0f) "1.0×" else "${speed}×",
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
                Text(story.titleZh, color = colors.jade, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(
                    if (showEnglish) "Hide EN" else "Show EN",
                    color = colors.muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                        .clickable { showEnglish = !showEnglish }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            story.paragraphs.forEach { para ->
                val groups = if (isMandoLens) para.mandoGroups else para.cantoGroups
                val ttsText = if (isMandoLens) para.mandoTts else para.cantoTts
                val langTag = if (isMandoLens) "zh-CN" else "zh-HK"
                val isPlaying = state.playingId == para.paragraphId

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.dp, if (isPlaying) colors.jade else colors.border, RoundedCornerShape(20.dp))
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
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onPlayAudio(para.paragraphId, ttsText, langTag, speed) }
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AudioWaveIcon(isPlaying = isPlaying, color = colors.jade)
                            Text("Listen", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(para.mandoTts, color = colors.amber, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    "Mando ▸",
                                    color = colors.amber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable {
                                        onPlayAudio("${para.paragraphId}_b", para.mandoTts, "zh-CN", speed)
                                    }
                                )
                            }
                            Text(para.bridgeNote, color = colors.muted, fontSize = 12.sp)
                        }
                    }

                    if (showEnglish) {
                        Text(para.english, color = colors.muted, fontSize = 13.sp, lineHeight = 18.sp)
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

        // Bottom thumb-zone non-destructive Switchboard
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
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(StudyTrack.CANTO to "Canto", StudyTrack.MANDO to "Mando", StudyTrack.BRIDGE to "Bridge").forEach { (lens, label) ->
                    val active = state.peekLens == lens
                    val activeColor = if (lens == StudyTrack.BRIDGE) colors.amber else colors.jade
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) activeColor else Color.Transparent)
                            .clickable { onSetPeekLens(lens) }
                            .heightIn(min = 40.dp),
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
