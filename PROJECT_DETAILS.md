# Project Details: AboutMe

## Overview
Personal portfolio showcase built with Compose Multiplatform (CMP) and Kotlin Multiplatform (KMP). Targets Android, iOS, Desktop (JVM), and Web (WasmJS/JS).

## Tech Stack
- **UI Framework**: Compose Multiplatform
- **Language**: Kotlin Multiplatform
- **DI**: Koin
- **Storage**: KStore
- **Network**: Ktor
- **Images**: Coil / Sketch
- **Config**: BuildKonfig
- **Backend/Analytics**: Supabase (Postgrest-kt)

## Project Structure

### Root
- `shared/`: Shared KMP UI and business logic module.
- `androidApp/`: Android application entry-point module.
- `desktopApp/`: Desktop (JVM) application entry-point module.
- `webApp/`: Web (WasmJS/JS) application entry-point module.
- `iosApp/`: Xcode project for iOS target.
- `gradle/`: Gradle wrapper and configuration.
- `kotlin-js-store/`: JS-specific storage implementation.
- `secret.properties`: Supabase credentials (ignored by git).
- `libs.versions.toml`: Dependency version catalog.

### shared/src
- `commonMain/`: 90% of logic. Contains ViewModels, Repositories, and shared UI.
    - `composeResources/`: Shared assets (drawables, fonts, values).
- `androidMain/`: Android-specific `actual` API implementations.
- `iosMain/`: iOS-specific `actual` API implementations and `MainViewController`.
- `jvmMain/`: Desktop-specific `actual` API implementations.
- `wasmJsMain/`: Web (Wasm) specific `actual` implementations.
- `jsMain/`: Web (JS) specific `actual` implementations.
- `webMain/`: Web shared `actual` implementations (`Dispatcher.web.kt`).

## Key Architecture
- **Clean Architecture**: Heavy emphasis on `commonMain` for business logic.
- **Platform Abstraction**: Platform-specific code handled via `expect`/`actual` or DI modules in platform source sets.
