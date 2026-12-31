package com.sifuu.icon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sifuu.icon.data.AppUiSettings
import com.sifuu.icon.data.BuiltInIcon
import com.sifuu.icon.data.CustomIconEntry
import com.sifuu.icon.ui.components.BuiltInGlassIconTile
import com.sifuu.icon.ui.components.CustomGlassIconTile
import com.sifuu.icon.ui.components.GlassPillChip
import com.sifuu.icon.ui.theme.LocalGlassPalette

private enum class IconFilter { ALL, CUSTOM, BUILT_IN }

private sealed interface GridIconItem {
    val key: String
    val label: String

    data class Custom(val entry: CustomIconEntry) : GridIconItem {
        override val key: String = "custom:${entry.packageName}"
        override val label: String = entry.displayLabel
    }

    data class BuiltIn(val icon: BuiltInIcon) : GridIconItem {
        override val key: String = "builtin:${icon.id}"
        override val label: String = icon.label
    }
}

@Composable
fun IconsScreen(
    builtInIcons: List<BuiltInIcon>,
    customIcons: List<CustomIconEntry>,
    customBitmaps: Map<String, ImageBitmap>,
    settings: AppUiSettings,
    onClickCustomIcon: (CustomIconEntry) -> Unit,
    onClickBuiltInIcon: (BuiltInIcon) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(IconFilter.ALL) }

    val items = remember(builtInIcons, customIcons, query, filter) {
        val q = query.trim().lowercase()
        buildList {
            if (filter != IconFilter.BUILT_IN) {
                customIcons
                    .filter {
                        q.isEmpty() ||
                            it.displayLabel.lowercase().contains(q) ||
                            it.appName.lowercase().contains(q) ||
                            it.packageName.lowercase().contains(q)
                    }
                    .forEach { add(GridIconItem.Custom(it)) }
            }
            if (filter != IconFilter.CUSTOM) {
                builtInIcons
                    .filter { q.isEmpty() || it.label.lowercase().contains(q) }
                    .forEach { add(GridIconItem.BuiltIn(it)) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp)
    ) {
        Text(
            text = "Icons",
            color = glass.textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
        Text(
            text = "${customIcons.size} custom · ${builtInIcons.size} built-in",
            color = glass.textSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Search icons or package…", color = glass.textSecondary, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accentCyan) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = glass.textSecondary)
                    }
                }
            },
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = glass.accentCyan,
                unfocusedBorderColor = glass.glassBorder,
                focusedTextColor = glass.textPrimary,
                unfocusedTextColor = glass.textPrimary,
                focusedContainerColor = glass.glassSurface,
                unfocusedContainerColor = glass.glassSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassPillChip(
                label = "All",
                selected = filter == IconFilter.ALL,
                onClick = { filter = IconFilter.ALL }
            )
            GlassPillChip(
                label = "Custom (${customIcons.size})",
                selected = filter == IconFilter.CUSTOM,
                onClick = { filter = IconFilter.CUSTOM }
            )
            GlassPillChip(
                label = "Built-in (${builtInIcons.size})",
                selected = filter == IconFilter.BUILT_IN,
                onClick = { filter = IconFilter.BUILT_IN }
            )
        }

        Spacer(Modifier.height(14.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = glass.textSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (filter == IconFilter.CUSTOM && customIcons.isEmpty()) {
                            "No custom icons yet — tap + to add one"
                        } else {
                            "No icons found"
                        },
                        color = glass.textSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 128.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(items, key = { it.key }) { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        when (item) {
                            is GridIconItem.Custom -> {
                                Box {
                                    CustomGlassIconTile(
                                        bitmap = customBitmaps[item.entry.packageName],
                                        contentDescription = item.label,
                                        shapeOption = settings.iconShape,
                                        frameStyle = item.entry.frameStyle,
                                        imageScale = item.entry.scale,
                                        size = 66.dp,
                                        onClick = { onClickCustomIcon(item.entry) }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp)
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(glass.accentCyan)
                                            .border(1.dp, Color(0xFF060911), CircleShape)
                                    )
                                }
                            }
                            is GridIconItem.BuiltIn -> {
                                BuiltInGlassIconTile(
                                    icon = item.icon,
                                    shapeOption = settings.iconShape,
                                    frameStyle = settings.frameStyle,
                                    size = 66.dp,
                                    onClick = { onClickBuiltInIcon(item.icon) }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.label,
                            color = glass.textPrimary.copy(alpha = 0.88f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
