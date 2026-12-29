// WeatherVisuals.kt
package com.example.weather.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.data.HourForecast
import com.example.weather.data.WeatherIcon
import com.example.weather.settings.Format
import com.example.weather.settings.IconStyle
import com.example.weather.settings.TempUnit
import com.example.weather.settings.WindUnit
import com.example.weather.ui.theme.AppColors
import com.example.weather.ui.theme.Spacing

fun iconVector(icon: WeatherIcon): ImageVector = when (icon) {
    WeatherIcon.SUN -> Icons.Filled.WbSunny
    WeatherIcon.SUN_CLOUD -> Icons.Filled.WbCloudy
    WeatherIcon.CLOUD -> Icons.Filled.Cloud
    WeatherIcon.RAIN -> Icons.Filled.Grain
}

fun iconTint(icon: WeatherIcon): Color = when (icon) {
    WeatherIcon.SUN -> AppColors.SunIcon
    WeatherIcon.SUN_CLOUD -> AppColors.SunCloudIcon
    WeatherIcon.CLOUD -> AppColors.CloudIcon
    WeatherIcon.RAIN -> AppColors.RainIcon
}

@Composable
fun StyledIcon(
    imageVector: ImageVector,
    tint: Color,
    size: Dp = 26.dp,
    style: IconStyle = IconStyle.FILLED
) {
    val iconModifier = when (style) {
        IconStyle.FILLED -> Modifier.size(size)
        IconStyle.OUTLINED -> Modifier
            .size(size)
            .border(1.dp, tint.copy(alpha = 0.8f), CircleShape)
            .padding(3.dp)
        IconStyle.ROUNDED -> Modifier
            .size(size)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.18f))
            .padding(3.dp)
    }

    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = tint,
        modifier = iconModifier
    )
}

@Composable
fun WeatherGlyph(
    icon: WeatherIcon,
    size: Dp = 26.dp,
    style: IconStyle = IconStyle.FILLED,
    tintOverride: Color? = null,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val unit = this.size.minDimension / 100f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f

        when (icon) {
            WeatherIcon.SUN -> drawSun(cx, cy, unit, tintOverride)
            WeatherIcon.SUN_CLOUD -> {
                drawSun(cx - 16f * unit, cy - 18f * unit, unit * 0.72f, tintOverride)
                drawCloud(cx + 10f * unit, cy + 14f * unit, unit * 0.86f, dark = false, tint = tintOverride)
            }
            WeatherIcon.CLOUD -> drawCloud(cx, cy, unit, dark = false, tint = tintOverride)
            WeatherIcon.RAIN -> {
                drawCloud(cx, cy - 10f * unit, unit * 0.9f, dark = true, tint = tintOverride)
                drawRainDrops(cx, cy + 18f * unit, unit)
            }
        }
    }
}

private fun DrawScope.drawSun(cx: Float, cy: Float, unit: Float, tint: Color?) {
    val radius = 27f * unit

    drawCircle(
        color = (tint ?: AppColors.SunCore).copy(alpha = 0.16f),
        radius = radius * 1.55f,
        center = Offset(cx, cy)
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AppColors.SunHighlight, AppColors.SunCore, AppColors.SunShadow),
            center = Offset(cx, cy),
            radius = radius
        ),
        radius = radius,
        center = Offset(cx, cy)
    )

    val rays = 8
    repeat(rays) { i ->
        rotate(i * (360f / rays), pivot = Offset(cx, cy)) {
            drawRoundRect(
                color = AppColors.SunCore.copy(alpha = 0.92f),
                topLeft = Offset(cx - 3.2f * unit, cy - radius - 12f * unit),
                size = Size(6.4f * unit, 10f * unit),
                cornerRadius = CornerRadius(3.2f * unit)
            )
        }
    }
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, unit: Float, dark: Boolean, tint: Color?) {
    val brush = when {
        tint != null -> Brush.verticalGradient(listOf(tint.copy(alpha = 0.96f), tint.copy(alpha = 0.72f)))
        dark -> Brush.verticalGradient(listOf(AppColors.CloudDarkTop, AppColors.CloudDarkBottom))
        else -> Brush.verticalGradient(listOf(AppColors.CloudTop, AppColors.CloudBottom))
    }

    val r = 21f * unit

    drawCircle(brush = brush, radius = r * 0.62f, center = Offset(cx - r * 0.72f, cy + r * 0.18f))
    drawCircle(brush = brush, radius = r * 0.88f, center = Offset(cx - r * 0.04f, cy - r * 0.22f))
    drawCircle(brush = brush, radius = r * 0.68f, center = Offset(cx + r * 0.72f, cy + r * 0.08f))
    drawRoundRect(
        brush = brush,
        topLeft = Offset(cx - r * 0.95f, cy + r * 0.02f),
        size = Size(r * 1.9f, r * 0.78f),
        cornerRadius = CornerRadius(r * 0.39f)
    )

    drawCircle(
        color = Color.White.copy(alpha = if (dark) 0.20f else 0.28f),
        radius = r * 0.36f,
        center = Offset(cx - r * 0.16f, cy - r * 0.34f)
    )
}

