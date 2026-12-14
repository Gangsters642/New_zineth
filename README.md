# ZENITH — Phase 1

**Think. Assist. Automate.**

## 📱 Download the APK

Grab **ZENITH.apk** from the [latest release](../../releases/latest).
Every push to `main` runs the unit tests, builds the APK with GitHub
Actions, and publishes it there automatically. Requires Android 8.0+.

## ✨ v0.2.0 — Cyber UI update

Same app, same package (`com.zenith.assistant`), same features — a
complete future-tech, hacker-level interface:

- Animated matrix-rain + VR perspective-grid background on every screen
- Boot sequence splash (`HACKER MODE: ON`) with progress bar
- Glitch title, HUD rings, blinking `SYS.ONLINE` status pills
- Reactor-style voice orb: tick rings, counter-rotating arcs, orbiting
  particles, state colours (green listening, magenta speaking)
- Waveform equalizer bars on Home, Chat (while listening) and Voice
- Terminal-style chat: neon bubbles, hacker typing loader, starter chips
- Clean grouped Settings: one card per group, API fields expand only in
  API mode, Save pinned at the bottom with clear status feedback
- Animated screen transitions and a glass neon bottom bar

No function was removed or changed: chat, voice recognition, TTS,
mock/API providers and every setting behave exactly as before.
The project also moved to the standard Android Studio layout
(`app/src/main/java/...`) so it builds as-is, locally and in CI.

---

ZENITH is a personal AI assistant Android app. Phase 1 delivers the working
foundation: a futuristic home screen, text chat, a voice conversation screen
(Android speech recognition + text-to-speech), a configurable AI provider
layer with an offline mock mode, and a settings screen.

Phase 1 deliberately does **not** include permanent memory or Android phone
automation. The home screen shows those as clearly labelled placeholders
("NOT ACTIVE YET"), not fake features. Do not start Phase 2 until Phase 1 is
tested and working on a real device/emulator.

---

## 1. Architecture

Clean, layered MVVM. The UI never performs HTTP requests and never talks to
speech engines directly.

```
UI (Compose screens)
  │  state down, events up
ViewModels (StateFlow + coroutines)
  │
Repositories (ChatRepository, SettingsRepository)
  ├── AIProvider interface ── MockAIProvider (offline, no key)
  │                        └─ ApiAIProvider (HTTPS, OpenAI-compatible)
  └── Speech services ────── SpeechRecognitionService (SpeechRecognizer)
                             TextToSpeechService (TextToSpeech)
```

Key decisions:

- **MVVM + StateFlow.** Each screen has a ViewModel exposing one immutable
  `StateFlow<UiState>`. Screens collect it with `collectAsStateWithLifecycle()`.
- **Repository pattern.** `ChatRepository` owns the in-memory conversation and
  routes messages to the currently configured provider.
  `SettingsRepository` persists settings and exposes them as a `StateFlow`, so
  theme/provider/voice changes apply app-wide after saving.
- **AIProvider interface.** `suspend fun generateResponse(messages): Result<String>`.
  `AIProviderFactory` picks `MockAIProvider` or `ApiAIProvider` from settings.
  A future secure backend is one new implementation of this interface.
- **Speech as services.** `SpeechRecognitionService` wraps `SpeechRecognizer`
  and emits a `SharedFlow` of events (ready / partial / result / error).
  `TextToSpeechService` wraps `TextToSpeech`, queues speech requested before
  the engine is ready, applies language + rate from settings, and exposes
  `isSpeaking`. Both are created with the **application context**, so they
  cannot leak an Activity. ViewModels stop listening/speaking in `onCleared()`.
- **Manual dependency injection.** `AppContainer` (created in
  `ZenithApplication`) wires everything and provides ViewModel factories.
  No DI framework in Phase 1: the graph is small and manual wiring keeps every
  dependency visible. `AppContainer` is the single migration point if you
  later adopt Hilt/Koin.
- **No heavy networking dependency.** The API provider uses
  `HttpURLConnection` + `org.json`, both built into Android, behind the
  `AIProvider` interface. Add Retrofit/OkHttp later only if you need them.
- **Settings storage.** `SharedPreferences` via `SettingsRepository`.
  Prototype-only; see "API-key security" below.

### SDK levels

- `minSdk = 26` (Android 8.0). Rationale: covers the overwhelming majority of
  devices still in use, gives stable `SpeechRecognizer`/`TextToSpeech`
  behaviour, adaptive launcher icons, and modern Compose support, without
  legacy compatibility workarounds for very old Android versions.
- `compileSdk = 35`, `targetSdk = 35` (Android 15).

---

## 2. Project structure

