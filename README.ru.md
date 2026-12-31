<div align="center">

**Русский** · [English](README.md)

</div>

<div align="center">
  <img src="assets/hero-ru.svg" width="100%" alt="Glass Notes — офлайн-заметки для Android в стиле Liquid Glass">
</div>

<p align="center">
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassNotes/releases/latest"><img src="https://img.shields.io/badge/DOWNLOAD-APK%206.0-171013?style=for-the-badge&logo=android&logoColor=ff4d6d" alt="Скачать APK 6.0"></a>
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassNotes/actions/workflows/build.yml"><img src="https://github.com/baouleerqewrtyew123-cloud/GlassNotes/actions/workflows/build.yml/badge.svg" alt="Build APK"></a>
  <br>
  <img src="https://img.shields.io/badge/KOTLIN-2.0.20-171013?style=for-the-badge&logo=kotlin&logoColor=f5e6e9" alt="Kotlin 2.0.20">
  <img src="https://img.shields.io/badge/COMPOSE-171013?style=for-the-badge&logo=jetpackcompose&logoColor=f5e6e9" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-171013?style=for-the-badge&logo=android&logoColor=f5e6e9" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/VERSION-6.0-171013?style=for-the-badge&logo=git&logoColor=f5e6e9" alt="Версия 6.0">
  <img src="https://img.shields.io/badge/LICENSE-GPL--3.0--or--later-171013?style=for-the-badge&logo=opensourceinitiative&logoColor=f5e6e9" alt="Лицензия GPL-3.0-or-later">
</p>

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

**Glass Notes** — офлайн-приложение для заметок под Android в стиле «Liquid Glass». Kotlin + Jetpack Compose (Material 3), один модуль `:app`, одна Activity, **без бэкенда, без базы данных, без DI, без Navigation-библиотеки и без тестов**. Весь интерфейс — на русском.

В версии 6.0 появился **интерфейс в духе GlassAlarm** с тремя переключаемыми оформлениями — прежний **старый UI**, **Frosted Glass** и **Liquid Glass**, — а также стартовые экраны знакомства, 10 палитр акцента и оптимизированное хранение заметок.

Умеет: текстовые блоки с форматированием, чек-листы, картинки (галерея/камера), аудиозаписи, **вложенные файлы любого типа (шифруются AES-256-GCM)**, цвет и картинка фона заметки, закрепление, папки, напоминания, поиск, сетка 1/2 колонки, ручная сортировка перетаскиванием, шифрование заметок паролем, темы (встроенные, готовые, свои), настраиваемая шторка, свои шрифты, профиль с аватаркой, резервная копия в ZIP и синхронизация по FTP/FTPS.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 📥 Скачать

