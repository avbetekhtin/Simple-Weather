// TodayScreen.kt
package com.example.weather.ui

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.data.HourForecast
import com.example.weather.data.TodayForecast
import com.example.weather.settings.AppSettings
import com.example.weather.settings.Format
import com.example.weather.settings.Language
import com.example.weather.settings.TempUnit
import com.example.weather.ui.theme.GolosFamily
import com.example.weather.ui.theme.NunitoFamily
import com.example.weather.ui.theme.SkyColors
import java.util.Calendar

@Composable
fun TodayScreen(
    city: String,
    today: TodayForecast,
    settings: AppSettings,
    onTempTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val english = settings.language == Language.ENGLISH

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TodayHero(today = today, settings = settings, english = english, onTempTap = onTempTap)
        MetricsGrid(today = today, settings = settings, english = english, modifier = Modifier.padding(top = 6.dp))
        HourlyCard(
            today = today,
            settings = settings,
            english = english,
            modifier = Modifier.padding(top = 6.dp)
        )
        SunCard(today = today, english = english, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun TodayHero(
    today: TodayForecast,
    settings: AppSettings,
    english: Boolean,
    onTempTap: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // «Медальон»: цветной круг + погодная иллюстрация
        Box(Modifier.size(width = 168.dp, height = 96.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(96.dp)
                    .shadow(12.dp, CircleShape, ambientColor = Color(0x59FF965A), spotColor = Color(0x59FF965A))
                    .clip(CircleShape)
                    .drawBehind {
                        drawRect(
                            brush = Brush.radialGradient(
                                0f to Color(0xFFFFF4A8),
                                0.24f to Color(0xFFFFD15C),
                                0.50f to Color(0xFFFF9F6E),
                                0.78f to Color(0xFF86CCFF),
                                1f to Color(0xFF6DB8FF),
                                center = Offset(size.width * 0.30f, size.height * 0.24f),
                                radius = size.width * 0.90f
                            )
                        )
                    }
            )
            // Пара белых «искорок» вокруг медальона
            Box(
                Modifier
                    .offset(x = 76.dp, y = 20.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
            )
            Box(
                Modifier
                    .offset(x = 144.dp, y = 44.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.65f))
            )
            Box(
                Modifier
                    .offset(x = 30.dp, y = 68.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.60f))
            )
            WeatherGlyph(today.icon, 104.dp, modifier = Modifier.align(Alignment.Center))
        }

        val tempText = Format.temp(today.tempNowC, settings.tempUnit)
        val tempNumber = tempText.dropLast(1)
        val tempSuffix = tempText.last().toString()

        Row(
            modifier = Modifier
                .padding(top = 0.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onTempTap)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = tempNumber,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 84.sp,
                lineHeight = 82.sp,
                letterSpacing = (-2.6).sp,
                color = SkyColors.Ink
            )
            Text(
                text = tempSuffix,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                lineHeight = 38.sp,
                color = SkyColors.Ink,
                modifier = Modifier.offset(y = 6.dp)
            )
        }

        Text(
            text = conditionText(today.condition, english),
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.3).sp,
            color = SkyColors.Ink,
            modifier = Modifier.padding(top = 3.dp)
        )

        Row(
            modifier = Modifier.padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (english) "Feels like " else "Ощущается как ",
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = SkyColors.Muted
            )
            Text(
                signedTemp(today.feelsLikeC, settings.tempUnit),
                fontFamily = GolosFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = SkyColors.Ink2
            )
        }

        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TempChip(
                up = true,
                value = Format.temp(today.highC, settings.tempUnit),
                label = if (english) "max" else "макс"
            )
            TempChip(
                up = false,
                value = Format.temp(today.lowC, settings.tempUnit),
                label = if (english) "min" else "мин"
            )
        }
    }
}

@Composable
private fun TempChip(up: Boolean, value: String, label: String) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(Color(0x9EFFFFFF))
            .border(1.dp, SkyColors.WhiteBorder, shape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (up) "↑" else "↓",
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.5.sp,
            color = if (up) SkyColors.Coral else Color(0xFF3C7BFF)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            value,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            lineHeight = 17.sp,
            letterSpacing = (-0.3).sp,
            color = SkyColors.Ink
        )
        Spacer(Modifier.width(3.dp))
        Text(
            label,
            fontFamily = GolosFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            color = SkyColors.Muted
        )
    }
}

