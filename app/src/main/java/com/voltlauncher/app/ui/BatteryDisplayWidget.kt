package com.voltlauncher.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voltlauncher.app.battery.BatteryDisplayStyle
import com.voltlauncher.app.battery.BatteryState
import com.voltlauncher.app.battery.BatteryStyleConfig
import com.voltlauncher.app.battery.ChargingIndicatorStyle

fun resolveBatteryColor(battery: BatteryState, config: BatteryStyleConfig): Color {
    if (!config.useDynamicColor) {
        return Color(config.customColorArgb.toInt())
    }
    return when {
        battery.isCharging -> Color(0xFF00E676)
        battery.percentage <= 20 -> Color(0xFFFF5252)
        battery.percentage <= 50 -> Color(0xFFFFB74D)
        else -> Color(0xFF69F0AE)
    }
}

@Composable
fun BatteryDisplayWidget(
    battery: BatteryState,
    config: BatteryStyleConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = resolveBatteryColor(battery, config)
    val infiniteTransition = rememberInfiniteTransition(label = "chargingPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val percentText = if (config.showPercentSign) {
        "${battery.percentage}%"
    } else {
        "${battery.percentage}"
    }

    val containerModifier = modifier
        .clip(RoundedCornerShape(28.dp))
        .clickable(onClick = onClick)

    when (config.displayStyle) {
        BatteryDisplayStyle.MINIMAL -> {
            Column(
                modifier = containerModifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BatteryMainRow(
                    percentText = percentText,
                    battery = battery,
                    config = config,
                    accentColor = accentColor,
                    pulseAlpha = pulseAlpha
                )
                BatterySubDetails(battery = battery, config = config)
            }
        }

        BatteryDisplayStyle.PILL -> {
            Column(
                modifier = containerModifier
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(
                        width = 1.5.dp,
                        color = accentColor.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(horizontal = 28.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BatteryMainRow(
                    percentText = percentText,
                    battery = battery,
                    config = config,
                    accentColor = accentColor,
                    pulseAlpha = pulseAlpha
                )
                BatterySubDetails(battery = battery, config = config)
            }
        }

        BatteryDisplayStyle.BAR -> {
            Column(
                modifier = containerModifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BatteryMainRow(
                    percentText = percentText,
                    battery = battery,
                    config = config,
                    accentColor = accentColor,
                    pulseAlpha = pulseAlpha
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (battery.percentage / 100f).coerceIn(0.02f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accentColor)
                    )
                }
                BatterySubDetails(battery = battery, config = config)
            }
        }

        BatteryDisplayStyle.RING -> {
            val ringSize = (config.fontSizeSp * 3.1f).coerceIn(110f, 210f).dp
            Column(
                modifier = containerModifier
                    .background(Color.Black.copy(alpha = 0.38f))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(ringSize),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(ringSize)) {
                        val strokeWidth = 10.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        drawArc(
                            color = Color.White.copy(alpha = 0.15f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * (battery.percentage / 100f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    BatteryMainRow(
                        percentText = percentText,
                        battery = battery,
                        config = config,
                        accentColor = accentColor,
                        pulseAlpha = pulseAlpha
                    )
                }
                BatterySubDetails(battery = battery, config = config)
            }
        }
    }
}

@Composable
private fun BatteryMainRow(
    percentText: String,
    battery: BatteryState,
    config: BatteryStyleConfig,
    accentColor: Color,
    pulseAlpha: Float
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = percentText,
            color = accentColor,
            fontSize = config.fontSizeSp.sp,
            fontFamily = config.fontOption.fontFamily,
            fontWeight = config.composeFontWeight()
        )

        if (battery.isCharging) {
            when (config.chargingIndicator) {
                ChargingIndicatorStyle.BOLT_ICON -> {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Charging",
                        tint = accentColor,
                        modifier = Modifier
                            .size((config.fontSizeSp * 0.7f).coerceIn(18f, 44f).dp)
                            .alpha(pulseAlpha)
                    )
                }

                ChargingIndicatorStyle.PULSING_DOT -> {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }

                ChargingIndicatorStyle.TEXT_LABEL -> {
                    Spacer(modifier = Modifier.width(8.dp))
                    val label = if (battery.chargeSource.isNotEmpty()) {
                        "CHG (${battery.chargeSource})"
                    } else {
                        "CHG"
                    }
                    Text(
                        text = label,
                        color = accentColor.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.alpha(pulseAlpha)
                    )
                }

                ChargingIndicatorStyle.NONE -> Unit
            }
        }
    }
}

@Composable
private fun BatterySubDetails(
    battery: BatteryState,
    config: BatteryStyleConfig
) {
    if (!config.showChargingDetails) return

    val statusText = when {
        battery.isFull -> "Fully Charged"
        battery.isCharging && battery.chargeSource.isNotEmpty() -> "Charging via ${battery.chargeSource}"
        battery.isCharging -> "Charging"
        else -> "Discharging"
    }
    val tempText = if (battery.temperatureC > 0f) " • ${battery.temperatureC}°C" else ""
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "$statusText$tempText",
        color = Color.White.copy(alpha = 0.78f),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
}
