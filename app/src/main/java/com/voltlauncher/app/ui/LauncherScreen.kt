package com.voltlauncher.app.ui

import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.voltlauncher.app.battery.BatteryState
import com.voltlauncher.app.battery.BatteryStyleConfig
import com.voltlauncher.app.launcher.AppInfo
import com.voltlauncher.app.launcher.launchApp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LauncherScreen(
    battery: BatteryState,
    config: BatteryStyleConfig,
    apps: List<AppInfo>,
    onConfigChange: (BatteryStyleConfig) -> Unit
) {
    val context = LocalContext.current
    var showDrawer by remember { mutableStateOf(false) }
    var showCustomizer by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = showDrawer || showCustomizer) {
        when {
            showCustomizer -> showCustomizer = false
            showDrawer -> {
                showDrawer = false
                searchQuery = ""
            }
        }
    }

    // Live clock for home screen
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

    val dockApps = remember(apps, config.dockPackages) {
        if (config.dockPackages.isNotEmpty()) {
            config.dockPackages.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
        } else {
            apps.take(4)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.25f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.45f)
                    )
                )
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -30f && !showDrawer) {
                        showDrawer = true
                    }
                }
            }
    ) {
        // Home Screen Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Tune button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = { showCustomizer = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Customize Battery",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Clock & Date
            Text(
                text = timeFormat.format(Date(nowMillis)),
                color = Color.White,
                fontSize = 54.sp,
                fontWeight = FontWeight.Light
            )
            Text(
                text = dateFormat.format(Date(nowMillis)),
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Custom Battery Percentage Display
            BatteryDisplayWidget(
                battery = battery,
                config = config,
                onClick = { showCustomizer = true }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap battery to customize",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Swipe up / All Apps button
            IconButton(
                onClick = { showDrawer = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = "All Apps",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.forEach { app ->
                    AppIconTile(
                        app = app,
                        showLabel = false,
                        onClick = { launchApp(context, app.packageName) },
                        onLongClick = {
                            val updated = config.dockPackages.filterNot { it == app.packageName }
                            onConfigChange(config.copy(dockPackages = updated))
                        }
                    )
                }
            }
        }

        // App Drawer Overlay
        AnimatedVisibility(
            visible = showDrawer,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            AppDrawerOverlay(
                apps = apps,
                dockPackages = config.dockPackages,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onAppClick = { app ->
                    showDrawer = false
                    searchQuery = ""
                    launchApp(context, app.packageName)
                },
                onTogglePin = { app ->
                    val current = config.dockPackages.toMutableList()
                    if (current.contains(app.packageName)) {
                        current.remove(app.packageName)
                    } else if (current.size < 5) {
                        current.add(app.packageName)
                    }
                    onConfigChange(config.copy(dockPackages = current))
                },
                onClose = {
                    showDrawer = false
                    searchQuery = ""
                }
            )
        }

        // Battery Customizer Sheet
        if (showCustomizer) {
            BatteryCustomizerSheet(
                battery = battery,
                config = config,
                onConfigChange = onConfigChange,
                onDismiss = { showCustomizer = false }
            )
        }
    }
}

@Composable
private fun AppDrawerOverlay(
    apps: List<AppInfo>,
    dockPackages: List<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onTogglePin: (AppInfo) -> Unit,
    onClose: () -> Unit
) {
    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) {
            apps
        } else {
            apps.filter { it.label.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE101216))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search apps...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF40C4FF),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close App Drawer",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Long-press an app to pin/unpin from dock (max 5)",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                val isPinned = dockPackages.contains(app.packageName)
                AppIconTile(
                    app = app,
                    showLabel = true,
                    isPinned = isPinned,
                    onClick = { onAppClick(app) },
                    onLongClick = { onTogglePin(app) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppIconTile(
    app: AppInfo,
    showLabel: Boolean,
    isPinned: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        drawableToImageBitmap(app.icon)
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            bitmap = iconBitmap,
            contentDescription = app.label,
            modifier = Modifier.size(48.dp)
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isPinned) "• ${app.label}" else app.label,
                color = if (isPinned) Color(0xFF69F0AE) else Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
    return drawable.toBitmap(width = 128, height = 128).asImageBitmap()
}
