# Chào: notes for the builder

Chào is a native Android app (Kotlin, Jetpack Compose, Material 3) that teaches basic Vietnamese to one
English-speaking learner who practices with a Vietnamese friend. The owner wants it complete as shipped: do not
add churn. Change it only when the owner asks or when something is broken.

## Layout

- `app/src/main/assets/course/*.txt`: the whole course in plain text (format in README.md). `phrasebook.txt`
  lists Talk-tab phrases by their exact Vietnamese.
- `core/`: pure Kotlin, JVM-tested. `CourseText` (parser), `Answers` (grading, tone-tolerant), `Srs` (Leitner
  schedule), `StepBuilder` (lesson and review exercises), `Progress` (saved state), `Guide` (tones, sounds,
  pronouns, regional words), `Versions`.
- `data/Store.kt`: progress as one JSON file with atomic writes and a `.bak` fallback.
  `data/Updater.kt`: checks GitHub releases.
- `audio/Speaker.kt`: Android TextToSpeech in vi-VN.
- `ui/`: Compose screens. `AppState` is a process-wide singleton so a lesson survives rotation.

## Rules

- Never lose progress. If a `Progress` field changes meaning, bump `Progress.version` and migrate in
  `Store.migrate`, with a test.
- Item ids come from the Vietnamese text. Editing an item's Vietnamese resets that one item's review history,
  so fix typos freely but don't reword items for style.
- Never change the signing key in `signing/` (see its README).
- Builds happen in GitHub Actions; a local SDK build works too (`./gradlew testDebugUnitTest assembleDebug`).
- Releases: bump `VERSION` on main and update `RELEASE_NOTES.md`.