```
ZENITH/
├── README.md
├── settings.gradle.kts
├── build.gradle.kts                  (root; plugins only)
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml            (version catalog: all versions in one place)
│   └── wrapper/
│       └── gradle-wrapper.properties (Gradle 8.9)
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/zenith/assistant/
        │   │   ├── MainActivity.kt
        │   │   ├── ZenithApplication.kt
        │   │   ├── di/
        │   │   │   └── AppContainer.kt
        │   │   ├── domain/model/
        │   │   │   ├── ChatMessage.kt
        │   │   │   └── AppSettings.kt
        │   │   ├── data/
        │   │   │   ├── ai/
        │   │   │   │   ├── AIProvider.kt
        │   │   │   │   ├── MockAIProvider.kt
        │   │   │   │   ├── ApiAIProvider.kt
        │   │   │   │   └── AIProviderFactory.kt
        │   │   │   ├── repository/
        │   │   │   │   ├── ChatRepository.kt
        │   │   │   │   └── SettingsRepository.kt
        │   │   │   └── speech/
        │   │   │       ├── SpeechRecognitionService.kt
        │   │   │       └── TextToSpeechService.kt
        │   │   └── ui/
        │   │       ├── theme/        (Color.kt, Type.kt, Theme.kt)
        │   │       ├── components/   (ZenithLogo.kt, VoiceOrb.kt)
        │   │       ├── navigation/   (ZenithNavGraph.kt)
        │   │       ├── home/         (HomeScreen.kt, HomeViewModel.kt)
        │   │       ├── chat/         (ChatScreen.kt, ChatViewModel.kt)
        │   │       ├── voice/        (VoiceScreen.kt, VoiceViewModel.kt)
        │   │       └── settings/     (SettingsScreen.kt, SettingsViewModel.kt)
        │   └── res/
        │       ├── values/           (strings.xml, colors.xml, themes.xml)
        │       ├── drawable/         (ic_launcher_foreground.xml)
        │       └── mipmap-anydpi-v26/ (ic_launcher.xml, ic_launcher_round.xml)
        └── test/java/com/zenith/assistant/
            ├── MockAIProviderTest.kt
            └── AppSettingsTest.kt
```

Package name: `com.zenith.assistant`.

---

## 3. Android Studio setup

Requirements:

- **Android Studio** (a recent stable release that supports Android Gradle
  Plugin 8.7.x; e.g. Ladybug or newer).
- **JDK 17** — use the JDK bundled with Android Studio
  (Settings → Build, Execution, Deployment → Build Tools → Gradle →
  Gradle JDK). Do not point the project at JDK 8/11.
- **Android SDK Platform 35** and **Build-Tools** for API 35, installed via
  SDK Manager.
- A physical device (recommended for microphone/speech testing) running
  Android 8.0+, or an emulator with Google APIs and a working microphone.
  Note: speech recognition quality/availability depends on the speech service
  installed on the device; some emulators have none, in which case the app
  shows its "not available" state and text chat still works.

Open the project:

1. Unzip `zenith-phase1.zip`.
2. In Android Studio: **Open** → select the `ZENITH` folder (the one containing
   `settings.gradle.kts`).
3. Let Gradle sync finish. The first sync downloads dependencies; you need an
   internet connection for that step.
4. If Android Studio offers to create/update the Gradle wrapper, accept —
   `gradle-wrapper.properties` already pins Gradle 8.9. (The wrapper JAR and
   `gradlew` scripts are generated by Android Studio / `gradle wrapper`; they
   are binary/generated files and are not hand-written in this package.)
5. Select a device and press **Run**.

No API key is required to launch or test: the app starts in Mock mode.

---

## 4. Dependencies and their purposes

All versions are pinned in `gradle/libs.versions.toml`. Do not bump them
casually; upgrade deliberately and re-test.

| Dependency | Version | Purpose |
|---|---|---|
| Android Gradle Plugin | 8.7.3 | Android build tooling |
| Kotlin | 2.0.21 | Language + Compose compiler plugin |
| Gradle (wrapper properties) | 8.9 | Build runner pinned for the project |
| Jetpack Compose BOM | 2024.12.01 | Aligns all Compose library versions |
| Compose UI / UI Graphics / Tooling Preview | via BOM | Compose runtime, drawing, previews |
| Material 3 | via BOM | Design system (dark futuristic theme) |
| Material Icons Core | via BOM | Mic/send/settings/etc. icons |
| Navigation Compose | 2.8.5 | Home/Chat/Voice/Settings navigation |
| Lifecycle ViewModel Compose | 2.8.7 | ViewModels in Compose |
| Lifecycle Runtime Compose | 2.8.7 | `collectAsStateWithLifecycle()` |
| Activity Compose | 1.9.3 | `setContent`, permission launchers, edge-to-edge |
| Core KTX | 1.15.0 | AndroidX core extensions, permission checks |
| Kotlinx Coroutines Android | 1.9.0 | Async work, StateFlow/SharedFlow |
| JUnit | 4.13.2 | Local unit tests |
| Kotlinx Coroutines Test | 1.9.0 | `runTest` for suspend functions in tests |

