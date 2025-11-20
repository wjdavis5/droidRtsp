# Implementation Guide - DroidRtsp

## Overview
This document provides detailed information about the implementation of DroidRtsp, an Android RTSP video streaming server.

## Architecture

### Three-Layer Architecture

1. **Presentation Layer** (`MainActivity.kt`)
   - User interface and configuration
   - Camera preview using CameraX
   - Permission management
   - Service lifecycle control

2. **Service Layer** (`RtspService.kt`)
   - Android Foreground Service
   - Notification management
   - Wake lock management for 24/7 operation
   - Service lifecycle

3. **Protocol Layer** (`RtspServer.kt`)
   - RTSP protocol implementation
   - Camera2 API integration
   - Network socket management
   - Client connection handling

## Key Components

### MainActivity.kt

**Responsibilities:**
- Display camera preview
- Manage user configuration (port, camera, quality)
- Request and handle permissions
- Start/stop the RTSP service
- Display server status and connection information

**Key Features:**
- Uses CameraX for simplified camera preview
- Permission handling for Camera, Notifications (API 33+)
- Real-time IP address display
- Configuration validation

**Important Methods:**
- `startCamera()`: Initializes camera preview with CameraX
- `startServer()`: Launches RtspService with configuration
- `getIPAddress()`: Retrieves device IP for display

### RtspService.kt

**Responsibilities:**
- Run as a foreground service for background operation
- Maintain wake lock to prevent sleep
- Create persistent notification
- Manage RtspServer lifecycle

**Key Features:**
- Foreground service with camera service type (API 34+)
- Wake lock with 10-hour timeout (renewable)
- START_STICKY for automatic restart
- Notification channel management

**Important Methods:**
- `acquireWakeLock()`: Prevents device sleep during streaming
- `createNotification()`: Shows persistent notification
- `startRtspServer()`: Initializes RTSP server instance

### RtspServer.kt

**Responsibilities:**
- Implement RTSP protocol
- Manage camera capture using Camera2 API
- Handle multiple client connections
- Stream video data

**RTSP Protocol Implementation:**

The server implements these RTSP methods:
- `OPTIONS`: Lists supported methods
- `DESCRIBE`: Returns SDP (Session Description Protocol)
- `SETUP`: Establishes streaming session
- `PLAY`: Starts streaming
- `TEARDOWN`: Ends session

**Camera2 Integration:**
- Opens camera with specified ID (0=back, 1=front)
- Creates ImageReader for YUV_420_888 format
- Configures capture session with TEMPLATE_PREVIEW
- Processes frames in separate thread

**Network Architecture:**
- ServerSocket listens on configured port (default 8554)
- Each client connection handled in separate thread
- TCP-based RTSP control channel
- Concurrent client support with ConcurrentHashMap

**Important Methods:**
- `openCamera()`: Initializes Camera2 with HandlerThread
- `handleClient()`: Processes RTSP requests from clients
- `processImage()`: Converts camera frames to byte arrays
- `startStreamingToClient()`: Manages frame delivery (simplified)

## Configuration Options

### Video Quality Settings

| Quality | Resolution | Use Case |
|---------|-----------|----------|
| LOW | 640x480 | Low bandwidth, older devices |
| MEDIUM | 1280x720 | Balanced quality/performance |
| HIGH | 1920x1080 | High quality, modern devices |

### Port Configuration
- Default: 8554 (standard RTSP port)
- Range: 1024-65535
- User configurable via UI

### Camera Selection
- Back camera (default): ID "0"
- Front camera: ID "1"
- Switchable during configuration

## Permissions Required

### Critical Permissions
- `CAMERA`: Required for video capture
- `FOREGROUND_SERVICE`: Required for background operation
- `WAKE_LOCK`: Prevents device sleep

### Optional Permissions
- `POST_NOTIFICATIONS`: Required on API 33+ for notification
- `FOREGROUND_SERVICE_CAMERA`: Specifies service type on API 34+

## Threading Model

### Main Thread
- UI operations
- Service lifecycle management
- CameraX lifecycle binding

### Camera Thread
- `HandlerThread` named "CameraThread"
- Camera2 callbacks
- Image processing
- Frame capture

### Network Threads
- ServerSocket accept loop
- One thread per client connection
- Streaming threads for active clients

## Data Flow

1. **Capture**: Camera2 → ImageReader → YUV_420_888 frame
2. **Process**: Frame → byte array conversion
3. **Store**: Latest frame cached in memory
4. **Stream**: Frame → RTSP client (simplified in current implementation)

