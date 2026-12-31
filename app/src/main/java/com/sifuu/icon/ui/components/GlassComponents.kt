package com.sifuu.icon.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sifuu.icon.data.BuiltInIcon
import com.sifuu.icon.data.IconFrameStyle
import com.sifuu.icon.data.IconShapeOption
import com.sifuu.icon.data.MainTab
import com.sifuu.icon.ui.theme.LocalGlassPalette

fun iconShapeFor(option: IconShapeOption): Shape = when (option) {
    IconShapeOption.SQUIRCLE -> RoundedCornerShape(percent = 28)
    IconShapeOption.ROUNDED -> RoundedCornerShape(percent = 18)
    IconShapeOption.CIRCLE -> CircleShape
}

@Composable
fun PrismBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.accentCyan.copy(alpha = if (glass.isDark) 0.22f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f, h * 0.10f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.16f, h * 0.10f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.accentViolet.copy(alpha = if (glass.isDark) 0.20f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f, h * 0.24f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.88f, h * 0.24f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.accentTeal.copy(alpha = if (glass.isDark) 0.12f else 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.88f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.50f, h * 0.88f)
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    strong: Boolean = false,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            if (strong) glass.glassSurfaceStrong else glass.glassSurface,
            glass.glassSurface.copy(alpha = if (glass.isDark) 0.05f else 0.65f)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glass.glassHighlight,
            glass.glassBorder,
            glass.glassBorder.copy(alpha = 0.08f)
        )
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
    ) {
        content()
    }
}

@Composable
fun BuiltInGlassIconTile(
    icon: BuiltInIcon,
    shapeOption: IconShapeOption,
    frameStyle: IconFrameStyle,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    onClick: (() -> Unit)? = null
) {
    val shape = iconShapeFor(shapeOption)
    val bgBrush = when (frameStyle) {
        IconFrameStyle.DARK_GLASS -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF1F2737),
                Color(0xFF0E131D)
            )
        )
        IconFrameStyle.SOFT -> Brush.linearGradient(
            colors = listOf(
                icon.primaryGlow.copy(alpha = 0.28f),
                icon.secondaryGlow.copy(alpha = 0.16f)
            )
        )
        IconFrameStyle.ORIGINAL -> Brush.linearGradient(
            colors = listOf(icon.primaryGlow, icon.secondaryGlow)
        )
    }

    val borderBrush = when (frameStyle) {
        IconFrameStyle.DARK_GLASS -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.40f),
                icon.primaryGlow.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.08f)
            )
        )
        IconFrameStyle.SOFT -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.35f),
                icon.primaryGlow.copy(alpha = 0.22f)
            )
        )
        IconFrameStyle.ORIGINAL -> Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
        )
    }

    val iconTint = when (frameStyle) {
        IconFrameStyle.DARK_GLASS -> icon.primaryGlow
        IconFrameStyle.SOFT -> Color.White
        IconFrameStyle.ORIGINAL -> Color.White
    }

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f)
            .clip(shape)
            .background(bgBrush)
            .then(
                if (frameStyle != IconFrameStyle.ORIGINAL) {
                    Modifier.border(1.dp, borderBrush, shape)
                } else Modifier.border(0.75.dp, borderBrush, shape)
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        // Subtle radial prism glow inside the dark glass tile
        if (frameStyle == IconFrameStyle.DARK_GLASS) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            icon.primaryGlow.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        center = Offset(this.size.width * 0.5f, this.size.height * 0.55f),
                        radius = this.size.width * 0.55f
                    )
                )
            }
        }
        Icon(
            imageVector = icon.vector,
            contentDescription = icon.label,
            tint = iconTint,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

@Composable
fun CustomGlassIconTile(
    bitmap: ImageBitmap?,
    contentDescription: String,
    shapeOption: IconShapeOption,
    frameStyle: IconFrameStyle,
    imageScale: Float,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    onClick: (() -> Unit)? = null
) {
    val shape = iconShapeFor(shapeOption)
    val bgBrush = when (frameStyle) {
        IconFrameStyle.DARK_GLASS -> Brush.linearGradient(
            colors = listOf(Color(0xFF232C3F), Color(0xFF0E131D))
        )
        IconFrameStyle.SOFT -> Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f))
        )
        IconFrameStyle.ORIGINAL -> Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.Transparent)
        )
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            Color(0xFF38BDF8).copy(alpha = 0.26f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f)
            .clip(shape)
            .background(bgBrush)
            .then(
                if (frameStyle != IconFrameStyle.ORIGINAL) {
                    Modifier.border(1.dp, borderBrush, shape)
                } else Modifier
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            val contentScale = if (frameStyle == IconFrameStyle.ORIGINAL) ContentScale.Crop else ContentScale.Fit
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (frameStyle == IconFrameStyle.ORIGINAL) Modifier
                        else Modifier.padding(size * 0.12f).scale(imageScale)
                    )
                    .clip(if (frameStyle == IconFrameStyle.ORIGINAL) shape else RoundedCornerShape(10.dp))
            )
        }
    }
}

@Composable
fun GlassFloatingNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        cornerRadius = 32.dp,
        strong = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavPillItem(
                label = "Home",
                icon = Icons.Rounded.Home,
                selected = selectedTab == MainTab.HOME,
                onClick = { onSelectTab(MainTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = "Icons",
                icon = Icons.Rounded.GridView,
                selected = selectedTab == MainTab.ICONS,
                onClick = { onSelectTab(MainTab.ICONS) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = "Settings",
                icon = Icons.Rounded.Settings,
                selected = selectedTab == MainTab.SETTINGS,
                onClick = { onSelectTab(MainTab.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val bg by animateColorAsState(
        targetValue = if (selected) glass.accentCyan.copy(alpha = 0.20f) else Color.Transparent,
        label = "navBg"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) glass.accentCyan else glass.textSecondary,
        label = "navTint"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = tint,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun GlassAddFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    Box(
        modifier = modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        glass.accentCyan,
                        glass.accentTeal,
                        glass.accentViolet
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.16f))
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Add custom app icon",
            tint = Color(0xFF04101C),
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
fun GlassPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val bg = if (selected) glass.accentCyan.copy(alpha = 0.22f) else glass.glassSurface
    val border = if (selected) glass.accentCyan.copy(alpha = 0.72f) else glass.glassBorder
    val textColor = if (selected) glass.accentCyan else glass.textSecondary

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