@Composable
private fun MetricsGrid(
    today: TodayForecast,
    settings: AppSettings,
    english: Boolean,
    modifier: Modifier = Modifier
) {
    val (pressureValue, pressureUnit) = splitValueUnit(
        Format.pressure(today.pressureHpa, settings.pressureUnit)
    )
    val (windValue, windUnit) = splitValueUnit(
        Format.wind(today.windMs, settings.windUnit)
    )

    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                label = if (english) "Pressure" else "Давление",
                value = pressureValue,
                unit = pressureUnit,
                note = if (english) "atmospheric" else "атмосферное",
                icon = Icons.Filled.Speed,
                iconTint = Color(0xFF8A5100),
                iconBg = Color(0xFFFFDD8A),
                labelColor = Color(0xFF7A5A1E),
                gradient = listOf(Color(0xFFFFF9E6), Color(0xFFFFEDBE)),
                shadowColor = Color(0x2EF0AA3C),
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = if (english) "Wind" else "Ветер",
                value = windValue,
                unit = windUnit,
                note = windDirectionLabel(today.windDir, english),
                icon = Icons.Filled.Air,
                iconTint = Color(0xFF0B8377),
                iconBg = Color(0xFFB4F0E2),
                labelColor = Color(0xFF0E7569),
                gradient = listOf(Color(0xFFE9FCF6), Color(0xFFD3F7ED)),
                shadowColor = Color(0x2414B496),
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                label = if (english) "Precipitation" else "Осадки",
                value = today.rainChance.toString(),
                unit = "%",
                note = if (today.rainChance < 30) {
                    if (english) "not expected" else "не ожидаются"
                } else {
                    if (english) "possible" else "возможны"
                },
                icon = Icons.Filled.Umbrella,
                iconTint = Color(0xFF1C66D6),
                iconBg = Color(0xFFB9DDFF),
                labelColor = Color(0xFF1B5CB0),
                gradient = listOf(Color(0xFFEAF5FF), Color(0xFFD8ECFF)),
                shadowColor = Color(0x242F82FF),
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = if (english) "Humidity" else "Влажность",
                value = today.humidity.toString(),
                unit = "%",
                note = "${if (english) "dew point" else "точка росы"} ${signedTemp(today.dewPointC, settings.tempUnit)}",
                icon = Icons.Filled.WaterDrop,
                iconTint = Color(0xFF6146DB),
                iconBg = Color(0xFFD9C9FF),
                labelColor = Color(0xFF5945BE),
                gradient = listOf(Color(0xFFF4EFFF), Color(0xFFEADFFF)),
                shadowColor = Color(0x247B63F0),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    unit: String,
    note: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    labelColor: Color,
    gradient: List<Color>,
    shadowColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .heightIn(min = 80.dp)
            .shadow(10.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(Brush.linearGradient(colors = gradient))
            .border(1.dp, Color.White.copy(alpha = 0.95f), shape)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.heightIn(min = 22.dp)
        ) {
            Box(
                Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                color = labelColor,
                maxLines = 1
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 1.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                value,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 21.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.5).sp,
                color = SkyColors.Ink,
                maxLines = 1
            )
            if (unit.isNotBlank()) {
                Spacer(Modifier.width(2.dp))
                Text(
                    unit,
                    fontFamily = GolosFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    color = Color(0xFF5C6C83),
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }
        }
        Text(
            note,
            fontFamily = GolosFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = SkyColors.Ink.copy(alpha = 0.48f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 0.dp)
        )
    }
}

