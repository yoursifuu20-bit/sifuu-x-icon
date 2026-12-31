package com.sifuu.icon.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sifuu.icon.data.IconFrameStyle
import com.sifuu.icon.data.IconShapeOption
import com.sifuu.icon.data.InstalledApp
import com.sifuu.icon.ui.theme.LocalGlassPalette

@Composable
fun CustomIconEditorDialog(
    app: InstalledApp,
    pickedBitmap: Bitmap,
    initialShape: IconShapeOption,
    initialFrameStyle: IconFrameStyle,
    onDismiss: () -> Unit,
    onSave: (displayLabel: String, frameStyle: IconFrameStyle, scale: Float, saveToGallery: Boolean) -> Unit
) {
    val glass = LocalGlassPalette.current
    val previewBitmap = remember(pickedBitmap) { pickedBitmap.asImageBitmap() }
    var displayLabel by remember(app.packageName) { mutableStateOf(app.label) }
    var frameStyle by remember { mutableStateOf(initialFrameStyle) }
    var scale by remember { mutableFloatStateOf(0.92f) }
    var saveToGallery by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            cornerRadius = 28.dp,
            strong = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (glass.isDark) Color(0xD90B111E) else Color(0xF5FFFFFF))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Custom Icon Preview",
                    color = glass.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = app.packageName,
                    color = glass.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(18.dp))

                // Before -> After preview
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, glass.glassBorder, RoundedCornerShape(16.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(glass.glassSurface)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Current", color = glass.textSecondary, fontSize = 11.sp)
                    }

                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = glass.accentCyan,
                        modifier = Modifier.size(22.dp)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CustomGlassIconTile(
                            bitmap = previewBitmap,
                            contentDescription = displayLabel,
                            shapeOption = initialShape,
                            frameStyle = frameStyle,
                            imageScale = scale,
                            size = 76.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("New Logo", color = glass.accentCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(18.dp))

                OutlinedTextField(
                    value = displayLabel,
                    onValueChange = { displayLabel = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = glass.accentCyan,
                        unfocusedBorderColor = glass.glassBorder,
                        focusedTextColor = glass.textPrimary,
                        unfocusedTextColor = glass.textPrimary,
                        focusedLabelColor = glass.accentCyan,
                        unfocusedLabelColor = glass.textSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))

                // Frame style selector
                Text(
                    text = "Icon Frame",
                    color = glass.textSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconFrameStyle.entries.forEach { style ->
                        GlassPillChip(
                            label = style.label,
                            selected = frameStyle == style,
                            onClick = { frameStyle = style },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (frameStyle != IconFrameStyle.ORIGINAL) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Logo Scale", color = glass.textSecondary, fontSize = 12.sp)
                        Text(
                            text = "${(scale * 100).toInt()}%",
                            color = glass.accentCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Slider(
                        value = scale,
                        onValueChange = { scale = it },
                        valueRange = 0.55f..1.20f,
                        colors = SliderDefaults.colors(
                            thumbColor = glass.accentCyan,
                            activeTrackColor = glass.accentCyan,
                            inactiveTrackColor = glass.glassSurfaceStrong
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Save PNG to Gallery",
                            color = glass.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Pictures/SifuuXIcon/ (512×512 PNG)",
                            color = glass.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = saveToGallery,
                        onCheckedChange = { saveToGallery = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF04101C),
                            checkedTrackColor = glass.accentCyan
                        )
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = glass.textSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(displayLabel.trim(), frameStyle, scale, saveToGallery) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = glass.accentCyan,
                            contentColor = Color(0xFF04101C)
                        )
                    ) {
                        Text(if (saveToGallery) "Save & Export" else "Save Icon", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
