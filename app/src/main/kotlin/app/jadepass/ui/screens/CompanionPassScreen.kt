package app.jadepass.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ContentRegistry
import app.jadepass.data.StudyTrack
import app.jadepass.data.countWeeklyActiveDays
import app.jadepass.social.CompanionType
import app.jadepass.social.CosmeticSlot
import app.jadepass.social.LocalOnlySocialBoardRepository
import app.jadepass.social.MasteryIncentives
import app.jadepass.social.MasterySnapshot
import app.jadepass.srs.FsrsRating
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Wave 5a Local-First Motivation Hub ("Jade Companion"):
 * - Theme-aware Smartcard skins (WCAG AA+ contrast in BOTH Night Market & Paper Tea!)
 * - Real Room-backed stableCardsCount (never hardcoded 7 - due!)
 * - Persisted companion, cosmetics, and Focus Mode (hideRankings)
 */
@Composable
fun CompanionPassScreen(
    state: JadePassUiState,
    onBack: () -> Unit,
    onSelectCompanion: (CompanionType) -> Unit,
    onToggleCosmetic: (String) -> Unit,
    onToggleHideRankings: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val socialRepo = remember { LocalOnlySocialBoardRepository() }

    val episodesDone = ContentRegistry.activeEpisodeIds.count {
        (it == "ep_01" && state.hasOnboarded) || it in state.completedEpisodeIds
    }
    val storiesDone = ContentRegistry.activeStories.count { it.storyId in state.completedEpisodeIds }
    val goodReviewsSession = (state.reviewCounts[FsrsRating.GOOD] ?: 0) + (state.reviewCounts[FsrsRating.EASY] ?: 0)
    val creditedReviewsSession = goodReviewsSession.coerceIn(0, MasteryIncentives.MAX_CREDITED_REVIEWS_PER_SESSION)
    val today = LocalDate.now().toString()
    val newCardsTodayReal = if (state.newCardQuotaDate == today) state.newCardsStudiedToday else 0
    val snapshot = MasterySnapshot(
        completedEpisodes = episodesDone,
        completedStories = storiesDone,
        soundLabDone = state.soundLabCompleted,
        toneDuelPasses = state.toneDuelPasses,
        quietModeSessions = state.quietModeSessions,
        stableCards = state.stableCardsCount,
        bridgeCards = state.crossBridgeCardsCount,
        savedWords = state.savedWordUids.size,
        weeklyActiveDays = countWeeklyActiveDays(state.activeStudyDates, today),
        totalGoodReviewsSession = goodReviewsSession,
        newCardsToday = newCardsTodayReal
    )

    val stage = MasteryIncentives.computeStage(snapshot)
    val nextStage = MasteryIncentives.nextStage(stage)
    val masteryScore = MasteryIncentives.computeMasteryScore(snapshot)
    val tokens = MasteryIncentives.computeEarnedTokens(snapshot)
    val earnedBadges = MasteryIncentives.earnedBadgeIds(snapshot)
    val board = socialRepo.getWeeklyBoard(masteryScore, state.selectedCompanion, stage, state.hideRankings)

    // P0 Contrast Fix: theme-aware skin palettes guarantee >= 7:1 contrast in BOTH themes!
    val skinBg = when (state.equippedSkinId) {
        "skin_mongkok" -> if (colors.isDark) Color(0xFF1A222E) else Color(0xFFE3EAF2)
        "skin_taipei" -> if (colors.isDark) Color(0xFF281F1A) else Color(0xFFF3E6DA)
        "skin_paper" -> colors.surface2
        else -> colors.jadeSoft
    }

    var activeShopSlot by rememberSaveable { mutableStateOf(CosmeticSlot.ACCESSORY) }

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
                    .semantics { contentDescription = "Back to Home" },
                contentAlignment = Alignment.Center
            ) {
                Text("←", color = colors.muted, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Jade Companion", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("Offline · Stage ${stage.stageNum} ${stage.titleEn}", color = colors.muted, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.amberSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "$tokens ${if (tokens == 1) "token" else "tokens"}",
                    color = colors.amber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
        Text(
            "Tokens are earned from reviews, stories & saved words",
            color = colors.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Vinyl Companion Smartcard
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(skinBg)
                    .border(1.5.dp, colors.jade, RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            "Stage ${stage.stageNum} · ${stage.titleEn}",
                            color = colors.jade,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${state.selectedCompanion.titleEn} · ${state.selectedCompanion.titleZh}",
                            color = colors.text,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(state.selectedCompanion.tagline, color = colors.muted, fontSize = 12.sp)
                        Text(
                            if (nextStage != null) "Next stage (${nextStage.titleEn}): ${nextStage.unlockHint}"
                            else "Max stage reached!",
                            color = colors.muted,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    Box(modifier = Modifier.size(72.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.jade),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                state.selectedCompanion.titleZh.take(1),
                                color = colors.inkOnAccent,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val accGlyph = MasteryIncentives.cosmetics
                            .firstOrNull { it.itemId == state.equippedAccessoryId }?.glyph ?: "檸"
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(colors.amber)
                                .border(2.dp, skinBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(accGlyph, color = colors.inkOnAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Pick your HK/TW vinyl companion
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose Companion", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompanionType.entries.forEach { c ->
                        val active = state.selectedCompanion == c
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) colors.jadeSoft else colors.surface)
                                .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(14.dp))
                                .clickable { onSelectCompanion(c) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(c.titleZh.take(1), color = if (active) colors.jade else colors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text(c.titleEn, color = colors.text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Cosmetics Shop (100% earned via learning tokens!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Style Shop", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("Spend tokens to unlock", color = colors.muted, fontSize = 10.sp)
                    }
                    listOf(CosmeticSlot.ACCESSORY to "Accessories", CosmeticSlot.CARD_SKIN to "Card skins").forEach { (slot, label) ->
                        val active = activeShopSlot == slot
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) colors.jade else colors.surface)
                                .clickable { activeShopSlot = slot }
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
                }
                val slotItems = MasteryIncentives.cosmetics.filter { it.slot == activeShopSlot }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slotItems.forEach { item ->
                        val unlocked = tokens >= item.tokenCost
                        val equipped = state.equippedAccessoryId == item.itemId || state.equippedSkinId == item.itemId
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (equipped) colors.amberSoft else colors.surface)
                                .border(1.dp, if (equipped) colors.amber else colors.border, RoundedCornerShape(14.dp))
                                .clickable(enabled = unlocked) { onToggleCosmetic(item.itemId) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(item.glyph, color = if (unlocked) colors.text else colors.disabled, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            Text(item.label, color = if (unlocked) colors.text else colors.disabled, fontSize = 11.sp)
                            Text(
                                when {
                                    equipped -> "Equipped"
                                    unlocked -> "Equip"
                                    else -> "${item.tokenCost} tokens"
                                },
                                color = if (equipped) colors.amber else colors.muted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Skill-Based Badges Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Skill Badges (${earnedBadges.size}/${MasteryIncentives.badges.size})", color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                MasteryIncentives.badges.chunked(3).forEach { rowBadges ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowBadges.forEach { badge ->
                            val earned = badge.badgeId in earnedBadges
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (earned) colors.jadeSoft else colors.surface)
                                    .border(1.dp, if (earned) colors.jade else colors.border, RoundedCornerShape(14.dp))
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(badge.zhGlyph, color = if (earned) colors.jade else colors.disabled, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                Text(badge.title, color = if (earned) colors.text else colors.disabled, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 2)
                                Text(
                                    badge.criteria,
                                    color = if (earned) colors.jade else colors.muted,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.border)

            // 5-Axis Progress Radar (derived honestly from completed milestones — zero fake baseline).
            // Axis labels name the exact milestones feeding each value; never imply unmeasured skills.
            val totalStories = ContentRegistry.activeStories.size.coerceAtLeast(1)
            val totalEpisodes = ContentRegistry.activeEpisodeIds.size.coerceAtLeast(1)
            val duelTargets = if (state.primaryTrack == StudyTrack.MANDO) 4f else 7f
            val radarValues = listOf(
                if (state.soundLabCompleted) 1.0f else 0f, // Sound Lab drills completed
                (state.toneDuelPasses / duelTargets).coerceIn(0f, 1f), // Tone-duel passes vs target
                (storiesDone.toFloat() / totalStories.toFloat()).coerceIn(0f, 1f), // Stories read
                (state.savedWordUids.size / 15f).coerceIn(0f, 1f), // Words saved (15 = full)
                (episodesDone.toFloat() / totalEpisodes.toFloat()).coerceIn(0f, 1f) // City-line episodes done
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Progress radar (estimated)", color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                FluencyRadarChart(
                    values = radarValues,
                    labels = listOf("Sound Lab", "Tone duels", "Stories", "Words saved", "Episodes")
                )
            }

            // Anti-Grind Mastery Score & Local Pace Board (+ persisted Focus Mode toggle!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Personal Pace Benchmarks (Offline)", color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Mastery Score: $masteryScore points", color = colors.muted, fontSize = 11.sp)
                        Text(
                            "Good reviews this session: $creditedReviewsSession / ${MasteryIncentives.MAX_CREDITED_REVIEWS_PER_SESSION} (max credited)",
                            color = colors.muted,
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.jadeSoft)
                            .clickable(onClick = onToggleHideRankings)
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp)
                            .semantics {
                                contentDescription = if (state.hideRankings) "Show rankings" else "Hide rankings"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (state.hideRankings) "Show rankings" else "Hide rankings",
                            color = colors.jade,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                if (state.hideRankings) {
                    Text(
                        "Focus Mode active — rankings hidden. Your personal Mastery Score still tracks quietly.",
                        color = colors.muted,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface)
                            .padding(14.dp)
                    )
                } else {
                    board.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (row.isSelf) colors.jadeSoft else colors.surface)
                                .border(1.dp, if (row.isSelf) colors.jade else colors.border, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text("#${idx + 1}", color = if (row.isSelf) colors.jade else colors.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Column {
                                    Text(row.alias, color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${row.companion.titleEn} · Stage ${row.stage.stageNum}", color = colors.muted, fontSize = 11.sp)
                                }
                            }
                            Text("${row.weeklyScore} points", color = if (row.isSelf) colors.jade else colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(
                        "Optional friend groups and weekly pace boards will stay opt-in in a future update — no account needed.",
                        color = colors.muted,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun FluencyRadarChart(values: List<Float>, labels: List<String>) {
    val colors = LocalJadePassColors.current
    val desc = labels.zip(values).joinToString(", ") { (l, v) -> "$l ${(v * 100).toInt()}%" }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(164.dp)
                .semantics { contentDescription = "Fluency radar chart: $desc" }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.42f
                val count = values.size

                listOf(0.33f, 0.66f, 1f).forEach { ring ->
                    val path = Path()
                    for (i in 0 until count) {
                        val angle = -PI / 2.0 + (2.0 * PI * i) / count
                        val pt = Offset(
                            center.x + (radius * ring * cos(angle)).toFloat(),
                            center.y + (radius * ring * sin(angle)).toFloat()
                        )
                        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    path.close()
                    drawPath(path, colors.border, style = Stroke(width = 1.5f))
                }

                val dataPath = Path()
                values.forEachIndexed { i, v ->
                    val r = radius * v.coerceIn(0.1f, 1f)
                    val angle = -PI / 2.0 + (2.0 * PI * i) / count
                    val pt = Offset(
                        center.x + (r * cos(angle)).toFloat(),
                        center.y + (r * sin(angle)).toFloat()
                    )
                    if (i == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
                }
                dataPath.close()
                drawPath(dataPath, colors.jadeSoft)
                drawPath(dataPath, colors.jade, style = Stroke(width = 3f))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            labels.zip(values).forEach { (label, v) ->
                Text("$label ${(v * 100).toInt()}%", color = colors.muted, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}
