# CafeScan

CafeScan is a cross-platform app for managing a cafe’s product catalog, inventory, and sales. It lets staff create products, adjust stock and prices, generate QR codes, scan items into a sale, and review sales summaries. Product, inventory, and sale data is stored locally first and synchronized with Firebase Firestore when available, so remote failures do not discard the local result.

## Project Status

This repository is currently an **MVP (Minimum Viable Product)** demonstrating a Kotlin Multiplatform architecture with offline-first capabilities and cloud synchronization.

### Future Roadmap
- [ ] Multi-user and role-based authentication
- [ ] Advanced sales analytics and reporting exports
- [ ] Firebase Crashlytics and Analytics integration for crash reporting and telemetry

## Technology Stack

| Area | Technologies | Description |
| --- | --- | --- |
| Language and platforms | Kotlin 2.4.21, Kotlin Multiplatform | Shares application logic across Android and iOS. Android has a minimum SDK of 24. A Desktop/JVM app module exists but is not currently included in `settings.gradle.kts`. |
| User interface | Compose Multiplatform 1.12.2, Material 3 | Builds the shared, declarative application UI. |
| Architecture and dependency injection | ViewModels, use cases, repositories, Koin 4.2.2 | Separates presentation, business rules, data access, and dependency wiring. |
| Local and cloud data | SQLDelight 2.4.1, GitLive Firebase SDK 2.8.0, Cloud Firestore | Persists data in a local SQLite database and provides remote product, inventory, and sale data. |
| Networking and asynchronous work | Ktor 3.6.1, Kotlinx Serialization 1.13.0, Kotlin Coroutines 1.11.0 | Configures an HTTP client with JSON support and provides coroutine/Flow-based asynchronous operations. |
| QR codes | QRKit 3.1.3, CameraK QR scanner 1.2 | Generates product QR codes and scans them with the camera. |
| Build and tests | Gradle Kotlin DSL, Gradle version catalog, Kotlin Test | Manages platform builds, dependency versions, and shared tests. |

## Architecture
![Architecture Diagram](./docs/Architecture.png)

## Sequence Diagrams

### Create Product
![Create Product](docs/diagram01.png)

### Load and Adjust Stock
![Load and Adjust Stock](docs/diagram02.png)

### Scan Products and Checkout
![Scan Products and Checkout](docs/diagram03.png)

## Project Structure

* [/app/shared](./app/shared/src) is for Compose Multiplatform UI code shared across target applications.
  - [commonMain](./app/shared/src/commonMain/kotlin) is for UI code common to all targets.
* [/sharedLogic](./sharedLogic/src) is for shared data, domain models, database, network, and business logic.
* [/app/androidApp](./app/androidApp) contains the Android application entry point.
* [/app/iosApp](./app/iosApp) contains the iOS Xcode application project.
* [/app/desktopApp](./app/desktopApp) contains the Desktop (JVM) application module; it is not currently included in `settings.gradle.kts`.

### Build and Run Android Application

To build and run the development version of the Android app:
- on macOS/Linux
  ```shell
  ./gradlew :app:androidApp:assembleDebug
  ```
- on Windows
  ```shell
  .\gradlew.bat :app:androidApp:assembleDebug
  ```

### Build and Run iOS Application

To build and run the development version of the iOS app, use the run configuration from the run widget
in your IDE’s toolbar or open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…