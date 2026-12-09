# GH Mobile

An Android-first companion app prototype for managing a future eSIM service.

## Current prototype features
- Dark dashboard and locally saved demo data-plan selection.
- Device-wide mobile-data usage since boot, read using Android TrafficStats.
- Local quest points and claim state.
- eSIM status screen that clearly indicates no carrier profile is provisioned.

## Important
This app does **not** create mobile data, activate an eSIM, or provide cellular service. Real eSIM activation and purchasable data plans require a supported carrier/eSIM provider and backend integration. The data-plan cards and quest points are prototype-only.

## Build
Open this folder in Android Studio, or run:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

Builds are produced by the GH Mobile GitHub Actions workflow on this branch.

SDK package configuration updated for CI.

CI uses the runner-provided Android SDK tools.

Build uses Java 17 targets for both Kotlin and Java.
