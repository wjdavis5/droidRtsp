# DroidRtsp UI Screenshots and Mockups

## Main Screen - Server Stopped

```
╔═══════════════════════════════════════╗
║  DroidRtsp                      ⋮     ║
╠═══════════════════════════════════════╣
║                                       ║
║  ┌─────────────────────────────────┐ ║
║  │                                 │ ║
║  │      [Camera Preview Area]      │ ║
║  │                                 │ ║
║  │         (4:3 ratio)             │ ║
║  │                                 │ ║
║  └─────────────────────────────────┘ ║
║                                       ║
║  ╔═══════════════════════════════╗   ║
║  ║     Server Status Card        ║   ║
║  ╠═══════════════════════════════╣   ║
║  ║ Status: Stopped               ║   ║
║  ║ IP Address: N/A               ║   ║
║  ║ RTSP URL: N/A                 ║   ║
║  ╚═══════════════════════════════╝   ║
║                                       ║
║  ╔═══════════════════════════════╗   ║
║  ║   Configuration Card          ║   ║
║  ╠═══════════════════════════════╣   ║
║  ║ Server Port                   ║   ║
║  ║ ┌───────────────────────────┐ ║   ║
║  ║ │ 8554                      │ ║   ║
║  ║ └───────────────────────────┘ ║   ║
║  ║                               ║   ║
║  ║ Camera                        ║   ║
║  ║  ⚫ Back Camera  ⚪ Front Camera║   ║
║  ║                               ║   ║
║  ║ Video Quality                 ║   ║
║  ║ ┌───────────────────────────┐ ║   ║
║  ║ │ Medium (720p)         ▼   │ ║   ║
║  ║ └───────────────────────────┘ ║   ║
║  ╚═══════════════════════════════╝   ║
║                                       ║
║  ┌─────────────────────────────────┐ ║
║  │      START SERVER               │ ║
║  └─────────────────────────────────┘ ║
║                                       ║
╚═══════════════════════════════════════╝
```

## Main Screen - Server Running

```
╔═══════════════════════════════════════╗
║  DroidRtsp                      ⋮     ║
╠═══════════════════════════════════════╣
║                                       ║
║  ┌─────────────────────────────────┐ ║
║  │   ╔═╗                           │ ║
║  │   ╚═╝ [Live Camera Preview]     │ ║
║  │                                 │ ║
║  │         (streaming)             │ ║
║  │                                 │ ║
║  └─────────────────────────────────┘ ║
║                                       ║
║  ╔═══════════════════════════════╗   ║
║  ║     Server Status Card        ║   ║
║  ╠═══════════════════════════════╣   ║
║  ║ Status: ● Running             ║   ║
║  ║ IP Address: 192.168.1.100     ║   ║
║  ║ RTSP URL:                     ║   ║
║  ║   rtsp://192.168.1.100:8554/  ║   ║
║  ║   live                        ║   ║
║  ╚═══════════════════════════════╝   ║
║                                       ║
║  ╔═══════════════════════════════╗   ║
║  ║   Configuration Card          ║   ║
║  ╠═══════════════════════════════╣   ║
║  ║ Server Port                   ║   ║
║  ║ ┌───────────────────────────┐ ║   ║
║  ║ │ 8554                      │ ║   ║  (disabled)
║  ║ └───────────────────────────┘ ║   ║
║  ║                               ║   ║
║  ║ Camera                        ║   ║
║  ║  ⚫ Back Camera  ⚪ Front Camera║   ║  (disabled)
║  ║                               ║   ║
║  ║ Video Quality                 ║   ║
║  ║ ┌───────────────────────────┐ ║   ║
║  ║ │ Medium (720p)         ▼   │ ║   ║  (disabled)
║  ║ └───────────────────────────┘ ║   ║
║  ╚═══════════════════════════════╝   ║
║                                       ║
║  ┌─────────────────────────────────┐ ║
║  │      STOP SERVER                │ ║
║  └─────────────────────────────────┘ ║
║                                       ║
╚═══════════════════════════════════════╝
```

## Notification - Server Running

```
╔═══════════════════════════════════════╗
║  Notifications                    ⋮   ║
╠═══════════════════════════════════════╣
║                                       ║
║  ┌─────────────────────────────────┐ ║
║  │ 📹 DroidRtsp              now    │ ║
║  │ RTSP Server Running              │ ║
║  │ Streaming video on port 8554     │ ║
║  │                            Tap > │ ║
║  └─────────────────────────────────┘ ║
║                                       ║
╚═══════════════════════════════════════╝
```

## Permission Request Dialog

```
╔═══════════════════════════════════════╗
║                                       ║
║  ╔═══════════════════════════════╗   ║
║  ║ Allow DroidRtsp to access    ║   ║
║  ║ this device's camera?         ║   ║
║  ║                               ║   ║
║  ║ This app needs camera access  ║   ║
║  ║ to stream video.              ║   ║
║  ║                               ║   ║
║  ║  ┌─────────────────────────┐ ║   ║
║  ║  │       DENY              │ ║   ║
║  ║  └─────────────────────────┘ ║   ║
║  ║  ┌─────────────────────────┐ ║   ║
║  ║  │       ALLOW             │ ║   ║
║  ║  └─────────────────────────┘ ║   ║
║  ╚═══════════════════════════════╝   ║
║                                       ║
╚═══════════════════════════════════════╝
```

