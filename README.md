# FL9 Gallery — Android source project

First prototype: select up to 15 photos from the phone, show them in a 3-column gallery, tap a photo to open it, pinch to zoom (up to 5x), reset zoom, and close.

## Build an APK
1. Open this folder in Android Studio (recent version).
2. Let Gradle sync and install the Android SDK Platform 35 if prompted.
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

This is the phone app only. It does not yet send photos to Redmi Watch 6; that needs a separate watch-side app and a verified transfer method/device SDK.