@Composable
private fun HourlyCard(
    today: TodayForecast,
    settings: AppSettings,
    english: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, shape, ambientColor = Color(0x2A28508C), spotColor = Color(0x2A28508C))
            .clip(shape)
            .background(Color(0xADFFFFFF))
            .border(1.dp, SkyColors.WhiteBorder, shape)
            .padding(top = 10.dp, bottom = 7.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (english) "Hourly forecast" else "Почасовой прогноз",
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                lineHeight = 17.sp,
                letterSpacing = (-0.2).sp,
                color = SkyColors.Ink
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (english) "swipe →" else "листайте →",
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                color = SkyColors.Faint
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            today.hours.forEachIndexed { index, hour ->
                HourCell(hour = hour, settings = settings, english = english, current = index == 0)
            }
        }
    }
}

@Composable
private fun HourCell(
    hour: HourForecast,
    settings: AppSettings,
    english: Boolean,
    current: Boolean
) {
    val shape = RoundedCornerShape(20.dp)
    val windText = (Format.wind(hour.windMs, settings.windUnit) + " " + hour.windDir).trim()

    val backgroundModifier = if (current) {
        Modifier
            .shadow(10.dp, shape, ambientColor = Color(0x80505AFF), spotColor = Color(0x80505AFF))
            .clip(shape)
            .background(Brush.linearGradient(listOf(SkyColors.HourNowStart, SkyColors.HourNowEnd)))
    } else {
        Modifier
            .clip(shape)
            .background(Color(0x8CFFFFFF))
            .border(1.dp, Color.White.copy(alpha = 0.85f), shape)
    }

    Column(
        modifier = Modifier
            .width(68.dp)
            .then(backgroundModifier)
            .padding(top = 6.dp, bottom = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (current) (if (english) "Now" else "Сейчас") else hour.time,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = if (current) Color.White.copy(alpha = 0.86f) else Color(0xFF78869C)
        )
        Spacer(Modifier.height(1.dp))
        WeatherGlyph(hour.icon, 29.dp)
        Spacer(Modifier.height(0.dp))
        Text(
            Format.temp(hour.tempC, settings.tempUnit),
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Black,
            fontSize = 17.sp,
            lineHeight = 20.sp,
            letterSpacing = (-0.4).sp,
            color = if (current) Color.White else SkyColors.Ink
        )
        Text(
            windText,
            fontFamily = GolosFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            color = if (current) Color.White.copy(alpha = 0.82f) else Color(0xFF8491A4),
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun SunCard(
    today: TodayForecast,
    english: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .shadow(14.dp, shape, ambientColor = Color(0x59FF8C5A), spotColor = Color(0x59FF8C5A))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFFE98A), Color(0xFFFFC37C), Color(0xFFFF9D8A))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.86f), shape)
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawSunArc(today.sunrise, today.sunset)
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 17.dp)
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SunBlock(
                label = if (english) "Sunrise" else "Восход",
                value = today.sunrise,
                alignCenter = false,
                endAligned = false,
                valueSize = 19.sp
            )
            SunBlock(
                label = if (english) "Daylight" else "Световой день",
                value = today.dayLength,
                alignCenter = true,
                endAligned = false,
                valueSize = 13.sp
            )
            SunBlock(
                label = if (english) "Sunset" else "Закат",
                value = today.sunset,
                alignCenter = false,
                endAligned = true,
                valueSize = 19.sp
            )
        }
    }
}

