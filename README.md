# Guitar 365

Learn guitar from day 1 to day 365, on Android and Windows.

- **Course**: 52 weekly themes (open chords → strumming → 7ths & blues → fingerpicking → power chords → barre chords → scales & soloing → theory → songwriting → performance), 7 lessons per week plus a day-365 graduation.
- **Tuner**: chromatic YIN pitch detection with standard-tuning string guide.
- **Chord Check**: listens to a strum and tells you whether it sounded like the target chord, and which notes are missing.
- **Metronome**: sample-accurate, accent, beats per bar, tap tempo. Lessons open it at the right BPM.
- **Exercises**: 25 exercises (warm-ups, fretting, picking, strumming, changes, lead, rhythm, fingerstyle) with tab, a practice timer and metronome. Lessons link to them.
- **Chord library**: 40 chord diagrams that unlock as you progress.
- **Streaks + daily reminder** and a **practice log**.

## Project layout

- `shared/` — everything both apps use: the course, exercises, chords, tuner/chord-check audio analysis, and all screens (Compose).
- `app/` — Android: activity, microphone/speaker, saved data, reminders.
- `desktop/` — Windows (Compose Desktop): window, microphone/speaker via Java Sound, saved data in `%APPDATA%\Guitar365`.

## Builds

GitHub Actions builds on every push to `main`:

- **Guitar365-apk** — Android APK
- **Guitar365-windows-installer** — `.msi` installer (Start menu + desktop shortcut)
- **Guitar365-windows-portable** — zip you can unpack and run without installing
