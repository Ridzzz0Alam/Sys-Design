# AGENT.md

Guidance for any AI coding agent (Claude, Codex, Copilot, Cursor, …) working in this repository.

## Authorship (required)

- **Ridzzz0Alam is the sole author of every commit.** Commit with the repository owner's
  configured git identity only.
- **Never add a `Co-Authored-By:` trailer**, "Generated with Claude" line, or any other
  AI attribution to commit messages, PR titles, PR bodies, tags or release notes.
- Never commit under an AI or bot identity, and never change `user.name` / `user.email`.
- The goal: only Ridzzz0Alam appears as author and in the GitHub contributors list.

## Project

Sys Design: a personal Android app (Kotlin, Jetpack Compose) for daily system design
practice, plus an optional Ktor sync server backed by Neon Postgres. See `README.md`.

- `app/`: Android app. State is one JSON file (`data/local/LocalStore.kt`); every progress
  change goes through `data/ProgressRepository.kt`; pure logic lives in `domain/Logic.kt`.
- `server/`: Ktor + Exposed + Flyway + HikariCP. Merge rules in `server/.../Data.kt` must
  stay identical to `app/.../data/remote/Sync.kt`. The wire format (`SyncPayload`) is
  duplicated on both sides: change both together.

## Commands

```bash
./gradlew :app:assembleDebug       # build the APK
./gradlew :app:installDebug        # install on the connected phone
./gradlew :app:testDebugUnitTest   # app logic tests
./gradlew :server:test             # server tests
./gradlew :server:run              # run the server (reads server/.env)
```

## Rules

- Never commit `server/.env`, `local.properties`, keystores or tokens.
- Questions, flashcards and game rounds must stay original content.
- Run the unit tests before committing changes to `domain/`, `data/` or `server/`.
