# DroidRtsp Architecture Diagram

## System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         Android Device                          │
│                                                                 │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │                    DroidRtsp Application                   │ │
│  │                                                            │ │
│  │  ┌──────────────────────────────────────────────────────┐ │ │
│  │  │              MainActivity (UI Layer)                  │ │ │
│  │  │  • Camera Preview (CameraX)                          │ │ │
│  │  │  • Configuration UI                                   │ │ │
│  │  │  • Permission Management                              │ │ │
│  │  │  • Server Control                                     │ │ │
│  │  └────────────────┬─────────────────────────────────────┘ │ │
│  │                   │ Start/Stop Service                     │ │
│  │                   ↓                                        │ │
│  │  ┌──────────────────────────────────────────────────────┐ │ │
│  │  │          RtspService (Service Layer)                  │ │ │
│  │  │  • Foreground Service                                 │ │ │
│  │  │  • Notification Management                            │ │ │
│  │  │  • Wake Lock Management                               │ │ │
│  │  └────────────────┬─────────────────────────────────────┘ │ │
│  │                   │ Manages                                │ │
│  │                   ↓                                        │ │
│  │  ┌──────────────────────────────────────────────────────┐ │ │
│  │  │          RtspServer (Protocol Layer)                  │ │ │
│  │  │  ┌─────────────────────────────────────────────────┐ │ │ │
│  │  │  │         Network (TCP Socket Server)             │ │ │ │
│  │  │  │  • Listen on port 8554                          │ │ │ │
│  │  │  │  • Accept client connections                    │ │ │ │
│  │  │  │  • Handle RTSP protocol                         │ │ │ │
│  │  │  └──────────┬──────────────────────────────────────┘ │ │ │
│  │  │             │                                          │ │ │
│  │  │  ┌──────────┴──────────────────────────────────────┐ │ │ │
│  │  │  │         Camera (Camera2 API)                     │ │ │ │
│  │  │  │  • Open camera device                            │ │ │ │
│  │  │  │  • Configure capture session                     │ │ │ │
│  │  │  │  • Capture YUV frames                            │ │ │ │
│  │  │  │  • Process image data                            │ │ │ │
│  │  │  └──────────────────────────────────────────────────┘ │ │ │
│  │  └──────────────────────────────────────────────────────┘ │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ RTSP Stream (TCP)
                              │ rtsp://IP:8554/live
                              ↓
                   ┌──────────────────────┐
                   │   RTSP Client        │
                   │  • VLC Player        │
                   │  • FFmpeg/FFplay     │
                   │  • GStreamer         │
                   │  • Custom Client     │
                   └──────────────────────┘
```

## Component Communication Flow

### Startup Sequence

```
User                MainActivity         RtspService          RtspServer
 |                       |                    |                   |
 |--[Tap Start]--------->|                    |                   |
 |                       |--[Start Service]-->|                   |
 |                       |                    |--[Create Server]->|
 |                       |                    |                   |--[Open Camera]
 |                       |                    |                   |--[Start Socket]
 |                       |                    |<--[Ready]---------|
 |                       |<--[Running]--------|                   |
 |<--[Show URL]----------|                    |                   |
 |                       |                    |                   |
```

### Client Connection Flow

```
Client              RtspServer           Camera2
  |                     |                   |
  |--[TCP Connect]----->|                   |
  |                     |                   |
  |--[OPTIONS]--------->|                   |
  |<--[200 OK]----------|                   |
  |                     |                   |
  |--[DESCRIBE]-------->|                   |
  |<--[SDP]-------------|                   |
  |                     |                   |
  |--[SETUP]----------->|                   |
  |<--[200 OK]----------|                   |
  |                     |                   |
  |--[PLAY]------------>|                   |
  |<--[200 OK]----------|                   |
  |                     |--[Start Capture]->|
  |                     |<--[Frames]--------|
  |<--[Stream Data]-----|                   |
  |<--[Stream Data]-----|                   |
  |       ...           |       ...         |
  |--[TEARDOWN]-------->|                   |
  |<--[200 OK]----------|                   |
  |--[TCP Close]------->|                   |
```

## Data Flow

### Camera Capture to Client Stream

```
┌─────────────┐       ┌──────────────┐       ┌─────────────┐
│   Camera    │       │  ImageReader │       │   Buffer    │
│   Hardware  │──────>│  (YUV_420)   │──────>│  (Memory)   │
└─────────────┘       └──────────────┘       └─────────────┘
                                                     │
                                                     ↓
                                              ┌─────────────┐
                                              │   Process   │
                                              │   to Bytes  │
                                              └─────────────┘
                                                     │
                                                     ↓
                                              ┌─────────────┐
                                              │   Latest    │
                                              │   Frame     │
                                              └─────────────┘
                                                     │
                                   ┌─────────────────┴─────────────────┐
                                   │                                   │
                                   ↓                                   ↓
                            ┌──────────┐                        ┌──────────┐
                            │ Client 1 │                        │ Client 2 │
                            │  Stream  │                        │  Stream  │
                            └──────────┘                        └──────────┘
