package com.sifuu.icon.ui.screens

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sifuu.icon.BuildConfig
import com.sifuu.icon.data.AppUiSettings
import com.sifuu.icon.data.IconFrameStyle
import com.sifuu.icon.data.IconShapeOption
import com.sifuu.icon.data.ThemeMode
import com.sifuu.icon.ui.components.GlassCard
import com.sifuu.icon.ui.components.GlassPillChip
import com.sifuu.icon.ui.theme.LocalGlassPalette

@Composable
fun SettingsScreen(
    settings: AppUiSettings,
    customIconCount: Int,
    onUpdateSettings: (AppUiSettings) -> Unit,
    onSaveAllToGallery: () -> Unit,
    onExportJson: () -> Unit,
    onClearCustomIcons: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Settings",
            color = glass.textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
        Text(
            text = "Customize appearance & local icon library",
            color = glass.textSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(2.dp))

        // Appearance card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Appearance",
                    color = glass.accentCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Theme", color = glass.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            GlassPillChip(
                                label = mode.label,
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings(settings.copy(themeMode = mode)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Material You", color = glass.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Dynamic colors from wallpaper", color = glass.textSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = settings.useMaterialYou,
                            onCheckedChange = { onUpdateSettings(settings.copy(useMaterialYou = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF04101C),
                                checkedTrackColor = glass.accentCyan
                            )
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Default Icon Shape", color = glass.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconShapeOption.entries.forEach { shape ->
                            GlassPillChip(
                                label = shape.label,
                                selected = settings.iconShape == shape,
                                onClick = { onUpdateSettings(settings.copy(iconShape = shape)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Default Preview Style", color = glass.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconFrameStyle.entries.forEach { style ->
                            GlassPillChip(
                                label = style.label,
                                selected = settings.frameStyle == style,
                                onClick = { onUpdateSettings(settings.copy(frameStyle = style)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Custom Icons Library card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Custom Icons ($customIconCount)",
                    color = glass.accentCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = customIconCount > 0, onClick = onSaveAllToGallery)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Download,
                        contentDescription = null,
                        tint = if (customIconCount > 0) glass.accentCyan else glass.textSecondary.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Save All PNGs to Gallery",
                            color = if (customIconCount > 0) glass.textPrimary else glass.textSecondary.copy(alpha = 0.5f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Exports 512×512 PNGs to Pictures/SifuuXIcon/",
                            color = glass.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = customIconCount > 0, onClick = onExportJson)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Share,
                        contentDescription = null,
                        tint = if (customIconCount > 0) glass.textPrimary else glass.textSecondary.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Export Mapping JSON",
                            color = if (customIconCount > 0) glass.textPrimary else glass.textSecondary.copy(alpha = 0.5f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Share saved app icon metadata as JSON",
                            color = glass.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = customIconCount > 0) { showClearConfirm = true }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = if (customIconCount > 0) Color(0xFFF87171) else glass.textSecondary.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Clear All Custom Icons",
                            color = if (customIconCount > 0) Color(0xFFF87171) else glass.textSecondary.copy(alpha = 0.5f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Remove all uploaded gallery icons from this app",
                            color = glass.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // About card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "About",
                    color = glass.accentCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Sifuu X Icon v${BuildConfig.VERSION_NAME}",
                    color = glass.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = BuildConfig.APPLICATION_ID,
                    color = glass.textSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Clean · Local Storage Only · No Ads",
                    color = glass.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = if (glass.isDark) Color(0xFF0E1525) else Color.White,
            title = { Text("Clear all custom icons?", color = glass.textPrimary) },
            text = {
                Text(
                    "This deletes all $customIconCount uploaded gallery icons saved in Sifuu X Icon.",
                    color = glass.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearCustomIcons()
                    }
                ) {
                    Text("Clear All", color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = glass.textSecondary)
                }
            }
        )
    }
}
