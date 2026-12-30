# SIFTA

**Your Second Brain** — a bilingual Android productivity companion.

SIFTA starts with a polished dashboard for notes and tasks. Persian is the default language with RTL layout; English uses LTR layout.

## Current MVP
- Persian / English language switch
- Vazirmatn typography for Persian and Inter for English
- RTL / LTR layout direction
- Dashboard with daily overview
- Create and complete tasks
- Create and search notes
- Dark Material 3 interface
- Demo data held in memory (local persistence is next)

## Tech
- Kotlin
- Jetpack Compose
- Material 3
- Android Gradle Plugin

## Build
Open the project in Android Studio (Ladybug or newer) and run the `app` configuration. GitHub Actions builds a debug APK on pushes and pull requests.

## Roadmap
1. Local persistence with Room + DataStore
2. Reminder notifications
3. Share-to-SIFTA and document capture
4. AI summarization through a configurable provider
5. Release signing and Play Store preparation

## Languages
- فارسی — زبان پیش‌فرض، راست‌چین
- English — left-to-right

AI features will be clearly marked until a provider and privacy policy are configured.