Not used in Phase 1, on purpose: Retrofit/OkHttp (built-in
`HttpURLConnection` is enough behind the interface), Room/DataStore (no
permanent memory yet; SharedPreferences is enough for settings), Hilt/Koin
(manual `AppContainer` is clearer at this size).

---

## 5. Implementation sequence (how Phase 1 was built)

1. Project skeleton: Gradle Kotlin DSL, version catalog, manifest, resources,
   launcher icon, theme.
2. Domain models: `ChatMessage`, `AppSettings` (+ provider/theme enums).
3. AI layer: `AIProvider`, `MockAIProvider`, `ApiAIProvider`,
   `AIProviderFactory`.
4. Repositories: `SettingsRepository` (StateFlow + SharedPreferences),
   `ChatRepository` (conversation + provider routing).
5. Speech services: recognition wrapper with event flow; TTS wrapper with
   ready/speaking state and a pre-init queue.
6. Dependency container + Application + MainActivity (theme reacts to settings).
7. Navigation graph with bottom bar (Home / Chat / Voice / Settings).
8. Screens + ViewModels: Home (orb, status, quick actions, placeholders),
   Chat (bubbles, timestamps, loading/error, voice input, speak reply, clear),
   Voice (orb states, permission flow, recognized text, spoken reply),
   Settings (provider, endpoint/model/key, language, TTS rate, theme, about,
   security warning).
9. Unit tests for the mock provider, settings defaults, provider factory,
   and message roles.

Suggested order for your own changes: change one layer at a time, run the app,
then move on. If a file already exists and you are about to replace it, read
its current contents first.

---

## 6. How to run and test

### Run

- Android Studio → select device → **Run** (green triangle), or
- after the wrapper is generated: `./gradlew :app:assembleDebug` and install
  the APK from `app/build/outputs/apk/debug/`.

### Manual test script (mock mode, no key needed)

1. **Launch.** Home shows the crown-Z logo, ZENITH, tagline, status pill
   ("Mock mode • Ready offline"), greeting, animated orb, Talk to Zenith,
   Quick Actions, and Memory/Automation placeholders marked NOT ACTIVE YET.
2. **Chat.** Bottom bar → Chat. Send "Hello". You should see your bubble with
   a timestamp, a "Zenith is thinking..." indicator, then a reply starting
   with `[Mock]`. Tap the speaker icon on the reply: it should be read aloud.
   Tap the trash icon: the conversation clears. Send an empty message: the
   send button stays disabled.
3. **Chat voice input.** Tap the microphone in Chat, allow permission, speak.
   Recognized text should appear in the input field. Deny permission on a
   fresh install: you should get a clear error message, not a crash.
4. **Voice.** Bottom bar → Voice. Tap the orb, allow microphone permission,
   say "Hello Zenith". Status moves Listening → Processing → Speaking; the
   recognized text and the reply are shown, and the reply is spoken. Tap the
   orb while speaking to stop. "Hear again" replays the reply.
5. **Settings.** Bottom bar → Settings. Change TTS rate and theme
   (Dark / Follow system), tap **Save settings**, and confirm the theme
   applies. Change voice language to Hindi (India), save, then test Voice —
   recognition/TTS quality depends on the device's installed engines/voices.
6. **API mode (optional).** Settings → API provider → enter an
   OpenAI-compatible HTTPS endpoint, model name, and your API key → Save.
   Chat should now return real replies. Enter a wrong key: you should get a
   readable HTTP error in the chat, not a crash. Switch back to Mock to return
   to offline mode.
7. **Restart the app.** Settings (provider, language, rate, theme) persist.
   The conversation does not — that is intentional in Phase 1.

### Unit tests

In Android Studio, right-click `app/src/test` → **Run Tests**, or:

```
./gradlew :app:testDebugUnitTest
```

Tests cover mock-provider replies/errors, settings defaults, provider
factory selection, and message-role mapping.

---

## 7. Acceptance checklist

Phase 1 is complete when all of these are true on your machine/device:

- [ ] Project syncs and builds successfully in Android Studio.
- [ ] App launches with no API key configured (Mock mode).
- [ ] Home screen shows logo, name, tagline, status, greeting, orb,
      Talk to Zenith, Quick Actions, placeholders, settings shortcut.