@Composable
private fun SunBlock(
    label: String,
    value: String,
    alignCenter: Boolean,
    endAligned: Boolean,
    valueSize: TextUnit
) {
    Column(
        horizontalAlignment = when {
            alignCenter -> Alignment.CenterHorizontally
            endAligned -> Alignment.End
            else -> Alignment.Start
        }
    ) {
        Text(
            label,
            fontFamily = GolosFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            color = Color(0xFF8C4A22)
        )
        Text(
            value,
            fontFamily = NunitoFamily,
            fontWeight = if (alignCenter) FontWeight.Bold else FontWeight.ExtraBold,
            fontSize = valueSize,
            lineHeight = (valueSize.value * 1.12f).sp,
            letterSpacing = (-0.2).sp,
            color = Color(0xFF3B1F0D),
            maxLines = 1
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSunArc(sunrise: String, sunset: String) {
    val start = Offset(size.width * 0.199f, 58.dp.toPx())
    val control = Offset(size.width * 0.50f, 10.dp.toPx())
    val end = Offset(size.width * 0.801f, 58.dp.toPx())

    val track = Path().apply {
        moveTo(start.x, start.y)
        quadraticBezierTo(control.x, control.y, end.x, end.y)
    }
    drawPath(
        path = track,
        color = Color.White.copy(alpha = 0.55f),
        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
    )

    val t = sunProgress(sunrise, sunset)
    if (t > 0.01f) {
        val measure = PathMeasure()
        measure.setPath(track, false)
        val progress = Path()
        measure.getSegment(0f, measure.length * t, progress, true)
        drawPath(
            path = progress,
            color = Color(0xFFE8552A),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    val oneMinus = 1f - t
    val x = oneMinus * oneMinus * start.x + 2f * oneMinus * t * control.x + t * t * end.x
    val y = oneMinus * oneMinus * start.y + 2f * oneMinus * t * control.y + t * t * end.y
    drawCircle(color = Color.White.copy(alpha = 0.38f), radius = 15.dp.toPx(), center = Offset(x, y))
    drawCircle(color = Color(0xFFFFF6C9), radius = 6.8.dp.toPx(), center = Offset(x, y))
    drawCircle(
        color = Color.White.copy(alpha = 0.90f),
        radius = 2.1.dp.toPx(),
        center = Offset(x - 1.8.dp.toPx(), y - 1.8.dp.toPx())
    )
}

private fun sunProgress(sunrise: String, sunset: String): Float {
    return try {
        val rise = minutesOfDay(sunrise) ?: return 0.68f
        val set = minutesOfDay(sunset) ?: return 0.68f
        if (set <= rise) return 0.68f
        val cal = Calendar.getInstance()
        val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        ((now - rise).toFloat() / (set - rise)).coerceIn(0f, 1f)
    } catch (_: Exception) {
        0.68f
    }
}

private fun minutesOfDay(value: String): Int? {
    val parts = value.trim().split(":")
    if (parts.size != 2) return null
    val hours = parts[0].toIntOrNull() ?: return null
    val minutes = parts[1].take(2).toIntOrNull() ?: return null
    return hours * 60 + minutes
}

private fun splitValueUnit(text: String): Pair<String, String> {
    val index = text.indexOf(' ')
    return if (index < 0) text to "" else text.substring(0, index) to text.substring(index + 1)
}

private fun signedTemp(celsius: Int, unit: TempUnit): String {
    val text = Format.temp(celsius, unit)
    return if (celsius > 0) "+$text" else text
}

private fun windDirectionLabel(direction: String, english: Boolean): String {
    val d = direction.trim().uppercase().replace("Ё", "Е")
    return if (english) {
        when (d) {
            "С" -> "N"
            "ССВ" -> "NNE"
            "СВ" -> "NE"
            "ВСВ" -> "ENE"
            "В" -> "E"
            "ВЮВ" -> "ESE"
            "ЮВ" -> "SE"
            "ЮЮВ" -> "SSE"
            "Ю" -> "S"
            "ЮЮЗ" -> "SSW"
            "ЮЗ" -> "SW"
            "ЗЮЗ" -> "WSW"
            "З" -> "W"
            "ЗСЗ" -> "WNW"
            "СЗ" -> "NW"
            "ССЗ" -> "NNW"
            else -> direction
        }
    } else {
        when (d) {
            "С" -> "северный"
            "ССВ" -> "северо-северо-восточный"
            "СВ" -> "северо-восточный"
            "ВСВ" -> "восточно-северо-восточный"
            "В" -> "восточный"
            "ВЮВ" -> "восточно-юго-восточный"
            "ЮВ" -> "юго-восточный"
            "ЮЮВ" -> "юго-юго-восточный"
            "Ю" -> "южный"
            "ЮЮЗ" -> "юго-юго-западный"
            "ЮЗ" -> "юго-западный"
            "ЗЮЗ" -> "западно-юго-западный"
            "З" -> "западный"
            "ЗСЗ" -> "западно-северо-западный"
            "СЗ" -> "северо-западный"
            "ССЗ" -> "северо-северо-западный"
            else -> direction
        }
    }
}

private fun conditionText(condition: String, english: Boolean): String {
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
