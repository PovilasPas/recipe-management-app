# recipe-management-app

## Set up the build environment

1. Install **JDK 21** and set `JAVA_HOME` to its installation directory. In Android Studio, select JDK 21 as the Gradle JDK.
2. In Android Studio's **SDK Manager**, install **Android SDK Platform 37**, **Android SDK Build-Tools**, and **Android SDK Platform-Tools**. Accept the SDK licenses.
3. Open the project root (the folder containing `settings.gradle.kts`) in Android Studio and let Gradle sync. For a terminal-only build, set `ANDROID_HOME` to the Android SDK directory or create a `local.properties` file in the project root with your SDK path.

Example `local.properties` on Windows

```properties
sdk.dir=C:/Users/YourName/AppData/Local/Android/Sdk
```

The first build requires internet access to download Gradle 9.6.0 and the project dependencies.

## Generate an APK

Run the command for your platform from the project root.

| APK | Windows PowerShell | macOS or Linux |
| --- | --- | --- |
| Debug | `.\gradlew.bat :app:assembleDebug` | `sh ./gradlew :app:assembleDebug` |
| Unsigned release | `.\gradlew.bat :app:assembleRelease` | `sh ./gradlew :app:assembleRelease` |

The debug APK is ready to install at `app/build/outputs/apk/debug/app-debug.apk`.

The release command creates `app/build/outputs/apk/release/app-release-unsigned.apk`. Android requires a signed APK for installation. To generate a signed release APK, use **Build → Generate Signed Bundle / APK** in Android Studio, select **APK**, and follow the signing prompts.

## Install the APK

Use an emulator or device running **Android 7.0 (API 24)** or newer. For a physical device, enable USB debugging, connect it to your computer, and approve the connection.

To install the debug APK from the project root, run the command for your platform.

- **Windows PowerShell** — `.\gradlew.bat :app:installDebug`
- **macOS or Linux** — `sh ./gradlew :app:installDebug`

To install an existing signed APK, add the Android SDK's `platform-tools` directory to your `PATH` and replace the example path with your APK's location.

```sh
adb install -r "path/to/signed.apk"
```