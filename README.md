# CameraTest

React Native + Kotlin Android app that:
- requests camera permission on app launch
- shows a simple `Open Camera` button
- renders a native Android CameraX preview when clicked

## Prerequisites (Windows)

- Node.js (LTS)
- Android Studio (with Android SDK installed)
- JDK 17

## Android configuration

1. Set Android SDK path in `android/local.properties`:

```properties
sdk.dir=C:\\Users\\asus\\AppData\\Local\\Android\\Sdk
```

2. Ensure JDK 17 is used:
- `android/gradle.properties` already contains:

```properties
org.gradle.java.home=C:\\Program Files\\Java\\jdk-17
```

3. New architecture is disabled for straightforward happy-path build:

```properties
newArchEnabled=false
```

## Run the app

From project root:

```bash
npm install
npm start
```

In a second terminal:

```bash
npm run android
```

## Happy path test flow

1. Launch app.
2. Camera permission prompt appears immediately.
3. Tap `Allow`.
4. Tap `Open Camera`.
5. Camera preview is shown.
