# Architecture

How WiFiAnalyzer is built: its parts, how they connect, and which code runs on which thread.
Source paths are relative to `app/src/main/kotlin/com/vrem/wifianalyzer/`.

## Overview

WiFiAnalyzer is a single Android app module with one activity, `MainActivity`. Its UI is Jetpack Compose.
The code is split into layers. A lower layer never uses a higher one, and packages never depend on each other in a circle (`PackageCycleTest`).

```mermaid
flowchart
    Root["MainActivity, MainContext"] --> Navigation["Navigation"]
    Navigation --> Features["Features"]
    Features --> Services["Services"]
    Services --> Model["Wi-Fi model"]
    Model --> UI["Shared UI"]
```

Each arrow means "uses".

| Layer | Packages | What it does |
|---|---|---|
| Shared UI | `ui` | Theme, colours, spacing and shared components. Uses no other app package. |
| Wi-Fi model | `wifi.band`, `wifi.model`, `wifi.detail` | Bands, channels and access point data, and how an access point is shown. |
| Services | `settings`, `wifi.scanner`, `wifi.manager`, `wifi.predicate`, `permission` | Stored settings, Wi-Fi scans, Wi-Fi on and off, filter rules, location permission. |
| Features | `wifi.accesspoint`, `wifi.channelrating`, `wifi.channelgraph`, `wifi.timegraph`, `wifi.graphutils`, `wifi.channelavailable`, `wifi.status`, `wifi.info`, `wifi.filter`, `vendor`, `export`, `about` | One package per screen or feature. |
| Navigation | `navigation` | The frame around every screen, the menus, and switching screens. |
| Root | `MainActivity`, `MainContext` | Starts the app and holds the shared services. |

`MainContext` is a single shared object that creates the services once and hands them to the rest of the app.
Small helpers that are not specific to this app live in `com.vrem.util`.

## Startup and lifecycle

`MainActivity.onCreate`:

1. `MainContext.initialize` creates the shared services: settings, scanner, navigation, filter, option menu and messages.
2. The theme is applied, and the activity starts listening for settings changes.
3. The last selected tab is opened.
4. `setContent` draws the frame.

While the app runs:

| Event | What happens |
|---|---|
| `onStart` | No location permission: the permission dialog opens. |
| `onResume` | Permission granted: the scan loop starts. Otherwise it stays paused. |
| `onPause` | The scan loop pauses and stops listening for scan results. |
| `onStop` | The scan loop stops. Wi-Fi is turned off if the "Wi-Fi off on exit" setting is on. |

## How a screen is connected

The app keeps the current screen as one value, `NavigationMenuController.navigationMenu()`.
Tapping a menu item changes that value, and Compose redraws the frame with the new screen.

Every screen has three parts:

- **Route**: gets the screen's ViewModel, passes its state to the Screen, and asks for a scan when the app returns to the foreground.
- **ViewModel**: turns scan results and settings into the state the screen shows.
- **Screen**: draws the state it is given and reports taps through callbacks.

`ScreenHost` creates a screen's ViewModel when the screen opens and clears it when the screen closes.
ViewModels get their services from `MainContext` through default constructor values, so `viewModel()` needs no factory.

```mermaid
flowchart
    Menu["NavigationMenuController"] --> Activity["MainActivity.setContent"]
    Activity --> Frame["AppFrame"]
    Frame --> Host["ScreenHost"]
    Host --> Route["NavigationMenu.route"]
    Route -->|"viewModel()"| ViewModel["AccessPointsViewModel"]
    Route -->|"state and callbacks"| Screen["AccessPointsScreen"]
    Scanner["ScannerService.wiFiData()"] --> ViewModel
    Scanner --> Activity
    Context["MainContext"] -.->|"default constructor values"| ViewModel
```

## Frame and dialogs

`AppFrame` draws everything around the screen:

- **Toolbar**: the screen title and the option icons (Wi-Fi band, scan Play/Pause, filter). `OptionMenu` decides which icons the current screen shows.
- **Drawer**: every menu entry. It opens from the toolbar's menu button.
- **Bottom bar**: the four main tabs. It is hidden on other screens.
- **Status header and warning**: the current connection, and warnings such as Wi-Fi or location off. Shown on screens with `wiFiStatusVisible`.
- **Message**: a short message at the bottom, sent through `MessageRequest`.

