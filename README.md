# LunaDial

LunaDial is a free, open-source clock app for Android phones and tablets. It is easy to read, uses few resources, and is comfortable to leave running — on a desk, a nightstand, or a spare display.

<table>
  <tr>
    <td><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Digital clock" /></td>
    <td><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Analog clock" /></td>
  </tr>
  <tr>
    <td><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="Clock customization settings" /></td>
    <td><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Night display in pure black" /></td>
  </tr>
</table>

## Download

- GitHub: Download `app-release.apk` from the [latest release](https://github.com/GT-610/lunadial/releases/latest); one universal APK covers every device.
- F-Droid:

[<img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80">](https://f-droid.org/packages/com.gt610.lunadial)

## Features

- Digital and analog clocks with a month calendar that can sit on either side in landscape or above or below in portrait
- 12- or 24-hour time, seconds, a second hand, and leading zeros
- Light, dark, or system appearance, with system, Material You, or custom accent colors
- A dimmer night display that you can enable manually, schedule, or follow the system theme
- A screen brightness control for this app only, with an optional swipe gesture and a dimmer night level
- An option to keep the screen awake
- Subtle periodic movement during extended night display to reduce OLED burn-in risk
- English and Simplified Chinese

## Privacy

LunaDial does not need network access and does not collect usage data. Your preferences stay on your device.

## Building from source
You can use Android Studio, or:

| Component | Version |
|---|---|
| JDK | Temurin 25 |
| Gradle | 9.7.0 (via the wrapper) |
| Android Gradle plugin | 9.3.1 |
| Kotlin | 2.4.21 |
| compileSdk / targetSdk / minSdk | 37 / 36 / 24 |

```bash
export JAVA_HOME=/path/to/java/home
export ANDROID_HOME=/path/to/android-sdk            # needs platforms;android-37.0 and build-tools;37.0.0

./gradlew :app:assembleDebug                        # debug APK
./gradlew :app:assembleRelease :app:bundleRelease    # release APKs + App Bundle
```

Release builds are signed when `key.properties` exists in the repository root:

```properties
storeFile=lunadial-release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

Otherwise the release build produces unsigned APKs.

## Help and contributing

Found a problem or have an idea? Please [open an issue](https://github.com/GT-610/lunadial/issues). Contributions are welcome.

## Sponsor

If LunaDial earns a place on your desk, you can [support its development](https://gt610.dpdns.org/sponsor/). All donation options are listed on that page and nowhere else, so the list stays current even as details change.

## License

[GNU General Public License v3.0](LICENSE)
