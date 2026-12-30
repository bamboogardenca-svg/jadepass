package app.jadepass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.RailStation
import app.jadepass.data.SeedContent
import app.jadepass.data.StudyTrack
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState

@Composable
fun RailHomeScreen(
    state: JadePassUiState,
    onOpenTracks: () -> Unit,
    onOpenAa: () -> Unit,
    onOpenPass: () -> Unit,
    onOpenSoundLab: () -> Unit,
    onOpenToneDuel: () -> Unit = {},
    onOpenCompanion: () -> Unit = {},
    onReplayEp1: () -> Unit,
    onOpenEpisode: (String) -> Unit,
    onLockedTap: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val trackLabel = when (state.primaryTrack) {
        StudyTrack.MANDO -> "Putonghua ▾"
        StudyTrack.BRIDGE -> "Bridge ▾"
        StudyTrack.CANTO -> "Cantonese ▾"
    }

    val doneIds = state.completedEpisodeIds
    val ep1Done = state.hasOnboarded || "ep_01" in doneIds
    val ep2Done = "ep_02" in doneIds
    val ep3Done = "ep_03" in doneIds
    val ep4Done = "ep_04" in doneIds
    val ep5Done = "ep_05" in doneIds

    val unlockedCount = listOf(ep1Done, ep2Done, ep3Done, ep4Done, ep5Done).count { it }
    val weeklyDone = unlockedCount.coerceIn(0, 5)
    val stampCount = state.stamps().count { it.unlocked }

    // Sequential unlock across Line 1 (Ep. 01 & 02 always reachable)
    val stations = listOf(
        RailStation(
            "01", "ep_01",
            if (state.primaryTrack == StudyTrack.MANDO) "Taipei / Shanghai Café" else "Cha Chaan Teng",
            if (state.primaryTrack == StudyTrack.MANDO) "冰柠檬茶" else "茶餐廳",
            if (ep1Done) "Ep. 1 · Done ✓ · Replay 15s order" else "Ep. 1 · First 15s order",
            isDone = ep1Done, isActive = !ep1Done
        ),
        RailStation(
            "02", "ep_02", "Texting a Friend", "約朋友出街",
            if (ep2Done) "Ep. 2 · Done ✓ · Replay" else "Ep. 2 · 2-turn chat · 2 min",
            isDone = ep2Done, isActive = ep1Done && !ep2Done
        ),
        RailStation(
            "03", "ep_03", "Wrong Drink Order", "落錯單",
            when {
                ep3Done -> "Ep. 3 · Done ✓ · Replay"
                ep2Done -> "Ep. 3 · Changed tones (變調)"
                else -> "Ep. 3 · Complete Ep. 2 to unlock"
            },
            isDone = ep3Done, isActive = ep2Done && !ep3Done, isLocked = !ep2Done
        ),
        RailStation(
            "04", "ep_04", "Temple St. Night Walk", "廟街夜市",
            when {
                ep4Done -> "Ep. 4 · Done ✓ · Replay"
                ep3Done -> "Ep. 4 · False friends & markets"
                else -> "Ep. 4 · Complete Ep. 3 to unlock"
            },
            isDone = ep4Done, isActive = ep3Done && !ep4Done, isLocked = !ep3Done
        ),
        RailStation(
            "05", "ep_05", "Splitting the Bill", "埋單 AA 制",
            when {
                ep5Done -> "Ep. 5 · Done ✓ · Line 1 Complete"
                ep4Done -> "Ep. 5 · 唔該 vs 多謝 finale"
                else -> "Ep. 5 · Complete Ep. 4 to unlock"
            },
            isDone = ep5Done, isActive = ep4Done && !ep5Done, isLocked = !ep4Done
        )
    )

    val nextEpisode = SeedContent.episodes.firstOrNull { it.episodeId !in doneIds }
        ?: SeedContent.episodes.last()
    val allLine1Done = SeedContent.episodes.all { it.episodeId in doneIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Line 1", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.surface2)
                            .clickable(onClickLabel = "Change primary track", onClick = onOpenTracks)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(trackLabel, color = colors.text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("JadePass", color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Text("玉通", color = colors.muted, fontSize = 15.sp, modifier = Modifier.padding(bottom = 2.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenPass)
                        .padding(horizontal = 10.dp)
                        .semantics { contentDescription = "Passport stamps, backup and credits" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("玉 $stampCount/5", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
        }

        // Anti-Guilt Weekly Rhythm Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            WeeklyRhythmRing(done = weeklyDone, goal = 5)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("$unlockedCount of 5 episodes · calm pace", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                val dueSuffix = if (state.dueCardKeys.isNotEmpty()) "${state.dueCardKeys.size} due" else "All reviews caught up"
                val savedSuffix = if (state.savedWordUids.isNotEmpty()) " · ${state.savedWordUids.size} saved" else ""
                Text("$dueSuffix$savedSuffix", color = colors.muted, fontSize = 12.sp)
            }
        }

        // Primary Continue CTA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.jadeSoft)
                .border(1.dp, colors.jade, RoundedCornerShape(18.dp))
                .clickable { onOpenEpisode(nextEpisode.episodeId) }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    if (allLine1Done) "Replay Episode ${nextEpisode.num}" else "Continue Episode ${nextEpisode.num}",
                    color = colors.jade,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text("${nextEpisode.title}  ${nextEpisode.zhLabel}", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("${nextEpisode.stampLabel} · 2-turn live chat", color = colors.muted, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.jade),
                contentAlignment = Alignment.Center
            ) {
                Text("→", color = colors.inkOnAccent, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Quick Lab Row: Sound Lab + Live Tone Duel (Wave 4) + Jade Companion (Wave 5a)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, if (state.soundLabCompleted) colors.amber else colors.border, RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenSoundLab)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(if (state.soundLabCompleted) "Sound ✓" else "Sound Lab", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Ear Drills", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, if (state.toneDuelPasses > 0) colors.jade else colors.border, RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenToneDuel)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(if (state.primaryTrack == StudyTrack.MANDO) "4 Tones" else "6 Tones", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Tone Duel", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenCompanion)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("Pass", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Companion", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Dynamic Per-Station Transit Rail
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Route stations", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 6.dp))
            stations.forEachIndexed { idx, station ->
                StationRailRow(
                    station = station,
                    isFirst = idx == 0,
                    isLast = idx == stations.lastIndex,
                    onClick = {
                        when {
                            station.isLocked -> onLockedTap("Complete Ep. ${station.num.toInt() - 1} first to unlock Ep. ${station.num}")
                            station.episodeId == "ep_01" -> onReplayEp1()
                            else -> onOpenEpisode(station.episodeId)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WeeklyRhythmRing(done: Int, goal: Int) {
    val colors = LocalJadePassColors.current
    val sweep = (done.toFloat() / goal.toFloat()).coerceIn(0f, 1f) * 360f
    Box(
        modifier = Modifier
            .size(50.dp)
            .semantics { contentDescription = "$done of $goal episodes completed on Line 1" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            drawArc(colors.surface2, 0f, 360f, useCenter = false, style = stroke)
            drawArc(colors.jade, -90f, sweep, useCenter = false, style = stroke)
        }
        Text("$done/$goal", color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StationRailRow(
    station: RailStation,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val upperColor = if (station.isDone || station.isActive) colors.jade else colors.border
    val lowerColor = if (station.isDone) colors.jade else colors.border
    val stateDesc = when {
        station.isDone -> "Completed"
        station.isActive -> "Current episode"
        else -> "Locked"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick)
            .semantics { stateDescription = stateDesc },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .width(40.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (isFirst) Color.Transparent else upperColor)
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            station.isDone -> colors.jade
                            station.isActive -> colors.surface
                            else -> colors.bg
                        }
                    )
                    .border(
                        2.dp,
                        if (station.isDone || station.isActive) colors.jade else colors.border,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (station.isDone) "✓" else station.num,
                    color = when {
                        station.isDone -> colors.inkOnAccent
                        station.isActive -> colors.jade
                        else -> colors.disabled
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (isLast) Color.Transparent else lowerColor)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        station.title,
                        color = if (station.isLocked) colors.disabled else colors.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2
                    )
                    Text(
                        station.meta,
                        color = if (station.isActive) colors.jade else colors.muted,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    station.zhLabel,
                    color = if (station.isLocked) colors.disabled else colors.muted,
                    fontSize = 12.sp
                )
            }
            if (!isLast) HorizontalDivider(color = colors.border)
        }
    }
}
