// ForecastScreens.kt
package com.example.weather.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.data.DayForecast
import com.example.weather.data.HourForecast
import com.example.weather.data.WeatherIcon
import com.example.weather.settings.AppSettings
import com.example.weather.settings.Format
import com.example.weather.settings.Language
import com.example.weather.ui.theme.GolosFamily
import com.example.weather.ui.theme.NunitoFamily
import com.example.weather.ui.theme.SkyColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ThreeDayScreen(
    days: List<DayForecast>,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val english = settings.language == Language.ENGLISH

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 12.dp)
    ) {
        PageHead(
            eyebrow = if (english) "Forecast" else "Прогноз",
            title = if (english) "Three days" else "Три дня",
            subtitle = formatDateRange(days, english),
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 2.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.take(3).forEachIndexed { index, day ->
                DayCard(day = day, index = index, settings = settings, english = english)
            }
        }
    }
}

@Composable
private fun PageHead(
    eyebrow: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Box(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFE58A), Color(0xFFFFD166))))
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                eyebrow.uppercase(),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                letterSpacing = 1.3.sp,
                color = Color(0xFF7A4A00)
            )
        }
        Text(
            title,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            lineHeight = 35.sp,
            letterSpacing = (-1.1).sp,
            color = SkyColors.Ink,
            modifier = Modifier.padding(top = 3.dp)
        )
        Text(
            subtitle,
            fontFamily = GolosFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            color = SkyColors.Muted,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun DayCard(
    day: DayForecast,
    index: Int,
    settings: AppSettings,
    english: Boolean
) {
    val shape = RoundedCornerShape(28.dp)
    val cardColors = when (index % 3) {
        0 -> listOf(Color(0xFFFDFEFF), Color(0xFFCDEEFF), Color(0xFFFFF4D4))
        1 -> listOf(Color(0xFFFBFEFF), Color(0xFFD3F8EE))
        else -> listOf(Color(0xFFFDFEFF), Color(0xFFFFEBD2))
    }
    val haloColors = when (index % 3) {
        0 -> listOf(Color(0xFFFFE884), Color(0xFFFFB275))
        1 -> listOf(Color(0xFFC9F5FF), Color(0xFF9BE0FF))
        else -> listOf(Color(0xFFEADFFF), Color(0xFFC7B5FF))
    }
    val haloShadow = when (index % 3) {
        0 -> Color(0x3DFF965A)
        1 -> Color(0x383CA0E6)
        else -> Color(0x388264F0)
    }
    val cardShadow = when (index % 3) {
        0 -> Color(0x263C78C8)
        1 -> Color(0x221EAA96)
        else -> Color(0x26F09650)
    }
    val compactHeader = LocalConfiguration.current.screenWidthDp < 380 &&
        LocalDensity.current.fontScale > 1.15f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, shape, ambientColor = cardShadow, spotColor = cardShadow)
            .clip(shape)
            .background(Brush.linearGradient(colors = cardColors))
            .border(1.dp, Color.White.copy(alpha = 0.95f), shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        dayTitle(day.dateIso, english),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        letterSpacing = (-0.5).sp,
                        color = SkyColors.Ink,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "· ${if (compactHeader) dayDateShort(day.dateIso, english) else dayDateLong(day.dateIso, english)}",
                        fontFamily = GolosFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = SkyColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        displayCondition(day.description, english),
                        fontFamily = GolosFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                        color = SkyColors.Muted,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(7.dp))
                    Icon(
                        Icons.Filled.WaterDrop,
                        contentDescription = null,
                        tint = SkyColors.Cobalt,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "${day.rainChance}%",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = SkyColors.Cobalt
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(8.dp, CircleShape, ambientColor = haloShadow, spotColor = haloShadow)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(haloColors))
                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                WeatherGlyph(day.icon, 41.dp)
            }
            Spacer(Modifier.width(7.dp))
            Row(
                modifier = Modifier.widthIn(min = 64.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    Format.temp(day.highC, settings.tempUnit),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    lineHeight = 25.sp,
                    letterSpacing = (-0.6).sp,
                    color = SkyColors.Ink,
                    maxLines = 1
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    Format.temp(day.lowC, settings.tempUnit),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    letterSpacing = (-0.2).sp,
                    color = Color(0xFF6C7B90),
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }

        if (day.hours.isEmpty()) {
            Text(
                if (english) "No hourly data" else "Нет почасовых данных",
                fontFamily = GolosFamily,
                fontSize = 12.sp,
                color = Color(0xFF69788D),
                modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 12.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                day.hours.forEach { hour ->
                    DayHourCell(hour = hour, settings = settings, modifier = Modifier.width(82.dp))
                }
            }
        }
    }
}