private fun DrawScope.drawRainDrops(cx: Float, cy: Float, unit: Float) {
    val dropBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF93DAFF), Color(0xFF2E86F5)),
        startY = cy,
        endY = cy + 14f * unit
    )
    repeat(3) { i ->
        val x = cx - 17f * unit + i * 17f * unit
        rotate(12f, pivot = Offset(x, cy)) {
            drawRoundRect(
                brush = dropBrush,
                topLeft = Offset(x - 2.6f * unit, cy),
                size = Size(5.2f * unit, 14f * unit),
                cornerRadius = CornerRadius(2.6f * unit)
            )
        }
    }
}

@Composable
fun PagerDots(current: Int, count: Int, modifier: Modifier = Modifier, dark: Boolean = false) {
    val activeColor = if (dark) Color(0xFF35D6E8) else AppColors.AccentBlue
    val inactiveColor = if (dark) activeColor.copy(alpha = 0.35f) else AppColors.TextDark.copy(alpha = 0.18f)

    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        repeat(count) { i ->
            val active = i == current
            val dotWidth by animateDpAsState(
                targetValue = if (active) 18.dp else 7.dp,
                label = "dotWidth"
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(7.dp)
                    .width(dotWidth)
                    .clip(if (active) RoundedCornerShape(4.dp) else CircleShape)
                    .background(if (active) activeColor else inactiveColor)
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    dark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .shadow(2.dp, shape, clip = false)
            .clip(shape)
            .background(if (dark) AppColors.CardDark else AppColors.CardLight)
            .border(1.dp, if (dark) AppColors.CardDarkBorder else AppColors.CardLightBorder, shape)
            .padding(Spacing.l),
        content = content
    )
}

@Composable
fun CardTitle(text: String, dark: Boolean = false) {
    Text(
        text = text.uppercase(),
        color = if (dark) AppColors.TextLightTertiary else AppColors.TextDarkTertiary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(bottom = Spacing.m)
    )
}

@Composable
fun HourColumn(
    h: HourForecast,
    tempUnit: TempUnit,
    iconStyle: IconStyle = IconStyle.FILLED,
    windUnit: WindUnit = WindUnit.MS,
    dark: Boolean = false
) {
    val primary = if (dark) AppColors.TextLight else AppColors.TextDark
    val secondary = if (dark) AppColors.TextLightSecondary else AppColors.TextDarkSecondary
    val tertiary = if (dark) AppColors.TextLightTertiary else AppColors.TextDarkTertiary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Text(h.time, color = tertiary, fontSize = 14.sp)
        WeatherGlyph(h.icon, 28.dp, iconStyle)
        Text(
            Format.temp(h.tempC, tempUnit),
            color = primary,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            h.windDir,
            color = secondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            Format.wind(h.windMs, windUnit),
            color = tertiary,
            fontSize = 14.sp
        )
        h.rainChance?.let {
            Text(
                "$it%",
                color = AppColors.AccentBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
