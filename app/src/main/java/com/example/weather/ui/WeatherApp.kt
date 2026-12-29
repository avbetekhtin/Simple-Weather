package com.example.weather.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.WeatherUiState
import com.example.weather.settings.AppSettings
import com.example.weather.settings.IconStyle
import com.example.weather.settings.Language
import com.example.weather.settings.PressureUnit
import com.example.weather.settings.TempUnit
import com.example.weather.settings.WindUnit
import com.example.weather.ui.theme.GolosFamily
import com.example.weather.ui.theme.NunitoFamily
import com.example.weather.ui.theme.SkyColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class Nav { HOME, SETTINGS, ABOUT }

@Composable
fun WeatherApp(
    state: WeatherUiState,
    settings: AppSettings,
    onPickCity: (String) -> Unit,
    onGeolocation: () -> Unit,
    onRetry: () -> Unit,
    onTheme: (com.example.weather.settings.ThemeMode) -> Unit,
    onTempUnit: (TempUnit) -> Unit,
    onWindUnit: (WindUnit) -> Unit,
    onPressureUnit: (PressureUnit) -> Unit,
    onIconStyle: (IconStyle) -> Unit,
    onLanguage: (Language) -> Unit,
    onTriggerEasterEgg: () -> Unit,
    onDismissEasterEgg: () -> Unit
) {
    var nav by remember { mutableStateOf(Nav.HOME) }
    var showCityPicker by remember { mutableStateOf(false) }

    when (nav) {
        Nav.SETTINGS -> SettingsScreen(
            settings = settings,
            onTheme = onTheme,
            onTempUnit = onTempUnit,
            onWindUnit = onWindUnit,
            onPressureUnit = onPressureUnit,
            onIconStyle = onIconStyle,
            onLanguage = onLanguage,
            onAbout = { nav = Nav.ABOUT },
            onBack = { nav = Nav.HOME }
        )

        Nav.ABOUT -> AboutScreen(onBack = { nav = Nav.SETTINGS })

        Nav.HOME -> HomeContent(
            state = state,
            settings = settings,
            onOpenSettings = { nav = Nav.SETTINGS },
            onOpenCityPicker = { showCityPicker = true },
            onRetry = onRetry,
            onTriggerEasterEgg = onTriggerEasterEgg
        )
    }

    if (showCityPicker) {
        CityPickerDialog(
            onCity = onPickCity,
            onGeolocation = onGeolocation,
            onDismiss = { showCityPicker = false }
        )
    }

    // Открытка-пасхалка поверх всего остального
    if (state.easterEggLoading || state.easterEgg != null) {
        EasterEggPostcard(
            loading = state.easterEggLoading,
            data = state.easterEgg,
            settings = settings,
            onDismiss = onDismissEasterEgg
        )
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun HomeContent(
    state: WeatherUiState,
    settings: AppSettings,
    onOpenSettings: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRetry: () -> Unit,
    onTriggerEasterEgg: () -> Unit
) {
    val data = state.data
    val english = settings.language == Language.ENGLISH

    Box(
        modifier = Modifier
            .fillMaxSize()
            .skyBackground()
    ) {
        Column(Modifier.fillMaxSize()) {
            WeatherTopBar(
                city = state.city,
                english = english,
                onCityClick = onOpenCityPicker,
                onRefresh = onRetry,
                onSettings = onOpenSettings
            )

            when {
                state.isLoading -> LoadingBox(
                    english = english,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )

                state.errorMessage != null -> ErrorBox(
                    message = state.errorMessage,
                    english = english,
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )

                data != null -> {
                    // --- Пасхалка: считаем 5 быстрых нажатий по температуре ---
                    var tapCount by remember { mutableIntStateOf(0) }
                    var lastTapTime by remember { mutableLongStateOf(0L) }
                    val onTempTap: () -> Unit = {
                        val now = System.currentTimeMillis()
                        tapCount = if (now - lastTapTime <= 1500L) tapCount + 1 else 1
                        lastTapTime = now
                        if (tapCount >= 5) {
                            tapCount = 0
                            onTriggerEasterEgg()
                        }
                    }

                    val pagerState = rememberPagerState(pageCount = { 3 })
                    val scope = rememberCoroutineScope()

                    Column(Modifier.weight(1f).fillMaxWidth()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) { page ->
                            when (page) {
                                0 -> TodayScreen(
                                    city = state.city,
                                    today = data.today,
                                    settings = settings,
                                    onTempTap = onTempTap,
                                    modifier = Modifier.fillMaxSize()
                                )

                                1 -> ThreeDayScreen(
                                    days = data.threeDay,
                                    settings = settings,
                                    modifier = Modifier.fillMaxSize()
                                )

                                else -> WeekScreen(
                                    days = data.week,
                                    settings = settings,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        HomeTabBar(
                            current = pagerState.currentPage,
                            english = english,
                            onSelect = { target ->
                                scope.launch { pagerState.animateScrollToPage(target) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.skyBackground(): Modifier = drawBehind {
    // Базовый вертикальный градиент: небо -> тёплый горизонт
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF9AD5FF),
            0.30f to Color(0xFFC9E9FF),
            0.64f to Color(0xFFFFF3DE),
            1f to Color(0xFFFFE2C2)
        )
    )
    // Солнечное свечение справа сверху
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xD1FFCF5C), Color(0x00FFCF5C)),
            center = Offset(size.width * 0.88f, 0f),
            radius = size.width * 0.74f
        )
    )
    // Голубое свечение слева
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x9E58BAFF), Color(0x0058BAFF)),
            center = Offset(0f, size.height * 0.24f),
            radius = size.width * 0.60f
        )
    )
    // Коралловое свечение справа
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x6BFF9E78), Color(0x00FF9E78)),
            center = Offset(size.width * 0.92f, size.height * 0.62f),
            radius = size.width * 0.70f
        )
    )
    // Мятное свечение слева снизу
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x5758E8CD), Color(0x0058E8CD)),
            center = Offset(size.width * 0.04f, size.height * 0.80f),
            radius = size.width * 0.55f
        )
    )
}

