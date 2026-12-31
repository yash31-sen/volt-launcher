package com.voltlauncher.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.voltlauncher.app.battery.BatteryPrefsRepository
import com.voltlauncher.app.battery.rememberBatteryState
import com.voltlauncher.app.launcher.rememberInstalledApps
import com.voltlauncher.app.ui.LauncherScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefsRepo = BatteryPrefsRepository(applicationContext)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                val batteryState by rememberBatteryState(applicationContext)
                val installedApps by rememberInstalledApps(applicationContext)
                var config by remember { mutableStateOf(prefsRepo.load()) }

                LaunchedEffect(config.hideSystemStatusBar) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    if (config.hideSystemStatusBar) {
                        controller.hide(WindowInsetsCompat.Type.statusBars())
                    } else {
                        controller.show(WindowInsetsCompat.Type.statusBars())
                    }
                }

                LauncherScreen(
                    battery = batteryState,
                    config = config,
                    apps = installedApps,
                    onConfigChange = { updated ->
                        config = updated
                        prefsRepo.save(updated)
                    }
                )
            }
        }
    }
}
