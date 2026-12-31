<div align="center">

**English** · [Русский](README.ru.md)

</div>

<div align="center">
  <img src="assets/hero-en.svg" width="100%" alt="Glass Notes — offline notes for Android in Liquid Glass style">
</div>

<p align="center">
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassNotes/releases/latest"><img src="https://img.shields.io/badge/DOWNLOAD-APK%206.0-171013?style=for-the-badge&logo=android&logoColor=ff4d6d" alt="Download APK 6.0"></a>
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassNotes/actions/workflows/build.yml"><img src="https://github.com/baouleerqewrtyew123-cloud/GlassNotes/actions/workflows/build.yml/badge.svg" alt="Build APK"></a>
  <br>
  <img src="https://img.shields.io/badge/KOTLIN-2.0.20-171013?style=for-the-badge&logo=kotlin&logoColor=f5e6e9" alt="Kotlin 2.0.20">
  <img src="https://img.shields.io/badge/COMPOSE-171013?style=for-the-badge&logo=jetpackcompose&logoColor=f5e6e9" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-171013?style=for-the-badge&logo=android&logoColor=f5e6e9" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/VERSION-6.0-171013?style=for-the-badge&logo=git&logoColor=f5e6e9" alt="Version 6.0">
  <img src="https://img.shields.io/badge/LICENSE-GPL--3.0--or--later-171013?style=for-the-badge&logo=opensourceinitiative&logoColor=f5e6e9" alt="License GPL-3.0-or-later">
</p>

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

**Glass Notes** is an offline notes app for Android in Liquid Glass style. Kotlin + Jetpack Compose (Material 3), one module `:app`, one Activity, **no backend, no database, no DI, no navigation library and no tests**. The whole UI is in Russian.

Version 6.0 adds a **GlassAlarm-inspired interface** with three selectable looks — the original **Old UI**, **Frosted Glass** and **Liquid Glass** — plus welcome/onboarding screens, 10 accent palettes and optimized note storage.

What it does: formatted text blocks, checklists, images (gallery/camera), audio recordings, **attachments of any type (encrypted with AES-256-GCM)**, per-note colour and background image, pinning, folders, reminders, search, 1/2 column grid, manual drag-and-drop sorting, password-protected notes, themes (built-in, presets, custom), a configurable drawer, custom fonts, a profile with an avatar, ZIP backups and FTP/FTPS sync.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 📥 Download

