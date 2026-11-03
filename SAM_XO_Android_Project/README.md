# SAM XO — Android assistant starter

SAM XO is an offline-first Android starter app for the Motorola moto g67 Power 5G. It includes a dark sci-fi dashboard, text input, Android speech-input handoff, text-to-speech replies, local task/note storage, time/date responses, and a small set of app-launch shortcuts.

## What works in this starter
- App runs without a network connection.
- Local notes and tasks are stored in Android app-private preferences.
- Basic command routing for tasks, notes, date/time, help, and a few app shortcuts.
- Voice input uses Android's speech-recognition service. **Offline voice recognition depends on whether an offline language pack/service is installed and selected**; the starter does not bundle a speech model.
- Spoken responses use Android TextToSpeech. Voice availability depends on installed TTS engines/languages.

## What is not implemented yet
- No general-purpose LLM is bundled. Unknown questions receive a transparent fallback response.
- No cloud AI provider is configured.
- No always-listening wake word; Android background microphone restrictions and battery use make this a separate feature.
- No unrestricted device control. Android only allows actions exposed through supported APIs, intents, permissions, and user confirmation.
- No alarm/calendar integrations, notification reading, or message sending yet.

## Build an installable debug APK
1. Install the latest stable Android Studio on a computer.
2. Install Android SDK Platform 35 and a compatible JDK (Android Studio's bundled JDK is fine).
3. Open this folder (`SAM_XO_Android_Project`) in Android Studio.
4. Allow Gradle sync to finish.
5. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. When finished, click **locate** in the notification. The APK is normally at:
   `app/build/outputs/apk/debug/app-debug.apk`
7. Copy the APK to the Motorola phone and install it. If prompted, allow installation from that file manager/browser.
8. Open SAM XO and grant microphone permission only if you want voice input.

## Build from a terminal
With Android SDK/Gradle environment configured, run:
- Windows: `gradlew.bat assembleDebug`
- macOS/Linux: `./gradlew assembleDebug`

The first build needs internet access to download Gradle/Android build dependencies. The installed app's starter features can then work offline.

## Add a local AI model later
For on-device text generation, integrate a maintained Android inference runtime such as `llama.cpp`'s Android example and let the user import a compatible GGUF model into app-private storage. Start with a small quantized model and a modest context size; benchmark heat, battery use, memory pressure, and token speed on the actual phone before shipping. The model file is separate from this starter APK and can be large. Review the model's licence before redistribution.

Official references:
- Android build docs: https://developer.android.com/build
- Android APK build docs: https://developer.android.com/build/build-for-release
- llama.cpp Android docs: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