@Composable
private fun DayHourCell(
    hour: HourForecast,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val windText = (Format.wind(hour.windMs, settings.windUnit) + " " + hour.windDir).trim()

    Column(
        modifier = modifier
            .shadow(2.dp, shape, ambientColor = Color(0x1428508C), spotColor = Color(0x1428508C))
            .clip(shape)
            .background(Color(0xB8FFFFFF))
            .border(1.dp, Color.White.copy(alpha = 0.90f), shape)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            hour.time,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = Color(0xFF6E7D93)
        )
        Spacer(Modifier.height(1.dp))
        WeatherGlyph(hour.icon, 25.dp)
        Spacer(Modifier.height(0.dp))
        Text(
            Format.temp(hour.tempC, settings.tempUnit),
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Black,
            fontSize = 17.sp,
            lineHeight = 19.sp,
            letterSpacing = (-0.5).sp,
            color = SkyColors.Ink
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Air,
                contentDescription = null,
                tint = Color(0xFF7D8BA0),
                modifier = Modifier.size(9.dp)
            )
            Spacer(Modifier.width(2.dp))
            Text(
                windText,
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                color = Color(0xFF69788D),
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
        Spacer(Modifier.height(1.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.WaterDrop,
                contentDescription = null,
                tint = Color(0xFF7D8BA0),
                modifier = Modifier.size(9.dp)
            )
            Spacer(Modifier.width(2.dp))
            Text(
                hour.humidity?.let { "$it%" } ?: "—",
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                color = Color(0xFF69788D),
                maxLines = 1
            )
        }
    }
}

