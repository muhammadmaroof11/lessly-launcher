package com.minimo.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.minimo.launcher.utils.BatteryChangeObserver
import com.minimo.launcher.utils.currentBatteryState
import java.text.NumberFormat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimo.launcher.ui.theme.rememberFontFamily
import com.minimo.launcher.utils.Constants
import com.minimo.launcher.utils.HomeClockMode
import com.minimo.launcher.utils.HomeDateFormat
import com.minimo.launcher.utils.HomeTimeFormat
import com.minimo.launcher.utils.defaultHomeDateTextSize

@Composable
fun TimeAndDateView(
    batteryRing: Boolean,
    horizontalAlignment: Alignment.Horizontal,
    showHomeClock: Boolean,
    clockMode: HomeClockMode,
    timeFormat: HomeTimeFormat,
    showBatteryLevel: Boolean,
    timeTextSize: Int?,
    dateTextSize: Int?,
    timeFont: String?,
    dateFormat: HomeDateFormat,
    textColor: Color,
    textShadow: Shadow?,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onBatteryClick: () -> Unit
) {
    val showTime = showHomeClock && clockMode != HomeClockMode.DateOnly
    val showDate = showHomeClock && clockMode != HomeClockMode.TimeOnly
    val currentDateTime = rememberCurrentDateTime(
        enabled = showHomeClock,
        updateEveryMinute = showTime
    )
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]
    val ring = batteryRing && showTime && configuration.screenHeightDp >= 520
    val timeText = if (showTime) {
        val formatter = remember(timeFormat, locale) { timeFormat.createFormatter(locale) }
        remember(currentDateTime, formatter) { currentDateTime.format(formatter) }
    } else {
        ""
    }
    val dateText = if (showDate) {
        val formatter = remember(dateFormat, locale) { dateFormat.createFormatter(locale) }
        val date = currentDateTime.toLocalDate()
        remember(date, formatter) { date.format(formatter) }
    } else {
        ""
    }
    val dateFontSize = (dateTextSize ?: defaultHomeDateTextSize(showHomeClock, clockMode)).sp
    val dateFontWeight =
        if (showDate && clockMode == HomeClockMode.DateOnly) FontWeight.Bold else null
    val timeFontFamily = timeFont?.let { rememberFontFamily(it) ?: FontFamily.Default }
        ?: LocalTextStyle.current.fontFamily

    Column(
        horizontalAlignment = horizontalAlignment,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (ring) {
            val context = LocalContext.current
            val owner = LocalLifecycleOwner.current
            var power by remember(context) { mutableStateOf(context.currentBatteryState()) }
            DisposableEffect(owner, context) {
                val observer = BatteryChangeObserver(context) { power = it }
                owner.lifecycle.addObserver(observer)
                onDispose {
                    owner.lifecycle.removeObserver(observer)
                    observer.dispose()
                }
            }
            val fraction = power?.percent?.div(100f) ?: 0f
            val level = power?.let { NumberFormat.getPercentInstance(locale).format(fraction) }
            val diameter = (configuration.screenHeightDp * 0.234f).coerceIn(142f, 202f).dp
            Box(
                modifier = Modifier.padding(top = 8.dp).size(diameter).clip(CircleShape)
                    .clickable(onClick = onClockClick)
                    .semantics { if (level != null) stateDescription = level }
                    .padding(3.dp)
                    .drawBehind {
                        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(textColor.copy(alpha = 0.13f), style = stroke)
                        if (fraction > 0f) {
                            drawArc(textColor, -90f, 360f * fraction, false, style = stroke)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BasicText(
                        text = timeText,
                        modifier = Modifier.fillMaxWidth(0.82f),
                        style = LocalTextStyle.current.copy(
                            color = textColor, shadow = textShadow, fontFamily = timeFontFamily,
                            fontWeight = FontWeight.Light, lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified,
                            letterSpacing = (-0.8).sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        ),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(10.sp, (timeTextSize ?: 42).sp, 1.sp)
                    )
                    if (showDate) {
                        BasicText(
                            text = dateText,
                            modifier = Modifier.fillMaxWidth(0.76f).clickable(onClick = onDateClick)
                                .padding(vertical = 5.dp),
                            style = LocalTextStyle.current.copy(
                                color = textColor.copy(alpha = 0.80f), shadow = textShadow,
                                lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            ),
                            maxLines = 1,
                            autoSize = TextAutoSize.StepBased(9.sp, (dateTextSize ?: 15).sp, 1.sp)
                        )
                    }
                }
            }
        } else if (showTime) {
            Text(
                modifier = Modifier.clickable(onClick = onClockClick),
                text = timeText,
                fontSize = (timeTextSize ?: Constants.DEFAULT_HOME_TIME_TEXT_SIZE).sp,
                lineHeight = timeTextSize?.let { (it * 1.2f).sp }
                    ?: LocalTextStyle.current.lineHeight,
                fontWeight = FontWeight.Bold,
                fontFamily = timeFontFamily,
                color = textColor,
                style = LocalTextStyle.current.copy(shadow = textShadow)
            )
        }
        if ((showDate && !ring) || showBatteryLevel) {
            // Preserve the existing date spacing; a battery on its own needs no top gap.
            if (showDate || showTime) Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showDate && !ring) {
                    Text(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clickable(onClick = onDateClick),
                        text = dateText,
                        fontSize = dateFontSize,
                        lineHeight = dateTextSize?.let { (it * 1.2f).sp }
                            ?: LocalTextStyle.current.lineHeight,
                        fontWeight = dateFontWeight,
                        color = textColor,
                        style = LocalTextStyle.current.copy(shadow = textShadow)
                    )
                }

                if (showDate && !ring && showBatteryLevel) {
                    Text(
                        "  |  ",
                        fontSize = dateFontSize,
                        fontWeight = dateFontWeight,
                        color = textColor,
                        style = LocalTextStyle.current.copy(shadow = textShadow)
                    )
                }

                if (showBatteryLevel) {
                    BatteryPercentView(
                        fontSize = dateFontSize,
                        fontWeight = dateFontWeight,
                        textColor = textColor,
                        textShadow = textShadow,
                        onClick = onBatteryClick
                    )
                }
            }
        }
    }
}
