package app.jadepass.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.SeedContent
import app.jadepass.data.StudyTrack
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.JadePassLogoBadge
import app.jadepass.ui.components.RubySentenceFlow
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState

@Composable
fun OnboardingTrackScreen(
    state: JadePassUiState,
    onBack: (() -> Unit)? = null,
    onOpenAa: (() -> Unit)? = null,
    onPickTrack: (StudyTrack) -> Unit
) {
    val colors = LocalJadePassColors.current
    val tracks = listOf(
        Triple(StudyTrack.CANTO, "Cantonese", "Spoken Guangzhou & Hong Kong"),
        Triple(StudyTrack.MANDO, "Mandarin", "Mainland & Taiwan themes"),
        Triple(StudyTrack.BRIDGE, "Both (Bridge)", "Shared roots side by side")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Fixed top bar: back + Aa stay visible while the track list scrolls (P1-5).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onBack)
                        .padding(end = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("← Home", color = colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            } else {
                Spacer(Modifier.height(10.dp))
            }
            if (onOpenAa != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .clickable(onClickLabel = "Reading display settings", onClick = onOpenAa)
                        .padding(horizontal = 12.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Reading display settings"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aa", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                JadePassLogoBadge(backgroundColor = colors.jade)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        "JadePass",
                        color = colors.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    // Keep 玉通 and Yuk6 Tung1 together on one line at 360dp + 1.5.
                    Text(
                        "玉通 · Yuk6 Tung1",
                        color = colors.muted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        "Cantonese & Mandarin",
                        color = colors.muted,
                        fontSize = 12.sp
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (state.hasOnboarded) "Switch primary track" else "Where should we start?",
                    color = colors.text,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Switch or peek anytime. No account needed.",
                    color = colors.muted,
                    fontSize = 13.sp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tracks.forEach { (track, title, sub) ->
                    val selected = state.primaryTrack == track
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) colors.jadeSoft else colors.surface)
                            .border(1.dp, if (selected) colors.jade else colors.border, RoundedCornerShape(18.dp))
                            .clickable { onPickTrack(track) }
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(title, color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                if (track == StudyTrack.CANTO) {
                                    Text(
                                        "Flagship",
                                        color = colors.amber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.amberSoft)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(sub, color = colors.muted, fontSize = 12.sp)
                        }
                        Text("→", color = colors.jade, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Hint moved inside the scroll column so the first track card is not pre-clipped at the fold (P1-5).
            Text(
                if (state.hasOnboarded) "Tap a track to return to Home" else "Tap a track to try your first 15-second order",
                color = colors.muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
fun OnboardingOrderScreen(
    state: JadePassUiState,
    onBack: () -> Unit,
    onToggleSlow: () -> Unit,
    onOrder: () -> Unit,
    onPlayWaiter: (String, String) -> Unit,
    onToggleBridge: () -> Unit,
    onOpenAa: (() -> Unit)? = null,
    onContinueToHome: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val isMando = state.primaryTrack == StudyTrack.MANDO
    val orderGroups = if (isMando) SeedContent.onboardMandoOrder else SeedContent.onboardCantoOrder
    val waiterZh = if (isMando) "好，马上来！" else "好，凍檸茶一杯！"
    val waiterSub = if (isMando) "Hǎo, mǎshàng lái! — “Coming right up!”" else "Hou2, dung3 ling4 caa4 jat1 bui1! — “Coming right up!”"
    val waiterLang = if (isMando) "zh-CN" else "zh-HK"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onBack)
                        .padding(end = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(if (state.hasOnboarded) "← Home" else "← Tracks", color = colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onOpenAa != null) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .widthIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                .clickable(onClickLabel = "Reading display settings", onClick = onOpenAa)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Aa", color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    SpeedChip(slow = state.display.slowAudio, onClick = onToggleSlow)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (isMando) "Stop 01 · Mandarin Café" else "Stop 01 · HK Tea Café (Cha Chaan Teng)",
                    color = colors.amber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text("Order an iced lemon tea.", color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }

            // Playable drink card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .border(1.dp, if (state.onboardOrdered) colors.jade else colors.border, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOrder)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (state.onboardOrdered) "Ordered ✓ · Tap to replay" else "Tap to order & hear",
                        color = colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        AudioWaveIcon(isPlaying = state.playingId == "tea", color = colors.jade)
                        Text("Listen", color = colors.jade, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                RubySentenceFlow(groups = orderGroups, display = state.display)
                Text(
                    if (isMando) "“One iced lemon tea, thank you.”" else "“Iced lemon tea, please.”",
                    color = colors.text,
                    fontSize = state.display.translationFontSp.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    if (isMando) "Mandarin says yì bēi (“one cup”): yī → yì before bēi."
                    else "HK omits yì bēi (“one cup”). Speech tip: the lemon word ning4 is widely pronounced ling4 (n→l).",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            AnimatedVisibility(visible = state.onboardOrdered) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Waiter reply
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.jadeSoft)
                            .clickable { onPlayWaiter(waiterZh, waiterLang) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(waiterZh, color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(waiterSub, color = colors.muted, fontSize = 12.sp)
                        }
                        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            AudioWaveIcon(isPlaying = state.playingId == "waiter", color = colors.jade)
                        }
                    }

                    // Optional Bridge Morph
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (state.onboardBridged) colors.surface2 else colors.surface)
                            .border(1.dp, if (state.onboardBridged) colors.amber else colors.border, RoundedCornerShape(18.dp))
                            .clickable(onClick = onToggleBridge)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Bridge Morph", color = colors.amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (state.onboardBridged) "Hide −" else if (isMando) "See Cantonese →" else "See Mandarin →",
                                color = colors.muted,
                                fontSize = 12.sp
                            )
                        }
                        if (state.onboardBridged) {
                            HorizontalDivider(color = colors.border)
                            Text("Cantonese: 凍檸茶，唔該 · dung3 ling4 caa4 m4 goi1 — “Iced lemon tea, please”", color = colors.text, fontSize = state.display.translationFontSp.sp, lineHeight = (state.display.translationFontSp * 1.35f).sp, fontFamily = FontFamily.Monospace)
                            Text("Mandarin: 一杯冰柠檬茶，谢谢 · yì bēi bīng níngméngchá, xièxie — “One iced lemon tea, thank you”", color = colors.text, fontSize = state.display.translationFontSp.sp, lineHeight = (state.display.translationFontSp * 1.35f).sp, fontFamily = FontFamily.Monospace)
                            Text("False friend: 凍 (dung3) means “cold / iced” in HK, vs. “frozen” in Mandarin!", color = colors.muted, fontSize = state.display.translationFontSp.sp)
                        } else {
                            Text("Compare both languages in 1 tap.", color = colors.muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (state.onboardOrdered) colors.jade else colors.surface)
                .border(
                    width = if (state.onboardOrdered) 0.dp else 1.dp,
                    color = if (state.onboardOrdered) colors.jade else colors.border,
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(onClick = onContinueToHome)
                .heightIn(min = 50.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                when {
                    state.onboardOrdered -> "Continue to Home →"
                    state.hasOnboarded -> "Back to Home →"
                    else -> "Skip to Home →"
                },
                color = if (state.onboardOrdered) colors.inkOnAccent else colors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SpeedChip(slow: Boolean, onClick: () -> Unit) {
    val colors = LocalJadePassColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .border(1.dp, if (slow) colors.jade else colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (slow) "Slow 0.75×" else "Speed 1.0×",
            color = if (slow) colors.jade else colors.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
