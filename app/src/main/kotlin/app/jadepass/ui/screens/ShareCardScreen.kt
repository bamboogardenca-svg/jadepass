package app.jadepass.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.SeedContent
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.components.JadePassLogoBadge
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ShareCardScreen(
    state: JadePassUiState,
    onPageChanged: (Int) -> Unit,
    onSetCardDark: (Boolean) -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String) -> Unit,
    onPlaySlow: (id: String, text: String, langTag: String) -> Unit = onPlayAudio,
    onExportBitmap: (Bitmap) -> Unit
) {
    val colors = LocalJadePassColors.current
    val haptics = LocalHapticFeedback.current
    val cards = SeedContent.shareCards
    val pagerState = rememberPagerState(
        initialPage = state.shareIndex.coerceIn(0, cards.lastIndex),
        pageCount = { cards.size }
    )
    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    val dark = state.shareDarkOverride ?: colors.isDark
    val cardBg = if (dark) Color(0xFF181B22) else Color(0xFFFBF8F2)
    val cardText = if (dark) Color(0xFFECE8E1) else Color(0xFF1B1E23)
    val cardMuted = if (dark) Color(0xFF9BA2B0) else Color(0xFF585F6B)
    val cardBorder = if (dark) Color(0xFF303542) else Color(0xFFDDD5C6)
    val jade = if (dark) Color(0xFF3CB592) else Color(0xFF1B6B55)
    val amber = if (dark) Color(0xFFE5AC58) else Color(0xFF875512)

    val graphicsLayer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val currentDensity = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bridge Cards", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "${pagerState.currentPage + 1} / ${cards.size}",
                color = colors.muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                pageSpacing = 12.dp
            ) { page ->
                val payload = cards[page]
                val mandoText = payload.resolveMando(state.display.script)
                val isCurrentPage = page == pagerState.currentPage
                val captureModifier = if (isCurrentPage) {
                    Modifier.drawWithContent {
                        graphicsLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(graphicsLayer)
                    }
                } else {
                    Modifier
                }

                // Fixed fontScale = 1f wrapper so PNG exports stay crisp regardless of accessibility scaling
                CompositionLocalProvider(LocalDensity provides Density(currentDensity.density, fontScale = 1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .then(captureModifier)
                            .clip(RoundedCornerShape(24.dp))
                            .background(cardBg)
                            .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                JadePassLogoBadge(backgroundColor = jade, modifier = Modifier.size(28.dp))
                                Text("JadePass · 玉通", color = cardText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(payload.lineLabel, color = cardMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }

                        val hkPlaying = state.playingId == "sc_hk_$page"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(if (hkPlaying) 1.5.dp else 0.dp, if (hkPlaying) jade else Color.Transparent, RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .combinedClickable(
                                    onClickLabel = "Play Cantonese audio",
                                    onLongClickLabel = "Play Cantonese slowly",
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlaySlow("sc_hk_$page", payload.cantoText, "zh-HK")
                                    },
                                    onClick = { onPlayAudio("sc_hk_$page", payload.cantoText, "zh-HK") }
                                ),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Cantonese", color = jade, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                AudioWaveIcon(isPlaying = hkPlaying, color = jade)
                            }
                            Text(payload.cantoText, color = cardText, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                            Text(payload.cantoReading, color = cardMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(jade))
                            Box(Modifier.weight(1f).height(1.dp).background(cardBorder))
                            Box(Modifier.size(8.dp).clip(CircleShape).background(amber))
                        }

                        val cnPlaying = state.playingId == "sc_cn_$page"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(if (cnPlaying) 1.5.dp else 0.dp, if (cnPlaying) amber else Color.Transparent, RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .combinedClickable(
                                    onClickLabel = "Play Mandarin audio",
                                    onLongClickLabel = "Play Mandarin slowly",
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlaySlow("sc_cn_$page", mandoText, "zh-CN")
                                    },
                                    onClick = { onPlayAudio("sc_cn_$page", mandoText, "zh-CN") }
                                ),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Mandarin", color = amber, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                AudioWaveIcon(isPlaying = cnPlaying, color = amber)
                            }
                            Text(mandoText, color = cardText, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                            Text(payload.mandoReading, color = cardMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            payload.shifts.forEachIndexed { idx, shift ->
                                val chipBg = when (idx) {
                                    0 -> if (dark) Color(0x243CB592) else Color(0x171B6B55)
                                    1 -> if (dark) Color(0x24E5AC58) else Color(0x17875512)
                                    else -> if (dark) Color(0x14FFFFFF) else Color(0x0F000000)
                                }
                                val chipColor = when (idx) {
                                    0 -> jade; 1 -> amber; else -> cardMuted
                                }
                                Text(
                                    shift,
                                    color = chipColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(chipBg)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(payload.gloss, color = cardMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("jadepass.app", color = cardMuted, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Pager dot indicator + gesture cue
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(cards.size) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) colors.jade else colors.border)
                                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                        )
                    }
                }
                Text(
                    "Swipe left or right for more cards",
                    color = colors.muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (dark) colors.surface2 else Color.Transparent)
                        .clickable { onSetCardDark(true) }
                        .heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Card: Dark", color = if (dark) colors.text else colors.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!dark) colors.surface2 else Color.Transparent)
                        .clickable { onSetCardDark(false) }
                        .heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Card: Light", color = if (!dark) colors.text else colors.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.jade)
                    .clickable {
                        scope.launch {
                            val bmp = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            onExportBitmap(bmp)
                        }
                    }
                    .heightIn(min = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Share Card (PNG)", color = colors.inkOnAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
