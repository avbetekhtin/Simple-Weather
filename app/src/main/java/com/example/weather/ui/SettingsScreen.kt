package com.example.weather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.settings.AppSettings
import com.example.weather.settings.IconStyle
import com.example.weather.settings.Language
import com.example.weather.settings.PressureUnit
import com.example.weather.settings.TempUnit
import com.example.weather.settings.ThemeMode
import com.example.weather.settings.WindUnit
import com.example.weather.ui.theme.AppColors
import androidx.compose.ui.graphics.Brush

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onTheme: (ThemeMode) -> Unit,
    onTempUnit: (TempUnit) -> Unit,
    onWindUnit: (WindUnit) -> Unit,
    onPressureUnit: (PressureUnit) -> Unit,
    onIconStyle: (IconStyle) -> Unit,
    onLanguage: (Language) -> Unit,
    onAbout: () -> Unit,
    onBack: () -> Unit
) {
    val onBg = MaterialTheme.colorScheme.onBackground
    val english = settings.language == Language.ENGLISH
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AppColors.TodayTop, AppColors.TodayMiddle, AppColors.TodayBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = onBg
                )
            }
            Text(if (english) "Settings" else "Настройки", color = onBg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(12.dp))
        SettingsGroup(if (english) "Appearance" else "Оформление") {
            SegmentRow(
                label = if (english) "Theme" else "Тема",
                options = listOf(
                    (if (english) "Light" else "Светлая") to ThemeMode.LIGHT,
                    (if (english) "Dark" else "Тёмная") to ThemeMode.DARK,
                    (if (english) "System" else "Как в системе") to ThemeMode.SYSTEM
                ),
                selected = settings.theme,
                onSelect = onTheme
            )
            SegmentRow(
                label = if (english) "Weather icons" else "Пиктограммы погоды",
                options = IconStyle.entries.map { it.title to it },
                selected = settings.iconStyle,
                onSelect = onIconStyle
            )
            SegmentRow(
                label = "Язык",
                options = Language.entries.map { it.title to it },
                selected = settings.language,
                onSelect = onLanguage
            )
        }

        Spacer(Modifier.height(16.dp))
        SettingsGroup(if (english) "Units" else "Единицы измерения") {
            SegmentRow(
                label = if (english) "Temperature" else "Температура",
                options = listOf(
                    "°C" to TempUnit.CELSIUS,
                    "F" to TempUnit.FAHRENHEIT
                ),
                selected = settings.tempUnit,
                onSelect = onTempUnit
            )
            SegmentRow(
                label = if (english) "Wind speed" else "Скорость ветра",
                options = listOf(
                    (if (english) "m/s" else "м/с") to WindUnit.MS,
                    (if (english) "km/h" else "км/ч") to WindUnit.KMH
                ),
                selected = settings.windUnit,
                onSelect = onWindUnit
            )
            SegmentRow(
                label = if (english) "Pressure" else "Давление",
                options = listOf(
                    (if (english) "mmHg" else "мм рт. ст.") to PressureUnit.MMHG,
                    (if (english) "hPa" else "гПа") to PressureUnit.HPA
                ),
                selected = settings.pressureUnit,
                onSelect = onPressureUnit
            )
        }

        Spacer(Modifier.height(16.dp))
        SettingsGroup(if (english) "Other" else "Прочее") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAbout() }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (english) "About" else "О приложении", color = onBg, fontSize = 16.sp)
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = onBg.copy(alpha = 0.5f)
                )
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Text(
        title.uppercase(),
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(AppColors.CardLight)
            .padding(horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
private fun <T> SegmentRow(
    label: String,
    options: List<Pair<String, T>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val onBg = MaterialTheme.colorScheme.onBackground
    Column(Modifier.padding(vertical = 12.dp)) {
        Text(label, color = onBg, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (text, value) ->
                val active = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                        .clickable { onSelect(value) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text,
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else onBg.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
