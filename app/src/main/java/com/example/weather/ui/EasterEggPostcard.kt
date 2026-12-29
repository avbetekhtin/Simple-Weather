package com.example.weather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.data.TodayForecast
import com.example.weather.settings.AppSettings
import com.example.weather.settings.Format
import com.example.weather.ui.theme.AppColors

/**
 * Пасхалка: полупрозрачная подложка на весь экран
 * плюс открытка снизу на половину экрана.
 */
@Composable
fun EasterEggPostcard(
    loading: Boolean,
    data: TodayForecast?,
    settings: AppSettings,
    onDismiss: () -> Unit
) {
    val noRipple = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = noRipple, indication = null) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.TodayTop, AppColors.TodayMiddle, AppColors.TodayBottom)
                    )
                )
                // перехватываем нажатия, чтобы тап по самой открытке её не закрывал
                .clickable(interactionSource = noRipple, indication = null) { }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("📮", fontSize = 44.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                "Привет из Калининграда\nот Бетехтина!",
                color = AppColors.TextDark,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )
            Spacer(Modifier.height(16.dp))

            when {
                loading -> {
                    CircularProgressIndicator(color = AppColors.AccentBlue)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Узнаём, что у нас сейчас…",
                        color = AppColors.TextDarkSecondary,
                        fontSize = 14.sp
                    )
                }

                data != null -> {
                    Text("А у нас сейчас", color = AppColors.TextDarkSecondary, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    WeatherGlyph(data.icon, 46.dp, settings.iconStyle)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        Format.temp(data.tempNowC, settings.tempUnit),
                        color = AppColors.TextDark,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        data.condition,
                        color = AppColors.TextDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                else -> {
                    Text(
                        "Не получилось узнать погоду.\nПроверь интернет и попробуй ещё раз.",
                        color = AppColors.TextDark,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = AppColors.AccentBlue, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
