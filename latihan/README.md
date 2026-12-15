# SOSEBEL Android

SOSEBEL (SODEGAU SELEGANI BELAU) is the native Android project described by the
provided product blueprint. The client uses Kotlin and Jetpack Compose.

## Open and run

Open this folder in Android Studio and run the `app` configuration on an Android
device or emulator. The app uses the supplied SOSEBEL logo and Indonesian copy.

## Current implementation status

This is the initial UI foundation: welcome/login and registration screens,
an unauthenticated preview, and the five primary tabs (Beranda, Pesan,
Komunitas, Status, Profil). Authentication, OTP, backend data, messaging,
notifications, and the other blueprint features are not connected yet. The UI
states this explicitly and does not generate demo OTP codes or sample messages.

## Planned architecture

Feature work should follow the blueprint's Kotlin MVVM and repository approach:
`core/`, `data/`, `domain/`, and `ui/` packages under
`app/src/main/java/com/sosebel/app/`. Backend and service credentials must be
configured outside the Android source code.
