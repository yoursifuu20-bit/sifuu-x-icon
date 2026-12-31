package com.sifuu.icon.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sifuu.icon.data.AppUiSettings
import com.sifuu.icon.data.BuiltInIcon
import com.sifuu.icon.data.CustomIconEntry
import com.sifuu.icon.data.IconFrameStyle
import com.sifuu.icon.data.IconShapeOption
import com.sifuu.icon.ui.components.BuiltInGlassIconTile
import com.sifuu.icon.ui.components.CustomGlassIconTile
import com.sifuu.icon.ui.components.GlassCard
import com.sifuu.icon.ui.components.GlassPillChip
import com.sifuu.icon.ui.theme.LocalGlassPalette

private sealed interface PreviewSlot {
    data class Custom(val entry: CustomIconEntry) : PreviewSlot
    data class BuiltIn(val icon: BuiltInIcon) : PreviewSlot
}

@Composable
fun HomeScreen(
    builtInIcons: List<BuiltInIcon>,
    customIcons: List<CustomIconEntry>,
    customBitmaps: Map<String, ImageBitmap>,
    settings: AppUiSettings,
    onChangeShape: (IconShapeOption) -> Unit,
    onChangeFrameStyle: (IconFrameStyle) -> Unit,
    onClickCustomIcon: (CustomIconEntry) -> Unit,
    onClickBuiltInIcon: (BuiltInIcon) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val totalCount = builtInIcons.size + customIcons.size

    // Show user's newly uploaded custom icons first, then fill up to 12 preview slots
    val previewItems = remember(customIcons, builtInIcons) {
        buildList {
            customIcons.take(12).forEach { add(PreviewSlot.Custom(it)) }
            val remaining = (12 - size).coerceAtLeast(0)
            builtInIcons.take(remaining).forEach { add(PreviewSlot.BuiltIn(it)) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp)
    ) {
        // Minimal top branding bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Sifuu X Icon",
                    color = glass.textPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Dark Liquid Glass Preview",
                    color = glass.textSecondary,
                    fontSize = 13.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(glass.glassSurfaceStrong)
                    .border(1.dp, glass.glassBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$totalCount Icons",
                    color = glass.accentCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // ONLY Preview Showcase Card at the top — nothing below it!
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 30.dp,
            strong = true
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Subtle internal prism wave glow
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glass.accentCyan.copy(alpha = 0.24f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.2f, size.height * 0.15f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.2f, size.height * 0.15f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glass.accentViolet.copy(alpha = 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.78f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.85f, size.height * 0.78f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    // Showcase status row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(glass.accentTeal)
                            )
                            Text(
                                text = "Preview",
                                color = glass.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (customIcons.isNotEmpty()) {
                            Text(
                                text = "${customIcons.size} custom",
                                color = glass.accentCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // 4x3 live icon grid
                    val rows = previewItems.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowItems.forEach { item ->
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when (item) {
                                            is PreviewSlot.Custom -> {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Box {
                                                        CustomGlassIconTile(
                                                            bitmap = customBitmaps[item.entry.packageName],
                                                            contentDescription = item.entry.displayLabel,
                                                            shapeOption = settings.iconShape,
                                                            frameStyle = item.entry.frameStyle,
                                                            imageScale = item.entry.scale,
                                                            size = 62.dp,
                                                            onClick = { onClickCustomIcon(item.entry) }
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(2.dp)
                                                                .size(9.dp)
                                                                .clip(CircleShape)
                                                                .background(glass.accentCyan)
                                                                .border(1.dp, Color(0xFF060911), CircleShape)
                                                        )
                                                    }
                                                    Spacer(Modifier.height(5.dp))
                                                    Text(
                                                        text = item.entry.displayLabel,
                                                        color = glass.textPrimary.copy(alpha = 0.9f),
                                                        fontSize = 10.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            is PreviewSlot.BuiltIn -> {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    BuiltInGlassIconTile(
                                                        icon = item.icon,
                                                        shapeOption = settings.iconShape,
                                                        frameStyle = settings.frameStyle,
                                                        size = 62.dp,
                                                        onClick = { onClickBuiltInIcon(item.icon) }
                                                    )
                                                    Spacer(Modifier.height(5.dp))
                                                    Text(
                                                        text = item.icon.label,
                                                        color = glass.textSecondary,
                                                        fontSize = 10.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                // Keep row alignment even if fewer than 4 items
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Hairline divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(glass.glassBorder.copy(alpha = 0.55f))
                    )

                    Spacer(Modifier.height(14.dp))

                    // Live preview style & shape controls inside the preview card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconFrameStyle.entries.forEach { style ->
                            GlassPillChip(
                                label = style.label,
                                selected = settings.frameStyle == style,
                                onClick = { onChangeFrameStyle(style) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconShapeOption.entries.forEach { shape ->
                            GlassPillChip(
                                label = shape.label,
                                selected = settings.iconShape == shape,
                                onClick = { onChangeShape(shape) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
