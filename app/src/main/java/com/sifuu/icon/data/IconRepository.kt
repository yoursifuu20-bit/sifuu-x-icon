package com.sifuu.icon.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

class IconRepository(private val context: Context) {

    private val iconsDir = File(context.filesDir, "custom_icons").apply { mkdirs() }
    private val metadataFile = File(context.filesDir, "custom_icons.json")

    fun getBuiltInIcons(): List<BuiltInIcon> = listOf(
        BuiltInIcon("camera", "Camera", Icons.Rounded.CameraAlt, Color(0xFF38BDF8), Color(0xFF0EA5E9)),
        BuiltInIcon("phone", "Phone", Icons.Rounded.Phone, Color(0xFF34D399), Color(0xFF10B981)),
        BuiltInIcon("messages", "Messages", Icons.Rounded.ChatBubble, Color(0xFF4ADE80), Color(0xFF22C55E)),
        BuiltInIcon("browser", "Browser", Icons.Rounded.Language, Color(0xFF60A5FA), Color(0xFF818CF8)),
        BuiltInIcon("music", "Music", Icons.Rounded.MusicNote, Color(0xFFFB7185), Color(0xFFE11D48)),
        BuiltInIcon("gallery", "Gallery", Icons.Rounded.PhotoLibrary, Color(0xFFC084FC), Color(0xFF38BDF8)),
        BuiltInIcon("clock", "Clock", Icons.Rounded.Schedule, Color(0xFFFBBF24), Color(0xFFF59E0B)),
        BuiltInIcon("calendar", "Calendar", Icons.Rounded.CalendarMonth, Color(0xFFF87171), Color(0xFFEF4444)),
        BuiltInIcon("settings", "Settings", Icons.Rounded.Settings, Color(0xFF94A3B8), Color(0xFF64748B)),
        BuiltInIcon("calculator", "Calculator", Icons.Rounded.Calculate, Color(0xFFFB923C), Color(0xFFF97316)),
        BuiltInIcon("files", "Files", Icons.Rounded.Folder, Color(0xFF2DD4BF), Color(0xFF0EA5E9)),
        BuiltInIcon("notes", "Notes", Icons.Rounded.Description, Color(0xFFFDE047), Color(0xFFF59E0B))
    )

