package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FashionColorCatalog
import com.example.model.AnalysisUiState
import com.example.model.BetterOutfitSuggestion
import com.example.model.CheckedOutfitRecord
import com.example.model.ColorHarmonySummary
import com.example.model.GarmentItem
import com.example.model.GarmentType
import com.example.model.StyleOccasion
import com.example.model.StyleSeason
import com.example.ui.components.OutfitVisualPreview
import com.example.ui.components.StyleResultSection
import com.example.ui.theme.ScoreHigh
import com.example.ui.theme.ScoreLow
import com.example.ui.theme.ScoreMedium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleCheckerScreen(
    items: List<GarmentItem>,
    selectedOccasion: StyleOccasion,
    selectedSeason: StyleSeason,
    liveHarmony: ColorHarmonySummary,
    analysisState: AnalysisUiState,
    recentRecords: List<CheckedOutfitRecord>,
    onPickPieceColor: (GarmentItem) -> Unit,
    onAddPiece: (GarmentType) -> Unit,
    onRemovePiece: (GarmentType) -> Unit,
    onSelectOccasion: (StyleOccasion) -> Unit,
    onSelectSeason: (StyleSeason) -> Unit,
    onRandomize: () -> Unit,
    onCheckStyle: () -> Unit,
    onApplySuggestion: (BetterOutfitSuggestion) -> Unit,
    onApplyHistory: (CheckedOutfitRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val missingPieces = GarmentType.entries.filter { type -> items.none { it.type == type } }
    var showResultSheet by remember { mutableStateOf(false) }

    LaunchedEffect(analysisState) {
        if (analysisState !is AnalysisUiState.Idle) {
            listState.animateScrollToItem(index = 4)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Editorial Hero Header
            item {
                AtelierHeroBanner()
            }

            // 2. Live Visual Outfit Preview
            item {
                OutfitVisualPreview(
                    items = items,
                    harmony = liveHarmony,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 3. Garment Color Slots Section
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.section_my_outfit),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        OutlinedButton(
                            onClick = onRandomize,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("randomize_button"),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_reset_outfit),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    items.forEach { item ->
                        GarmentColorRowCard(
                            item = item,
                            canRemove = items.size > 2,
                            onClick = { onPickPieceColor(item) },
                            onRemove = { onRemovePiece(item.type) }
                        )
                    }

                    if (missingPieces.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            missingPieces.forEach { missing ->
                                AssistChip(
                                    onClick = { onAddPiece(missing) },
                                    label = { Text("+ ${missing.shortLabelFa}") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("add_piece_${missing.id}")
                                )
                            }
                        }
                    }
                }
            }

            // 4. Occasion & Season + Primary CTA
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_context),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StyleOccasion.entries.forEach { occasion ->
                            FilterChip(
                                selected = selectedOccasion == occasion,
                                onClick = { onSelectOccasion(occasion) },
                                label = { Text(occasion.labelFa) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StyleSeason.entries.forEach { season ->
                            FilterChip(
                                selected = selectedSeason == season,
                                onClick = { onSelectSeason(season) },
                                label = { Text(season.labelFa) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            showResultSheet = true
                            onCheckStyle()
                        },
                        enabled = analysisState !is AnalysisUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("check_style_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (analysisState is AnalysisUiState.Loading) {
                                stringResource(R.string.btn_checking)
                            } else {
                                stringResource(R.string.btn_check_style)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 5. AI Style Analysis & Better Ideas Result
            item {
                StyleResultSection(
                    state = analysisState,
                    onRetry = {
                        showResultSheet = true
                        onCheckStyle()
                    },
                    onApplySuggestion = { suggestion ->
                        showResultSheet = false
                        onApplySuggestion(suggestion)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 6. Recent Checks Comparison Strip
            if (recentRecords.isNotEmpty()) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "امتیازهای اخیرت",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(recentRecords, key = { it.id }) { rec ->
                                RecentRecordCard(
                                    record = rec,
                                    onClick = { onApplyHistory(rec) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResultSheet && analysisState !is AnalysisUiState.Idle) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showResultSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نتیجه بررسی استایل",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(onClick = { showResultSheet = false }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.label_cancel)
                        )
                    }
                }
                StyleResultSection(
                    state = analysisState,
                    onRetry = onCheckStyle,
                    onApplySuggestion = { suggestion ->
                        showResultSheet = false
                        onApplySuggestion(suggestion)
                    }
                )
            }
        }
    }
}

@Composable
private fun AtelierHeroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_style_hero_1797495288747),
            contentDescription = stringResource(R.string.hero_banner_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.22f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GarmentColorRowCard(
    item: GarmentItem,
    canRemove: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val swatchColor = FashionColorCatalog.parseHexToColor(item.colorHex)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("garment_slot_${item.type.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconForGarment(item.type),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.type.labelFa,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.colorName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Color swatch pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                )
                if (canRemove) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_piece_${item.type.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.label_remove_piece),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(10.dp))
                }
            }
        }
    }
}

@Composable
private fun RecentRecordCard(
    record: CheckedOutfitRecord,
    onClick: () -> Unit
) {
    val scoreColor = when {
        record.score >= 80 -> ScoreHigh
        record.score >= 60 -> ScoreMedium
        else -> ScoreLow
    }

    Card(
        modifier = Modifier
            .width(176.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${record.score}/100",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scoreColor
                )
                Text(
                    text = record.occasion.labelFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = record.scoreTitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                record.items.forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(FashionColorCatalog.parseHexToColor(item.colorHex))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

private fun iconForGarment(type: GarmentType): ImageVector = when (type) {
    GarmentType.TOP -> Icons.Rounded.Checkroom
    GarmentType.OUTERWEAR -> Icons.Rounded.Style
    GarmentType.BOTTOM -> Icons.Rounded.Palette
    GarmentType.SHOES -> Icons.Rounded.AutoAwesome
    GarmentType.ACCESSORY -> Icons.Rounded.Watch
}
