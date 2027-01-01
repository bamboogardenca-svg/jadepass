package app.jadepass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ContentRegistry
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
    onSelectLine: (String) -> Unit = {},
    onLockedTap: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val fontScale = LocalDensity.current.fontScale
    val trackLabel = when (state.primaryTrack) {
        StudyTrack.MANDO -> "Mandarin ▾"
        StudyTrack.BRIDGE -> "Bridge ▾"
        StudyTrack.CANTO -> "Cantonese ▾"
    }

    val doneIds = state.completedEpisodeIds
    val lines = ContentRegistry.activeLines
    val activeLine = lines.firstOrNull { it.lineId == state.activeLineId } ?: lines.first()
    val lineEpisodes = activeLine.episodeIds.map { epId ->
        val isEp1 = epId == "ep_01"
        val isDone = (isEp1 && state.hasOnboarded) || epId in doneIds
        epId to isDone
    }
    val lineDoneCount = lineEpisodes.count { it.second }
    val stampCount = state.stamps().count { it.unlocked }
    val totalStamps = state.stamps().size.coerceAtLeast(1)

    // Build dynamic stations for the active CityLine
    val stations = activeLine.episodeIds.mapIndexed { idx, epId ->
        val isDone = (epId == "ep_01" && state.hasOnboarded) || epId in doneIds
        val prevDone = if (idx == 0) true else (activeLine.episodeIds[idx - 1] == "ep_01" && state.hasOnboarded) || activeLine.episodeIds[idx - 1] in doneIds
        val isLocked = idx > 1 && !prevDone
        if (epId == "ep_01") {
            RailStation(
                "01", "ep_01",
                if (state.primaryTrack == StudyTrack.MANDO) "HK Café (Mandarin lens)" else "Cha Chaan Teng",
                if (state.primaryTrack == StudyTrack.MANDO) "冰柠檬茶" else "茶餐廳",
                if (isDone) "Stop 01 · Done ✓ · Replay 15s order" else "Stop 01 · First 15s order",
                isDone = isDone, isActive = !isDone,
                zhLabelReading = if (state.primaryTrack == StudyTrack.MANDO) "bīng níngméngchá" else "caa4 caan1 teng1"
            )
        } else {
            val ep = ContentRegistry.allEpisodesById[epId]
            val title = ep?.title ?: epId
            val zh = ep?.zhLabel ?: ""
            val meta = when {
                isDone -> "Ep. ${ep?.num ?: ""} · Done ✓ · Replay"
                !isLocked -> "Ep. ${ep?.num ?: ""} · ${ep?.stampLabel ?: "2-turn chat"}"
                else -> "Ep. ${ep?.num ?: ""} · Complete previous to unlock"
            }
            RailStation(
                ep?.num ?: "0${idx + 1}", epId, title, zh, meta,
                isDone = isDone, isActive = prevDone && !isDone, isLocked = isLocked,
                zhLabelReading = ep?.zhLabelReading
            )
        }
    }

    val lineChatEpisodes = activeLine.episodeIds.mapNotNull { ContentRegistry.allEpisodesById[it] }
    val nextEpisode = lineChatEpisodes.firstOrNull { it.episodeId !in doneIds }
        ?: lineChatEpisodes.lastOrNull()
        ?: SeedContent.episodes.first()
    val allLineDone = lineChatEpisodes.isNotEmpty() && lineChatEpisodes.all { it.episodeId in doneIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header (wraps gracefully at fontScale >= 1.3f)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Line ${activeLine.lineNumber} · ${activeLine.cityEn}", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    if (fontScale < 1.3f) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.surface2)
                                .clickable(onClickLabel = "Change primary track", onClick = onOpenTracks)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(trackLabel, color = colors.text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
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
                        .semantics { contentDescription = "Passport stamps, $stampCount of $totalStamps, backup and credits" }
                        .clickable(onClick = onOpenPass)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Pass $stampCount/$totalStamps", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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

        if (fontScale >= 1.3f) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface2)
                    .clickable(onClickLabel = "Change primary track", onClick = onOpenTracks)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trackLabel, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Metro Line Strip (shown when 2+ lines are active)
        if (lines.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lines.forEach { line ->
                    val selected = line.lineId == activeLine.lineId
                    val done = line.episodeIds.count { (it == "ep_01" && state.hasOnboarded) || it in doneIds }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) colors.jadeSoft else colors.surface)
                            .border(1.dp, if (selected) colors.jade else colors.border, RoundedCornerShape(999.dp))
                            .clickable { onSelectLine(line.lineId) }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${line.cityShort} $done/${line.episodeIds.size}",
                            color = if (selected) colors.jade else colors.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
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
            WeeklyRhythmRing(done = lineDoneCount, goal = activeLine.episodeIds.size, lineLabel = activeLine.cityEn)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("$lineDoneCount of ${activeLine.episodeIds.size} stops · ${activeLine.cityEn}", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                    if (allLineDone) "Replay Episode ${nextEpisode.num}" else "Continue Episode ${nextEpisode.num}",
                    color = colors.jade,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text("${nextEpisode.title}  ${nextEpisode.zhLabel}", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                nextEpisode.zhLabelReading?.let { reading ->
                    Text(
                        reading,
                        color = colors.muted,
                        fontSize = state.display.readingFontSp.sp,
                        lineHeight = (state.display.readingFontSp * 1.25f).sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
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

        // Quick Lab Row (horizontally scrollable at fontScale >= 1.3f so 360dp never clips!)
        val labScrollMod = if (fontScale >= 1.3f) Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()) else Modifier.fillMaxWidth()
        Row(modifier = labScrollMod, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val cardMod = if (fontScale >= 1.3f) Modifier.widthIn(min = 124.dp) else Modifier.weight(1f)
            Column(
                modifier = cardMod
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
                modifier = cardMod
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
                modifier = cardMod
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
                    readingFontSp = state.display.readingFontSp,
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
private fun WeeklyRhythmRing(done: Int, goal: Int, lineLabel: String = "Line 1") {
    val colors = LocalJadePassColors.current
    val sweep = (done.toFloat() / goal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) * 360f
    Box(
        modifier = Modifier
            .size(50.dp)
            .semantics { contentDescription = "$done of $goal episodes completed in $lineLabel" },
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
    readingFontSp: Float,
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
                    station.zhLabelReading?.let { reading ->
                        Text(
                            reading,
                            color = if (station.isLocked) colors.disabled else colors.muted,
                            fontSize = readingFontSp.sp,
                            lineHeight = (readingFontSp * 1.25f).sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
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