- [ ] Bottom navigation reaches Home, Chat, Voice, and Settings.
- [ ] Chat works in mock mode: send, loading, reply, timestamps, auto-scroll,
      clear conversation, error state, speak-reply button.
- [ ] Voice screen opens; orb shows idle/listening/processing/speaking states.
- [ ] Microphone permission is requested; denial is handled gracefully.
- [ ] Speech recognition result is shown and sent to the provider.
- [ ] Text-to-speech speaks the reply (and a chat reply via the speaker icon).
- [ ] If the device has no speech recognizer, the app says so and text chat
      still works.
- [ ] Settings screen is accessible; provider/endpoint/model/key/language/
      TTS rate/theme can be changed and saved; theme applies.
- [ ] No critical errors remain unexplained.

---

## 8. API-key security

Read this before putting a real key into the app.

- **Never hardcode a real API key in source code.** Keys committed to a repo
  (even a private one) leak through history, forks, backups, and screenshots.
  This project contains no key; the field starts empty.
- **What Phase 1 does:** the key you type in Settings is stored in
  app-private `SharedPreferences` on the device and sent directly from the
  phone to the provider over HTTPS (`Authorization: Bearer ...`).
- **Why that is only prototype-grade:** app-private storage is not a vault.
  The key can be recovered from a rooted device, a device backup, malware with
  elevated access, or by anyone who can extract the app's data. Anyone with
  the key can spend your provider quota. `android:allowBackup="false"` and
  HTTPS-only endpoints reduce, but do not remove, this risk.
- **Mitigations if you test with a real key:** use a separate key just for
  ZENITH, set the lowest spend/rate limits the provider allows, never share
  builds containing your key, and revoke the key if the device is lost.
- **Future secure design (recommended before any public release):**
  1. Run a small backend you control (any HTTPS API).
  2. Store the provider key only on that server, in a secrets manager /
     environment variable.
  3. The app authenticates to *your* backend (user accounts or at least a
     per-install token), sends the conversation, and your backend calls the
     AI provider and returns the reply.
  4. Add rate limiting, abuse controls, and logging on the backend.
  5. In the app, implement this as a new `AIProvider` (e.g.
     `BackendAIProvider`) and point `AIProviderFactory` at it. No UI changes
     are needed — that is exactly what the interface is for.
  6. If a key must ever live on-device, use Android Keystore-backed encrypted
     storage, understanding it raises the bar but cannot make a shipped secret
     truly secret.

The API provider speaks the OpenAI-compatible chat-completions format
(`POST {model, messages[]}` → `choices[0].message.content`), so it works with
OpenAI and with other providers' OpenAI-compatible endpoints by changing the
endpoint and model in Settings. Check your provider's current documentation
for its exact endpoint URL and model name; do not guess them.

---

## 9. Verification note (honest status)

This package was authored and statically checked in an environment **without
Java or the Android SDK**, so it has **not been compiled or run** by its
author. Do not treat it as build-verified until you build it.

Static checks that were performed:

- Every file listed in the structure above exists.
- Kotlin package declarations match their folder paths.
- Imports were checked against the classes defined in the project and the
  declared dependencies (no references to undefined project classes).
- Brace balance was checked for every Kotlin file.
- Manifest references (`@mipmap/ic_launcher`, `@string/app_name`,
  `@style/Theme.ZENITH`, application/activity class names) resolve to files
  and classes in the project; adaptive-icon foreground/background references
  resolve.
- No API key or secret is present anywhere in the source.
- Memory/Automation are placeholders only; mock replies are labelled `[Mock]`.

Known gaps you should expect to handle on first build:

- The Gradle wrapper JAR and `gradlew`/`gradlew.bat` scripts are not included
  (generated files). Android Studio will offer to create them, or run
  `gradle wrapper --gradle-version 8.9` once with a local Gradle install.
- First Gradle sync needs internet access to download dependencies.
- Speech recognition/TTS behaviour varies by device and installed engines;
  test on a real device, including Hindi if you plan to use it.
- If Android Studio suggests newer dependency versions, upgrade one at a
  time and re-run the manual test script after each change.

If the first build reports errors, fix them one at a time from the top of the
build output — later errors are often consequences of the first one.

---

## 10. What comes next (not Phase 1)

Only after the acceptance checklist passes:

- Phase 2 candidates: permanent memory (Room/DataStore + a memory model),
  owner profile, richer voice conversation loop.
- Later: Android automation, secure backend for the AI provider, wake-word
  exploration, widgets/notifications.

Keep each phase tested and working before starting the next.
