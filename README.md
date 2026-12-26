# Java, Kotlin, and Android

A Compose Multiplatform reader that teaches Java, Kotlin, and Android from beginner to advanced. Lessons are data: each one has a track, a level, and a list of blocks (paragraphs, code, and API entries with a definition, signature, and example).

This copy was prepared for Tejaswini Tikariha.

## What you can do in the reader

- Open the front page, the table of contents, or a lesson
- Search titles and lesson text
- Mark lessons read and keep that progress on this machine
- Switch light and dark themes
- Use a wide window with a contents column, or a narrow window with the Menu button

## Requirements

- JDK 17 or newer (JDK 21 is fine)
- A desktop Linux, macOS, or Windows machine for the desktop target
- For the web target, a browser with WebAssembly GC support

The Gradle wrapper downloads Gradle on the first run. The first build also downloads the Kotlin and Compose dependencies.

## Run the desktop reader

From this directory:

```bash
./gradlew :composeApp:run
```

The window title is `Java, Kotlin, and Android`.

## Run the web reader

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

Gradle prints a local address, usually `http://localhost:8080`.

To produce a static web build:

```bash
./gradlew :composeApp:wasmJsBrowserDistribution
```

The output is under `composeApp/build/dist/wasmJs/productionExecutable`.

## Project layout

- `composeApp/src/commonMain/kotlin/book/content` — lesson text
- `composeApp/src/commonMain/kotlin/book/ui` — the reader
- `composeApp/src/commonMain/kotlin/book/model` — book, lesson, and search types
- `composeApp/src/desktopMain` — desktop window and progress file
- `composeApp/src/wasmJsMain` — web entry point and browser storage

Progress on desktop is stored in `~/.java-kotlin-android-book.properties`. Progress in the browser is stored in local storage.

## Scope of the catalogs

The Java, Kotlin, and Android reference chapters are selected catalogs of APIs a learner actually meets, including older forms that still appear in existing code. They are not a complete listing of the JDK, the Kotlin standard library, or the Android SDK. Each reference page says this.

## Android

This project targets desktop and web so it can be built and read without an emulator. The Android chapters still teach project structure, Activities, Compose, and the older platform APIs. An Android application module is not included, because this machine does not have the Android SDK.
