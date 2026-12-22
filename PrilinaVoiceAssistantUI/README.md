# Prilina Voice Assistant UI (Android Native)

Neon cyan / electric-blue / violet Android voice assistant UI starter.

## Open in Android Studio
Open this folder as a project, allow Gradle sync, then run the app.

## Included
- Kotlin Activity + XML layout
- Cyan / blue / purple neon theme
- Prilina-inspired vector emblem placeholder
- Idle, Listening, Thinking and Speaking waveform states
- Runtime microphone permission and Android SpeechRecognizer input
- Text input dialog, mute UI toggle and end-session control

## Integration status
This is a UI and speech-input starter, not the complete autonomous Prilina engine. Android SpeechRecognizer can depend on the installed system provider and network. Connect recognition results to the existing Prilina intent/router/LLM pipeline; connect the existing TTS engine to Speaking state and the mute control. For fully offline recognition, integrate the local ASR engine.

The repository folder is self-contained and does not replace other repository content.
