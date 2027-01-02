package app.jadepass.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.ContentRegistry
import app.jadepass.data.XRayLabItem
import app.jadepass.ui.components.AudioWaveIcon
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState

/** Short English gloss for a picker chip: drops bilingual parentheses and secondary senses. */
private fun pickerGloss(meaning: String): String {
    val primary = meaning.substringBefore(" · ").substringBefore(" (")
    return primary.trim().ifEmpty { meaning }
}

/**
 * Interactive X-Ray Character Lab:
 * - Phono-semantic (形聲字 · jing4 sing1 zi6) breakdown FIRST + sound family transfer strip
 * - Explicit REAL ETYMOLOGY vs MEMORY HOOK badges (linguistics audit guardrail)
 * - Offline Mi-Zi-Ge (米字格 · mai5 zi6 gaak3) finger-trace practice pad with HK EDB vs GB stroke notes
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun XRayLabScreen(
    state: JadePassUiState,
    onBack: () -> Unit,
    onPlayAudio: (id: String, text: String, langTag: String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val items = ContentRegistry.allXRayItems
    var selectedIdx by rememberSaveable { mutableIntStateOf(0) }
    val item = items[selectedIdx.coerceIn(0, (items.size - 1).coerceAtLeast(0))]
    val glyph = item.resolveGlyph(state.display.script)

    var showGuide by rememberSaveable { mutableStateOf(true) }
    val strokes = remember(selectedIdx, state.display.script) { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember(selectedIdx, state.display.script) { mutableStateOf<List<Offset>>(emptyList()) }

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
                Text(
                    "X-Ray Character Lab",
                    color = colors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    softWrap = true
                )
                Text(
                    "Sound families · origin · trace pad",
                    color = colors.muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    softWrap = true
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Character selector strip: glyph + reading + short English gloss per chip
            // Wrapping FlowRow keeps every picker chip reachable without horizontal clipping.
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEachIndexed { idx, entry ->
                    val active = idx == selectedIdx
                    val entryGlyph = entry.resolveGlyph(state.display.script)
                    val gloss = pickerGloss(entry.meaning)
                    Box(
                        modifier = Modifier
                            .widthIn(min = 156.dp)
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.jade else colors.surface)
                            .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(14.dp))
                            .selectable(selected = active, role = Role.Tab) { selectedIdx = idx }
                            .semantics { contentDescription = "$entryGlyph ${entry.jyutping}, $gloss" },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    entryGlyph,
                                    color = if (active) colors.inkOnAccent else colors.text,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    entry.jyutping,
                                    color = if (active) colors.inkOnAccent else colors.muted,
                                    fontSize = state.display.readingFontSp.sp,
                                    lineHeight = (state.display.readingFontSp * 1.25f).sp,
                                    fontFamily = FontFamily.Monospace,
                                    softWrap = true
                                )
                            }
                            Text(
                                gloss,
                                color = if (active) colors.inkOnAccent else colors.muted,
                                fontSize = state.display.translationFontSp.sp,
                                lineHeight = (state.display.translationFontSp * 1.25f).sp,
                                softWrap = true
                            )
                        }
                    }
                }
            }

            // Character summary + badge
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                // At XL / narrow widths stack the audio buttons and component cards so the
                // glyph, readings, classification and roles read across the full card width.
                val compact = LocalDensity.current.fontScale >= 1.3f || maxWidth < 360.dp
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (compact) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            XRayIdentityBlock(
                                item = item,
                                glyph = glyph,
                                readingFontSp = state.display.readingFontSp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            XRayAudioButtons(
                                item = item,
                                playingId = state.playingId,
                                onPlayAudio = onPlayAudio
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            XRayIdentityBlock(
                                item = item,
                                glyph = glyph,
                                readingFontSp = state.display.readingFontSp,
                                modifier = Modifier.weight(1f)
                            )
                            XRayAudioButtons(
                                item = item,
                                playingId = state.playingId,
                                onPlayAudio = onPlayAudio
                            )
                        }
                    }

                    // Component decomposition
                    Text(
                        item.classification,
                        color = colors.muted,
                        fontSize = state.display.translationFontSp.sp,
                        fontWeight = FontWeight.Medium,
                        softWrap = true
                    )
                    if (compact) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            XRayComponentCard(
                                glyph = item.leftComponent,
                                role = item.leftRole,
                                background = colors.jadeSoft,
                                roleFontSp = state.display.translationFontSp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            XRayComponentCard(
                                glyph = item.rightComponent,
                                role = item.rightRole,
                                background = colors.amberSoft,
                                roleFontSp = state.display.translationFontSp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            XRayComponentCard(
                                glyph = item.leftComponent,
                                role = item.leftRole,
                                background = colors.jadeSoft,
                                roleFontSp = state.display.translationFontSp,
                                modifier = Modifier.weight(1f)
                            )
                            XRayComponentCard(
                                glyph = item.rightComponent,
                                role = item.rightRole,
                                background = colors.amberSoft,
                                roleFontSp = state.display.translationFontSp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Sound family: ${item.soundFamily.joinToString(" · ")}", color = colors.text, fontSize = state.display.translationFontSp.sp, lineHeight = (state.display.translationFontSp * 1.35f).sp)
                    Text(item.deepNote, color = colors.muted, fontSize = state.display.translationFontSp.sp, lineHeight = (state.display.translationFontSp * 1.4f).sp)
                }
            }

            // Interactive Mi-Zi-Ge (米字格) Trace Pad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Trace Pad · ${item.strokeCountLabel}", color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, softWrap = true)
                        Text(item.strokeOrderCue, color = colors.muted, fontSize = 11.sp, softWrap = true)
                    }
                    Box(
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.jadeSoft)
                            .clickable { showGuide = !showGuide }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (showGuide) "Hide guide" else "Show guide",
                            color = colors.jade,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.bg)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val guideSp = with(androidx.compose.ui.platform.LocalDensity.current) {
                        (maxWidth * 0.68f).toSp()
                    }
                    if (showGuide) {
                        Text(
                            glyph,
                            color = colors.muted,
                            fontSize = guideSp,
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.alpha(0.18f)
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics {
                                contentDescription = "Character trace pad for $glyph, ${item.strokeCountLabel}. Drag to practice strokes."
                            }
                            .pointerInput(selectedIdx, state.display.script) {
                                detectDragGestures(
                                    onDragStart = { start -> activeStroke = listOf(start) },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        activeStroke = activeStroke + change.position
                                    },
                                    onDragEnd = {
                                        if (activeStroke.size > 1) strokes.add(activeStroke)
                                        activeStroke = emptyList()
                                    },
                                    onDragCancel = { activeStroke = emptyList() }
                                )
                            }
                    ) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        val gridColor = colors.border
                        drawLine(gridColor, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 2f, pathEffect = dash)
                        drawLine(gridColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 2f, pathEffect = dash)
                        drawLine(gridColor, Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = 1.5f, pathEffect = dash)
                        drawLine(gridColor, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = 1.5f, pathEffect = dash)

                        val brush = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val inkColor = colors.jade
                        (strokes + listOfNotNull(activeStroke.takeIf { it.size > 1 })).forEach { pts ->
                            val path = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                pts.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(path, inkColor, style = brush)
                        }
                    }
                }

                Text(item.strokeStandardNote, color = colors.muted, fontSize = 11.sp)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bg)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable(enabled = strokes.isNotEmpty()) { strokes.removeAt(strokes.lastIndex) }
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Undo stroke",
                            color = if (strokes.isNotEmpty()) colors.text else colors.disabled,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bg)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .clickable(enabled = strokes.isNotEmpty()) { strokes.clear() }
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Clear (${strokes.size})",
                            color = if (strokes.isNotEmpty()) colors.coral else colors.disabled,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun XRayIdentityBlock(
    item: XRayLabItem,
    glyph: String,
    readingFontSp: Float,
    modifier: Modifier = Modifier
) {
    val colors = LocalJadePassColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            if (item.isRealEtymology) "REAL ETYMOLOGY" else "MEMORY HOOK",
            color = if (item.isRealEtymology) colors.jade else colors.amber,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (item.isRealEtymology) colors.jadeSoft else colors.amberSoft)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            "$glyph · ${item.meaning}",
            color = colors.text,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            softWrap = true
        )
        Text(
            "Cantonese ${item.jyutping}  ·  Mandarin ${item.pinyin}",
            color = colors.muted,
            fontSize = readingFontSp.sp,
            lineHeight = (readingFontSp * 1.3f).sp,
            fontFamily = FontFamily.Monospace,
            softWrap = true
        )
    }
}

@Composable
private fun XRayAudioButtons(
    item: XRayLabItem,
    playingId: String?,
    onPlayAudio: (id: String, text: String, langTag: String) -> Unit
) {
    val colors = LocalJadePassColors.current
    val hkPlaying = playingId == "xr_hk"
    val cnPlaying = playingId == "xr_cn"
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.jadeSoft)
                .clickable(onClickLabel = "Play Cantonese audio") { onPlayAudio("xr_hk", item.glyphHk, "zh-HK") }
                .semantics(mergeDescendants = true) {
                    contentDescription = "Play Cantonese pronunciation: ${item.glyphHk}"
                    stateDescription = if (hkPlaying) "Playing" else "Not playing"
                }
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                AudioWaveIcon(isPlaying = hkPlaying, color = colors.jade)
                Text("HK", color = colors.jade, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.amberSoft)
                .clickable(onClickLabel = "Play Mandarin audio") { onPlayAudio("xr_cn", item.glyphSc, "zh-CN") }
                .semantics(mergeDescendants = true) {
                    contentDescription = "Play Mandarin pronunciation: ${item.glyphSc}"
                    stateDescription = if (cnPlaying) "Playing" else "Not playing"
                }
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                AudioWaveIcon(isPlaying = cnPlaying, color = colors.amber)
                Text("CN", color = colors.amber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun XRayComponentCard(
    glyph: String,
    role: String,
    background: Color,
    roleFontSp: Float,
    modifier: Modifier = Modifier
) {
    val colors = LocalJadePassColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(12.dp)
    ) {
        Text(glyph, color = colors.text, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, softWrap = true)
        Text(role, color = colors.muted, fontSize = roleFontSp.sp, softWrap = true)
    }
}
