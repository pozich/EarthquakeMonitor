# Мониторинг землетрясений (вариант 56)

Android-приложение, которое показывает зарегистрированные землетрясения по данным
[USGS Earthquake API](https://earthquake.usgs.gov/fdsnws/event/1/). Есть список событий,
фильтр по магнитуде и дате, экран подробностей и сохранённые события с заметками.

## Как требования покрыты в коде

| Требование | Реализация |
|---|---|
| Не менее 3 экранов | События, Подробности, Сохранённые, Настройки (`ui/*`), навигация — `ui/navigation/AppNavigation.kt` (Navigation Compose + нижняя панель) |
| REST API | `data/remote/UsgsApiService.kt` — Retrofit + Gson, запрос `fdsnws/event/1/query` с параметрами `starttime`, `minmagnitude` |
| Room, CRUD | `data/local/` — таблица `saved_earthquakes`: **C** — звёздочка в списке или на экране деталей, **R** — экран «Сохранённые» и поиск по месту или заметке, **U** — редактирование заметки (диалог или экран деталей), **D** — повторное нажатие на звёздочку, с отменой через Snackbar. Вторая таблица, `cached_earthquakes`, — офлайн-кэш последней загрузки |
| DataStore (≥ 2 настроек) | `data/settings/SettingsRepository.kt`: пороговая магнитуда, период (сутки/неделя/месяц), единицы расстояния (км/мили), автообновление, время последней синхронизации |
| WorkManager | `work/RefreshWorker.kt` — периодическая задача раз в час (только при наличии сети): загружает данные USGS с фильтрами из DataStore и обновляет кэш в Room. Включается и выключается переключателем в настройках (`EarthquakeApp.kt`) |
| MVVM, Repository, ViewModel | `data/repository/EarthquakeRepository.kt` — единая точка доступа к сети, Room и DataStore. На каждый экран своя ViewModel со `StateFlow<UiState>`, UI собирает состояние через `collectAsStateWithLifecycle` |
| Jetpack Compose, Material 3 | Весь UI: `Scaffold`, `TopAppBar`, `NavigationBar`, `FilterChip`, `Slider`, `PullToRefreshBox`, `SnackbarHost`, `AlertDialog` |
| Android Views + Compose | `ui/detail/MagnitudeGaugeView.kt` — собственный `View`, который рисует шкалу магнитуды на `Canvas` с анимацией через `ValueAnimator`. На экран деталей он встроен через `AndroidView` (`EarthquakeDetailScreen.kt`) |
| Обработка ошибок | Ошибка сети показывается в Snackbar, данные остаются из кэша. Worker делает до трёх повторов (`Result.retry`) |

## Структура

```
com.poz.earthquakemonitor
├── EarthquakeApp.kt          Application: DI-контейнер, планирование WorkManager
├── AppContainer.kt           ручной DI: Retrofit, Room, DataStore, Repository
├── MainActivity.kt
├── data
│   ├── remote                Retrofit-интерфейс и DTO GeoJSON
│   ├── local                 Room: Entity, DAO, AppDatabase
│   ├── settings              DataStore Preferences
│   ├── model                 доменная модель Earthquake, DateRange, DistanceUnit
│   └── repository            EarthquakeRepository
├── work                      RefreshWorker (CoroutineWorker)
└── ui
    ├── list | detail | saved | settings   экран + ViewModel
    ├── navigation            NavHost и нижняя панель
    ├── common                форматирование, бейдж магнитуды, фабрика ViewModel
    └── theme                 Material 3 тема
```

## Поток данных

1. При открытии экран списка показывает то, что лежит в кэше Room, — данные видны сразу, даже без сети.
2. Если данным больше 10 минут, после изменения фильтра или по жесту pull-to-refresh
   `EarthquakeRepository.refresh()` запрашивает USGS и заменяет кэш.
3. Room отдаёт `Flow`, ViewModel объединяет его с настройками и избранным через `combine`, и UI обновляется сам.
4. `RefreshWorker` раз в час выполняет то же обновление в фоне.

## Сборка

Откройте проект в Android Studio и запустите конфигурацию `app`. Нужен JDK 17–21:
Gradle 8.10.2 не запускается на более новых версиях Java.

Стек: Kotlin 2.0.21, AGP 8.7.3, compileSdk 35, minSdk 26, Compose BOM 2024.12.01,
Room 2.6.1, DataStore 1.1.1, WorkManager 2.10.0, Retrofit 2.11.0.