```

## Threading Model

```
┌────────────────────────────────────────────────────────────────┐
│                          Main Thread                            │
│  • UI Updates                                                   │
│  • Activity Lifecycle                                           │
│  • Service Start/Stop                                           │
└────────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────────┐
│                       Camera Thread                             │
│  • HandlerThread("CameraThread")                                │
│  • Camera2 Callbacks                                            │
│  • Image Processing                                             │
│  • Frame Capture                                                │
└────────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────────┐
│                      Server Accept Thread                       │
│  • ServerSocket.accept() loop                                   │
│  • Create new thread per client                                 │
└────────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────────┐
│                     Client Handler Threads                      │
│  • Thread 1: Client 1 RTSP commands                             │
│  • Thread 2: Client 2 RTSP commands                             │
│  • Thread N: Client N RTSP commands                             │
└────────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────────┐
│                    Streaming Threads                            │
│  • Thread 1: Stream to Client 1                                 │
│  • Thread 2: Stream to Client 2                                 │
│  • Thread N: Stream to Client N                                 │
└────────────────────────────────────────────────────────────────┘
```

## State Diagram

### Service States

```
┌─────────┐
│ Stopped │
└────┬────┘
     │
     │ startService(ACTION_START)
     ↓
┌─────────┐     ┌──────────────┐
│Starting │────>│  Foreground  │
└─────────┘     │   Service    │
                │   Running    │
                └──────┬───────┘
                       │
                       │ startService(ACTION_STOP)
                       ↓
                ┌──────────┐
                │ Stopping │
                └────┬─────┘
                     │
                     ↓
                ┌─────────┐
                │ Stopped │
                └─────────┘
```

### Client Connection States

```
┌──────────────┐
│ Disconnected │
└──────┬───────┘
       │
       │ TCP Connect
       ↓
┌──────────────┐     OPTIONS
│  Connected   │────────────┐
└──────┬───────┘            │
       │                    ↓
       │ DESCRIBE     ┌──────────┐
       │─────────────>│  Ready   │
       │              └────┬─────┘
       │                   │
       │ SETUP             │
       │<──────────────────┘
       ↓
┌──────────────┐
│  Configured  │
└──────┬───────┘
       │
       │ PLAY
       ↓
┌──────────────┐
│  Streaming   │
└──────┬───────┘
       │
       │ TEARDOWN
       ↓
┌──────────────┐
│ Disconnected │
└──────────────┘
```

## Permission Flow

```
App Start
   │
   ↓
Check Camera Permission ──┐
   │                      │
   Yes                    No
   │                      │
   ↓                      ↓
Start Camera       Request Permission
   │                      │
   │                  ┌───┴────┐
   │               Granted   Denied
   │                  │         │
   │                  ↓         ↓
   │              Start     Show Error
   │              Camera       │
   │                  │         │
   └──────────────────┴─────────┘
                      │
                      ↓
              Ready to Stream
```

## Network Architecture

```
┌────────────────────────────────────────────────┐
│              Android Device (Server)           │
│                                                │
│  IP: 192.168.1.100                             │
│  Port: 8554                                    │
│                                                │
│  ┌──────────────────────────────────────────┐ │
│  │         RTSP Server (TCP)                │ │
│  │  • Control Channel                       │ │
│  │  • Command/Response                      │ │
│  └──────────────────────────────────────────┘ │
└────────────────────────────────────────────────┘
                     │
                     │ TCP Socket
                     │ (RTSP Protocol)
                     │
      ┌──────────────┼──────────────┐
      │              │              │
      ↓              ↓              ↓
┌──────────┐   ┌──────────┐   ┌──────────┐
│ Client 1 │   │ Client 2 │   │ Client N │
│   VLC    │   │  FFplay  │   │  Custom  │
└──────────┘   └──────────┘   └──────────┘
```

## Resource Management

```
┌──────────────────────────────────────────────┐
│           Application Lifecycle              │
│                                              │
│  onCreate                                    │
│     │                                        │
│     ├─> Create CameraExecutor                │
│     ├─> Setup UI                             │
│     └─> Request Permissions                  │
│                                              │
│  onResume                                    │
│     │                                        │
│     └─> Update Camera Preview                │
│                                              │
│  onPause                                     │
│     │                                        │
│     └─> (Camera continues via Service)       │
│                                              │
│  onDestroy                                   │
│     │                                        │
│     ├─> Shutdown CameraExecutor              │
│     └─> Service continues if running         │
│                                              │
└──────────────────────────────────────────────┘

┌──────────────────────────────────────────────┐
│             Service Lifecycle                │
│                                              │
│  onCreate                                    │
│     │                                        │
│     ├─> Create Notification Channel          │
│     └─> Acquire Wake Lock                    │
│                                              │
│  onStartCommand(ACTION_START)                │
│     │                                        │
│     ├─> Start Foreground                     │
│     ├─> Open Camera                          │
│     └─> Start RTSP Server                    │
│                                              │
│  onStartCommand(ACTION_STOP)                 │
│     │                                        │
│     ├─> Stop RTSP Server                     │
│     ├─> Close Camera                         │
│     └─> Stop Self                            │
│                                              │
│  onDestroy                                   │
│     │                                        │
│     ├─> Release Wake Lock                    │
│     └─> Cleanup Resources                    │
│                                              │
└──────────────────────────────────────────────┘
```

This architecture provides a clean separation of concerns with well-defined responsibilities for each component.
