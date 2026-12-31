package com.sifuu.icon.data

import android.content.Context

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("sifuu_x_icon_prefs", Context.MODE_PRIVATE)

    fun load(): AppUiSettings {
        val theme = prefs.getString("theme_mode", ThemeMode.DARK.name)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.DARK
        val shape = prefs.getString("icon_shape", IconShapeOption.SQUIRCLE.name)
            ?.let { runCatching { IconShapeOption.valueOf(it) }.getOrNull() }
            ?: IconShapeOption.SQUIRCLE
        val style = prefs.getString("frame_style", IconFrameStyle.DARK_GLASS.name)
            ?.let { runCatching { IconFrameStyle.valueOf(it) }.getOrNull() }
            ?: IconFrameStyle.DARK_GLASS
        val materialYou = prefs.getBoolean("material_you", false)

        return AppUiSettings(
            themeMode = theme,
            useMaterialYou = materialYou,
            iconShape = shape,
            frameStyle = style
        )
    }

    fun save(settings: AppUiSettings) {
        prefs.edit()
            .putString("theme_mode", settings.themeMode.name)
            .putBoolean("material_you", settings.useMaterialYou)
            .putString("icon_shape", settings.iconShape.name)
            .putString("frame_style", settings.frameStyle.name)
            .apply()
    }
}