## Quality Selection Dropdown

```
╔═══════════════════════════════════════╗
║  Video Quality                        ║
╠═══════════════════════════════════════╣
║  ┌─────────────────────────────────┐ ║
║  │ Low (480p)                      │ ║
║  ├─────────────────────────────────┤ ║
║  │ ✓ Medium (720p)                 │ ║
║  ├─────────────────────────────────┤ ║
║  │ High (1080p)                    │ ║
║  └─────────────────────────────────┘ ║
╚═══════════════════════════════════════╝
```

## Error State - No Permission

```
╔═══════════════════════════════════════╗
║  DroidRtsp                      ⋮     ║
╠═══════════════════════════════════════╣
║                                       ║
║  ┌─────────────────────────────────┐ ║
║  │         ⚠                       │ ║
║  │                                 │ ║
║  │  Camera Permission Required     │ ║
║  │                                 │ ║
║  └─────────────────────────────────┘ ║
║                                       ║
║  ╔═══════════════════════════════╗   ║
║  ║ This app requires camera      ║   ║
║  ║ permission to stream video.   ║   ║
║  ║                               ║   ║
║  ║ ┌───────────────────────────┐ ║   ║
║  ║ │  Grant Permission         │ ║   ║
║  ║ └───────────────────────────┘ ║   ║
║  ╚═══════════════════════════════╝   ║
║                                       ║
╚═══════════════════════════════════════╝
```

## Screen States

### 1. Initial State (First Launch)
- Camera preview shows "waiting for permission"
- Status card shows "Stopped"
- Configuration enabled
- "Start Server" button visible
- Permission dialog appears automatically

### 2. Ready State (Permission Granted)
- Camera preview active showing live feed
- Status card shows "Stopped" with device IP
- Configuration enabled with default values
- "Start Server" button enabled

### 3. Running State (Server Active)
- Camera preview continues
- Status card shows "Running" with green indicator
- Full RTSP URL displayed and selectable
- Configuration disabled (grayed out)
- "Stop Server" button visible
- Persistent notification in status bar

### 4. Background State (App Minimized)
- Foreground service continues
- Notification remains visible
- Camera continues streaming
- Wake lock prevents sleep

## Color Scheme

### Light Theme (Default)
- **Primary**: Purple 500 (#6200EE)
- **Primary Variant**: Purple 700 (#3700B3)
- **Secondary**: Teal 200 (#03DAC5)
- **Background**: White (#FFFFFF)
- **Surface**: White (#FFFFFF)
- **Error**: Red 500 (#F44336)

### Status Indicators
- **Running**: Green (#4CAF50)
- **Stopped**: Gray (#9E9E9E)
- **Error**: Red (#F44336)

## Typography

- **Title**: 20sp, Bold
- **Status**: 18sp, Bold
- **Body**: 14sp, Regular
- **URL**: 14sp, Monospace
- **Button**: 16sp, Bold

## UI Components

### Material Design Components Used
- `MaterialButton` for actions
- `MaterialCardView` for information cards
- `TextInputLayout` with outlined style for port input
- `RadioGroup` for camera selection
- `Spinner` for quality selection
- `PreviewView` (CameraX) for camera feed
- `ConstraintLayout` for responsive layout
- `ScrollView` for small screen support

## Accessibility

- All interactive elements have minimum 48dp touch targets
- Content descriptions for screen readers
- High contrast text
- Selectable URL text for easy copying
- Clear error messages
- Logical tab order

## Responsive Design

### Portrait Mode (Default)
- Full width components
- Scrollable for small screens
- Camera preview maintains 4:3 aspect ratio

### Landscape Mode
- Side-by-side layout could be implemented
- Camera preview on left
- Controls on right

### Different Screen Sizes
- **Small phones (< 5")**: Scrollable, compact spacing
- **Medium phones (5-6")**: Default layout
- **Large phones (> 6")**: Extra padding, larger preview
- **Tablets**: Could use multi-pane layout

## User Interaction Flow

```
App Launch
    │
    ↓
Request Permissions ──→ Denied ──→ Show Error
    │                              ↑
    Granted                        │
    ↓                              │
Show Main UI                       │
    │                              │
    ├─→ Configure Settings         │
    │   (Port, Camera, Quality)    │
    │                              │
    ↓                              │
Tap "Start Server" ────→ Error ───┘
    │                  (No Permission)
    Success
    ↓
Server Running
    │
    ├─→ Shows URL
    ├─→ Disables Config
    ├─→ Changes Button to "Stop"
    ├─→ Shows Notification
    │
    ↓
User Can:
    ├─→ Minimize App (Server continues)
    ├─→ Copy URL
    └─→ Stop Server
        │
        ↓
    Back to Ready State
```

## Animation & Transitions

- Smooth button state changes
- Fade in/out for status updates
- Material motion for dialogs
- Progress indicators during camera initialization

This UI design provides a clean, intuitive interface focused on ease of use while showing all necessary information for RTSP streaming.
