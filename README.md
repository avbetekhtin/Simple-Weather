# Simple Weather — прогноз погоды для Android

Простое и яркое приложение прогноза погоды на **Kotlin + Jetpack Compose**. Данные — Open-Meteo (бесплатно, без API-ключей).

**Текущая версия: 1.0.5 (versionCode 6)** · minSdk 24 · target/compile SDK 34

| Сегодня | Три дня | Неделя |
| --- | --- | --- |
| ![Сегодня](docs/screenshots/today.png) | ![Три дня](docs/screenshots/forecast.png) | ![Неделя](docs/screenshots/week.png) |

## Возможности

- **Три экрана прогноза** с переключением свайпом и нижними вкладками «Сегодня · 3 дня · Неделя».
- **Сегодня** — текущая температура, состояние и «ощущается как», максимум/минимум; цветные плитки давления, ветра, осадков и влажности; почасовой прогноз с акцентом «Сейчас»; карточка солнца с дугой, восходом, закатом и световым днём.
- **Три дня** — карточки дней с цветовыми акцентами, сводкой дня и лентой почасового прогноза (время, иконка, температура, ветер, влажность).
- **Неделя** — одна таблица с разноцветными шкалами диапазонов температур; «сегодня» раскрыт, остальные дни раскрываются по нажатию.
- **Город** — выбор из списка (10 городов) или по геолокации.
- **Настройки** — светлая/тёмная/системная тема, °C/°F, м/с ⇄ км/ч, мм рт. ст. ⇄ гПа, язык (русский/English), стиль иконок.
- **О приложении** — данные Open-Meteo, обратная связь.
- **Пасхалка** — 5 быстрых нажатий по температуре открывают открытку с текущей погодой Калининграда.

## Что нового в 1.0.5

- Новый яркий интерфейс **«Свет» (версия 2)**: голубое небо с солнечным свечением и тёплым горизонтом, цветные «стеклянные» карточки, объёмные погодные иконки.
- Крупная температура и цветной «медальон» погоды на экране «Сегодня».
- Цветные плитки показателей, почасовые карточки с градиентным акцентом «Сейчас», солнечная карточка.
- Разноцветные карточки дней в «Трёх днях», цветные кружки-иконки и градиентные шкалы температур в «Неделе».
- Нижняя панель вкладок вместо точек-индикатора; выбор города — нажатием на название в шапке.
- Шрифты **Nunito** (заголовки и цифры) и **Golos Text** (текст) с поддержкой кириллицы.
- `versionCode` увеличен с 5 до 6, `versionName` — с 1.0.4 до 1.0.5.
- Release-сборка подписывается релизным ключом проекта (см. раздел «Сборка»).

## Стек

- Kotlin 2.2.10, Android Gradle Plugin 9.4.1, Gradle 9.6.0
- Jetpack Compose (BOM 2024.06.00), Material 3, Material Icons Extended
- MVVM: Repository → ViewModel (StateFlow) → Compose UI
- Сеть — `HttpURLConnection` + kotlinx-serialization-json 1.6.3
- Геолокация — play-services-location 21.3.0
- minSdk 24, targetSdk / compileSdk 34

## Сборка

Требуются JDK 17 и Android SDK (platform 34, build-tools 34+).

```bash
# debug
./gradlew assembleDebug

# подписанный release APK и AAB
./gradlew assembleRelease bundleRelease
```

Готовые файлы:

- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`
- копии с версией в имени — в `app/release/` (не входят в git)

Для подписи release в `local.properties` (файл **не** коммитится) должны быть заданы:

```properties
sdk.dir=...
releaseStoreFile=keystore/weather-release.jks
releaseStorePassword=...
releaseKeyAlias=...
releaseKeyPassword=...
```

Без этих параметров `assembleRelease` соберёт неподписанный APK. Ключи и пароли в репозиторий не попадают: `local.properties`, `keystore/`, `*.jks`, `*.keystore`, `*.pem` исключены в `.gitignore`.

## Установка

Скачайте APK из раздела **Releases** репозитория и установите на устройство Android 7.0+ (разрешите установку из неизвестных источников).

> Примечание: предыдущие APK (например, `Simple Weather 1.8.0.apk` с внутренней версией 1.0.2) были подписаны отладочным ключом Android Debug, поэтому новая релизная сборка не устанавливается поверх них обычным обновлением — сначала удалите старую версию.

## Структура проекта

```
WeatherApp/
├─ build.gradle.kts, settings.gradle.kts, gradle.properties, .gitignore
├─ docs/screenshots/               скриншоты приложения
├─ licenses/                       лицензии шрифтов OFL
└─ app/
   ├─ build.gradle.kts, proguard-rules.pro
   └─ src/main/
      ├─ AndroidManifest.xml
      ├─ java/com/example/weather/
      │  ├─ MainActivity.kt, WeatherViewModel.kt
      │  ├─ data/         модели, Open-Meteo API, репозиторий, города
      │  ├─ location/     геолокация
      │  ├─ settings/     настройки и форматирование единиц
      │  └─ ui/           WeatherApp, TodayScreen, ForecastScreens, SettingsScreen,
      │                   AboutScreen, PickerDialogs, EasterEggPostcard, WeatherVisuals
      │      └─ theme/    цвета, типографика, шрифты (Nunito, Golos Text)
      └─ res/             шрифты, иконки, темы
```

## Шрифты и лицензии

- **Nunito** — © The Nunito Project Authors, SIL Open Font License 1.1 (`licenses/OFL-Nunito.txt`)
- **Golos Text** — © The Golos Text Project Authors, SIL Open Font License 1.1 (`licenses/OFL-GolosText.txt`)

## Данные

Погода предоставляется сервисом [Open-Meteo](https://open-meteo.com/) без ключей и подписок.
