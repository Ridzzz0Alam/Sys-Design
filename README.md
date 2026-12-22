<div align="center">

# Sys Design

**An Android app for practising system design a little every day, built with Kotlin and Jetpack Compose.**

Answer one question a day, keep your streak alive, review flashcards just before you forget them,
and play short games on request flows, bottlenecks and capacity maths. It works fully offline, with
no account.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-34A853?logo=android&logoColor=white)
![Ktor](https://img.shields.io/badge/Sync-Ktor%20%C2%B7%20Neon%20Postgres-2563EB?logo=ktor&logoColor=white)
![Offline](https://img.shields.io/badge/works-offline-34D399)

<img src="docs/screenshots/banner.png" alt="Sys Design: home screen, question links and key terms, a flashcard, and progress charts" width="100%" />

</div>

---

## Contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots](#screenshots)
- [Install](#install)
- [First launch](#first-launch)
- [Sync (optional)](#sync-optional)
- [Privacy and cost](#privacy-and-cost)
- [Tech stack](#tech-stack)
- [How it works](#how-it-works)
- [Project structure](#project-structure)
- [Development](#development)
- [Content and credits](#content-and-credits)
- [Limitations and roadmap](#limitations-and-roadmap)
- [Author](#author)

## Overview

Sys Design turns system design study into a short daily habit. The questions, flashcards and games
ship inside the app, and your progress is stored on the phone. A small server for backing progress up
to a Postgres database is included, but you don't need it.

Highlights:

- **Question of the day:** 120 original questions across five topics, each with an explanation and a
  reason for every option.
- **Links about that exact question:** one or two hand-picked articles or docs, plus tappable key
  terms such as `CRDT` or `Yjs`.
- **150 flashcards** with spaced repetition (SM-2), and a "Learn more" link on the back of each one.
- **74 lessons** in a Learn tab, from CAP and caching to RAG and AI agents.
- **Four mini-games**, including back-of-the-envelope capacity maths.
- **A review queue** that brings back your mistakes until they stick.
- **Streaks, XP and levels**, reminders, and a home-screen widget.

## Features

### Daily question
- One multiple-choice question a day from the topics you choose: Databases, Infrastructure, APIs,
  Distributed theory and Product design. Each is rated Core, Senior or Staff.
- After you answer you get an explanation, and **Compare all 4 options** says why each one works or
  fails. Some questions also include a flow diagram.
- **Read more** links to reading on exactly what was asked, and **Key terms** explains the buzzwords.
  Both appear only after you answer, so they give nothing away.
- **Open the full lesson** jumps to the matching topic in Learn.

### Practice and review
- **Extra practice:** five-question rounds by topic and difficulty. Today's question is kept out
  until you've answered it.
- **Review queue:** a question you got wrong is due straight away. Once you get it right it comes back
  after 3 days, then after 14, and then leaves the queue.

### Flashcards
- 150 terms, 30 per topic. Tap to flip, then grade **Again**, **Hard**, **Good** or **Easy**, or swipe
  left for Again and right for Good.
- The SM-2 algorithm decides when each card returns, with up to 10 new cards a day.
- **Drill by topic** when you want to focus on one area.

### Learn
- 74 topics and sub-topics with a summary, key takeaways and links, plus search.
- Topics that are also on [roadmap.sh/system-design](https://roadmap.sh/system-design) show the free
  resources listed there. The others, such as RAG and AI agents, use hand-picked links.
- Mark a topic as learned to track your progress and earn XP.

### Mini-games
- **Match the term:** pair five terms with their definitions against the clock.
- **Order the request flow:** put the six steps of a real process in the right order.
- **Spot the bottleneck:** read the symptoms and find what is choking the system, 20 seconds a round.
- **Capacity math:** estimate QPS, storage and bandwidth, with a cheat sheet to help.

### Streaks and progress
- A daily streak with **freezes** that cover a missed day (up to 3 saved). You earn one, plus bonus XP,
  at 7, 30, 100 and 365 days.
- XP and levels, from Intern Architect to Principal Architect.
- Stats: a 16-week activity map, accuracy by topic, XP charts, personal bests and answer history.

### Reminders, widget and look
- A daily reminder at the time you pick, an optional "streak at risk" nudge at 8 PM and an optional
  Sunday summary. All are scheduled on the phone, without Firebase.
- A **home-screen widget** with your streak and whether today's question is done.
- **Light and dark themes**, or follow the phone.

## Screenshots

> Taken on a OnePlus 7 (Android 12) with sample progress.

### Every day

| Home | Daily question | Links and key terms | Home (light) |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="200" /> | <img src="docs/screenshots/question.png" width="200" /> | <img src="docs/screenshots/question-links.png" width="200" /> | <img src="docs/screenshots/home-light.png" width="200" /> |

### Learn and flashcards

| Learn | A lesson | Flashcard | Flipped |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/learn.png" width="200" /> | <img src="docs/screenshots/lesson.png" width="200" /> | <img src="docs/screenshots/flashcard-front.png" width="200" /> | <img src="docs/screenshots/flashcard-back.png" width="200" /> |

### Mini-games

| Match the term | Order the request flow | Spot the bottleneck | Capacity math |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/match.png" width="200" /> | <img src="docs/screenshots/order.png" width="200" /> | <img src="docs/screenshots/bottleneck.png" width="200" /> | <img src="docs/screenshots/capacity-math.png" width="200" /> |

### Progress

| Stats | Activity and accuracy | Flashcard decks | Learn (light) |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/stats.png" width="200" /> | <img src="docs/screenshots/stats-activity.png" width="200" /> | <img src="docs/screenshots/flashcards.png" width="200" /> | <img src="docs/screenshots/learn-light.png" width="200" /> |

## Install

There is no packaged download yet, so build it from source. You need Android Studio (or the Android
SDK command-line tools), JDK 17 or newer, and a phone with USB or wireless debugging turned on.

```bash
git clone https://github.com/Ridzzz0Alam/sysdesign.git
cd sysdesign
./gradlew :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Use the **release** build on a real phone: it scrolls noticeably more smoothly than a debug build. It
is signed with your computer's debug key, so it installs straight away, and updates built on the same
computer keep your progress.

In Android Studio, open the project folder, let Gradle sync, choose the **app** configuration and
press Run.

## First launch

1. Pick the **topics** you want questions from.
2. Choose your **reminder time** and allow notifications.
3. Answer your first question. Your streak starts there.

You can change the topics, reminders and theme later in **Settings** (top right on the home screen).

## Sync (optional)

Sync keeps a copy of your progress in your own [Neon](https://neon.com) Postgres database. The phone
never holds the database password: it talks to the small server in `server/`, and only that server
talks to Neon.

1. Create a Neon project, open **Connect** and copy the connection string.
2. Copy the example settings and fill them in:

   ```bash
   cp server/.env.example server/.env
   openssl rand -hex 32      # use this as API_TOKEN
   ```

   | Variable | What it is |
   |---|---|
   | `DATABASE_URL` | The Neon connection string |
   | `API_TOKEN` | A long random secret (at least 16 characters), also entered in the app |
   | `PORT` | Port to listen on, 8080 by default |

3. Start the server. It creates its tables on the first run.

   ```bash
   ./gradlew :server:run

   # or in Docker
   ./gradlew :server:fatJar
   docker build -t sys-design-server server
   docker run --env-file server/.env -p 8080:8080 sys-design-server
   ```

4. In the app, open **Settings → Sync with Neon**, enter the server URL and the same token, tap
   **Save**, then **Sync now**.

   | Where the app runs | Server URL |
   |---|---|
   | Android emulator | `http://10.0.2.2:8080` |
   | Phone on the same Wi-Fi | `http://<your-computer-IP>:8080` |
   | Anywhere | The `https://` address of wherever you host the server |

The app then syncs about 30 seconds after a change, every 6 hours in the background, and when you pull
down on the home screen. Use `https://` for anything outside your own network, because plain `http://`
sends the token unencrypted.

## Privacy and cost

- **Your progress stays on the phone** unless you set up sync, and then it goes only to your server.
- There are no accounts, ads or analytics.
- Without sync, the app goes online only to fetch the Learn resource list from GitHub. Links open in
  your browser.
- Keep `server/.env` private. It holds your database password and is ignored by Git.
- The app is free to run. Sync costs whatever your database and host charge; Neon has a free plan.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Widget | Jetpack Glance |
| Background work | WorkManager for sync, AlarmManager for reminders |
| Storage | One JSON file in private app storage, written atomically (`kotlinx.serialization`) |
| Networking | Ktor client with OkHttp |
| Server | Ktor 3, Exposed, Flyway, HikariCP |
| Database | PostgreSQL on Neon |
| Build | Gradle 9.4 (Kotlin DSL), Android Gradle Plugin 9.2 |
| Platform | `minSdk 26`, `targetSdk 36`, `compileSdk 36` |

## How it works

```
 Compose screens ──> ProgressRepository ──> LocalStore (one JSON file)          offline
                          │        │
                          │        └── domain/Logic.kt (streaks, SM-2, XP, review queue)
                          │
                          └── SyncWorker ──> Ktor server ──> Neon Postgres      optional
                                                 │
                                    merged progress comes back to the phone

 Learn tab ──> RoadmapStore ──> roadmap.sh topic files on GitHub (kept for offline use)
```

- **Offline first.** Every change goes through `ProgressRepository` and is saved on the phone before
  anything touches the network. The file is written to a temporary copy and then swapped in, so a
  crash can't leave it half-written.
- **Daily question.** The pick depends on the date and your topics. It stays the same all day and
  prefers questions you haven't had yet.
- **Links.** Each question has its own links (`QuestionLinks`), and one shared glossary (`Glossary`)
  feeds both the key-term chips and the flashcards. Tests check that every question and card is covered.
- **Merging.** The phone and the server use the same rules, so syncing twice is harmless:

  | Data | Rule |
  |---|---|
  | Daily answers | One per day; the earliest wins |
  | Flashcards | The most recent review wins |
  | Practice, games, lessons, streak days | Combined from both sides |
  | XP per day | The higher value wins |

## Project structure

```
app/src/main/java/com/sysdesign/app/
├── MainActivity.kt / SysDesignApp.kt   App entry and a simple dependency container
├── data/
│   ├── ProgressRepository.kt           Every progress change goes through here
│   ├── content/                        Questions, flashcards, games, lessons and links
│   ├── local/LocalStore.kt             The JSON file on the phone
│   ├── model/Models.kt                 Data classes
│   └── remote/                         Sync client, merge rules and roadmap.sh downloads
├── domain/Logic.kt                     Streaks, SM-2, levels, daily picker and review queue
├── notify/                             Reminders and notifications
├── widget/                             Home-screen widget
├── work/SyncWorker.kt                  Background sync
└── ui/                                 Theme, shared components, navigation and screens

server/                                 Ktor sync server, database migrations and Dockerfile
docs/screenshots/                       README images
```

## Development

```bash
./gradlew :app:testDebugUnitTest   # app logic and content tests
./gradlew :server:test             # server tests
./gradlew :app:installDebug        # install a debug build on the connected phone
```

Where to add content, all under `data/content/`:

| To add | Edit |
|---|---|
| A question | `QuestionsCoreTopics.kt` or `QuestionsSystemTopics.kt`, then its links in `QuestionLinks.kt` and its lesson in `QuestionReading.kt` |
| A flashcard | `FlashcardDeck.kt`, then its link in `Glossary.kt` |
| A key term | `Glossary.kt` |
| A game round | `GameContent.kt` or `EstimationContent.kt` |
| A lesson | `LearnLibrary.kt` |

Answers can go in any position, because options are shuffled for each question. The tests also check
how many questions and cards there are, so update those numbers when you add more.

The sync format is defined in both the app (`data/remote/Sync.kt`) and the server (`Data.kt`). Change
them together.

## Content and credits

- The questions, explanations, flashcards, game rounds and icons are original to this project.
- Learn resources come from [roadmap.sh](https://roadmap.sh/system-design). Their content is licensed
  for personal use, so the app downloads the lists on the phone and none of them are stored in this
  repository.
- Linked articles, docs and papers belong to their authors. The app only links to them.

## Limitations and roadmap

- It is a personal project: debug-signed, not on the Play Store, and without a packaged release yet.
- The sync server is built for one person, with a single shared token.
- Resource links need an internet connection, and outside pages can move or disappear.
- Next: host the sync server on Google Cloud Run with Neon.

## Author

Made by **[Ridzzz0Alam](https://github.com/Ridzzz0Alam)**.
