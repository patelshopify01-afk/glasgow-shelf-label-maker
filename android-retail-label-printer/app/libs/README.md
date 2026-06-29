# Place SUNMI SDK files here

The project **builds and runs without anything in this folder** — it uses the
mock printer (`MockSunmiPrinterManager`) and the broadcast-based scanner, both of
which work on any device.

To drive real SUNMI printer hardware, drop the SUNMI printer AAR/JAR here, e.g.:

```
app/libs/SunmiPrinterLibrary.aar
```

Then:

1. In `app/build.gradle.kts`, uncomment the matching dependency line:
   ```kotlin
   implementation(name = "SunmiPrinterLibrary", ext = "aar")
   ```
   (The `flatDir` repository pointing at this folder is already configured in
   `settings.gradle.kts`.)

2. Rename `app/src/main/java/com/retail/labelprinter/sunmi/SunmiPrinterController.kt.template`
   to `SunmiPrinterController.kt`.

3. In `sunmi/SunmiPrinterManager.kt`, change `PrinterFactory.create()` to return
   `SunmiPrinterController(context)` instead of `MockSunmiPrinterManager()`.

Where to obtain the SUNMI SDK:
- SUNMI Developer Portal / Partner Platform (printer "InnerPrinter" SDK).
- Some versions are published on JitPack as `com.sunmi:printerlibrary` — if you
  prefer that route, enable the JitPack repo in `settings.gradle.kts` and add the
  remote dependency instead of a local AAR.

> The hardware **scanner** needs no SDK — the SUNMI scan engine broadcasts results
> which `SunmiScannerManager` already receives.
