package app.jadepass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ChatEpisode
import app.jadepass.data.CityLine
import app.jadepass.data.ContentRegistry
import app.jadepass.data.RailStation
import app.jadepass.data.ScriptProfile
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
    val script = state.display.script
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
            val mandoLens = state.primaryTrack == StudyTrack.MANDO
            RailStation(
                "01", "ep_01",
                if (mandoLens) "HK Café (Mandarin lens)" else "Cha Chaan Teng",
                zhLabel = ep01ZhLabel(state.primaryTrack, ScriptProfile.HK_TRAD),
                meta = if (isDone) "Stop 01 · Done ✓ · Replay 15s order" else "Stop 01 · First 15s order",
                isDone = isDone, isActive = !isDone,
                zhLabelReading = if (mandoLens) "bīng níngméngchá" else "caa4 caan1 teng1",
                zhLabelSc = ep01ZhLabel(state.primaryTrack, ScriptProfile.CN_SIMP)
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
                zhLabelReading = ep?.zhLabelReading,
                zhLabelTw = ep?.zhLabelTw,
                zhLabelSc = ep?.zhLabelSc
            )
        }
    }

    val lineChatEpisodes = activeLine.episodeIds.mapNotNull { ContentRegistry.allEpisodesById[it] }
    val nextEpisode = lineChatEpisodes.firstOrNull { it.episodeId !in doneIds }
        ?: lineChatEpisodes.lastOrNull()
        ?: SeedContent.episodes.first()
    val allLineDone = lineChatEpisodes.isNotEmpty() && lineChatEpisodes.all { it.episodeId in doneIds }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Content width excludes the 20.dp horizontal screen padding: stack below 360.dp content width
        // (i.e. 360dp phones) or at 1.3x+ font scale; 411dp / 1.0 keeps the rc10 inline header.
        val compact = fontScale >= 1.3f || maxWidth - 40.dp < 360.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = if (compact) 6.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 14.dp)
        ) {
            HomeHeader(
                compact = compact,
                lineNumber = activeLine.lineNumber,
                cityEn = activeLine.cityEn,
                trackLabel = trackLabel,
                stampCount = stampCount,
                totalStamps = totalStamps,
                onOpenTracks = onOpenTracks,
                onOpenPass = onOpenPass,
                onOpenAa = onOpenAa
            )

            // On compact/XL layouts the primary CTA sits immediately under the header so it stays above the fold.
            if (compact) {
                ContinueEpisodeCta(
                    episode = nextEpisode,
                    allLineDone = allLineDone,
                    readingFontSp = state.display.readingFontSp,
                    script = script,
                    onOpenEpisode = onOpenEpisode
                )
            }

            // Metro Line Strip (shown when 2+ lines are active; wraps so no city chip is clipped)
            if (lines.size > 1) {
                MetroLineStrip(
                    lines = lines,
                    activeLineId = activeLine.lineId,
                    doneIds = doneIds,
                    hasOnboarded = state.hasOnboarded,
                    onSelectLine = onSelectLine
                )
            }

            // Anti-Guilt Weekly Rhythm Card
            WeeklyRhythmCard(
                done = lineDoneCount,
                goal = activeLine.episodeIds.size,
                cityEn = activeLine.cityEn,
                dueCount = state.dueCardKeys.size,
                savedCount = state.savedWordUids.size
            )

            if (!compact) {
                ContinueEpisodeCta(
                    episode = nextEpisode,
                    allLineDone = allLineDone,
                    readingFontSp = state.display.readingFontSp,
                    script = script,
                    onOpenEpisode = onOpenEpisode
                )
            }

            // Quick Lab Row (3 columns normally; 2-column wrap at large font scale so no card is clipped)
            QuickLabSection(
                soundLabCompleted = state.soundLabCompleted,
                toneDuelPasses = state.toneDuelPasses,
                primaryTrack = state.primaryTrack,
                fontScale = fontScale,
                onOpenSoundLab = onOpenSoundLab,
                onOpenToneDuel = onOpenToneDuel,
                onOpenCompanion = onOpenCompanion
            )

            // Dynamic Per-Station Transit Rail
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Route stations", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 6.dp))
                stations.forEachIndexed { idx, station ->
                    StationRailRow(
                        station = station,
                        readingFontSp = state.display.readingFontSp,
                        script = script,
                        isFirst = idx == 0,
                        isLast = idx == stations.lastIndex,
                        onClick = {
                            when {
                                station.isLocked -> onLockedTap(lockedEpisodeMessage(station.num))
                                station.episodeId == "ep_01" -> onReplayEp1()
                                else -> onOpenEpisode(station.episodeId)
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Home header. Normal scale (411dp / 1.0): rc10 inline layout (line label + track chip beside brand, Pass + Aa on the right).
 * Compact (360dp or 1.3x+ font scale): stacked rows so `玉通` stays atomic, the line label wraps cleanly and the
 * single track chip gets a full-width 48dp row.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeHeader(
    compact: Boolean,
    lineNumber: Int,
    cityEn: String,
    trackLabel: String,
    stampCount: Int,
    totalStamps: Int,
    onOpenTracks: () -> Unit,
    onOpenPass: () -> Unit,
    onOpenAa: () -> Unit
) {
    val colors = LocalJadePassColors.current
    if (compact) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "JadePass",
                        color = colors.text,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        "玉通",
                        color = colors.muted,
                        fontSize = 15.sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .align(Alignment.Bottom)
                            .padding(bottom = 2.dp)
                    )
                }
                HomeAaButton(onOpenAa = onOpenAa)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Line $lineNumber · $cityEn",
                    color = colors.muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
                HomePassChip(stampCount = stampCount, totalStamps = totalStamps, onOpenPass = onOpenPass)
            }
            TrackPickerChip(
                label = trackLabel,
                onClick = onOpenTracks,
                fontSize = 12.sp,
                horizontalPadding = 14.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Line $lineNumber · $cityEn",
                        color = colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    TrackPickerChip(
                        label = trackLabel,
                        onClick = onOpenTracks,
                        fontSize = 11.sp,
                        horizontalPadding = 10.dp,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .widthIn(min = 96.dp)
                    )
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("JadePass", color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Text("玉通", color = colors.muted, fontSize = 15.sp, modifier = Modifier.padding(bottom = 2.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                HomePassChip(stampCount = stampCount, totalStamps = totalStamps, onOpenPass = onOpenPass)
                HomeAaButton(onOpenAa = onOpenAa)
            }
        }
    }
}

@Composable
private fun HomePassChip(stampCount: Int, totalStamps: Int, onOpenPass: () -> Unit) {
    val colors = LocalJadePassColors.current
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
            .semantics { contentDescription = "Passport stamps, $stampCount of $totalStamps, backup and credits" }
            .clickable(onClick = onOpenPass)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Pass $stampCount/$totalStamps", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HomeAaButton(onOpenAa: () -> Unit) {
    val colors = LocalJadePassColors.current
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

/** Track picker pill: single-line label (never split mid-word), >=48dp touch height, intrinsic or full-width. */
@Composable
private fun TrackPickerChip(
    label: String,
    onClick: () -> Unit,
    fontSize: TextUnit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalJadePassColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(colors.surface2)
            .clickable(onClickLabel = "Change primary track", onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = colors.text,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetroLineStrip(
    lines: List<CityLine>,
    activeLineId: String,
    doneIds: Set<String>,
    hasOnboarded: Boolean,
    onSelectLine: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        lines.forEach { line ->
            val selected = line.lineId == activeLineId
            val done = line.episodeIds.count { (it == "ep_01" && hasOnboarded) || it in doneIds }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) colors.jadeSoft else colors.surface)
                    .border(1.dp, if (selected) colors.jade else colors.border, RoundedCornerShape(999.dp))
                    .selectable(selected = selected, role = Role.Tab) { onSelectLine(line.lineId) }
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

@Composable
private fun ContinueEpisodeCta(
    episode: ChatEpisode,
    allLineDone: Boolean,
    readingFontSp: Float,
    script: ScriptProfile,
    onOpenEpisode: (String) -> Unit
) {
    val colors = LocalJadePassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.jadeSoft)
            .border(1.dp, colors.jade, RoundedCornerShape(18.dp))
            .clickable { onOpenEpisode(episode.episodeId) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                if (allLineDone) "Replay Episode ${episode.num}" else "Continue Episode ${episode.num}",
                color = colors.jade,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text("${episode.title}  ${episode.resolveZhLabel(script)}", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            episode.zhLabelReading?.let { reading ->
                Text(
                    reading,
                    color = colors.muted,
                    fontSize = readingFontSp.sp,
                    lineHeight = (readingFontSp * 1.25f).sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text("${episode.stampLabel} · 2-turn live chat", color = colors.muted, fontSize = 12.sp)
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
}

@Composable
private fun WeeklyRhythmCard(
    done: Int,
    goal: Int,
    cityEn: String,
    dueCount: Int,
    savedCount: Int
) {
    val colors = LocalJadePassColors.current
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
        WeeklyRhythmRing(done = done, goal = goal, lineLabel = cityEn)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("$done of $goal stops · $cityEn", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            val dueSuffix = if (dueCount > 0) "$dueCount due" else "All reviews caught up"
            val savedSuffix = if (savedCount > 0) " · $savedCount saved" else ""
            Text("$dueSuffix$savedSuffix", color = colors.muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun QuickLabSection(
    soundLabCompleted: Boolean,
    toneDuelPasses: Int,
    primaryTrack: StudyTrack,
    fontScale: Float,
    onOpenSoundLab: () -> Unit,
    onOpenToneDuel: () -> Unit,
    onOpenCompanion: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val soundLabel = if (soundLabCompleted) "Sound ✓" else "Sound Lab"
    val soundBorder = if (soundLabCompleted) colors.amber else colors.border
    val toneLabel = if (primaryTrack == StudyTrack.MANDO) "4 Tones" else "6 Tones"
    val toneBorder = if (toneDuelPasses > 0) colors.jade else colors.border
    if (fontScale >= 1.3f) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickLabCard(
                    label = soundLabel,
                    title = "Ear Drills",
                    labelColor = colors.amber,
                    borderColor = soundBorder,
                    onClick = onOpenSoundLab,
                    modifier = Modifier.weight(1f)
                )
                QuickLabCard(
                    label = toneLabel,
                    title = "Tone Duel",
                    labelColor = colors.jade,
                    borderColor = toneBorder,
                    onClick = onOpenToneDuel,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                QuickLabCard(
                    label = "Pass",
                    title = "Companion",
                    labelColor = colors.amber,
                    borderColor = colors.border,
                    onClick = onOpenCompanion,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickLabCard(
                label = soundLabel,
                title = "Ear Drills",
                labelColor = colors.amber,
                borderColor = soundBorder,
                onClick = onOpenSoundLab,
                modifier = Modifier.weight(1f)
            )
            QuickLabCard(
                label = toneLabel,
                title = "Tone Duel",
                labelColor = colors.jade,
                borderColor = toneBorder,
                onClick = onOpenToneDuel,
                modifier = Modifier.weight(1f)
            )
            QuickLabCard(
                label = "Pass",
                title = "Companion",
                labelColor = colors.amber,
                borderColor = colors.border,
                onClick = onOpenCompanion,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickLabCard(
    label: String,
    title: String,
    labelColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(label, color = labelColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(title, color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
    script: ScriptProfile,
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
            .heightIn(min = 48.dp)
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
                    station.resolveZhLabel(script),
                    color = if (station.isLocked) colors.disabled else colors.muted,
                    fontSize = 12.sp
                )
            }
            if (!isLast) HorizontalDivider(color = colors.border)
        }
    }
}

/**
 * Script-resolved Chinese label for the ep_01 onboarding stop. Kept top-level and pure
 * so all three script profiles (and both track lenses) can be unit-tested.
 */
internal fun ep01ZhLabel(primaryTrack: StudyTrack, script: ScriptProfile): String {
    val mandoLens = primaryTrack == StudyTrack.MANDO
    return when (script) {
        ScriptProfile.HK_TRAD, ScriptProfile.TW_TRAD -> if (mandoLens) "冰檸檬茶" else "茶餐廳"
        ScriptProfile.CN_SIMP -> if (mandoLens) "冰柠檬茶" else "茶餐厅"
    }
}

/**
 * Locked-station message with zero-padded episode numbers and a safe fallback when
 * the station number is not numeric. Kept top-level so it can be unit-tested.
 */
internal fun lockedEpisodeMessage(stationNum: String): String {
    val numeric = stationNum.toIntOrNull()
    return if (numeric != null && numeric > 1) {
        val current = numeric.toString().padStart(2, '0')
        val previous = (numeric - 1).toString().padStart(2, '0')
        "Complete Ep. $previous first to unlock Ep. $current"
    } else {
        val displayNum = if (numeric != null) numeric.toString().padStart(2, '0') else stationNum
        "Complete the previous episode first to unlock Ep. $displayNum"
    }
}
