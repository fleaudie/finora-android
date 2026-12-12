# Release 1.0.0

Version code: 2. Room schema: 4.

## Build and sign

Create a private release keystore in Android Studio. Keep it and its password securely backed up outside Git. Configure local `keystore.properties` with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`. Never publish these files.

```powershell
git check-ignore finora-release.jks keystore.properties
.\gradlew.bat assembleDebug test lint ktlintCheck detekt assembleRelease
.\gradlew.bat :app:connectedDebugAndroidTest :data:connectedDebugAndroidTest
.\gradlew.bat :app:signingReport
```

Use a disposable emulator for tests. Verify the actual APK signature with Android SDK Build Tools `apksigner verify --verbose --print-certs <apk>` before publishing. Without local signing properties the release APK may be unsigned. Do not publish an unsigned APK.

## Validation record

Developer-reported manual results: financial hardening 8/8, backup security 10/10, release smoke 12/12. Final automated test counts and signing verification are not recorded here because the final reports were not supplied.

## Distribution

Publish the verified signed APK from `app/build/outputs/apk/release/` as a GitHub Release asset for tag `v1.0.0`. Do not publish private keys, credentials, financial data or local backup files. Use synthetic records for screenshots.