@Composable
fun WeekScreen(
    days: List<DayForecast>,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val english = settings.language == Language.ENGLISH
    var expandedDate by remember(days.firstOrNull()?.dateIso) {
        mutableStateOf<String?>(days.firstOrNull()?.dateIso)
    }
    val weekMin = days.minOfOrNull { it.lowC } ?: 0
    val weekMax = days.maxOfOrNull { it.highC } ?: 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 12.dp)
    ) {
        PageHead(
            eyebrow = if (english) "Forecast" else "Прогноз",
            title = if (english) "Week" else "Неделя",
            subtitle = formatDateRange(days, english),
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 2.dp)
        )

        val shape = RoundedCornerShape(30.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp)
                .shadow(12.dp, shape, ambientColor = Color(0x2A28508C), spotColor = Color(0x2A28508C))
                .clip(shape)
                .background(Color(0xC7FFFFFF))
                .border(1.dp, SkyColors.WhiteBorder, shape)
        ) {
            days.forEachIndexed { index, day ->
                val isExpanded = expandedDate == day.dateIso
                WeekDayRow(
                    day = day,
                    settings = settings,
                    english = english,
                    expanded = isExpanded,
                    weekMin = weekMin,
                    weekMax = weekMax,
                    onToggle = {
                        expandedDate = if (isExpanded) null else day.dateIso
                    }
                )
                AnimatedVisibility(visible = isExpanded) {
                    WeekExpanded(day = day, settings = settings, english = english)
                }
                if (index < days.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(SkyColors.Ink.copy(alpha = 0.065f))
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekDayRow(
    day: DayForecast,
    settings: AppSettings,
    english: Boolean,
    expanded: Boolean,
    weekMin: Int,
    weekMax: Int,
    onToggle: () -> Unit
) {
    val isToday = isTodayIso(day.dateIso)
    val compactDayLabel = LocalConfiguration.current.screenWidthDp < 380 &&
        LocalDensity.current.fontScale > 1.15f
    val rowModifier = if (isToday) {
        Modifier.background(Brush.horizontalGradient(listOf(Color(0x3D7CC4FF), Color(0x4DFFECAA))))
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(rowModifier)
            .clickable(onClick = onToggle)
            .heightIn(min = 60.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.width(64.dp)) {
            Text(
                if (isToday) (if (english) "Today" else "Сегодня") else weekdayShort(day.dateIso, english),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = if (compactDayLabel) 11.sp else 12.5.sp,
                lineHeight = if (compactDayLabel) 14.sp else 16.sp,
                letterSpacing = (-0.3).sp,
                color = if (isToday) SkyColors.CobaltDeep else SkyColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(1.dp))
            Text(
                dayDateShort(day.dateIso, english),
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                color = SkyColors.Faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(6.dp))

        val haloColors = weekHaloColors(day.icon)
        val haloShadow = if (day.icon == WeatherIcon.CLOUD) Color(0x26F0A050) else Color(0x263C8CD8)
        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(4.dp, CircleShape, ambientColor = haloShadow, spotColor = haloShadow)
                .clip(CircleShape)
                .background(Brush.linearGradient(haloColors))
                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            WeatherGlyph(day.icon, 28.dp)
        }
        Spacer(Modifier.width(6.dp))

        Column(Modifier.weight(1f)) {
            Text(
                displayCondition(day.description, english),
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                color = SkyColors.Ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.WaterDrop,
                    contentDescription = null,
                    tint = SkyColors.Cobalt,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    "${day.rainChance}%",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    color = SkyColors.Cobalt
                )
            }
        }
        Spacer(Modifier.width(6.dp))

        Column(
            modifier = Modifier.width(66.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    Format.temp(day.highC, settings.tempUnit),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                    letterSpacing = (-0.3).sp,
                    color = SkyColors.Ink,
                    maxLines = 1
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    Format.temp(day.lowC, settings.tempUnit),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    letterSpacing = (-0.2).sp,
                    color = SkyColors.Faint,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(5.dp))
            TemperatureBar(
                lowC = day.lowC,
                highC = day.highC,
                weekMin = weekMin,
                weekMax = weekMax,
                modifier = Modifier
                    .width(64.dp)
                    .height(5.dp)
            )
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Filled.ExpandMore,
            contentDescription = if (expanded) {
                if (english) "Collapse" else "Свернуть"
            } else {
                if (english) "Expand" else "Раскрыть"
            },
            tint = if (expanded) SkyColors.Cobalt else Color(0xFF96A2B4),
            modifier = Modifier
                .size(15.dp)
                .rotate(if (expanded) 180f else 0f)
        )
    }
}

@Composable
private fun WeekExpanded(
    day: DayForecast,
    settings: AppSettings,
    english: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Color(0x5CFFF1CB), Color(0x0AFFFFFF)))
            )
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (english) "HOURLY FORECAST" else "ПОЧАСОВОЙ ПРОГНОЗ",
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.8.sp,
                color = Color(0xFF5B6C86)
            )
            Text(
                if (english) "swipe →" else "листайте →",
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = SkyColors.Faint
            )
        }
        if (day.hours.isEmpty()) {
            Text(
                if (english) "No hourly data" else "Нет почасовых данных",
                fontFamily = GolosFamily,
                fontSize = 12.sp,
                color = Color(0xFF69788D),
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                day.hours.forEach { hour ->
                    DayHourCell(hour = hour, settings = settings, modifier = Modifier.width(78.dp))
                }
            }
        }
    }
}

@Composable
private fun TemperatureBar(
    lowC: Int,
    highC: Int,
    weekMin: Int,
    weekMax: Int,
    modifier: Modifier = Modifier
) {
    val trackColors = listOf(
        Color(0x3338A9FF),
        Color(0x332CD4D9),
        Color(0x3DFFC53D),
        Color(0x42FF8E55)
    )
    val fillColors = listOf(
        Color(0xFF38A9FF),
        Color(0xFF2CD4D9),
        Color(0xFFFFC53D),
        Color(0xFFFF8E55)
    )
    Canvas(modifier) {
        val h = size.height
        val corner = CornerRadius(h / 2f, h / 2f)
        drawRoundRect(
            brush = Brush.horizontalGradient(trackColors, startX = 0f, endX = size.width),
            cornerRadius = corner
        )
        val span = (weekMax - weekMin).coerceAtLeast(1).toFloat()
        var left = ((lowC - weekMin) / span).coerceIn(0f, 1f) * size.width
        var right = ((highC - weekMin) / span).coerceIn(0f, 1f) * size.width
        val minWidth = 8.dp.toPx()
        if (right - left < minWidth) {
            right = (left + minWidth).coerceAtMost(size.width)
            if (right - left < minWidth) {
                left = (right - minWidth).coerceAtLeast(0f)
            }
        }
        drawRoundRect(
            brush = Brush.horizontalGradient(fillColors, startX = 0f, endX = size.width),
            topLeft = Offset(left, 0f),
            size = Size(right - left, h),
            cornerRadius = corner
        )
    }
}

