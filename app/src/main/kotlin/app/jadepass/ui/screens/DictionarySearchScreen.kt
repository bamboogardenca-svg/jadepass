package app.jadepass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.jadepass.data.DictFilter
import app.jadepass.data.DictSearchEntry
import app.jadepass.data.displayReadings
import app.jadepass.ui.theme.LocalJadePassColors
import app.jadepass.vm.JadePassUiState
import java.util.Locale

/**
 * Offline instant dictionary search powered by isolated read-only dictionary.db (SQLite FTS5).
 * Supports Hanzi (unigram + bigram), toneless Jyutping/Pinyin (ü/v normalized), and English.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DictionarySearchScreen(
    state: JadePassUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (DictFilter) -> Unit,
    onOpenEntry: (DictSearchEntry) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenAa: () -> Unit
) {
    val colors = LocalJadePassColors.current
    val quickChips = listOf("dumplings", "thank you", "no ice", "m4 goi1", "zau bing")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    "Offline Dictionary",
                    color = colors.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (state.dictMeta.rowCount > 0) "%,d entries · 100%% offline".format(Locale.US, state.dictMeta.rowCount)
                    else "Offline bilingual dictionary",
                    color = colors.muted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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

        Spacer(Modifier.height(12.dp))

        // Search input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surface)
                .border(1.dp, if (state.searchQuery.isNotEmpty()) colors.jade else colors.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.muted, modifier = Modifier.size(20.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (state.searchQuery.isEmpty()) {
                    Text(
                        "English, Jyutping, Pinyin, or Hanzi…",
                        color = colors.muted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(colors.jade),
                    textStyle = TextStyle(color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.searchQuery.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onQueryChange("") }
                        .semantics { contentDescription = "Clear search" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.muted, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Filter chips
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DictFilter.entries.forEach { filter ->
                val active = state.searchFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) colors.jade else colors.surface)
                        .border(1.dp, if (active) colors.jade else colors.border, RoundedCornerShape(999.dp))
                        .selectable(selected = active, role = Role.Tab) { onFilterChange(filter) }
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        filter.label,
                        color = if (active) colors.inkOnAccent else colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (state.searchQuery.isEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier.heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Try:", color = colors.muted, fontSize = 11.sp)
                }
                quickChips.forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.amberSoft)
                            .clickable(onClickLabel = "Search for $chip", role = Role.Button) { onQueryChange(chip) }
                            .heightIn(min = 48.dp)
                            .widthIn(min = 48.dp)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            chip,
                            color = colors.amber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Results list
        if (state.searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No matches found", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (state.searchFilter == DictFilter.SAVED) "Bookmark words while reading or searching to see them here."
                        else "Try English (dumplings), Jyutping (zau bing), Pinyin (qu bing), Hanzi…",
                        color = colors.muted,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(state.searchResults, key = { it.entryUid }) { entry ->
                    val isSaved = entry.entryUid in state.savedWordUids
                    val mainText = entry.resolveDisplayText(state.display.script)
                    val isCantonese = entry.regionTag == "HK"
                    val regionLabel = when {
                        isCantonese -> "Cantonese"
                        entry.regionTag == "Pan-Chinese" && entry.jyutping.isNotBlank() -> "Shared (HK + Mandarin)"
                        entry.regionTag == "Pan-Chinese" -> "Mandarin"
                        else -> entry.regionTag
                    }
                    val readings = displayReadings(entry)
                    val readingsText = readings.joinToString("  ·  ") { reading ->
                        if (reading.isLiteralReading) "literal reading: ${reading.text}" else reading.text
                    }
                    val readingFontSp = state.display.readingFontSp
                    val translationFontSp = state.display.translationFontSp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClickLabel = "Open word details and audio") { onOpenEntry(entry) }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(mainText, color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    regionLabel,
                                    color = if (isCantonese) colors.jade else colors.muted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isCantonese) colors.jadeSoft else colors.surface2)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (readingsText.isNotEmpty()) {
                                Text(
                                    readingsText,
                                    color = colors.muted,
                                    fontSize = readingFontSp.sp,
                                    lineHeight = (readingFontSp * 1.25f).sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                entry.english,
                                color = colors.text,
                                fontSize = translationFontSp.sp,
                                lineHeight = (translationFontSp * 1.3f).sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!entry.bridgeShift.isNullOrBlank()) {
                                Text(
                                    entry.bridgeShift,
                                    color = colors.amber,
                                    fontSize = translationFontSp.sp,
                                    lineHeight = (translationFontSp * 1.3f).sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSave(entry.entryUid) }
                                .semantics {
                                    contentDescription = if (isSaved) "Remove from saved deck" else "Save to review deck"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isSaved) colors.jade else colors.muted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = colors.border)
                }
            }
        }
    }
}