## Future Enhancements

### Priority 1 - Core Functionality
- [ ] Integrate H.264 hardware encoder (MediaCodec)
- [ ] Implement proper RTP packetization (RFC 3984)
- [ ] Add NAL unit fragmentation for H.264
- [ ] Implement RTCP for feedback

### Priority 2 - Reliability
- [ ] Add proper error handling and recovery
- [ ] Implement connection timeout handling
- [ ] Add automatic reconnection logic
- [ ] Improve frame synchronization

### Priority 3 - Features
- [ ] Audio streaming support
- [ ] Multiple resolution options
- [ ] Bitrate control
- [ ] Frame rate configuration
- [ ] Recording capability

### Priority 4 - Security
- [ ] RTSP authentication (Basic/Digest)
- [ ] RTSPS (RTSP over TLS)
- [ ] IP whitelist/blacklist
- [ ] Password protection

## Testing Strategy

### Unit Testing
- Test RTSP protocol parsing
- Test SDP generation
- Test camera configuration

### Integration Testing
- Test service lifecycle
- Test client connection/disconnection
- Test configuration changes

### Manual Testing
- Test with VLC Media Player
- Test with FFmpeg/FFplay
- Test 24-hour continuous operation
- Test network interruption recovery
- Test on multiple Android versions (API 23-34)

## Performance Considerations

### Memory
- Single frame buffer (reduces memory usage)
- Client map with weak references
- Timely image closure to prevent leaks

### Battery
- Wake lock only during streaming
- Efficient camera usage
- Minimize CPU usage in idle state

### Network
- TCP for RTSP control (reliable)
- Frame rate control to prevent network congestion
- Automatic quality adjustment (future)

## Debugging

### Enable Logging
All components use Android Log with consistent tags:
- `MainActivity`: UI and lifecycle events
- `RtspService`: Service lifecycle
- `RtspServer`: Protocol and streaming events

### Common Issues

**Camera won't open:**
- Check permission is granted
- Verify camera ID is valid
- Check if another app is using camera

**Client can't connect:**
- Verify IP address is correct
- Check firewall settings
- Ensure port is not blocked
- Confirm both devices on same network

**Stream stutters:**
- Reduce quality setting
- Check network bandwidth
- Verify device performance

## Code Style

### Kotlin Conventions
- Use explicit types for public APIs
- Prefer `val` over `var`
- Use extension functions where appropriate
- Null safety with `?.` and `?:`

### Resource Management
- Always close camera resources
- Release wake locks in onDestroy
- Close sockets in finally blocks
- Shutdown executor services

### Error Handling
- Log all exceptions with context
- Graceful degradation
- User-friendly error messages
- Recovery when possible

## Dependencies

### Core Android
- AndroidX Core KTX 1.12.0
- AppCompat 1.6.1
- Material Components 1.11.0

### Camera
- CameraX Core 1.3.1
- CameraX Camera2 1.3.1
- CameraX Lifecycle 1.3.1
- CameraX View 1.3.1

### Coroutines
- Kotlinx Coroutines Android 1.7.3

### Lifecycle
- Lifecycle Runtime KTX 2.7.0
- Lifecycle Service 2.7.0

## Version Compatibility

### Minimum Version (API 23 - Android 6.0)
- Basic RTSP functionality
- Camera2 API support
- Foreground service support

### Target Version (API 34 - Android 14)
- Full feature support
- Camera service type
- Enhanced notifications
- Improved background restrictions

### Tested Versions
- Should be tested on:
  - API 23 (Android 6.0) - Galaxy S6 era
  - API 28 (Android 9.0) - Foreground service changes
  - API 29 (Android 10) - Scoped storage
  - API 31 (Android 12) - Permission updates
  - API 33 (Android 13) - Notification permissions
  - API 34 (Android 14) - Service types

## Build Configuration

### Gradle
- Gradle 8.0
- Android Gradle Plugin 7.4.2
- Kotlin 1.9.20

### Compile Options
- Source compatibility: Java 8
- Target compatibility: Java 8
- Kotlin JVM target: 1.8

### Build Types
- Debug: Full debugging, no obfuscation
- Release: ProGuard rules applied, optimized

## Deployment

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

### Installation
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Maintenance

### Regular Updates
- Keep dependencies updated
- Monitor Android API changes
- Update target SDK annually
- Review security advisories

### Monitoring
- Check crash reports
- Monitor battery usage
- Track network usage
- User feedback

This implementation provides a solid foundation for an RTSP streaming server on Android with room for enhancements and optimizations.