private fun weekHaloColors(icon: WeatherIcon): List<Color> = when (icon) {
    WeatherIcon.SUN -> listOf(Color(0xFFFFE884), Color(0xFFFFB275))
    WeatherIcon.SUN_CLOUD -> listOf(Color(0xFFFFE884), Color(0xFFC9F5FF))
    WeatherIcon.CLOUD -> listOf(Color(0xFFFFE6B3), Color(0xFFFFC88A))
    WeatherIcon.RAIN -> listOf(Color(0xFFBFE8FF), Color(0xFF8FD4FF))
}

private fun capitalize(text: String, locale: Locale): String =
    text.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }

private fun parseIsoDate(dateIso: String): Date? = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateIso)
} catch (_: Exception) {
    null
}

private fun isTodayIso(dateIso: String): Boolean =
    dateIso == SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun dayTitle(dateIso: String, english: Boolean): String {
    if (isTodayIso(dateIso)) return if (english) "Today" else "Сегодня"
    val locale = if (english) Locale.ENGLISH else Locale("ru")
    val date = parseIsoDate(dateIso) ?: return dateIso
    return capitalize(SimpleDateFormat("EEEE", locale).format(date), locale)
}

private fun weekdayShort(dateIso: String, english: Boolean): String {
    val locale = if (english) Locale.ENGLISH else Locale("ru")
    val date = parseIsoDate(dateIso) ?: return dateIso
    val text = SimpleDateFormat("EEE", locale).format(date).trimEnd('.')
    return capitalize(text, locale)
}

private fun dayDateLong(dateIso: String, english: Boolean): String {
    val locale = if (english) Locale.ENGLISH else Locale("ru")
    val date = parseIsoDate(dateIso) ?: return dateIso
    return SimpleDateFormat("d MMMM", locale).format(date)
}

private fun dayDateShort(dateIso: String, english: Boolean): String {
    val locale = if (english) Locale.ENGLISH else Locale("ru")
    val date = parseIsoDate(dateIso) ?: return dateIso
    return SimpleDateFormat("d MMM", locale).format(date).trimEnd('.')
}

private fun formatDateRange(days: List<DayForecast>, english: Boolean): String {
    if (days.isEmpty()) return ""
    val locale = if (english) Locale.ENGLISH else Locale("ru")
    val firstDate = parseIsoDate(days.first().dateIso) ?: return ""
    val lastDate = parseIsoDate(days.last().dateIso) ?: return ""
    val calFirst = Calendar.getInstance().apply { time = firstDate }
    val calLast = Calendar.getInstance().apply { time = lastDate }
    val sameMonth = calFirst.get(Calendar.YEAR) == calLast.get(Calendar.YEAR) &&
        calFirst.get(Calendar.MONTH) == calLast.get(Calendar.MONTH)
    return if (sameMonth) {
        if (english) {
            val month = SimpleDateFormat("MMM", locale).format(firstDate).trimEnd('.')
            "$month ${calFirst.get(Calendar.DAY_OF_MONTH)} – ${calLast.get(Calendar.DAY_OF_MONTH)}"
        } else {
            val month = SimpleDateFormat("MMMM", locale).format(firstDate)
            "${calFirst.get(Calendar.DAY_OF_MONTH)} — ${calLast.get(Calendar.DAY_OF_MONTH)} $month"
        }
    } else {
        if (english) {
            val m1 = SimpleDateFormat("MMM", locale).format(firstDate).trimEnd('.')
            val m2 = SimpleDateFormat("MMM", locale).format(lastDate).trimEnd('.')
            "$m1 ${calFirst.get(Calendar.DAY_OF_MONTH)} – $m2 ${calLast.get(Calendar.DAY_OF_MONTH)}"
        } else {
            val m1 = SimpleDateFormat("MMMM", locale).format(firstDate)
            val m2 = SimpleDateFormat("MMMM", locale).format(lastDate)
            "${calFirst.get(Calendar.DAY_OF_MONTH)} $m1 — ${calLast.get(Calendar.DAY_OF_MONTH)} $m2"
        }
    }
}

private fun displayCondition(condition: String, english: Boolean): String {
    val c = condition.trim()
    if (!english) return c
    return when {
        c.contains("Пасмур", ignoreCase = true) -> "Cloudy"
        c.contains("Дожд", ignoreCase = true) || c.contains("Лив", ignoreCase = true) -> "Rain"
        c.contains("Снег", ignoreCase = true) -> "Snow"
        c.contains("Морос", ignoreCase = true) -> "Drizzle"
        c.contains("Туман", ignoreCase = true) -> "Fog"
        c.contains("облач", ignoreCase = true) -> "Partly cloudy"
        else -> "Clear"
    }
}