Готовый APK: [**Releases → `GlassNotes-6.0.apk`**](https://github.com/baouleerqewrtyew123-cloud/GlassNotes/releases/latest) (версия 6.0, versionCode 5, ~17 МБ, Android 8.0+). Разрешите установку из неизвестных источников и установите.

> Это обычная пользовательская сборка. Gradle по традиции называет её `debug` (исходное имя `app-debug.apk`) и подписывает debug-ключом — в проекте так задумано для **обеих** сборок (debug и release), чтобы любой APK сразу ставился на телефон.

APK не содержит ваших заметок и вложений: заметки создаются на устройстве и лежат только в приватной папке приложения.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ✨ Возможности

### Интерфейс и знакомство (новое в 6.0)
- **Три интерфейса**, переключаются в любой момент в **Настройки → Интерфейс**:
  - **Старый интерфейс** — прежний вид Glass Notes со всеми старыми темами (Liquid Glass/Классика, готовые и свои темы);
  - **Liquid Glass** — тёмные полупрозрачные панели, живые цветные сферы, тонкие блики по кромке и глянцевые кнопки (вдохновлено GlassAlarm);
  - **Frosted Glass** — светлые молочные панели над мягким пастельным фоном.
- **Стартовые экраны знакомства** при первом запуске: что умеет приложение, выбор темы вживую (**Старый / Frosted Glass / Liquid Glass**) с мини-превью и короткая инструкция «как всё устроено». Знакомство можно пройти заново из настроек; у существующих пользователей старый UI сохраняется без изменений.
- **10 палитр акцента** для новых интерфейсов: Glass Dark, Crimson, Blue, Violet, Emerald, Orange, Solar, Teal, Rose, Minimal.
- **Новый главный экран** для Frosted/Liquid: заголовок со счётчиками заметок и папок, стеклянная строка поиска, стеклянные карточки, нижняя док-панель (Все / Напоминания / Архив / Корзина), анимированная кнопка «+» и живой фон с цветными сферами.
- **Старый интерфейс сохранён** отдельным путём: темы, шторка, карточки и анимации работают как раньше.
- **Оптимизация данных заметок**: индекс id в памяти для быстрого поиска заметки, кэш поискового текста (не пересчитывается на каждое нажатие), склеенные отложенные атомарные записи (`data.json.tmp` → rename), автоматический откат на `data.json.bak` и сохранение повреждённых файлов (`data.json.corrupt-*`), а также пропуск пустых записей настроек.

### Заметки
- **Блоки**: текст, чек-лист, картинка (галерея или камера), аудиозапись (перемотка, пауза при сворачивании), **вложенный файл любого типа** (PDF, документ, архив — сохраняется сразу в зашифрованном виде).
- **Форматирование текста**: панель в стиле Google Keep появляется прямо над клавиатурой и не сбивает ввод — H1/H2/Aa/мелкий, жирный, курсив, подчёркнутый, зачёркнутый, сброс форматирования. Размер применяется к абзацу; в карточках на главном экране — только начертания.
- **Отмена и повтор действий**: стрелки в верхней панели редактора (текст, форматирование, блоки, чек-листы, цвет/фон, папка, напоминание, закрепление).
- **Архив и корзина**: архив скрывает заметки из общей выдачи; удаление перемещает заметку в корзину с возможностью восстановления, вечным удалением и автоочисткой через 7 дней (как в Google Keep).
- **Цвет и фон заметки**: 10 цветов (`NoteColors`) или своя картинка; закрепление; папки.
- **Напоминания** (AlarmManager; после перезагрузки пересоздаются; для защищённой заметки в уведомлении только «Заметка защищена паролем»).
- **Главный экран**: сетка 1 или 2 колонки, секции «Закреплённые» / «Другие», поиск по заголовку/тексту/папке, чипы папок, фильтр «Напоминания» и «Без папки», ручной порядок с **перетаскиванием карточек** (долгое нажатие → перетаскивание; отпустить без движения → меню).
- **Поиск по заметке** с подсветкой совпадений и переходом по ним.

### Редактор (в раскладке Google Keep)
- Сверху: «назад», **отменить/повторить**, далее **закрепить**, **напоминание**, **пароль**.
- Снизу: «+» (снимок, картинка, аудио, файл, чек-лист, текст), «цвет и фон», «формат», «ещё».
- Кнопка «формат» открывает горизонтальную панель над клавиатурой: можно выделять текст и менять шрифт прямо во время письма.
- Остальные панели — нижние шторки; в «ещё»: папка, в архив/из архива, найти в заметке, скопировать, отправить, удалить. Папка заметки показывается чипом под текстом.
- Автосохранение при паузе/выходе; пустая заметка без вложений при закрытии удаляется; новая заметка до первого сохранения живёт черновиком в памяти.

### Внешний вид
- **Темы**: Liquid Glass (тёмная/светлая, следуют системной), Классика (тёмная/светлая), готовые **Океан, Закат, Бумага, AMOLED**, а также **свои темы** с редактором: цвета, градиент фона, «капли», скругление, густота стекла, стекло вкл/выкл.
- **«Стекло»**: полупрозрачная поверхность, блик и светящаяся кромка; фон — картинка с размытием (Android 12+) и затемнением или живые цветные «капли».
- **Шторка** (боковое меню): цвет, картинка, непрозрачность, размытие, затемнение, ширина, скругление, блик; цвет текста подбирается по контрасту.
- **Свои шрифты** `.ttf`/`.otf` (проверяются при импорте, попадают в резервную копию).
- **Профиль**: имя и аватарка с кадрированием (512×512, учитывает EXIF-поворот).
- Адаптивная векторная иконка (блокнот) с монохромным слоем.

### Шифрование и приватность
- **Заметка под паролем**: PBKDF2-HMAC-SHA256 (210 000 итераций) → AES-256-GCM; на диске `blocks` пустой, содержимое — в `enc`, своя соль у каждой заметки. Ключ живёт **только в памяти** и сбрасывается при закрытии редактора — повторное открытие всегда спрашивает пароль. Ввод — PIN (цифровая клавиатура) или текст, минимальная длина настраивается.
- Заголовки защищённых заметок по умолчанию видны в списке (переключатель `showLockedTitles`).
- **Вложенные файлы шифруются всегда**: потоковый AES-256-GCM (формат `GNE1`, чанки по 64 КиБ, свой случайный ключ на каждый файл). Открытие — временная расшифрованная копия в `cacheDir/open/`, которая чистится при закрытии редактора и старте приложения; кнопка «скачать» расшифровывает сразу в выбранный файл.
- **Пароль FTP** хранится отдельно (`secret.xml`) и **исключён** из облачного бэкапа, переноса устройства и ZIP-копии.
- Разрешения: `INTERNET`, `RECORD_AUDIO` (запись аудио), `POST_NOTIFICATIONS` (Android 13+), `RECEIVE_BOOT_COMPLETED` (напоминания). Запрашиваются в момент действия.

### Резервные копии и синхронизация
- **ZIP-копия** (`manifest.json`, `data.json`, `settings.json`, `media/*`): заметки, вложения, темы, шрифты и настройки (без пароля FTP). Импорт в двух режимах: **Replace** (заменяет заметки и настройки) или **Merge** (только заметки/папки, побеждает более новый `updatedAt`).
- **FTP / FTPS**: сервер, порт, логин, пароль, папка (по умолчанию `/GlassNotes`); операции «Проверить», «Отправить», «Скачать» (заменяет всё), «Синхронизировать» (скачать → слить → отправить). На сервере один файл `glassnotes_backup.zip`. FTPS — явный (AUTH TLS, `PBSZ 0`, `PROT P`), пассивный режим, UTF-8.
- Переносимость: в JSON пути абсолютные, но при чтении каждый путь проходит через `Media.fix` — файл ищется по имени в `media/` текущей установки.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🛠️ Быстрая сборка

**Требования:** JDK 17+, Android SDK (platform 35 + build-tools 35), интернет при первой сборке (скачается Gradle 8.7 и зависимости). Gradle wrapper уже в проекте.

### Без компьютера — GitHub Actions
Залей проект в GitHub-репозиторий → вкладка **Actions** → **Build APK** → артефакт **`GlassNotes-apk`**. Workflow (`.github/workflows/build.yml`) сам ставит JDK 17, Android SDK 35 и Gradle 8.7.

### Готовый скрипт (Windows / Linux / macOS)
Скрипт сам находит JDK (из Android Studio `jbr`, если `JAVA_HOME` не задан) и Android SDK, при необходимости создаёт `local.properties`, собирает APK и кладёт его в `dist/`:

```bash
./build.sh          # debug APK в dist/
./build.sh release  # release APK в dist/
```
```bat
build.bat           :: Windows: debug APK в dist\
build.bat release   :: Windows: release APK в dist\
```

### Вручную
```bash
./gradlew assembleDebug            # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:compileDebugKotlin  # быстрая проверка, что код компилируется
./gradlew lint                     # lint не роняет сборку — отчёт смотреть глазами
```

### Android Studio
Откройте папку проекта (Koala+) и нажмите **Run** / **Build → Build APK(s)**.

### Если не собирается
- `SDK location not found` — создайте `local.properties` со строкой `sdk.dir=C:/Users/ВАШ_ПОЛЬЗОВАТЕЛЬ/AppData/Local/Android/Sdk` (прямые слэши) или задайте `ANDROID_HOME`.
- `Android Gradle plugin requires Java 17` — укажите `JAVA_HOME` на JDK 17+ (например, `C:\Program Files\Android\Android Studio\jbr`).
- Не скачиваются зависимости — проверьте интернет/VPN: используются Google Maven, Maven Central и Gradle Plugin Portal (репозитории добавлять в `app/build.gradle.kts` нельзя — в `settings.gradle.kts` стоит `FAIL_ON_PROJECT_REPOS`).
- `compileSdk = 35` и AGP 8.5.2: предупреждение погашено в `gradle.properties` строкой `android.suppressUnsupportedCompileSdk=35` — не убирайте её, не обновив AGP.

### Подпись и тесты
- **И debug, и release подписываются debug-ключом** (сознательно: любой APK ставится сразу). `isMinifyEnabled = false` — для публикации в магазине это нужно будет менять.
- **Автотестов нет**: `./gradlew test` ничего не проверяет. «Работает» = собирается + проверено руками на устройстве/эмуляторе.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 💾 Данные и перенос

Всё лежит в приватной папке приложения; **`media/` — единственное место для вложений**.

| Где | Что |
|---|---|
| `filesDir/data.json` | Заметки и папки (запись: `data.json.tmp` → rename) |
| `filesDir/media/` | Картинки, аудио `.m4a`, **зашифрованные вложения `.enc`**, фоны, аватарка, шрифты |
| SharedPreferences `settings` → `json` | Все настройки одним JSON (кроме пароля FTP) |
| SharedPreferences `secret` → `ftpPass` | Пароль FTP; `secret.xml` исключён из облачного бэкапа, переноса устройства и ZIP-копии |
| `cacheDir/sync_*.zip` | Временный файл при FTP-обмене (удаляется в `finally`) |
| `cacheDir/open/<id>/<имя>` | Временная расшифрованная копия вложения (чистится при закрытии редактора и старте) |

- В манифесте `android:allowBackup="true"` с правилами `backup_rules.xml` / `data_extraction_rules.xml` (исключён только `secret.xml`): Android **может** сам сохранить данные приложения в резервную копию Google и восстановить их при переустановке — это поведение ОС, а не гарантия приложения. Надёжный перенос — ZIP-копия или FTP-синхронизация.
- Удаление приложения стирает `data.json` и `media/` (кроме случая, когда система восстановит их из своего облачного бэкапа).
- Загруженные с FTP данные заменяют локальные целиком (в режиме «Скачать»); в режиме «Синхронизировать» заметки сливаются по `updatedAt`.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ⚙️ Технологии

| Что | Версия / значение |
|---|---|
| Язык / компилятор | Kotlin 2.0.20 + `org.jetbrains.kotlin.plugin.compose` |
| Android Gradle Plugin / Gradle | 8.5.2 / 8.7 (wrapper) |
| JDK | 17+ |
| `minSdk` / `targetSdk` / `compileSdk` | 26 / 35 / 35 |
| Compose BOM | 2024.09.03 (ui, foundation, animation, material3, material-icons-extended) |
| Прочее | core-ktx 1.13.1, lifecycle 2.8.6, activity-compose 1.9.2, Coil 2.7.0, commons-net 3.11.1 (FTP/FTPS) |
| `applicationId` / `namespace` | `com.glassnotes.app` |
| `versionCode` / `versionName` | 5 / `6.0` |

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🗂️ Структура проекта

```
GlassNotes/
├── build.gradle.kts, settings.gradle.kts, gradle.properties   # корневая конфигурация
├── gradlew, gradlew.bat, gradle/wrapper/                      # Gradle 8.7
├── build.sh, build.bat                                        # сборка одним кликом (Linux/macOS/Windows)
├── .github/workflows/build.yml                                # CI: APK-артефакт
└── app/src/main/
    ├── AndroidManifest.xml
    ├── java/com/glassnotes/app/    # весь код: плоский пакет, 23 файла (~6300 строк)
    └── res/
        ├── values/strings.xml      # только app_name (остальной текст захардкожен по-русски в Kotlin)
        ├── values/themes.xml       # Theme.GlassNotes (платформенный Material.NoActionBar)
        ├── xml/backup_rules.xml, data_extraction_rules.xml   # исключают secret.xml из облачного бэкапа
        ├── xml/file_paths.xml      # FileProvider: files-path "media/" + cache-path "open/"
        └── drawable/, mipmap-anydpi-v26/                     # адаптивная иконка (блокнот)
```

### Карта файлов (`app/src/main/java/com/glassnotes/app/`)

| Файл | Что внутри |
|---|---|
| `MainActivity.kt` | `MainActivity` (edge-to-edge, intent от уведомления) и корневой `App()`: тема, гейт знакомства, **самодельная навигация** на `AnimatedContent` |
| `Design.kt` | Токены нового UI из GlassAlarm: `UiStyle` (Старый / Liquid / Frosted), `GlassPalette` (10 палитр), `GlassColors`, `buildGlassColors`, `glassThemeSpec` |
| `Welcome.kt` | Стартовые экраны знакомства: вступление, живой выбор темы с превью, страница «как всё устроено» |
| `NewUi.kt` | Компоненты нового UI: анимированный `StyleBackdrop`, `StylePreview`, `NewStyleTile`, кнопки, бейджи, пилюли палитр, карточка настроек `UiStyleSection` |
| `CardsNew.kt` | `NewNoteCard` — стеклянная карточка заметки в стиле GlassAlarm для Frosted/Liquid |
| `Model.kt` | Модель: `Note`, `Block` (`TextBlock`/`CheckBlock`/`ImageBlock`/`AudioBlock`/`FileBlock`), `Folder`, флаги стилей `St`; JSON; `Media` (починка путей); `normalizePositions`; `Note.payload()/withPayload()` для шифрования |
| `Data.kt` | `Repo` (хранилище заметок/папок, запись `data.json`, `importFile`), `Settings` + JSON, `SettingsStore` (SharedPreferences), `filterNotes()`, **`MainVm`** (единственная ViewModel) |
| `Crypto.kt` | `Crypto`: PBKDF2-HMAC-SHA256 → AES-256-GCM (шифрование заметок) |
| `FileCrypto.kt` | `FileCrypto`: потоковый AES-256-GCM для вложенных файлов (чанки 64 КиБ, свой ключ на файл), временные расшифрованные копии |
| `Backup.kt` | `Backup.write/read` — ZIP-копия (`data.json`, `settings.json`, `media/*`) |
| `Ftp.kt` | `FtpSync` — test/upload/download/push/pull/sync по FTP/FTPS |
| `Reminders.kt` | `Reminders` (AlarmManager), `ReminderReceiver`, `BootReceiver`, `AudioRecorder`, `newPlayer()` |
| `Theme.kt` | `ThemeSpec`, встроенные/готовые темы, `resolveTheme`, `toScheme()`, `GlassNotesTheme`, `NoteColors` |
| `Glass.kt` | `GlassSurface`, `GlassIconButton`, `GlassDialog`, `AppBackground` (+ «капли»), `pressable`, `noRippleClickable`, `PlainAnimatedVisibility` |
| `Home.kt` | `HomeScreen`: сетка заметок, поиск, чипы папок, FAB, шторка, диалоги |
| `Cards.kt` | `NoteCard` — карточка заметки, `MiniChip`, `formatTime` |
| `Reorder.kt` | `GridReorder` + `Modifier.reorderGestures` — перетаскивание карточек |
| `Editor.kt` | `EditorScreen` в раскладке Keep: верхняя/нижняя панели, шторки `KeepSheet`, поиск `FindBar`, чип папки, UI блоков |
| `RichText.kt` | Посимвольные стили (`adjustStyles`, `buildStyled`) и состояние редактора (`EditorState`, `ETextBlock`, …) |
| `Dialogs.kt` | `ConfirmDialog`, `TextInputDialog`, `FolderPickerDialog`, `ReminderDialog`, `RecordDialog` |
| `PasswordScreen.kt` | Полноэкранный ввод/создание пароля (текст или цифровая клавиатура), анимации успеха/ошибки |
| `Settings.kt` | `SettingsScreen` (профиль, фон, защита…), `SettingsCard` |
| `SettingsExtra.kt` | Секции настроек: `ThemeSection`, `NotesSection`, `DrawerSection`, `FontSection`, `BackupSection`, `FtpSection` |
| `ThemeEditor.kt` | `ThemeEditorScreen` и `ThemePreview` |
| `ColorPicker.kt` | `ColorPickerDialog` (палитра + HSV + HEX), `ColorDot`, `ColorRow`, `PalettePresets` |
| `Profile.kt` | `Avatar`, `AvatarCropper` (кадрирование с учётом EXIF) |
| `Fonts.kt` | `Fonts.import/family` — свои шрифты `.ttf`/`.otf` |

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🏛️ Архитектура

```
UI (Compose) ─ collectAsState ─▶  Repo.notes / Repo.folders      (MutableStateFlow)
                                  SettingsStore.state            (MutableStateFlow<Settings>)
   │ действия пользователя
   ▼
MainVm ── save / delete / unlock / keys / drafts / togglePin ──▶ Repo.upsert / applyOrder / delete …
   │                                                              │ persist(): снимок состояния
   │                                                              ▼
   │                                          однопоточный writer ─▶ filesDir/data.json (tmp + rename)
   ├─▶ Reminders.schedule(...)  ─▶ AlarmManager ─▶ ReminderReceiver ─▶ уведомление ─▶ MainActivity(noteId)
   └─ SettingsStore.update { } ─▶ SharedPreferences "settings"/"json"  (+ "secret"/"ftpPass")
```

- **Единственная `MainVm`** (`by viewModels()` в `MainActivity`) владеет `SettingsStore` и `Repo` и состоянием главного экрана: `query`, `filter`, `pendingUnlock`, `externalOpen`, черновики и ключи шифрования. Отдельных ViewModel на экран нет.
- Состояние — `StateFlow` + `collectAsState()`; иммутабельные data class, изменение = `update { copy(...) }`.
- Редактор работает не с `Note` напрямую, а с `EditorState`; при `commit()` собирает `Note` (`toNote()`) и отдаёт в `MainVm.save`.
- **Навигация самодельная**: четыре маршрута в `rememberSaveable`-строке (`"home"`, `"settings"`, `"theme"`, `"editor"`), `AnimatedContent`, `BackHandler` в каждом экране; `gridState` создан в `App()`, чтобы сохранялась прокрутка при возврате из редактора.
- Запись `data.json` — **один выделенный поток** (`Executors.newSingleThreadExecutor()`), записи строго по очереди, каждая — полный снимок. Копирование файлов, бэкап и FTP — `Dispatchers.IO`; PBKDF2 (210 000 итераций) — только вне главного потока.

### Форматы данных

`data.json`:
```jsonc
{
  "notes": [{
    "id": "uuid", "title": "…", "pinned": false,
    "createdAt": 0, "updatedAt": 0, "pos": -3,          // pos: меньше — выше
    "blocks": [ /* блоки */ ],
    "bgColor": 2,            // необязательно: индекс в NoteColors
    "bgImage": "/abs/path",  // необязательно
    "folderId": "uuid",      // необязательно
    "reminderAt": 0,         // необязательно, epoch millis
    "enc": "base64", "salt": "base64",   // только у защищённых заметок
    "media": ["/abs/path"]               // только у защищённых: вложения (lockedMedia)
  }],
  "folders": [{ "id": "uuid", "name": "…" }]
}
```
Блоки (`t` — дискриминатор): `text` (стили в RLE `"<сколько символов>:<код стиля>,…"`), `check` (пункты с `done`), `image` (`path`), `audio` (`path`, `dur`), `file` (`path` на `.enc`, `name`, `size`, `mime`, `key` — Base64 ключа AES-256 файла). Коды стиля `St`: `BOLD=1, ITALIC=2, UNDER=4, STRIKE=8`, размер — биты 4..6 (0 = 16sp, 1 = 13sp, 2 = 22sp, 3 = 30sp).

**Защищённая заметка на диске**: `blocks` пуст, содержимое в `enc` = `Base64(iv[12] ‖ AES-GCM(ciphertext+tag))`, открытый текст — `{"title":…, "blocks":[…]}`; `salt` — 16 случайных байт, своя у каждой заметки. `title` на диске открыт только при `showLockedTitles`. Метаданные (`pinned`, `pos`, `bgColor`, `bgImage`, `folderId`, `reminderAt`, даты) остаются открытыми.

**ZIP-копия** (`manifest.format = 1`): `manifest.json` (`{"app":"GlassNotes","format":1,"time":…}`), `data.json`, `settings.json` (пути — только имена файлов, `ftpPass` не включается), `media/<имя>` (дедупликация по имени). Импорт: **Replace** заменяет заметки/папки и настройки (пароль FTP сохраняется) и чистит неиспользуемые файлы; **Merge** — только заметки/папки, побеждает больший `updatedAt`.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ⛓️ Что важно не сломать

- **Совместимость форматов.** Пользовательские данные (`data.json`, ZIP-копии, настройки) живут дольше версии кода: читать через `optX(key, default)` / `has(key)`, новые поля — необязательные, существующие ключи не переименовывать.
- **`NoteColors` — только добавлять в конец** (в заметке хранится индекс).
- **Биты `St` и ключи JSON** (`"t":"text"`, `"bg"`, `"b1"` …) не менять.
- **Все пути из JSON — через `Media.fix`; все новые файлы вложений — через `Repo.newMediaFile`/`copyToMedia`** (в `filesDir/media`).
- **Заметки сохранять через `MainVm.save`**, а не напрямую через `Repo.upsert` (шифрование, `updatedAt`, напоминание). Исключение — простые метаданные вроде `togglePin`.
- **PBKDF2 — не на главном потоке.** Ключ расшифровки не писать на диск и в лог.
- **Не читать содержимое защищённых заметок «в обход»** (поиск, превью, уведомления): для `note.locked` — только заголовок/плашка.
- **Последний блок редактора — всегда текстовый** (`EditorState`).
- **Колбэки перетаскивания — через `SideEffect`**, координаты — в системе окна.
- **Пароль FTP и ключи не попадают в ZIP и в облачный бэкап.**
- Каждый `Receiver`/`Provider`/разрешение объявлены в `AndroidManifest.xml` — новый компонент без записи там работать не будет.
- **Вложенные файлы — только в зашифрованном виде.** Новый файл = `Repo.newMediaFile("enc")` + `FileCrypto.encrypt`; ключ — в `FileBlock.key` (не в лог и не вне JSON заметки); формат `GNE1` и ключи JSON (`"t":"file"`, `"key"`) не менять; расшифрованное — только в `cacheDir/open/` и на время использования.

### Заметки о коде

- **Язык**: UI-строки, ошибки, комментарии и KDoc — по-русски; идентификаторы — по-английски. Стиль `kotlin.code.style=official`, отступ 4 пробела.
- **Организация**: плоский пакет `com.glassnotes.app`; новый файл — по смыслу фичи, имя в PascalCase (`Reminders.kt`, `Backup.kt`); синглтоны — `object`.
- Проект сознательно минималистичен: без DI, Room, Navigation и Hilt. Диффы — небольшие, чужие участки попутно не переформатируем.
- **UI**: стеклянные элементы — только `GlassSurface`, `GlassIconButton`, `GlassDialog`; нажатия — `Modifier.pressable(...)` или `noRippleClickable` (ripple не используется). Цвета — из `MaterialTheme.colorScheme` / `LocalThemeSpec`, без хардкода (кроме смысловых). Скругления — из `LocalThemeSpec.current.corner`. Анимации: `tween(200–400)` / `spring(0.4–0.65)`. Отступы — `statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()`.
- **Рецепты**:
  - *Новая настройка*: поле в `Settings` (`Data.kt`) → запись в `toJson` и чтение в `settingsFromJson` через `optX(..., d.field)` → если путь к файлу: в `filePaths()` и `mapPath(..., export)` → UI в `Settings.kt`/`SettingsExtra.kt` с `vm.settings.update { ... }` → если секрет: по образцу `ftpPass` (отдельный файл + исключение в `backup_rules.xml`/`data_extraction_rules.xml`).
  - *Новое поле заметки*: `Note` (с дефолтом) → `toJson`/`noteFromJson` (`has(key)` для nullable) → `EditorState` + `toNote()` → UI в `EditorScreen` → при необходимости `NoteCard`/`filterNotes`; учесть в `MainVm.save` (сравнение «не изменилось») и в шифровании (в payload попадают только `title` и `blocks`).
  - *Новый тип блока*: `Block`-наследник + `toJson`/`blockFromJson` + `mediaPaths()`/`searchableText()` (`Model.kt`) → `EBlock`-наследник + `toE`/`toModel` (`RichText.kt`) → ветка в `BlockHost` и кнопка в `AddPanel` (`Editor.kt`) → превью в `Preview` (`Cards.kt`); файлы — через `Repo.newMediaFile`.
  - *Новая тема*: `ThemeSpec` в `PresetThemes` (`Theme.kt`) с **уникальным и неизменным `id`**. *Новый цвет заметки* — только в конец `NoteColors`.
  - *Новый экран*: ветка в `App()` (`when` внутри `AnimatedContent`), значение в `depth()`, `BackHandler` в экране; состояние, переживающее поворот, — `rememberSaveable`.
- **Перед коммитом**: `./gradlew assembleDebug` проходит; пройден вручную затронутый сценарий (создать/изменить/закрыть заметку; пароль: установить/закрыть/открыть/снять; экспорт/импорт копии); проверены тёмная/светлая тема и тема со стеклом/без; старые данные читаются; `README.md` и версия обновлены.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🌑 Известные ограничения и риски

- **Повреждённый `data.json`**: в 6.0 хранится `data.json.bak` с прошлым удачным снимком, битый файл сохраняется как `data.json.corrupt-<время>`, а при загрузке используется откат на `.bak` / `.tmp`; ошибки записи по-прежнему проглатываются после атомарной попытки tmp→rename.
- **Картинки и аудио защищённых заметок не шифруются** — шифруется только JSON-описание; на диске и в копии они лежат как есть. (Вложенные **файлы** шифруются всегда.)
- **Ключ вложения обычной (не защищённой) заметки** лежит рядом с файлом в `data.json` — защита от случайного просмотра, но не от того, кто читает `data.json`.
- **Расшифрованная копия вложения** живёт в `cacheDir/open/`, пока открыт редактор/не перезапущено приложение; внешнее приложение может её сохранить.
- **Осиротевшие файлы**: удаление блока, замена фона и т. п. файл не удаляют — чистятся только при удалении заметки и импорте `Replace`.
- **FTP**: удаления не синхронизируются («надгробий» нет) — удалённая на одном устройстве заметка при слиянии вернётся (UI предупреждает); закрепление и перестановка не меняют `updatedAt` и не синхронизируются; `pos` с разных устройств несопоставимы. Пароль FTP хранится в SharedPreferences открытым текстом; без FTPS всё передаётся открыто.
- **Напоминания неточные** (`setAndAllowWhileIdle`, без `SCHEDULE_EXACT_ALARM`) — в Doze могут задержаться.
- **Размытие работает только на Android 12+** (API 31); без картинки фон оживляют «капли».
- **Версия продублирована** в трёх местах: `app/build.gradle.kts` (`versionCode/versionName`), заголовок `README.md` и текст «Glass Notes 6.0» в `Settings.kt` — при смене версии правьте все три.
- **`manifest.format` при импорте не проверяется**; `PasswordDialog` и `sha256` — мёртвый код; размер APK великоват (`material-icons-extended` без R8); CI до этого не было; тестов нет.
- **Другие особенности**: `GlassSurface` имитирует стекло (реального backdrop-blur нет), `Repo.load` может потерять данные при сбое чтения, `MainVm.keys` — обычный `HashMap` (теоретическая гонка), уведомление использует системную иконку `android.R.drawable.ic_popup_reminder`.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ⚖️ Лицензия

Проект распространяется под лицензией **GPL-3.0-or-later** — см. [`LICENSE`](LICENSE). Вы можете использовать, изучать, изменять и распространять Glass Notes; любая изменённая версия, которую вы распространяете, должна оставаться свободной на тех же условиях.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>
<p align="center">
  <sub>🖤 <b>Glass Notes</b> · GPL-3.0-or-later · сделано с ♥ и Liquid Glass</sub>
</p>
