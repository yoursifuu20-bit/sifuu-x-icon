package com.sifuu.icon

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sifuu.icon.data.AppPreferences
import com.sifuu.icon.data.AppUiSettings
import com.sifuu.icon.data.BuiltInIcon
import com.sifuu.icon.data.CustomIconEntry
import com.sifuu.icon.data.IconRepository
import com.sifuu.icon.data.InstalledApp
import com.sifuu.icon.data.MainTab
import com.sifuu.icon.ui.components.AppPickerSheet
import com.sifuu.icon.ui.components.BuiltInGlassIconTile
import com.sifuu.icon.ui.components.CustomGlassIconTile
import com.sifuu.icon.ui.components.CustomIconEditorDialog
import com.sifuu.icon.ui.components.GlassAddFab
import com.sifuu.icon.ui.components.GlassCard
import com.sifuu.icon.ui.components.GlassFloatingNavBar
import com.sifuu.icon.ui.components.PrismBackground
import com.sifuu.icon.ui.screens.HomeScreen
import com.sifuu.icon.ui.screens.IconsScreen
import com.sifuu.icon.ui.screens.SettingsScreen
import com.sifuu.icon.ui.theme.LocalGlassPalette
import com.sifuu.icon.ui.theme.SifuuXIconTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = AppPreferences(applicationContext)
        val repository = IconRepository(applicationContext)
        setContent {
            var settings by remember { mutableStateOf(prefs.load()) }
            SifuuXIconTheme(
                themeMode = settings.themeMode,
                useMaterialYou = settings.useMaterialYou
            ) {
                SifuuXIconApp(
                    repository = repository,
                    settings = settings,
                    onUpdateSettings = { updated ->
                        settings = updated
                        prefs.save(updated)
                    }
                )
            }
        }
    }
}