@Composable
private fun WeatherTopBar(
    city: String,
    english: Boolean,
    onCityClick: () -> Unit,
    onRefresh: () -> Unit,
    onSettings: () -> Unit
) {
    val date = remember(english) {
        val locale = if (english) Locale.ENGLISH else Locale("ru")
        SimpleDateFormat("EEEE, d MMMM", locale)
            .format(Date())
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 20.dp, top = 6.dp)
            .height(54.dp),
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onCityClick)
                .padding(top = 2.dp, bottom = 4.dp, end = 6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(27.dp)
                    .clip(CircleShape)
                    .background(SkyColors.Cobalt.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = SkyColors.Cobalt,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = city,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        lineHeight = 26.sp,
                        letterSpacing = (-0.7).sp,
                        color = SkyColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        Icons.Filled.ExpandMore,
                        contentDescription = if (english) "Choose city" else "Выбрать город",
                        tint = SkyColors.Ink.copy(alpha = 0.42f),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = date,
                    fontFamily = GolosFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp,
                    color = SkyColors.Muted,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundIconButton(
                icon = Icons.Filled.Refresh,
                contentDescription = if (english) "Refresh forecast" else "Обновить прогноз",
                onClick = onRefresh
            )
            RoundIconButton(
                icon = Icons.Filled.Settings,
                contentDescription = if (english) "Settings" else "Настройки",
                onClick = onSettings
            )
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val shape = CircleShape
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(8.dp, shape, ambientColor = Color(0x2628508C), spotColor = Color(0x2628508C))
            .clip(shape)
            .background(Color(0xA3FFFFFF))
            .border(1.dp, SkyColors.WhiteBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = SkyColors.Ink,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HomeTabBar(
    current: Int,
    english: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(31.dp)
    Row(
        modifier = modifier
            .height(62.dp)
            .shadow(16.dp, shape, ambientColor = Color(0x55304E8C), spotColor = Color(0x55304E8C))
            .clip(shape)
            .background(Color(0xD1FFFFFF))
            .border(1.dp, SkyColors.WhiteBorder, shape)
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TabItem(
            title = if (english) "Today" else "Сегодня",
            icon = Icons.Filled.WbSunny,
            active = current == 0,
            iconColor = Color(0xFFFFAA2B),
            onClick = { onSelect(0) },
            modifier = Modifier.weight(1f)
        )
        TabItem(
            title = if (english) "3 days" else "3 дня",
            icon = Icons.Filled.CalendarMonth,
            active = current == 1,
            iconColor = Color(0xFF2F8FE8),
            onClick = { onSelect(1) },
            modifier = Modifier.weight(1f)
        )
        TabItem(
            title = if (english) "Week" else "Неделя",
            icon = Icons.Filled.BarChart,
            active = current == 2,
            iconColor = Color(0xFFFF7A59),
            onClick = { onSelect(2) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RowScope.TabItem(
    title: String,
    icon: ImageVector,
    active: Boolean,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            .fillMaxHeight()
            .then(
                if (active) Modifier.shadow(
                    10.dp,
                    shape,
                    ambientColor = Color(0x804F55FF),
                    spotColor = Color(0x804F55FF)
                ) else Modifier
            )
            .clip(shape)
            .then(
                if (active) Modifier.background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF2F6BFF), Color(0xFF6B5CFF))
                    )
                ) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (active) Color.White else iconColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            title,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            letterSpacing = (-0.2).sp,
            color = if (active) Color.White else Color(0xFF5B6B82),
            maxLines = 1
        )
    }
}

@Composable
private fun LoadingBox(english: Boolean, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = SkyColors.Cobalt, strokeWidth = 3.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                if (english) "Loading forecast…" else "Загрузка прогноза…",
                color = SkyColors.Ink,
                fontFamily = GolosFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun ErrorBox(
    message: String,
    english: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (english) "Something went wrong" else "Не получилось",
                color = SkyColors.Ink,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                color = SkyColors.Muted,
                fontFamily = GolosFamily,
                fontSize = 15.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(SkyColors.Cobalt, SkyColors.Violet)))
                    .clickable(onClick = onRetry)
                    .padding(horizontal = 22.dp, vertical = 11.dp)
            ) {
                Text(
                    if (english) "Try again" else "Повторить",
                    color = Color.White,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
