package com.voltlauncher.app.battery

import android.content.Context
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

enum class BatteryFontOption(val label: String, val fontFamily: FontFamily) {
    SANS_SERIF("Sans", FontFamily.SansSerif),
    MONOSPACE("Mono", FontFamily.Monospace),
    SERIF("Serif", FontFamily.Serif),
    CURSIVE("Cursive", FontFamily.Cursive)
}

enum class BatteryDisplayStyle(val label: String) {
    MINIMAL("Minimal"),
    PILL("Pill"),
    BAR("Bar"),
    RING("Ring")
}

enum class ChargingIndicatorStyle(val label: String) {
    BOLT_ICON("Bolt"),
    PULSING_DOT("Pulse"),
    TEXT_LABEL("Label"),
    NONE("None")
}

data class BatteryStyleConfig(
    val fontOption: BatteryFontOption = BatteryFontOption.MONOSPACE,
    val fontSizeSp: Float = 44f,
    val fontWeightValue: Int = 700,
    val useDynamicColor: Boolean = true,
    val customColorArgb: Long = 0xFFFFFFFF,
    val showPercentSign: Boolean = true,
    val showChargingDetails: Boolean = true,
    val chargingIndicator: ChargingIndicatorStyle = ChargingIndicatorStyle.BOLT_ICON,
    val displayStyle: BatteryDisplayStyle = BatteryDisplayStyle.PILL,
    val hideSystemStatusBar: Boolean = true,
    val dockPackages: List<String> = emptyList()
) {
    fun composeFontWeight(): FontWeight = when (fontWeightValue) {
        300 -> FontWeight.Light
        400 -> FontWeight.Normal
        600 -> FontWeight.SemiBold
        800 -> FontWeight.ExtraBold
        else -> FontWeight.Bold
    }
}

class BatteryPrefsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("volt_launcher_prefs", Context.MODE_PRIVATE)

    fun load(): BatteryStyleConfig {
        val fontName = prefs.getString(KEY_FONT, BatteryFontOption.MONOSPACE.name)
        val styleName = prefs.getString(KEY_STYLE, BatteryDisplayStyle.PILL.name)
        val chargingName = prefs.getString(KEY_CHARGING_STYLE, ChargingIndicatorStyle.BOLT_ICON.name)
        val dockRaw = prefs.getString(KEY_DOCK_PACKAGES, "") ?: ""

        return BatteryStyleConfig(
            fontOption = BatteryFontOption.entries.firstOrNull { it.name == fontName }
                ?: BatteryFontOption.MONOSPACE,
            fontSizeSp = prefs.getFloat(KEY_FONT_SIZE, 44f).coerceIn(16f, 72f),
            fontWeightValue = prefs.getInt(KEY_FONT_WEIGHT, 700),
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            customColorArgb = prefs.getLong(KEY_CUSTOM_COLOR, 0xFFFFFFFF),
            showPercentSign = prefs.getBoolean(KEY_SHOW_PERCENT, true),
            showChargingDetails = prefs.getBoolean(KEY_SHOW_CHARGING_DETAILS, true),
            chargingIndicator = ChargingIndicatorStyle.entries.firstOrNull { it.name == chargingName }
                ?: ChargingIndicatorStyle.BOLT_ICON,
            displayStyle = BatteryDisplayStyle.entries.firstOrNull { it.name == styleName }
                ?: BatteryDisplayStyle.PILL,
            hideSystemStatusBar = prefs.getBoolean(KEY_HIDE_STATUS_BAR, true),
            dockPackages = dockRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        )
    }

    fun save(config: BatteryStyleConfig) {
        prefs.edit()
            .putString(KEY_FONT, config.fontOption.name)
            .putFloat(KEY_FONT_SIZE, config.fontSizeSp)
            .putInt(KEY_FONT_WEIGHT, config.fontWeightValue)
            .putBoolean(KEY_DYNAMIC_COLOR, config.useDynamicColor)
            .putLong(KEY_CUSTOM_COLOR, config.customColorArgb)
            .putBoolean(KEY_SHOW_PERCENT, config.showPercentSign)
            .putBoolean(KEY_SHOW_CHARGING_DETAILS, config.showChargingDetails)
            .putString(KEY_CHARGING_STYLE, config.chargingIndicator.name)
            .putString(KEY_STYLE, config.displayStyle.name)
            .putBoolean(KEY_HIDE_STATUS_BAR, config.hideSystemStatusBar)
            .putString(KEY_DOCK_PACKAGES, config.dockPackages.joinToString(","))
            .apply()
    }

    companion object {
        private const val KEY_FONT = "font_option"
        private const val KEY_FONT_SIZE = "font_size_sp"
        private const val KEY_FONT_WEIGHT = "font_weight"
        private const val KEY_DYNAMIC_COLOR = "use_dynamic_color"
        private const val KEY_CUSTOM_COLOR = "custom_color_argb"
        private const val KEY_SHOW_PERCENT = "show_percent_sign"
        private const val KEY_SHOW_CHARGING_DETAILS = "show_charging_details"
        private const val KEY_CHARGING_STYLE = "charging_indicator_style"
        private const val KEY_STYLE = "display_style"
        private const val KEY_HIDE_STATUS_BAR = "hide_system_status_bar"
        private const val KEY_DOCK_PACKAGES = "dock_packages"
    }
}
