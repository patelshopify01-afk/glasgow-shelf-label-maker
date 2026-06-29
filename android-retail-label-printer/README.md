# Retail Label Printer (SUNMI)

A native **Android (Kotlin)** app for printing 80mm retail shelf labels on SUNMI
handheld devices (built for the **SUNMI L3** + SUNMI built-in printer). Offline-first,
MVVM, Room, Coroutines, Jetpack Compose.

> **Build note:** This is a real Android Studio / Gradle project. It is meant to be
> compiled into an APK on your own machine — it was generated outside an Android
> build environment, so the APK itself is not pre-built here.

---

## Features

- **Item database** (local Room/SQLite): item_id, barcode/UPC, description, price,
  department, size, brand, last_updated. Add / edit / delete. Search by barcode,
  description, or department.
- **Scan to look up**: receives barcodes from the SUNMI hardware scanner; opens the
  print screen if found, or offers to create a new item if not. Manual barcode entry
  is also supported (useful for testing without a SUNMI device).
- **Bulk CSV import/update**: upsert by barcode (`barcode, description, price,
  department, size, brand`), with an added / updated / failed summary. CSV export of
  the whole database.
- **80mm shelf-label printing**: store name, item description, large price,
  barcode/UPC, optional size/brand. Single print and multiple copies via the label
  preview screen; **batch printing** by long-pressing an item in the list to enter
  multi-select, then tapping **Print N** (uses the default copies per item). Printer
  status / error handling (no paper, not connected, service not bound).
- **Settings**: store name, label width (80/58mm), default copies, **test mode**, and
  a **printer-test button** that prints a sample shelf label.
- **Test mode** (no hardware required): print jobs are rendered and logged to Logcat
  so the full flow works on an emulator or any phone.

---

## Project structure

```
android-retail-label-printer/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── sample_items.csv                 # example import file
├── app/
│   ├── build.gradle.kts
│   ├── libs/                        # <-- put SUNMI SDK AAR/JAR here (optional)
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/retail/labelprinter/
│           ├── LabelPrinterApp.kt          # Application + DI container
│           ├── AppContainer.kt             # manual dependency injection
│           ├── data/
│           │   ├── local/                  # Room: Item entity, DAO, AppDatabase
│           │   ├── repository/ItemRepository.kt
│           │   ├── csv/CsvManager.kt        # import/export + upsert
│           │   └── settings/SettingsStore.kt # DataStore preferences
│           ├── sunmi/
│           │   ├── SunmiPrinterManager.kt   # interface + MockSunmiPrinterManager
│           │   ├── SunmiPrinterController.kt.template  # REAL SDK impl (activate it)
│           │   ├── SunmiScannerManager.kt   # broadcast-based scanner (no SDK needed)
│           │   ├── LabelTemplateRenderer.kt # 80mm label layout
│           │   └── PrinterStatus.kt
│           └── ui/                          # Compose screens + ViewModels (MVVM)
│               ├── MainActivity.kt
│               ├── navigation/              # NavGraph + routes
│               └── screens/                 # dashboard, items, edit, scan,
│                                            # preview, csv, settings
```

---

## Build instructions

### Option A — Android Studio (recommended)
1. Install **Android Studio** (Koala / 2024.1+).
2. **File → Open** and select the `android-retail-label-printer` folder.
3. Let Gradle sync (it provisions the Gradle wrapper and downloads dependencies).
4. Plug in your SUNMI device (USB debugging on) or start an emulator.
5. Press **Run** ▶.

### Option B — command line
You need **JDK 17** and the **Android SDK** installed, with `ANDROID_HOME`/
`ANDROID_SDK_ROOT` set and a `local.properties` containing `sdk.dir=/path/to/sdk`.

```bash
cd android-retail-label-printer

# First time only, if gradle-wrapper.jar is not present:
gradle wrapper --gradle-version 8.9

# Debug build
./gradlew assembleDebug      # Windows: gradlew.bat assembleDebug

# Install to a connected device
./gradlew installDebug
```

The generated APK lands at:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Generating a release APK

1. Create a keystore (once):
   ```bash
   keytool -genkey -v -keystore release.keystore -alias retail -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Add a `signingConfig` to `app/build.gradle.kts` (reference your keystore via
   `local.properties` / environment variables — do not commit secrets), and attach it
   to the `release` build type.
3. Build:
   ```bash
   ./gradlew assembleRelease
   ```
   Output: `app/build/outputs/apk/release/app-release.apk`.

For Play Store, use `./gradlew bundleRelease` to produce an `.aab` instead.

---

## Connecting the real SUNMI printer SDK

The app ships with a **mock printer** so it builds and runs anywhere. To print on
real hardware, see **`app/libs/README.md`**. Summary:

1. Put the SUNMI printer AAR in `app/libs/` and uncomment the dependency in
   `app/build.gradle.kts`.
2. Rename `sunmi/SunmiPrinterController.kt.template` → `SunmiPrinterController.kt`.
3. In `sunmi/SunmiPrinterManager.kt`, make `PrinterFactory.create()` return
   `SunmiPrinterController(context)`.

The **scanner** needs no SDK — SUNMI broadcasts scan results, which
`SunmiScannerManager` already receives.

---

## Testing without a SUNMI device

- Turn on **Settings → Test mode**, or just run on an emulator (the mock printer is
  the default). Print actions render the exact label text and write it to **Logcat**
  under the tag `SunmiPrinter`.
- Use **Settings → Print sample label** to exercise the full print path.
- Use **Scan lookup → Enter barcode manually** to simulate scans.
- Import `sample_items.csv` from the **Import / Export** screen to populate data.

---

## Tech stack

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- MVVM (ViewModel + StateFlow), Coroutines
- Room (SQLite) with Flow
- DataStore Preferences (settings)
- Min SDK 24, Target/Compile SDK 34, JDK 17, AGP 8.5.2, Gradle 8.9
