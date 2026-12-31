package com.sifuu.icon.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector

enum class MainTab(val label: String) {
    HOME("Home"),
    ICONS("Icons"),
    SETTINGS("Settings")
}

enum class IconShapeOption(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED("Rounded"),
    CIRCLE("Circle")
}

enum class IconFrameStyle(val label: String) {
    DARK_GLASS("Glass"),
    SOFT("Soft"),
    ORIGINAL("Raw")
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    AMOLED("AMOLED"),
    SYSTEM("System")
}

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?
)

data class CustomIconEntry(
    val packageName: String,
    val appName: String,
    val displayLabel: String,
    val imagePath: String,
    val frameStyle: IconFrameStyle = IconFrameStyle.DARK_GLASS,
    val scale: Float = 0.88f,
    val updatedAt: Long = System.currentTimeMillis()
)

data class BuiltInIcon(
    val id: String,
    val label: String,
    val vector: ImageVector,
    val primaryGlow: Color,
    val secondaryGlow: Color
)

data class AppUiSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val useMaterialYou: Boolean = false,
    val iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    val frameStyle: IconFrameStyle = IconFrameStyle.DARK_GLASS
)