@Composable
private fun SifuuXIconApp(
    repository: IconRepository,
    settings: AppUiSettings,
    onUpdateSettings: (AppUiSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val builtInIcons = remember { repository.getBuiltInIcons() }
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var customIcons by remember { mutableStateOf<List<CustomIconEntry>>(emptyList()) }
    val customBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }

    // Installed apps state (loaded lazily when + is tapped)
    var showAppPicker by remember { mutableStateOf(false) }
    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var isLoadingApps by remember { mutableStateOf(false) }

    // Gallery pick -> editor flow
    var pendingApp by remember { mutableStateOf<InstalledApp?>(null) }
    var pendingBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Preview detail dialogs
    var selectedCustomDetail by remember { mutableStateOf<CustomIconEntry?>(null) }
    var selectedBuiltInDetail by remember { mutableStateOf<BuiltInIcon?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val app = pendingApp ?: return@rememberLauncherForActivityResult
        if (uri == null) {
            pendingApp = null
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val bitmap = repository.decodeBitmapFromUri(uri)
            if (bitmap != null) {
                pendingBitmap = bitmap
            } else {
                pendingApp = null
                snackbarHostState.showSnackbar("Could not load selected image")
            }
        }
    }

    // Load saved custom icons & their cached ImageBitmaps on start
    LaunchedEffect(Unit) {
        val loaded = repository.loadCustomIcons()
        customIcons = loaded
        loaded.forEach { entry ->
            repository.loadCustomIconBitmap(entry.imagePath)?.let { bmp ->
                customBitmaps[entry.packageName] = bmp
            }
        }
    }

    fun openAddFlow() {
        showAppPicker = true
        if (installedApps.isEmpty() && !isLoadingApps) {
            scope.launch {
                isLoadingApps = true
                installedApps = repository.loadInstalledApps()
                isLoadingApps = false
            }
        }
    }

    fun launchGalleryForApp(app: InstalledApp) {
        pendingApp = app
        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    PrismBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            when (selectedTab) {
                MainTab.HOME -> HomeScreen(
                    builtInIcons = builtInIcons,
                    customIcons = customIcons,
                    customBitmaps = customBitmaps,
                    settings = settings,
                    onChangeShape = { onUpdateSettings(settings.copy(iconShape = it)) },
                    onChangeFrameStyle = { onUpdateSettings(settings.copy(frameStyle = it)) },
                    onClickCustomIcon = { selectedCustomDetail = it },
                    onClickBuiltInIcon = { selectedBuiltInDetail = it }
                )

                MainTab.ICONS -> IconsScreen(
                    builtInIcons = builtInIcons,
                    customIcons = customIcons,
                    customBitmaps = customBitmaps,
                    settings = settings,
                    onClickCustomIcon = { selectedCustomDetail = it },
                    onClickBuiltInIcon = { selectedBuiltInDetail = it }
                )

                MainTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    customIconCount = customIcons.size,
                    onUpdateSettings = onUpdateSettings,
                    onSaveAllToGallery = {
                        scope.launch {
                            var saved = 0
                            customIcons.forEach { entry ->
                                val result = repository.saveEntryToGallery(entry, settings.iconShape)
                                if (result != null) saved++
                            }
                            snackbarHostState.showSnackbar(
                                if (saved > 0) "Saved $saved PNG(s) to Pictures/SifuuXIcon/"
                                else "Could not save PNGs to gallery"
                            )
                        }
                    },
                    onExportJson = {
                        scope.launch {
                            val json = repository.exportJson(customIcons)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "Sifuu X Icon Custom Mapping")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export JSON"))
                        }
                    },
                    onClearCustomIcons = {
                        scope.launch {
                            customIcons = repository.clearAllCustomIcons()
                            customBitmaps.clear()
                            snackbarHostState.showSnackbar("All custom icons removed")
                        }
                    }
                )
            }

            // Snackbar above bottom bar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 164.dp, start = 20.dp, end = 20.dp)
            )

            // Prominent + Floating Action Button (adds custom icon for any installed app)
            GlassAddFab(
                onClick = ::openAddFlow,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 92.dp)
            )

            // Floating Liquid Glass bottom navigation (Home, Icons, Settings — NO Apply, NO Request)
            GlassFloatingNavBar(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            )
        }
    }

    // Step 1: Installed Apps Picker Sheet
    if (showAppPicker) {
        AppPickerSheet(
            apps = installedApps,
            isLoading = isLoadingApps,
            customPackages = customIcons.map { it.packageName }.toSet(),
            onDismiss = { showAppPicker = false },
            onSelectApp = { app ->
                showAppPicker = false
                launchGalleryForApp(app)
            }
        )
    }

    // Step 2: Custom Logo Preview & Save Dialog
    val appToEdit = pendingApp
    val bitmapToEdit = pendingBitmap
    if (appToEdit != null && bitmapToEdit != null) {
        CustomIconEditorDialog(
            app = appToEdit,
            pickedBitmap = bitmapToEdit,
            initialShape = settings.iconShape,
            initialFrameStyle = settings.frameStyle,
            onDismiss = {
                pendingBitmap = null
                pendingApp = null
            },
            onSave = { displayLabel, frameStyle, scale, saveToGallery ->
                scope.launch {
                    val updated = repository.saveCustomIcon(
                        packageName = appToEdit.packageName,
                        appName = appToEdit.label,
                        displayLabel = displayLabel,
                        sourceBitmap = bitmapToEdit,
                        frameStyle = frameStyle,
                        scale = scale
                    )
                    customIcons = updated
                    updated.find { it.packageName == appToEdit.packageName }?.let { entry ->
                        repository.loadCustomIconBitmap(entry.imagePath)?.let { savedBmp ->
                            customBitmaps[entry.packageName] = savedBmp
                        }
                    }
                    val galleryPath = if (saveToGallery) {
                        repository.saveRenderedIconToGallery(
                            sourceBitmap = bitmapToEdit,
                            name = displayLabel.ifBlank { appToEdit.label },
                            shapeOption = settings.iconShape,
                            frameStyle = frameStyle,
                            scale = scale
                        )
                    } else null
                    pendingBitmap = null
                    pendingApp = null
                    val message = when {
                        saveToGallery && galleryPath != null -> "Saved to Pictures/SifuuXIcon/ · Long press app → Edit → Icon → Photos"
                        saveToGallery -> "Saved in app (gallery export failed)"
                        else -> "Saved custom icon for ${appToEdit.label}"
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }
        )
    }

    // Custom Icon Detail Dialog
    selectedCustomDetail?.let { entry ->
        val glass = LocalGlassPalette.current
        Dialog(onDismissRequest = { selectedCustomDetail = null }) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp, strong = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (glass.isDark) Color(0xE60B111E) else Color(0xF5FFFFFF))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomGlassIconTile(
                        bitmap = customBitmaps[entry.packageName],
                        contentDescription = entry.displayLabel,
                        shapeOption = settings.iconShape,
                        frameStyle = entry.frameStyle,
                        imageScale = entry.scale,
                        size = 96.dp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = entry.displayLabel,
                        color = glass.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.packageName,
                        color = glass.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                val savedPath = repository.saveEntryToGallery(entry, settings.iconShape)
                                selectedCustomDetail = null
                                snackbarHostState.showSnackbar(
                                    if (savedPath != null) "Saved to Pictures/SifuuXIcon/"
                                    else "Could not save PNG to gallery"
                                )
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = glass.accentCyan,
                            contentColor = Color(0xFF04101C)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save PNG to Gallery", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = {
                                scope.launch {
                                    customIcons = repository.deleteCustomIcon(entry.packageName)
                                    customBitmaps.remove(entry.packageName)
                                    selectedCustomDetail = null
                                    snackbarHostState.showSnackbar("Custom icon removed")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Delete", color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = {
                                selectedCustomDetail = null
                                scope.launch {
                                    val icon = installedApps.find { it.packageName == entry.packageName }?.icon
                                        ?: repository.loadAppIcon(entry.packageName)
                                    launchGalleryForApp(
                                        InstalledApp(
                                            packageName = entry.packageName,
                                            label = entry.appName,
                                            icon = icon
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Replace", color = glass.accentCyan, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    // Built-in Icon Detail Dialog
    selectedBuiltInDetail?.let { icon ->
        val glass = LocalGlassPalette.current
        Dialog(onDismissRequest = { selectedBuiltInDetail = null }) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp, strong = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (glass.isDark) Color(0xE60B111E) else Color(0xF5FFFFFF))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BuiltInGlassIconTile(
                        icon = icon,
                        shapeOption = settings.iconShape,
                        frameStyle = settings.frameStyle,
                        size = 96.dp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = icon.label,
                        color = glass.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Built-in Liquid Glass Icon",
                        color = glass.textSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    TextButton(onClick = { selectedBuiltInDetail = null }) {
                        Text("Close", color = glass.accentCyan, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
