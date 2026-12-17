package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FashionColorCatalog
import com.example.model.ColorHarmonySummary
import com.example.model.GarmentItem
import com.example.model.GarmentType
import com.example.ui.theme.ScoreHigh
import com.example.ui.theme.ScoreLow
import com.example.ui.theme.ScoreMedium

@Composable
fun OutfitVisualPreview(
    items: List<GarmentItem>,
    harmony: ColorHarmonySummary,
    modifier: Modifier = Modifier
) {
    val topColorRaw = items.firstOrNull { it.type == GarmentType.TOP }?.colorHex ?: "#FAF8F5"
    val outerColorRaw = items.firstOrNull { it.type == GarmentType.OUTERWEAR }?.colorHex
    val bottomColorRaw = items.firstOrNull { it.type == GarmentType.BOTTOM }?.colorHex ?: "#1D2B44"
    val shoesColorRaw = items.firstOrNull { it.type == GarmentType.SHOES }?.colorHex ?: "#EFE6D5"
    val accessoryColorRaw = items.firstOrNull { it.type == GarmentType.ACCESSORY }?.colorHex

    val topColor by animateColorAsState(
        targetValue = FashionColorCatalog.parseHexToColor(topColorRaw),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "topColor"
    )
    val outerColor by animateColorAsState(
        targetValue = outerColorRaw?.let { FashionColorCatalog.parseHexToColor(it) } ?: Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "outerColor"
    )
    val bottomColor by animateColorAsState(
        targetValue = FashionColorCatalog.parseHexToColor(bottomColorRaw),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bottomColor"
    )
    val shoesColor by animateColorAsState(
        targetValue = FashionColorCatalog.parseHexToColor(shoesColorRaw),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "shoesColor"
    )
    val accessoryColor by animateColorAsState(
        targetValue = accessoryColorRaw?.let { FashionColorCatalog.parseHexToColor(it) } ?: Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accessoryColor"
    )

    val outlineStrokeColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    val harmonyBadgeColor = when {
        harmony.heuristicScore >= 84 -> ScoreHigh
        harmony.heuristicScore >= 68 -> ScoreMedium
        else -> ScoreLow
    }
    val animatedHarmonyRatio by animateFloatAsState(
        targetValue = (harmony.heuristicScore / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "harmonyRatio"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left (in RTL: Right) — Stylized Mannequin Flat-Lay Canvas
            Box(
                modifier = Modifier
                    .size(width = 122.dp, height = 166.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(width = 104.dp, height = 148.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val stroke = Stroke(width = 2.2f)

                    // 1. Top / Shirt silhouette
                    val topPath = Path().apply {
                        moveTo(w * 0.30f, h * 0.08f)
                        lineTo(w * 0.70f, h * 0.08f)
                        lineTo(w * 0.88f, h * 0.24f)
                        lineTo(w * 0.76f, h * 0.33f)
                        lineTo(w * 0.71f, h * 0.25f)
                        lineTo(w * 0.71f, h * 0.48f)
                        lineTo(w * 0.29f, h * 0.48f)
                        lineTo(w * 0.29f, h * 0.25f)
                        lineTo(w * 0.24f, h * 0.33f)
                        lineTo(w * 0.12f, h * 0.24f)
                        close()
                    }
                    drawPath(path = topPath, color = topColor)
                    drawPath(path = topPath, color = outlineStrokeColor, style = stroke)

                    // 2. Optional Outerwear layered lapels over top
                    if (outerColorRaw != null) {
                        val leftLapel = Path().apply {
                            moveTo(w * 0.26f, h * 0.08f)
                            lineTo(w * 0.40f, h * 0.08f)
                            lineTo(w * 0.44f, h * 0.50f)
                            lineTo(w * 0.23f, h * 0.50f)
                            lineTo(w * 0.10f, h * 0.25f)
                            close()
                        }
                        val rightLapel = Path().apply {
                            moveTo(w * 0.74f, h * 0.08f)
                            lineTo(w * 0.60f, h * 0.08f)
                            lineTo(w * 0.56f, h * 0.50f)
                            lineTo(w * 0.77f, h * 0.50f)
                            lineTo(w * 0.90f, h * 0.25f)
                            close()
                        }
                        drawPath(path = leftLapel, color = outerColor)
                        drawPath(path = leftLapel, color = outlineStrokeColor, style = stroke)
                        drawPath(path = rightLapel, color = outerColor)
                        drawPath(path = rightLapel, color = outlineStrokeColor, style = stroke)
                    }

                    // 3. Bottom / Trousers silhouette
                    val pantsPath = Path().apply {
                        moveTo(w * 0.29f, h * 0.51f)
                        lineTo(w * 0.71f, h * 0.51f)
                        lineTo(w * 0.75f, h * 0.85f)
                        lineTo(w * 0.54f, h * 0.85f)
                        lineTo(w * 0.50f, h * 0.64f)
                        lineTo(w * 0.46f, h * 0.85f)
                        lineTo(w * 0.25f, h * 0.85f)
                        close()
                    }
                    drawPath(path = pantsPath, color = bottomColor)
                    drawPath(path = pantsPath, color = outlineStrokeColor, style = stroke)

                    // 4. Shoes pair
                    drawRoundRect(
                        color = shoesColor,
                        topLeft = Offset(w * 0.24f, h * 0.89f),
                        size = Size(w * 0.22f, h * 0.08f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = outlineStrokeColor,
                        topLeft = Offset(w * 0.24f, h * 0.89f),
                        size = Size(w * 0.22f, h * 0.08f),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = stroke
                    )
                    drawRoundRect(
                        color = shoesColor,
                        topLeft = Offset(w * 0.54f, h * 0.89f),
                        size = Size(w * 0.22f, h * 0.08f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = outlineStrokeColor,
                        topLeft = Offset(w * 0.54f, h * 0.89f),
                        size = Size(w * 0.22f, h * 0.08f),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = stroke
                    )

                    // 5. Optional Accessory (crossbody/bag badge)
                    if (accessoryColorRaw != null) {
                        drawRoundRect(
                            color = accessoryColor,
                            topLeft = Offset(w * 0.74f, h * 0.54f),
                            size = Size(w * 0.21f, h * 0.16f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = outlineStrokeColor,
                            topLeft = Offset(w * 0.74f, h * 0.54f),
                            size = Size(w * 0.21f, h * 0.16f),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = stroke
                        )
                    }
                }
            }

            // Live Harmony Info & Swatch Strip
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = harmonyBadgeColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = harmonyBadgeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = harmony.harmonyLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = harmonyBadgeColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_live_harmony),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${harmony.heuristicScore}٪",
                            style = MaterialTheme.typography.labelLarge,
                            color = harmonyBadgeColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedHarmonyRatio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(harmonyBadgeColor)
                        )
                    }
                }

                Text(
                    text = harmony.quickTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // Swatch strip of active garment colors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val c = FashionColorCatalog.parseHexToColor(item.colorHex)
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${items.size} تکه",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
