# Quick Start Guide - DroidRtsp

## Prerequisites

Before you begin, ensure you have:
- Android Studio (Arctic Fox or later)
- Android SDK with API 23+ and API 34
- An Android device or emulator running Android 6.0+
- Basic knowledge of Android development

## Setup Steps

### 1. Clone the Repository

```bash
git clone https://github.com/wjdavis5/droidRtsp.git
cd droidRtsp
```

### 2. Open in Android Studio

1. Launch Android Studio
2. Select "Open an Existing Project"
3. Navigate to the cloned `droidRtsp` directory
4. Click "OK"

Android Studio will:
- Sync Gradle files
- Download dependencies
- Index the project

### 3. Configure Android SDK

If you see SDK errors:

1. Go to **File → Project Structure → SDK Location**
2. Ensure Android SDK Location is set correctly
3. Go to **Tools → SDK Manager**
4. Install:
   - Android SDK Platform 34
   - Android SDK Build-Tools 34.0.0
   - Android SDK Platform-Tools

### 4. Build the Project

#### Using Android Studio:
- **Build → Make Project** (Ctrl+F9 / Cmd+F9)
- Wait for Gradle sync and build to complete

#### Using Command Line:
```bash
./gradlew assembleDebug
```

### 5. Run on Device/Emulator

#### Connect Android Device:
1. Enable Developer Options on your device
2. Enable USB Debugging
3. Connect via USB
4. Select device in Android Studio
5. Click Run (▶️) or press Shift+F10

#### Using Emulator:
1. **Tools → AVD Manager**
2. Create new Virtual Device
3. Select device (e.g., Pixel 4)
4. Select system image (API 23 or higher)
5. Click Run

## First Run

### 1. Grant Permissions

When the app launches:
- Tap "Allow" when prompted for Camera permission
- On Android 13+, also grant Notification permission

### 2. Configure Server

Default settings work for most cases:
- **Port**: 8554 (standard RTSP port)
- **Camera**: Back camera
- **Quality**: Medium (720p)

### 3. Start Server

1. Tap **"Start Server"** button
2. Note the RTSP URL displayed (e.g., `rtsp://192.168.1.100:8554/live`)
3. Keep the app running (you can minimize it)

### 4. Connect Client

#### Using VLC Media Player:

**Windows/Linux/Mac:**
```bash
vlc rtsp://192.168.1.100:8554/live
```

**Or via VLC GUI:**
1. Open VLC
2. Media → Open Network Stream
3. Enter: `rtsp://192.168.1.100:8554/live`
4. Click Play

#### Using FFplay:
```bash
ffplay -rtsp_transport tcp rtsp://192.168.1.100:8554/live
```

#### Using FFmpeg:
```bash
ffmpeg -rtsp_transport tcp -i rtsp://192.168.1.100:8554/live -c copy output.mp4
```

## Troubleshooting

### Build Issues

#### "SDK not found"
**Solution:** 
- Set ANDROID_HOME environment variable
- Or configure in Android Studio: File → Project Structure → SDK Location

#### "Could not resolve dependencies"
**Solution:**
- Check internet connection
- Go to File → Settings → Gradle
- Enable "Offline mode" if you have cached dependencies
- Or wait for network issues to resolve

### Runtime Issues

#### "Camera permission denied"
**Solution:**
- Settings → Apps → DroidRtsp → Permissions → Enable Camera

#### "Can't connect from client"
**Solution:**
- Verify both devices are on the same network
- Check the IP address shown in the app
- Try pinging the device IP
- Disable firewall temporarily to test

#### "App crashes on start"
**Solution:**
- Check Logcat in Android Studio
- Ensure Android version is 6.0+
- Try clearing app data: Settings → Apps → DroidRtsp → Clear Data

## Testing Different Scenarios

### Test Configuration Changes

1. Stop the server
2. Change port to 9000
3. Switch to front camera
4. Change quality to Low
5. Start server
6. Connect client to new URL: `rtsp://192.168.1.100:9000/live`

### Test Background Operation

1. Start server
2. Press Home button (minimize app)
3. Check notification bar for "RTSP Server Running"
4. Connect client - should still work
5. Open another app
6. Server should continue running

### Test 24/7 Operation

1. Plug device into charger
2. Start server
3. Disable screen timeout in Developer Options
4. Leave running overnight
5. Check if server is still running next day

## Development Tips

### Viewing Logs

#### Android Studio Logcat:
1. Open Logcat tab (View → Tool Windows → Logcat)
2. Filter by:
   - `MainActivity` - UI events
   - `RtspService` - Service lifecycle
   - `RtspServer` - Protocol and streaming

#### Command Line:
```bash
adb logcat | grep -E "MainActivity|RtspService|RtspServer"
```

### Debugging

1. Set breakpoints in Android Studio
2. Click Debug (🐛) instead of Run
3. App will pause at breakpoints
4. Inspect variables and step through code

### Hot Reload

For UI changes:
- Android Studio supports hot reload
- Apply Changes (Ctrl+F10) for quick updates
- Rebuild if major changes

## Network Configuration

### Finding Device IP

#### On Android Device:
1. Settings → About Phone → Status
2. Or Settings → WiFi → Current Network → IP Address

#### Using ADB:
```bash
adb shell ip addr show wlan0
```

### Port Forwarding (Advanced)

If client and server are on different networks:
```bash
# Forward port from computer to device
adb forward tcp:8554 tcp:8554

# Connect to localhost
vlc rtsp://localhost:8554/live
```

## Performance Monitoring

### Check Resource Usage

#### CPU:
```bash
adb shell top | grep droidrtsp
```

#### Memory:
```bash
adb shell dumpsys meminfo com.wjdavis5.droidrtsp
```

#### Battery:
Settings → Battery → Battery Usage → DroidRtsp

## Next Steps

Once you have the basic app running:

1. **Read IMPLEMENTATION.md** - Understand the architecture
2. **Review the code** - Start with MainActivity.kt
3. **Experiment** - Try different configurations
4. **Contribute** - Add features or fix issues
5. **Test** - Try on different devices and Android versions

## Getting Help

If you encounter issues:
1. Check the troubleshooting section above
2. Review logs in Logcat
3. Search existing GitHub issues
4. Create a new issue with:
   - Android version
   - Device model
   - Steps to reproduce
   - Log output

## Useful Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test

# Clear build
./gradlew clean

# Check for lint issues
./gradlew lint

# Generate APK and install
./gradlew installDebug
```

## Resources

- [Android Developer Documentation](https://developer.android.com)
- [Camera2 API Guide](https://developer.android.com/training/camera2)
- [RTSP RFC 2326](https://tools.ietf.org/html/rfc2326)
- [RTP RFC 3550](https://tools.ietf.org/html/rfc3550)
- [VLC Documentation](https://www.videolan.org/doc/)

Happy coding! 🚀
