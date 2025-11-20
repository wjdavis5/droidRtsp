# Build Notes

## Build Environment

This project requires access to Google's Maven repository and other standard Android build dependencies. If you encounter network restrictions:

### Alternative Build Methods

1. **Android Studio** (Recommended):
   - Open the project in Android Studio
   - Android Studio includes offline build capabilities and cached dependencies
   - Build > Build Bundle(s) / APK(s) > Build APK(s)

2. **Pre-configured Build Environment**:
   - Use a machine with unrestricted internet access
   - Or use Android Studio's SDK Manager which may have better network handling

3. **Gradle with Local Repository**:
   - If you have a local Maven repository with Android dependencies
   - Configure `repositories` in build.gradle to point to your local repo

### Common Build Issues

#### "Could not resolve host: dl.google.com"
This indicates network restrictions blocking Google's Maven repository. Solutions:
- Build on a different network
- Use Android Studio which handles network issues better
- Set up a local Maven mirror

#### SDK Not Found
Set ANDROID_HOME environment variable:
```bash
export ANDROID_HOME=/path/to/android/sdk
export ANDROID_SDK_ROOT=$ANDROID_HOME
```

## Build Requirements

- Android SDK Build Tools 34.0.0
- Android SDK Platform 34
- Android SDK Platform Tools
- CMake (optional, for NDK builds)
- NDK (optional, for native code)

All of these can be installed via Android Studio's SDK Manager.
