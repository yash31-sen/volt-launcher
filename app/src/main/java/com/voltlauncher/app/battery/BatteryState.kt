package com.voltlauncher.app.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlin.math.roundToInt

data class BatteryState(
    val percentage: Int = 100,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val chargeSource: String = "",
    val temperatureC: Float = 0f,
    val voltageMv: Int = 0
)

fun parseBatteryIntent(intent: Intent?): BatteryState {
    if (intent == null) return BatteryState()

    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val pct = if (level >= 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 100

    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING
    val isFull = status == BatteryManager.BATTERY_STATUS_FULL

    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val source = when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        BatteryManager.BATTERY_PLUGGED_DOCK -> "Dock"
        else -> ""
    }

    val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
    val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)

    return BatteryState(
        percentage = pct,
        isCharging = isCharging,
        isFull = isFull,
        chargeSource = source,
        temperatureC = tempTenths / 10f,
        voltageMv = voltage
    )
}

@Composable
fun rememberBatteryState(context: Context): State<BatteryState> {
    val state = remember {
        val initialIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        mutableStateOf(parseBatteryIntent(initialIntent))
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                state.value = parseBatteryIntent(intent)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(receiver, filter)
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    return state
}