    suspend fun loadCustomIcons(): List<CustomIconEntry> = withContext(Dispatchers.IO) {
        if (!metadataFile.exists()) return@withContext emptyList()
        runCatching {
            val raw = metadataFile.readText()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val path = obj.optString("imagePath")
                    if (path.isNotBlank() && File(path).exists()) {
                        val style = runCatching {
                            IconFrameStyle.valueOf(obj.optString("frameStyle", IconFrameStyle.DARK_GLASS.name))
                        }.getOrDefault(IconFrameStyle.DARK_GLASS)
                        add(
                            CustomIconEntry(
                                packageName = obj.getString("packageName"),
                                appName = obj.optString("appName", obj.getString("packageName")),
                                displayLabel = obj.optString("displayLabel", obj.optString("appName")),
                                imagePath = path,
                                frameStyle = style,
                                scale = obj.optDouble("scale", 0.88).toFloat().coerceIn(0.55f, 1.2f),
                                updatedAt = obj.optLong("updatedAt", 0L)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    suspend fun saveCustomIcon(
        packageName: String,
        appName: String,
        displayLabel: String,
        sourceBitmap: Bitmap,
        frameStyle: IconFrameStyle,
        scale: Float
    ): List<CustomIconEntry> = withContext(Dispatchers.IO) {
        val current = loadCustomIcons().toMutableList()

        // Remove previous PNG file for the same app package if replacing
        current.find { it.packageName == packageName }?.let { old ->
            runCatching { File(old.imagePath).delete() }
        }
        current.removeAll { it.packageName == packageName }

        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(iconsDir, "${safePkg}_${System.currentTimeMillis()}.png")

        val resized = scaleBitmapToSquareMax(sourceBitmap, 512)
        FileOutputStream(file).use { out ->
            resized.compress(Bitmap.CompressFormat.PNG, 95, out)
        }

        val entry = CustomIconEntry(
            packageName = packageName,
            appName = appName,
            displayLabel = displayLabel.ifBlank { appName },
            imagePath = file.absolutePath,
            frameStyle = frameStyle,
            scale = scale.coerceIn(0.55f, 1.2f),
            updatedAt = System.currentTimeMillis()
        )
        current.add(0, entry)
        persistMetadata(current)
        current
    }

    suspend fun deleteCustomIcon(packageName: String): List<CustomIconEntry> = withContext(Dispatchers.IO) {
        val current = loadCustomIcons().toMutableList()
        current.find { it.packageName == packageName }?.let { old ->
            runCatching { File(old.imagePath).delete() }
        }
        current.removeAll { it.packageName == packageName }
        persistMetadata(current)
        current
    }

    suspend fun clearAllCustomIcons(): List<CustomIconEntry> = withContext(Dispatchers.IO) {
        iconsDir.listFiles()?.forEach { runCatching { it.delete() } }
        runCatching { metadataFile.delete() }
        emptyList()
    }

    suspend fun exportJson(entries: List<CustomIconEntry>): String = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("app", "Sifuu X Icon")
            put("package", context.packageName)
            put("count", entries.size)
            val arr = JSONArray()
            entries.forEach { entry ->
                arr.put(
                    JSONObject().apply {
                        put("packageName", entry.packageName)
                        put("appName", entry.appName)
                        put("displayLabel", entry.displayLabel)
                        put("frameStyle", entry.frameStyle.name)
                        put("scale", entry.scale)
                        put("updatedAt", entry.updatedAt)
                    }
                )
            }
            put("customIcons", arr)
        }
        root.toString(2)
    }

    private fun persistMetadata(entries: List<CustomIconEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("packageName", entry.packageName)
                    put("appName", entry.appName)
                    put("displayLabel", entry.displayLabel)
                    put("imagePath", entry.imagePath)
                    put("frameStyle", entry.frameStyle.name)
                    put("scale", entry.scale.toDouble())
                    put("updatedAt", entry.updatedAt)
                }
            )
        }
        metadataFile.writeText(array.toString(2))
    }

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val seen = HashSet<String>()
        val list = ArrayList<InstalledApp>(resolveInfos.size)

        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
            val iconBitmap = runCatching {
                val drawable = info.loadIcon(pm)
                drawableToBitmap(drawable, 128).asImageBitmap()
            }.getOrNull()
            list.add(InstalledApp(packageName = pkg, label = label, icon = iconBitmap))
        }
        list.sortedBy { it.label.lowercase() }
    }

    suspend fun loadAppIcon(packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawableToBitmap(drawable, 192).asImageBitmap()
        }.getOrNull()
    }

    suspend fun decodeBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }

    suspend fun loadCustomIconBitmap(path: String): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        }.getOrNull()
    }

    suspend fun saveRenderedIconToGallery(
        sourceBitmap: Bitmap,
        name: String,
        shapeOption: IconShapeOption,
        frameStyle: IconFrameStyle,
        scale: Float
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val rendered = renderStyledIconBitmap(
                source = sourceBitmap,
                shapeOption = shapeOption,
                frameStyle = frameStyle,
                imageScale = scale,
                sizePx = 512
            )
            val safeName = name
                .lowercase()
                .replace(Regex("[^a-z0-9_-]+"), "_")
                .trim('_')
                .ifBlank { "icon" }
            val fileName = "SifuuXIcon_${safeName}_${System.currentTimeMillis()}.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SifuuXIcon")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@runCatching null
                resolver.openOutputStream(uri)?.use { out ->
                    if (!rendered.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        resolver.delete(uri, null, null)
                        return@runCatching null
                    }
                } ?: run {
                    resolver.delete(uri, null, null)
                    return@runCatching null
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Pictures/SifuuXIcon/$fileName"
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "SifuuXIcon"
                ).apply { mkdirs() }
                val outFile = File(dir, fileName)
                FileOutputStream(outFile).use { out ->
                    rendered.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(outFile.absolutePath),
                    arrayOf("image/png"),
                    null
                )
                "Pictures/SifuuXIcon/$fileName"
            }
        }.getOrNull()
    }

    suspend fun saveEntryToGallery(
        entry: CustomIconEntry,
        shapeOption: IconShapeOption
    ): String? = withContext(Dispatchers.IO) {
        val raw = BitmapFactory.decodeFile(entry.imagePath) ?: return@withContext null
        saveRenderedIconToGallery(
            sourceBitmap = raw,
            name = entry.displayLabel.ifBlank { entry.appName },
            shapeOption = shapeOption,
            frameStyle = entry.frameStyle,
            scale = entry.scale
        )
    }

    private fun renderStyledIconBitmap(
        source: Bitmap,
        shapeOption: IconShapeOption,
        frameStyle: IconFrameStyle,
        imageScale: Float,
        sizePx: Int
    ): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val s = sizePx.toFloat()
        val rect = RectF(0f, 0f, s, s)

        val clipPath = Path().apply {
            when (shapeOption) {
                IconShapeOption.SQUIRCLE -> addRoundRect(rect, s * 0.28f, s * 0.28f, Path.Direction.CW)
                IconShapeOption.ROUNDED -> addRoundRect(rect, s * 0.18f, s * 0.18f, Path.Direction.CW)
                IconShapeOption.CIRCLE -> addCircle(s / 2f, s / 2f, s / 2f, Path.Direction.CW)
            }
        }

        val saveCount = canvas.save()
        canvas.clipPath(clipPath)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Draw frame background
        when (frameStyle) {
            IconFrameStyle.DARK_GLASS -> {
                paint.shader = LinearGradient(
                    0f, 0f, s, s,
                    intArrayOf(0xFF232C3F.toInt(), 0xFF0E131D.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, paint)

                // Soft prism radial sheen inside dark glass tile
                paint.shader = RadialGradient(
                    s * 0.28f, s * 0.20f, s * 0.72f,
                    intArrayOf(0x3838BDF8, 0x0038BDF8),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, paint)

                paint.shader = RadialGradient(
                    s * 0.80f, s * 0.82f, s * 0.65f,
                    intArrayOf(0x2EA78BFA, 0x00A78BFA),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, paint)
                paint.shader = null
            }

            IconFrameStyle.SOFT -> {
                paint.shader = LinearGradient(
                    0f, 0f, s, s,
                    intArrayOf(0x38FFFFFF, 0x14FFFFFF),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, paint)
                paint.shader = null
            }

            IconFrameStyle.ORIGINAL -> {
                // Transparent outside the cropped image
            }
        }

        // Draw logo image
        if (frameStyle == IconFrameStyle.ORIGINAL) {
            val srcSize = min(source.width, source.height)
            val left = (source.width - srcSize) / 2
            val top = (source.height - srcSize) / 2
            val srcRect = Rect(left, top, left + srcSize, top + srcSize)
            canvas.drawBitmap(source, srcRect, rect, paint)
        } else {
            val innerArea = s * 0.76f * imageScale.coerceIn(0.55f, 1.20f)
            val ratio = min(innerArea / source.width.toFloat(), innerArea / source.height.toFloat())
            val drawW = source.width * ratio
            val drawH = source.height * ratio
            val dx = (s - drawW) / 2f
            val dy = (s - drawH) / 2f
            val dstRect = RectF(dx, dy, dx + drawW, dy + drawH)

            val logoSave = canvas.save()
            val logoCorner = min(drawW, drawH) * 0.16f
            val logoClip = Path().apply {
                addRoundRect(dstRect, logoCorner, logoCorner, Path.Direction.CW)
            }
            canvas.clipPath(logoClip)
            canvas.drawBitmap(source, null, dstRect, paint)
            canvas.restoreToCount(logoSave)
        }

        // Subtle glass specular rim border
        if (frameStyle != IconFrameStyle.ORIGINAL) {
            val strokeWidth = s * 0.014f
            val half = strokeWidth / 2f
            val borderRect = RectF(half, half, s - half, s - half)
            val borderPath = Path().apply {
                when (shapeOption) {
                    IconShapeOption.SQUIRCLE -> addRoundRect(borderRect, s * 0.28f - half, s * 0.28f - half, Path.Direction.CW)
                    IconShapeOption.ROUNDED -> addRoundRect(borderRect, s * 0.18f - half, s * 0.18f - half, Path.Direction.CW)
                    IconShapeOption.CIRCLE -> addCircle(s / 2f, s / 2f, s / 2f - half, Path.Direction.CW)
                }
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
                shader = LinearGradient(
                    0f, 0f, s, s,
                    intArrayOf(0x70FFFFFF, 0x4538BDF8, 0x18FFFFFF),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(borderPath, borderPaint)
        }

        canvas.restoreToCount(saveCount)
        return output
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun scaleBitmapToSquareMax(src: Bitmap, targetSize: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= 0 || h <= 0) return src
        val ratio = min(targetSize.toFloat() / w, targetSize.toFloat() / h)
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}
