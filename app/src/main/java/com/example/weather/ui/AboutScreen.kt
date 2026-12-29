package com.example.weather.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.ui.theme.AppColors
import androidx.compose.ui.graphics.Brush

private const val SUPPORT_EMAIL = "avbetekhtin@yandex.ru"

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onBg = MaterialTheme.colorScheme.onBackground
    var document by remember { mutableStateOf<Document?>(null) }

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
            Text("О приложении", color = onBg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(30.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.WbSunny,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text("Прогноз погоды", color = onBg, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("Версия 1.0.5", color = onBg.copy(alpha = 0.5f), fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                "Данные предоставлены сервисом Open-Meteo.\nПогода для всего мира без ключей и подписок.",
                color = onBg.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }

        Spacer(Modifier.height(30.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(AppColors.CardLight)
                .padding(16.dp)
        ) {
            Text(
                "Поддержка и документы",
                color = onBg,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Нашли ошибку или есть идея? Напишите нам. Здесь также доступны юридические документы.",
                color = onBg.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$SUPPORT_EMAIL")
                        putExtra(Intent.EXTRA_SUBJECT, "Прогноз погоды — обращение в поддержку")
                    }
                    try {
                        context.startActivity(Intent.createChooser(intent, "Написать в поддержку"))
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Почтовое приложение не найдено. Адрес: $SUPPORT_EMAIL",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Написать в поддержку")
            }
            Spacer(Modifier.height(10.dp))
            Button(onClick = { document = Document.PRIVACY }, modifier = Modifier.fillMaxWidth()) {
                Text("Политика конфиденциальности")
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { document = Document.TERMS }, modifier = Modifier.fillMaxWidth()) {
                Text("Пользовательское соглашение")
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "© 2026 Бетехтин",
            color = onBg.copy(alpha = 0.4f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        )
    }

    document?.let { selected ->
        AlertDialog(
            onDismissRequest = { document = null },
            title = { Text(selected.title) },
            text = {
                Text(
                    selected.text,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(onClick = { document = null }) { Text("Закрыть") }
            }
        )
    }
}

private enum class Document(val title: String, val text: String) {
    PRIVACY(
        "Политика конфиденциальности",
        "1. Общие положения\n" +
            "1.1. Настоящая Политика конфиденциальности определяет порядок обработки и защиты персональных данных Пользователей при использовании мобильного приложения.\n" +
            "1.2. Использование приложения означает безоговорочное согласие Пользователя с настоящей Политикой.\n\n" +
            "2. Сбор и использование персональных данных\n" +
            "2.1. Приложение может запрашивать доступ к следующим данным устройства: местоположение, камера, микрофон, хранилище, сетевые подключения. Доступ запрашивается только для обеспечения функциональности приложения.\n" +
            "2.2. Приложение не осуществляет сбор, хранение или передачу персональных данных Пользователя третьим лицам без явного согласия Пользователя, за исключением случаев, предусмотренных законодательством Российской Федерации.\n" +
            "2.3. Все данные, обрабатываемые локально на устройстве, защищены стандартными механизмами безопасности операционной системы Android.\n\n" +
            "3. Безопасность данных\n" +
            "3.1. Администрация приложения принимает все необходимые организационные и технические меры для защиты информации от несанкционированного доступа, изменения или уничтожения.\n\n" +
            "4. Заключительные положения\n" +
            "4.1. Настоящая Политика может быть обновлена. Продолжение использования приложения после обновления означает согласие с новой редакцией."
    ),
    TERMS(
        "Пользовательское соглашение",
        "1. Предмет соглашения\n" +
            "1.1. Настоящее Соглашение регулирует отношения между разработчиком приложения и Пользователем, возникающие в связи с использованием мобильного приложения.\n" +
            "1.2. Приложение предоставляется на условиях «как есть» (as is).\n\n" +
            "2. Права и обязанности сторон\n" +
            "2.1. Пользователь обязуется использовать приложение исключительно в законных целях, не нарушая права третьих лиц и не пытаясь несанкционированно модифицировать код приложения.\n" +
            "2.2. Разработчик вправе в любое время изменять функциональность приложения, приостанавливать или прекращать его поддержку без предварительного уведомления.\n\n" +
            "3. Интеллектуальная собственность\n" +
            "3.1. Все права на приложение, включая исходный код, дизайн, тексты и графические элементы, принадлежат разработчику. Копирование или распространение приложения без разрешения запрещено.\n\n" +
            "4. Ответственность\n" +
            "4.1. Разработчик не несет ответственности за возможные сбои в работе устройства Пользователя, вызванные использованием приложения, а также за прямой или косвенный ущерб, возникший в результате его использования.\n\n" +
            "5. Принятие условий\n" +
            "5.1. Начало использования приложения означает полное и безоговорочное принятие Пользователем всех условий настоящего Соглашения."
    )
}
