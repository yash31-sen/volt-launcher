package com.voltlauncher.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voltlauncher.app.battery.BatteryDisplayStyle
import com.voltlauncher.app.battery.BatteryFontOption
import com.voltlauncher.app.battery.BatteryState
import com.voltlauncher.app.battery.BatteryStyleConfig
import com.voltlauncher.app.battery.ChargingIndicatorStyle
import kotlin.math.roundToInt

private val colorSwatches = listOf(
    0xFFFFFFFFL, // White
    0xFF69F0AEL, // Mint Green
    0xFF40C4FFL, // Sky Cyan
    0xFFFFD740L, // Amber Gold
    0xFFFF5252L, // Coral Red
    0xFFE040FBL, // Neon Purple
    0xFFFF80ABL  // Soft Pink
)

private val weightOptions = listOf(
    300 to "Light",
    400 to "Regular",
    600 to "SemiBold",
    700 to "Bold",
    800 to "Extra"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryCustomizerSheet(
    battery: BatteryState,
    config: BatteryStyleConfig,
    onConfigChange: (BatteryStyleConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF16181D),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Customize Battery Display",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Live Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0E1014))
                    .padding(vertical = 18.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                BatteryDisplayWidget(
                    battery = battery,
                    config = config,
                    onClick = {}
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Display Style
            SectionTitle("Display Style")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BatteryDisplayStyle.entries.forEach { style ->
                    FilterChip(
                        selected = config.displayStyle == style,
                        onClick = { onConfigChange(config.copy(displayStyle = style)) },
                        label = { Text(style.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Font Family
            SectionTitle("Font Family")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BatteryFontOption.entries.forEach { font ->
                    FilterChip(
                        selected = config.fontOption == font,
                        onClick = { onConfigChange(config.copy(fontOption = font)) },
                        label = { Text(font.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Font Weight
            SectionTitle("Font Weight")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                weightOptions.forEach { (weightVal, label) ->
                    FilterChip(
                        selected = config.fontWeightValue == weightVal,
                        onClick = { onConfigChange(config.copy(fontWeightValue = weightVal)) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Font Size
            SectionTitle("Text Size: ${config.fontSizeSp.roundToInt()} sp")
            Slider(
                value = config.fontSizeSp,
                onValueChange = { onConfigChange(config.copy(fontSizeSp = it)) },
                valueRange = 18f..68f
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Charging Indicator
            SectionTitle("Charging Indicator")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChargingIndicatorStyle.entries.forEach { indicator ->
                    FilterChip(
                        selected = config.chargingIndicator == indicator,
                        onClick = { onConfigChange(config.copy(chargingIndicator = indicator)) },
                        label = { Text(indicator.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Color Mode
            ToggleRow(
                title = "Dynamic Battery Color",
                subtitle = "Changes color based on battery level & charging",
                checked = config.useDynamicColor,
                onCheckedChange = { onConfigChange(config.copy(useDynamicColor = it)) }
            )

            if (!config.useDynamicColor) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colorSwatches.forEach { argb ->
                        val selected = config.customColorArgb == argb
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(argb.toInt()))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color(0xFF40C4FF) else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    onConfigChange(config.copy(customColorArgb = argb))
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(8.dp))

            ToggleRow(
                title = "Show '%' Symbol",
                subtitle = "Display percentage sign next to the number",
                checked = config.showPercentSign,
                onCheckedChange = { onConfigChange(config.copy(showPercentSign = it)) }
            )

            ToggleRow(
                title = "Show Charging Details",
                subtitle = "Show AC/USB/Wireless source & battery temp",
                checked = config.showChargingDetails,
                onCheckedChange = { onConfigChange(config.copy(showChargingDetails = it)) }
            )

            ToggleRow(
                title = "Hide System Status Bar on Home",
                subtitle = "Hides Samsung's top bar so only your custom % shows",
                checked = config.hideSystemStatusBar,
                onCheckedChange = { onConfigChange(config.copy(hideSystemStatusBar = it)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Set as Default Home Launcher")
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