Ready APK: [**Releases → `GlassNotes-6.0.apk`**](https://github.com/baouleerqewrtyew123-cloud/GlassNotes/releases/latest) (version 6.0, versionCode 5, ~17 MB, Android 8.0+). Allow installation from unknown sources and install.

> This is a regular user build. Gradle traditionally calls it `debug` (original name `app-debug.apk`) and signs it with the debug key — intentional in this project for **both** builds (debug and release), so any APK installs on a phone right away.

The APK contains none of your notes or attachments: notes are created on the device and live only in the app's private folder.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ✨ Features

### Interfaces and onboarding (new in 6.0)
- **Three interfaces**, switchable at any time in **Settings → Interface**:
  - **Old UI** — the previous Glass Notes look with all existing themes (Liquid Glass/Classic, presets, custom theme editor);
  - **Liquid Glass** — dark translucent glass panels, drifting luminous colour orbs, hairline specular rims and glossy buttons (borrowed from GlassAlarm);
  - **Frosted Glass** — light milky panels over a soft pastel backdrop.
- **Welcome screens** on first launch: what the app can do, a live theme picker (**Old / Frosted Glass / Liquid Glass**) with mini previews, and a short “how it works” guide. The tour can be replayed from settings; existing data upgrades keep the Old UI without interruption.
- **10 accent palettes** for the new interfaces: Glass Dark, Crimson, Blue, Violet, Emerald, Orange, Solar, Teal, Rose, Minimal.
- **New home screen** for Frosted/Liquid: GlassAlarm-style header with note/folder counters, glass search pill, glass note cards, sliding bottom dock (All / Reminders / Archive / Trash), animated speed-dial FAB and animated background with drifting orbs.
- **Old UI is preserved** as a full code path: themes, drawer, cards and animations behave exactly as before.
- **Optimized note data**: in-memory id index for O(1) lookups, cached search text (no repeated lowercase/concatenation on each keystroke), coalesced debounced atomic writes (`data.json.tmp` → rename), automatic `data.json.bak` fallback and preservation of corrupt files (`data.json.corrupt-*`), plus a guard that skips no-op settings writes.

### Notes
- **Blocks**: text, checklist, image (gallery or camera), audio recording (seek, pauses on minimise), **an attachment of any type** (PDF, document, archive — stored encrypted right away).
- **Text formatting**: a Google Keep-style bar appears right above the keyboard without interrupting typing — H1/H2/Aa/small, bold, italic, underline, strikethrough and clear formatting. Sizes apply to a paragraph; on home-screen cards only the typefaces.
- **Undo and redo**: arrows in the editor's top bar (text, formatting, blocks, checklists, colour/background, folder, reminder, pin).
- **Archive and trash**: archive hides notes from the main list; deleting moves a note to trash with restore, delete forever and 7-day auto-purge (like Google Keep).
- **Note colour and background**: 10 colours (`NoteColors`) or your own image; pinning; folders.
- **Reminders** (AlarmManager; recreated after reboot; for a protected note the notification only says "Note is password-protected").
- **Home screen**: a 1 or 2 column grid, "Pinned" / "Others" sections, search by title/text/folder, folder chips, "Reminders" and "No folder" filters, manual order with **card drag-and-drop** (long press → drag; release without moving → menu).
- **In-note search** with match highlighting and jumping between matches.

### Editor (Google Keep layout)
- Top: "back", **undo/redo**, then **pin**, **reminder**, **password**.
- Bottom: "+" (snapshot, image, audio, file, checklist, text), "colour and background", "format", "more".
- The "format" button opens a horizontal bar above the keyboard, so text can be styled while typing.
- Other panels are bottom sheets; in "more": folder, archive/unarchive, find in note, copy, send, delete. The note's folder is shown as a chip under the text.
- Autosave on pause/exit; an empty note without attachments is deleted on close; a new note lives as an in-memory draft until the first save.

### Appearance
- **Themes**: Liquid Glass (dark/light, follows the system), Classic (dark/light), presets **Ocean, Sunset, Paper, AMOLED**, plus **custom themes** with an editor: colours, background gradient, "drops", corner radius, glass density, glass on/off.
- **"Glass"**: a translucent surface, a highlight and a glowing edge; the background is an image with blur (Android 12+) and dimming, or living colour "drops".
- **Drawer** (side menu): colour, image, opacity, blur, dimming, width, corner radius, highlight; text colour is picked by contrast.
- **Custom fonts** `.ttf`/`.otf` (validated on import, included in backups).
- **Profile**: name and avatar with cropping (512×512, respects EXIF rotation).
- Adaptive vector icon (notepad) with a monochrome layer.

### Encryption and privacy
- **Password-protected note**: PBKDF2-HMAC-SHA256 (210,000 iterations) → AES-256-GCM; on disk `blocks` is empty, the content lives in `enc`, and every note has its own salt. The key lives **in memory only** and is dropped when the editor closes — reopening always asks for the password. Input is a PIN (numeric keypad) or text, the minimum length is configurable.
- Titles of protected notes are visible in the list by default (the `showLockedTitles` toggle).
- **Attachments are always encrypted**: streaming AES-256-GCM (format `GNE1`, 64 KiB chunks, a random key per file). Opening creates a temporary decrypted copy in `cacheDir/open/`, cleaned when the editor closes and on app start; the "download" button decrypts straight into the chosen file.
- **The FTP password** is stored separately (`secret.xml`) and **excluded** from cloud backup, device transfer and ZIP copies.
- Permissions: `INTERNET`, `RECORD_AUDIO` (audio recording), `POST_NOTIFICATIONS` (Android 13+), `RECEIVE_BOOT_COMPLETED` (reminders). Requested at the moment of use.

### Backups and sync
- **ZIP backup** (`manifest.json`, `data.json`, `settings.json`, `media/*`): notes, attachments, themes, fonts and settings (no FTP password). Import in two modes: **Replace** (replaces notes and settings) or **Merge** (notes/folders only, the newer `updatedAt` wins).
- **FTP / FTPS**: server, port, login, password, folder (default `/GlassNotes`); operations "Test", "Upload", "Download" (replaces everything), "Sync" (download → merge → upload). One file `glassnotes_backup.zip` on the server. FTPS is explicit (AUTH TLS, `PBSZ 0`, `PROT P`), passive mode, UTF-8.
- Portability: JSON stores absolute paths, but on read every path goes through `Media.fix` — the file is looked up by name in `media/` of the current installation.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🛠️ Quick build

**Requirements:** JDK 17+, Android SDK (platform 35 + build-tools 35), internet on the first build (Gradle 8.7 and dependencies are downloaded). The Gradle wrapper is already in the project.

### Without a computer — GitHub Actions
Push the project to a GitHub repository → the **Actions** tab → **Build APK** → the **`GlassNotes-apk`** artifact. The workflow (`.github/workflows/build.yml`) installs JDK 17, Android SDK 35 and Gradle 8.7 itself.

### Ready-made script (Windows / Linux / macOS)
The script finds JDK (from Android Studio's `jbr` if `JAVA_HOME` is not set) and the Android SDK itself, creates `local.properties` if needed, builds the APK and puts it into `dist/`:

```bash
./build.sh          # debug APK in dist/
./build.sh release  # release APK in dist/
```
```bat
build.bat           :: Windows: debug APK in dist\
build.bat release   :: Windows: release APK in dist\
```

### Manually
```bash
./gradlew assembleDebug            # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:compileDebugKotlin  # quick check that the code compiles
./gradlew lint                     # lint never fails the build — read the report yourself
```

### Android Studio
Open the project folder (Koala+) and press **Run** / **Build → Build APK(s)**.

### If the build fails
- `SDK location not found` — create `local.properties` with the line `sdk.dir=C:/Users/YOUR_USER/AppData/Local/Android/Sdk` (forward slashes) or set `ANDROID_HOME`.
- `Android Gradle plugin requires Java 17` — point `JAVA_HOME` to JDK 17+ (for example `C:\Program Files\Android\Android Studio\jbr`).
- Dependencies won't download — check internet/VPN: Google Maven, Maven Central and the Gradle Plugin Portal are used (you can't add repositories to `app/build.gradle.kts` — `settings.gradle.kts` has `FAIL_ON_PROJECT_REPOS`).
- `compileSdk = 35` and AGP 8.5.2: the warning is silenced in `gradle.properties` by the line `android.suppressUnsupportedCompileSdk=35` — don't remove it without bumping AGP.

### Signing and tests
- **Both debug and release are signed with the debug key** (intentionally: any APK installs right away). `isMinifyEnabled = false` — that will have to change for store publishing.
- **No automated tests**: `./gradlew test` checks nothing. "Works" = compiles + checked manually on a device/emulator.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 💾 Data and migration

Everything lives in the app's private folder; **`media/` is the only place for attachments**.

| Where | What |
|---|---|
| `filesDir/data.json` | Notes and folders (write: `data.json.tmp` → rename) |
| `filesDir/media/` | Images, `.m4a` audio, **encrypted attachments `.enc`**, backgrounds, avatar, fonts |
| SharedPreferences `settings` → `json` | All settings as one JSON (except the FTP password) |
| SharedPreferences `secret` → `ftpPass` | The FTP password; `secret.xml` is excluded from cloud backup, device transfer and ZIP copies |
| `cacheDir/sync_*.zip` | Temporary file during FTP exchange (deleted in `finally`) |
| `cacheDir/open/<id>/<name>` | Temporary decrypted copy of an attachment (cleaned when the editor closes and on start) |

- The manifest has `android:allowBackup="true"` with `backup_rules.xml` / `data_extraction_rules.xml` rules (only `secret.xml` is excluded): Android **may** back up app data to Google and restore it on reinstall — that's OS behaviour, not an app guarantee. Reliable migration is a ZIP backup or FTP sync.
- Uninstalling the app erases `data.json` and `media/` (unless the system restores them from its cloud backup).
- Data downloaded from FTP replaces local data entirely (in "Download" mode); in "Sync" mode notes are merged by `updatedAt`.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ⚙️ Tech stack

| What | Version / value |
|---|---|
| Language / compiler | Kotlin 2.0.20 + `org.jetbrains.kotlin.plugin.compose` |
| Android Gradle Plugin / Gradle | 8.5.2 / 8.7 (wrapper) |
| JDK | 17+ |
| `minSdk` / `targetSdk` / `compileSdk` | 26 / 35 / 35 |
| Compose BOM | 2024.09.03 (ui, foundation, animation, material3, material-icons-extended) |
| Other | core-ktx 1.13.1, lifecycle 2.8.6, activity-compose 1.9.2, Coil 2.7.0, commons-net 3.11.1 (FTP/FTPS) |
| `applicationId` / `namespace` | `com.glassnotes.app` |
| `versionCode` / `versionName` | 5 / `6.0` |

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🗂️ Project structure

```
GlassNotes/
├── build.gradle.kts, settings.gradle.kts, gradle.properties   # root configuration
├── gradlew, gradlew.bat, gradle/wrapper/                      # Gradle 8.7
├── build.sh, build.bat                                        # one-click build (Linux/macOS/Windows)
├── .github/workflows/build.yml                                # CI: APK artifact
└── app/src/main/
    ├── AndroidManifest.xml
    ├── java/com/glassnotes/app/    # all the code: flat package, 23 files (~6300 lines)
    └── res/
        ├── values/strings.xml      # app_name only (all other text is hardcoded in Russian in Kotlin)
        ├── values/themes.xml       # Theme.GlassNotes (platform Material.NoActionBar)
        ├── xml/backup_rules.xml, data_extraction_rules.xml   # exclude secret.xml from cloud backup
        ├── xml/file_paths.xml      # FileProvider: files-path "media/" + cache-path "open/"
        └── drawable/, mipmap-anydpi-v26/                     # adaptive icon (notepad)
```

### File map (`app/src/main/java/com/glassnotes/app/`)

| File | What's inside |
|---|---|
| `MainActivity.kt` | `MainActivity` (edge-to-edge, intent from a notification) and the root `App()`: theme, onboarding gate, **hand-rolled navigation** on `AnimatedContent` |
| `Design.kt` | New UI design tokens from GlassAlarm: `UiStyle` (Old / Liquid / Frosted), `GlassPalette` (10 palettes), `GlassColors`, `buildGlassColors`, `glassThemeSpec` |
| `Welcome.kt` | Welcome/onboarding flow: intro, live theme picker with previews, how-to page |
| `NewUi.kt` | New-UI components: animated `StyleBackdrop`, `StylePreview`, `NewStyleTile`, buttons, badges, palette pills, `UiStyleSection` settings card |
| `CardsNew.kt` | `NewNoteCard` — GlassAlarm-style glass card for Frosted/Liquid interfaces |
| `Model.kt` | Model: `Note`, `Block` (`TextBlock`/`CheckBlock`/`ImageBlock`/`AudioBlock`/`FileBlock`), `Folder`, style flags `St`; JSON; `Media` (path repair); `normalizePositions`; `Note.payload()/withPayload()` for encryption |
| `Data.kt` | `Repo` (notes/folders storage, writing `data.json`, `importFile`), `Settings` + JSON, `SettingsStore` (SharedPreferences), `filterNotes()`, **`MainVm`** (the only ViewModel) |
| `Crypto.kt` | `Crypto`: PBKDF2-HMAC-SHA256 → AES-256-GCM (note encryption) |
| `FileCrypto.kt` | `FileCrypto`: streaming AES-256-GCM for attached files (64 KiB chunks, a key per file), temporary decrypted copies |
| `Backup.kt` | `Backup.write/read` — ZIP backup (`data.json`, `settings.json`, `media/*`) |
| `Ftp.kt` | `FtpSync` — test/upload/download/push/pull/sync over FTP/FTPS |
| `Reminders.kt` | `Reminders` (AlarmManager), `ReminderReceiver`, `BootReceiver`, `AudioRecorder`, `newPlayer()` |
| `Theme.kt` | `ThemeSpec`, built-in/preset themes, `resolveTheme`, `toScheme()`, `GlassNotesTheme`, `NoteColors` |
| `Glass.kt` | `GlassSurface`, `GlassIconButton`, `GlassDialog`, `AppBackground` (+ "drops"), `pressable`, `noRippleClickable`, `PlainAnimatedVisibility` |
| `Home.kt` | `HomeScreen`: note grid, search, folder chips, FAB, drawer, dialogs |
| `Cards.kt` | `NoteCard` — note card, `MiniChip`, `formatTime` |
| `Reorder.kt` | `GridReorder` + `Modifier.reorderGestures` — card drag-and-drop |
| `Editor.kt` | `EditorScreen` in Keep layout: top/bottom bars, `KeepSheet` sheets, `FindBar` search, folder chip, block UI |
| `RichText.kt` | Per-character styles (`adjustStyles`, `buildStyled`) and editor state (`EditorState`, `ETextBlock`, …) |
| `Dialogs.kt` | `ConfirmDialog`, `TextInputDialog`, `FolderPickerDialog`, `ReminderDialog`, `RecordDialog` |
| `PasswordScreen.kt` | Full-screen password entry/creation (text or numeric keypad), success/error animations |
| `Settings.kt` | `SettingsScreen` (profile, background, security…), `SettingsCard` |
| `SettingsExtra.kt` | Settings sections: `ThemeSection`, `NotesSection`, `DrawerSection`, `FontSection`, `BackupSection`, `FtpSection` |
| `ThemeEditor.kt` | `ThemeEditorScreen` and `ThemePreview` |
| `ColorPicker.kt` | `ColorPickerDialog` (palette + HSV + HEX), `ColorDot`, `ColorRow`, `PalettePresets` |
| `Profile.kt` | `Avatar`, `AvatarCropper` (EXIF-aware cropping) |
| `Fonts.kt` | `Fonts.import/family` — custom `.ttf`/`.otf` fonts |

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🏛️ Architecture

```
UI (Compose) ─ collectAsState ─▶  Repo.notes / Repo.folders      (MutableStateFlow)
                                  SettingsStore.state            (MutableStateFlow<Settings>)
   │ user actions
   ▼
MainVm ── save / delete / unlock / keys / drafts / togglePin ──▶ Repo.upsert / applyOrder / delete …
   │                                                              │ persist(): state snapshot
   │                                                              ▼
   │                                          single-thread writer ─▶ filesDir/data.json (tmp + rename)
   ├─▶ Reminders.schedule(...)  ─▶ AlarmManager ─▶ ReminderReceiver ─▶ notification ─▶ MainActivity(noteId)
   └─ SettingsStore.update { } ─▶ SharedPreferences "settings"/"json"  (+ "secret"/"ftpPass")
```

- **The single `MainVm`** (`by viewModels()` in `MainActivity`) owns `SettingsStore`, `Repo` and the home screen state: `query`, `filter`, `pendingUnlock`, `externalOpen`, drafts and encryption keys. No per-screen ViewModels.
- State is `StateFlow` + `collectAsState()`; immutable data classes, a change = `update { copy(...) }`.
- The editor works on `EditorState`, not `Note` directly; on `commit()` it builds a `Note` (`toNote()`) and hands it to `MainVm.save`.
- **Navigation is hand-rolled**: four routes in a `rememberSaveable` string (`"home"`, `"settings"`, `"theme"`, `"editor"`), `AnimatedContent`, `BackHandler` in every screen; `gridState` is created in `App()` so scrolling survives a return from the editor.
- Writing `data.json` happens on **one dedicated thread** (`Executors.newSingleThreadExecutor()`), writes are strictly sequential and each is a full snapshot. File copying, backup and FTP use `Dispatchers.IO`; PBKDF2 (210,000 iterations) never runs on the main thread.

### Data formats

`data.json`:
```jsonc
{
  "notes": [{
    "id": "uuid", "title": "…", "pinned": false,
    "createdAt": 0, "updatedAt": 0, "pos": -3,          // pos: smaller = higher
    "blocks": [ /* blocks */ ],
    "bgColor": 2,            // optional: index in NoteColors
    "bgImage": "/abs/path",  // optional
    "folderId": "uuid",      // optional
    "reminderAt": 0,         // optional, epoch millis
    "enc": "base64", "salt": "base64",   // protected notes only
    "media": ["/abs/path"]               // protected notes only: attachments (lockedMedia)
  }],
  "folders": [{ "id": "uuid", "name": "…" }]
}
```
Blocks (`t` is the discriminator): `text` (styles in RLE `"<char count>:<style code>,…"`), `check` (items with `done`), `image` (`path`), `audio` (`path`, `dur`), `file` (`path` to `.enc`, `name`, `size`, `mime`, `key` — Base64 of the file's AES-256 key). Style codes `St`: `BOLD=1, ITALIC=2, UNDER=4, STRIKE=8`, size — bits 4..6 (0 = 16sp, 1 = 13sp, 2 = 22sp, 3 = 30sp).

**Protected note on disk**: `blocks` is empty, the content is in `enc` = `Base64(iv[12] ‖ AES-GCM(ciphertext+tag))`, plaintext is `{"title":…, "blocks":[…]}`; `salt` is 16 random bytes, unique per note. `title` is plain on disk only with `showLockedTitles`. Metadata (`pinned`, `pos`, `bgColor`, `bgImage`, `folderId`, `reminderAt`, dates) stays plain.

**ZIP backup** (`manifest.format = 1`): `manifest.json` (`{"app":"GlassNotes","format":1,"time":…}`), `data.json`, `settings.json` (paths are file names only, `ftpPass` is not included), `media/<name>` (deduplicated by name). Import: **Replace** replaces notes/folders and settings (the FTP password is kept) and cleans unused files; **Merge** — notes/folders only, the larger `updatedAt` wins.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ⛓️ Design invariants

- **Format compatibility.** User data (`data.json`, ZIP backups, settings) outlives the code version: read via `optX(key, default)` / `has(key)`, new fields are optional, never rename existing keys.
- **`NoteColors` — append only** (notes store an index).
- **`St` bits and JSON keys** (`"t":"text"`, `"bg"`, `"b1"` …) never change.
- **All paths from JSON go through `Media.fix`; all new attachment files go through `Repo.newMediaFile`/`copyToMedia`** (into `filesDir/media`).
- **Save notes via `MainVm.save`**, not `Repo.upsert` directly (encryption, `updatedAt`, reminder). The exception is simple metadata like `togglePin`.
- **PBKDF2 never on the main thread.** Never write the decryption key to disk or to the log.
- **Never read the content of protected notes "around"** (search, previews, notifications): for `note.locked` — title/placeholder only.
- **The last editor block is always a text block** (`EditorState`).
- **Drag callbacks go through `SideEffect`**, coordinates are in window space.
- **The FTP password and keys never reach a ZIP or a cloud backup.**
- Every `Receiver`/`Provider`/permission is declared in `AndroidManifest.xml` — a new component without an entry there won't work.
- **Attachments exist only encrypted.** A new file = `Repo.newMediaFile("enc")` + `FileCrypto.encrypt`; the key goes to `FileBlock.key` (never to the log or outside the note JSON); the `GNE1` format and JSON keys (`"t":"file"`, `"key"`) never change; decrypted data only in `cacheDir/open/` and only while in use.

### Notes on the code

- **Language**: UI strings, errors, comments and KDoc — in Russian; identifiers — in English. Style `kotlin.code.style=official`, 4-space indent.
- **Organisation**: flat package `com.glassnotes.app`; a new file — by feature meaning, PascalCase name (`Reminders.kt`, `Backup.kt`); singletons are `object`.
- The project is deliberately minimal: no DI, Room, Navigation or Hilt. Keep diffs small — don't reformat unrelated sections along the way.
- **UI**: glass elements — only `GlassSurface`, `GlassIconButton`, `GlassDialog`; clicks — `Modifier.pressable(...)` or `noRippleClickable` (ripple is not used). Colours — from `MaterialTheme.colorScheme` / `LocalThemeSpec`, no hardcoding (except semantic colours). Corner radii — from `LocalThemeSpec.current.corner`. Animations: `tween(200–400)` / `spring(0.4–0.65)`. Insets — `statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()`.
- **Recipes**:
  - *New setting*: a field in `Settings` (`Data.kt`) → write in `toJson` and read in `settingsFromJson` via `optX(..., d.field)` → if it's a file path: into `filePaths()` and `mapPath(..., export)` → UI in `Settings.kt`/`SettingsExtra.kt` with `vm.settings.update { ... }` → if it's a secret: follow `ftpPass` (separate file + exclusion in `backup_rules.xml`/`data_extraction_rules.xml`).
  - *New note field*: `Note` (with a default) → `toJson`/`noteFromJson` (`has(key)` for nullable) → `EditorState` + `toNote()` → UI in `EditorScreen` → `NoteCard`/`filterNotes` if needed; account for it in `MainVm.save` (the "not changed" comparison) and in encryption (only `title` and `blocks` go into the payload).
  - *New block type*: a `Block` subclass + `toJson`/`blockFromJson` + `mediaPaths()`/`searchableText()` (`Model.kt`) → an `EBlock` subclass + `toE`/`toModel` (`RichText.kt`) → a branch in `BlockHost` and a button in `AddPanel` (`Editor.kt`) → preview in `Preview` (`Cards.kt`); files — via `Repo.newMediaFile`.
  - *New theme*: a `ThemeSpec` in `PresetThemes` (`Theme.kt`) with a **unique and immutable `id`**. *New note colour* — append only to `NoteColors`.
  - *New screen*: a branch in `App()` (`when` inside `AnimatedContent`), a value in `depth()`, a `BackHandler` in the screen; state that survives rotation — `rememberSaveable`.
- **Before committing**: `./gradlew assembleDebug` passes; the affected scenario is walked through manually (create/edit/close a note; password: set/close/open/remove; backup export/import); dark/light themes and a theme with/without glass are checked; old data still loads; `README.md` and the version are updated.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## 🌑 Known limitations and risks

- **Corrupt `data.json`**: 6.0 keeps `data.json.bak` of the previous good snapshot, preserves a broken file as `data.json.corrupt-<time>` and falls back to `.bak` / `.tmp` on load; write errors are still swallowed after the atomic tmp→rename attempt.
- **Images and audio of protected notes are not encrypted** — only the JSON description is; on disk and in backups they lie as is. (Attached **files** are always encrypted.)
- **An attachment key of a regular (unprotected) note** sits next to the file in `data.json` — protection against casual peeking, not against someone reading `data.json`.
- **A decrypted attachment copy** lives in `cacheDir/open/` while the editor is open / until the app restarts; an external app may keep it.
- **Orphaned files**: deleting a block, replacing a background etc. never delete the file — they are cleaned only on note deletion and a `Replace` import.
- **FTP**: deletions are not synced (no tombstones) — a note deleted on one device comes back on merge (the UI warns about this); pinning and reordering don't change `updatedAt` and are not synced; `pos` from different devices is not comparable. The FTP password is stored in SharedPreferences in plain text; without FTPS everything is transferred in the clear.
- **Reminders are imprecise** (`setAndAllowWhileIdle`, no `SCHEDULE_EXACT_ALARM`) — they may be delayed in Doze.
- **Blur only works on Android 12+** (API 31); without an image the background is brought to life by "drops".
- **The version is duplicated** in three places: `app/build.gradle.kts` (`versionCode/versionName`), the `README.md` heading and the "Glass Notes 6.0" text in `Settings.kt` — update all three when bumping.
- **`manifest.format` is not checked on import**; `PasswordDialog` and `sha256` are dead code; the APK is a bit heavy (`material-icons-extended` without R8); CI didn't exist before; there are no tests.
- **Other quirks**: `GlassSurface` imitates glass (no real backdrop-blur), `Repo.load` can lose data on a read failure, `MainVm.keys` is a plain `HashMap` (a theoretical race), the notification uses the system icon `android.R.drawable.ic_popup_reminder`.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

## ⚖️ License

Released under **GPL-3.0-or-later** — see [`LICENSE`](LICENSE). You may use, study, modify and distribute Glass Notes; any modified version you distribute must stay free under the same terms.

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>
<p align="center">
  <sub>🖤 <b>Glass Notes</b> · GPL-3.0-or-later · made with ♥ and Liquid Glass</sub>
</p>