Dialogs are open while a `visible()` value is true:

- **Filter**: the toolbar's filter icon opens it. Apply saves the filter and Reset clears it; the scan and toolbar refresh when a saved filter value changes. Closing discards unsaved changes.
- **Permission**: opens on start without location permission. Cancel or a denied permission closes the app.

## One scan, step by step

Two things happen independently:

1. Android reports finished scans through a broadcast, and `ScannerCallback` stores them in `Cache`.
2. The scan loop calls `Scanner.update()`, which starts the next scan and publishes what is in the cache.

A screen therefore shows the results that arrived before the latest `update()`.

`wiFiDataPublished()` is `false` until the first `update()` publishes. "No Data" shows only after that.

```mermaid
sequenceDiagram
    participant Loop as PeriodicScan
    participant Scanner
    participant Android as Android Wi-Fi
    participant Receiver as ScanResultsReceiver
    participant Cache
    participant ViewModel
    participant Route

    Android->>Receiver: scan results ready
    Receiver->>Cache: ScannerCallback.onSuccess stores results
    Loop->>Scanner: update()
    Scanner->>Android: startScan()
    Scanner->>Cache: Transformer.transformToWiFiData()
    Scanner->>Scanner: wiFiData() gets the new value
    Scanner-->>ViewModel: new WiFiData
    ViewModel->>ViewModel: build new screen state
    ViewModel-->>Route: new state
    Route->>Route: Compose redraws the Screen
    Loop->>Loop: wait for the scan interval, repeat
```

## Settings

`Settings` reads every value from a copy kept in memory, so reads are instant. Saving updates that copy at once and writes to disk in the background.

When a setting changes, `MainActivity.onSettingsChanged` runs:

- **Theme changed**: the scan stops and the activity restarts, because it is set up once in `onCreate`. The last main tab reopens.
- **Anything else**: the filters reload, "keep screen on" is applied, and a new scan runs.

## What the threads mean

- **Main thread**: the only thread that may change the screen. Long work on it freezes the app.
- **Main thread, after drawing**: waits until the current screen draw finishes, so scan results never arrive mid-draw.
- **Main thread, right away**: runs at once when the caller is already on the main thread (`Dispatchers.Main.immediate`).
- **Caller's thread**: runs at once on whatever thread sent the new value (`Dispatchers.Unconfined`).
- **Disk thread**: background thread for disk work (`Dispatchers.IO`), one settings write at a time.
- **Background thread**: background thread for heavy calculation (`Dispatchers.Default`).

A **coroutine** is work that can pause, for example "wait 5 seconds", without blocking its thread.
The scan loop is a coroutine on the main thread: while it waits, the main thread keeps handling taps and drawing.

## Code that runs on its own

| Trigger | Thread | Code |
|---|---|---|
| Scan loop: scan, wait for the scan interval, repeat | Main thread, after drawing | `PeriodicScan.scanLoop`, `MainContext.initialize` (`coroutineScope`) |
| Android reports new scan results | Main thread | `ScanResultsReceiver.onReceive` |
| `Scanner.update()` publishes new results | Main thread | `Scanner.update` |
| ViewModel rebuilds its screen state from new results | Main thread, right away | `*ViewModel.uiState` (`stateIn`) |
| Option menu updates the scan, filter and band icons | Caller's thread | `OptionMenu` (`stateIn`) |
| Screen redraws when its state changes, only while the app is visible | Main thread | Routes, `MainActivity.setFrameContent` (`collectAsStateWithLifecycle`) |
| App returns to the foreground, so the screen asks for a fresh scan | Main thread | Routes (`LifecycleEventEffect(ON_RESUME)`) |
| Leaving a screen runs its cleanup | Main thread | `ScreenHost`, `GraphRoute` (`DisposableEffect`) |
| Saving a setting | Disk thread, one write at a time | `Repository` (`dataStoreScope`) |
| A setting changed, so the app reloads data or restarts | Main thread | `MainActivity.collectSettingsChanges` |
| Graph points are prepared for drawing | Background thread | `GraphWrapper` (`coroutineScope`) |
