<div align="center">

# Sys Design

**An Android app built with Kotlin and Jetpack Compose for practising system design a little every day.**

Answer one question a day to keep your streak alive and review flashcards right before you forget them. You can also play quick games on request flows and bottlenecks alongside capacity maths. Everything works offline with no account needed.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-34A853?logo=android&logoColor=white)
![Ktor](https://img.shields.io/badge/Sync-Ktor%20%C2%B7%20Neon%20Postgres-2563EB?logo=ktor&logoColor=white)
![Offline](https://img.shields.io/badge/works-offline-34D399)

<img src="docs/screenshots/banner.png" alt="Sys Design app screens showing the home dashboard and daily question links plus flashcards and progress charts" width="100%" />

**[Download the latest APK](https://github.com/Ridzzz0Alam/sysdesign/releases/latest)**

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

Sys Design turns system design study into a short daily habit. Every question and flashcard ships inside the app alongside all four mini-games while your progress stays saved right on your phone. A lightweight server for backing progress up to Postgres is also included whenever you want it though you never have to run it.

Here is what comes inside the app.

- **Question of the day** gives you 120 original questions across five topics where each one includes a full explanation and a reason for every option.
- **Focused reading links** surface one or two hand-picked articles or docs about that exact question along with tappable key terms like `CRDT` or `Yjs`.
- **150 flashcards** powered by SM-2 spaced repetition with a Learn more link tucked on the back of every card.
- **74 lessons** in a dedicated Learn tab covering everything from CAP and caching to RAG and AI agents.
- **Four mini-games** that include back-of-the-envelope capacity maths.
- **A review queue** that brings back missed questions on a schedule until they actually stick.
- **Streaks and levels** paired with XP plus local reminders and a home-screen widget.

## Features

### Daily question
- You get one multiple-choice question each day pulled from the topics you pick across Databases and Infrastructure as well as APIs and Distributed theory plus Product design. Every question is tagged as Core or Senior or Staff.
- Once you answer you see a clear explanation and can open **Compare all 4 options** to read why each choice works or breaks down. Several questions also come with a visual flow diagram.
- **Read more** points directly to articles on the exact scenario you just answered while **Key terms** unpacks the buzzwords. Both stay hidden until after you pick an answer so nothing gets spoiled.
- **Open the full lesson** takes you straight to the matching guide in the Learn tab.

### Practice and review
- **Extra practice** runs five-question rounds filtered by topic and difficulty. Today's daily question stays out of the pool until you have answered it.
- **Review queue** shows any question you missed right away. After you get it right it returns 3 days later and then again after 14 days before clearing out of the queue.

### Flashcards
- Browse 150 terms split evenly with 30 cards per topic. Tap a card to flip it and grade yourself with **Again** or **Hard** or **Good** or **Easy**. You can also swipe left for Again and right for Good.
- The SM-2 algorithm schedules when each card comes back while introducing up to 10 new cards a day.
- Use **Drill by topic** whenever you want to focus on a single area.

### Learn
- Explore 74 topics and sub-topics complete with summaries and key takeaways plus curated links and instant search.
- Topics that appear on [roadmap.sh/system-design](https://roadmap.sh/system-design) pull in the free resources listed there while newer topics like RAG and AI agents use hand-picked links.
- Mark any topic as learned to track your progress and earn XP.

### Mini-games
- **Match the term** challenges you to pair five terms with their definitions against the clock.
- **Order the request flow** asks you to arrange six steps of a real system process into the right sequence.
- **Spot the bottleneck** gives you 20 seconds a round to read system symptoms and identify what is choking throughput.
- **Capacity math** trains your QPS and storage plus bandwidth estimates with a built-in cheat sheet whenever you need a quick reference.

### Streaks and progress
- Keep a daily streak going with **freezes** that protect a missed day up to 3 saved at a time. You earn a fresh freeze and bonus XP at 7 then 30 then 100 and 365 days.
- Level up with XP all the way from Intern Architect to Principal Architect.
- Track your growth with a 16-week activity map and topic accuracy breakdowns alongside XP charts plus personal bests and your full answer history.

### Reminders plus widget and themes
- Set a daily reminder at whatever time suits you along with an optional streak-at-risk nudge at 8 PM and an optional Sunday summary. Every reminder runs locally on your phone without Firebase.
- Pin the **home-screen widget** to glance at your streak and see whether today's question is done.
- Switch between **light and dark themes** or let the app follow your phone.

## Screenshots

> Captured on a OnePlus 7 running Android 12 with sample progress.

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

Download the APK from the [latest release](https://github.com/Ridzzz0Alam/sysdesign/releases/latest) on your phone, open it and allow the install when Android asks. It needs Android 8.0 or newer. The APK is debug-signed so Play Protect may warn about an unknown app.

### Build from source

Make sure you have Android Studio or the Android SDK command-line tools along with JDK 17 or newer plus a phone with USB or wireless debugging enabled.

```bash
git clone https://github.com/Ridzzz0Alam/sysdesign.git
cd sysdesign
./gradlew :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Use the **release** build on a real phone because it scrolls much more smoothly than a debug build. It is signed with your computer's debug key so it installs right away and future updates built on the same machine preserve your progress.

If you prefer Android Studio simply open the project folder and wait for Gradle to sync then pick the **app** configuration and press Run.

## First launch

1. Pick the **topics** you want questions from.
2. Choose your **reminder time** and allow notifications.
3. Answer your first question to kick off your streak.

You can adjust your topics and reminders or switch themes anytime in **Settings** at the top right of the home screen.

## Sync (optional)

Sync keeps a backup of your progress in your own [Neon](https://neon.com) Postgres database. Your phone never stores the database password because it only talks to the small server inside `server/` and that server handles the connection to Neon.

1. Create a Neon project then open **Connect** and copy your connection string.
2. Copy the example settings file and fill in your values.

   ```bash
   cp server/.env.example server/.env
   openssl rand -hex 32      # use this as API_TOKEN
   ```

   | Variable | What it is |
   |---|---|
   | `DATABASE_URL` | The Neon connection string |
   | `API_TOKEN` | A long random secret of at least 16 characters that you also enter in the app |
   | `PORT` | Port to listen on defaulting to 8080 |

3. Start the server and it will create all tables automatically on the first run.

   ```bash
   ./gradlew :server:run

   # or in Docker
   ./gradlew :server:fatJar
   docker build -t sys-design-server server
   docker run --env-file server/.env -p 8080:8080 sys-design-server
   ```

4. Inside the app open **Settings -> Sync with Neon** then enter your server URL and matching token before tapping **Save** and **Sync now**.

   | Where the app runs | Server URL |
   |---|---|
   | Android emulator | `http://10.0.2.2:8080` |
   | Phone on the same Wi-Fi | `http://<your-computer-IP>:8080` |
   | Anywhere | The `https://` address where you host the server |

Once configured the app syncs roughly 30 seconds after any change and every 6 hours in the background plus whenever you pull down on the home screen. Always use `https://` outside your home network because plain `http://` sends your token unencrypted.

## Privacy and cost

- **Your progress stays on your phone** unless you turn on sync and even then it only goes to your own server.
- There are no accounts or ads or analytics anywhere in the app.
- Without sync the app only reaches out to the network to fetch the Learn resource list from GitHub while external links open in your browser.
- Keep `server/.env` private because it contains your database password and stays ignored by Git.
- The app itself costs nothing to run. Sync only costs whatever your database and host charge and Neon offers a free tier.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose with Material 3 and Navigation Compose |
| Widget | Jetpack Glance |
| Background work | WorkManager for sync and AlarmManager for reminders |
| Storage | One JSON file in private app storage written atomically with `kotlinx.serialization` |
| Networking | Ktor client with OkHttp |
| Server | Ktor 3 with Exposed and Flyway plus HikariCP |
| Database | PostgreSQL on Neon |
| Build | Gradle 9.4 (Kotlin DSL) and Android Gradle Plugin 9.2 |
| Platform | `minSdk 26` targeting `targetSdk 36` and `compileSdk 36` |

## How it works

### Architecture

The phone is the source of truth. Everything inside the app works offline, and the cloud side is an
optional backup.

```mermaid
flowchart TB
    github["roadmap.sh topics<br/>on GitHub"]

    subgraph phone["Android app (works offline)"]
        roadmap["RoadmapStore<br/>saved Learn links"]
        ui["Compose screens"]
        repo["ProgressRepository"]
        logic["Domain logic<br/>streaks, SM-2, XP, reviews"]
        store[("LocalStore<br/>JSON file")]
        widget["Home-screen<br/>widget"]
        worker["SyncWorker<br/>background sync"]
    end

    subgraph cloud["Sync (optional)"]
        api["Ktor server"]
        db[("Neon<br/>Postgres")]
    end

    github -->|"weekly refresh"| roadmap
    roadmap --> ui
    ui -->|"answers, reviews, scores"| repo
    repo --- logic
    repo -->|"saves"| store
    repo -.->|"schedules"| worker
    store -->|"live state"| ui
    store --> widget
    worker <-->|"JSON + token"| api
    api <-->|"SQL over TLS"| db

    classDef app fill:#2563EB,stroke:#1E3A8A,color:#FFFFFF
    classDef data fill:#0E8F75,stroke:#085E4C,color:#FFFFFF
    classDef ext fill:#475569,stroke:#1E293B,color:#FFFFFF
    class ui,widget,repo,logic,worker,roadmap,api app
    class store,db data
    class github ext
    style phone fill:none,stroke:#2563EB,stroke-width:1.5px
    style cloud fill:none,stroke:#0E8F75,stroke-width:1.5px
```

### Sync flow

One request does both directions: the phone sends its progress, the server merges it and the merged
result comes back.

```mermaid
sequenceDiagram
    autonumber
    participant App as Android app
    participant File as LocalStore
    participant API as Ktor server
    participant DB as Neon Postgres

    App->>File: Save the change
    Note over App,File: Wait 30 seconds after the last change
    App->>API: POST /api/sync with progress and token
    alt Token is wrong
        API-->>App: 401 Unauthorized
    else Token is valid
        API->>DB: Merge in one transaction
        API->>DB: Read the merged progress
        DB-->>API: All rows
        API-->>App: Merged progress
        App->>File: Merge and save
    end
    Note over App,API: If a background sync fails, WorkManager retries it later
```

### Cloud deployment (planned)

The server is not hosted yet. This is the target setup, chosen because both Cloud Run and Neon scale
to zero when idle, which suits an app with one user and a few syncs a day.

```mermaid
flowchart LR
    dev["Developer machine"]
    phone["Android app"]

    subgraph gcp["Google Cloud"]
        direction TB
        registry["Artifact Registry<br/>Docker image"]
        run["Cloud Run<br/>Ktor server<br/>0 to 1 instances"]
        secrets["Secret Manager<br/>DATABASE_URL<br/>API_TOKEN"]
        registry -->|"deploy"| run
        secrets -->|"environment"| run
    end

    subgraph neon["Neon"]
        db[("Serverless Postgres<br/>Flyway migrations")]
    end

    dev -->|"push image"| registry
    phone <-->|"HTTPS + bearer token"| run
    run <-->|"SQL over TLS"| db

    classDef app fill:#2563EB,stroke:#1E3A8A,color:#FFFFFF
    classDef data fill:#0E8F75,stroke:#085E4C,color:#FFFFFF
    classDef ext fill:#475569,stroke:#1E293B,color:#FFFFFF
    class phone,run app
    class db data
    class dev,registry,secrets ext
    style gcp fill:none,stroke:#2563EB,stroke-width:1.5px
    style neon fill:none,stroke:#0E8F75,stroke-width:1.5px
```

### Review queue

A missed question keeps coming back until you have proved you remember it.

```mermaid
stateDiagram-v2
    direction LR
    state "Needs fix (due now)" as Fix
    state "3-day check" as Three
    state "14-day check" as Fourteen
    state "Out of the queue" as Done

    [*] --> Fix: Wrong answer
    Fix --> Three: Correct
    Three --> Fourteen: Correct when due
    Fourteen --> Done: Correct when due
    Three --> Fix: Wrong
    Fourteen --> Fix: Wrong
    Done --> Fix: Wrong again later
```

### Design notes

- **Offline first.** Every update flows through `ProgressRepository` and saves locally before anything touches the network. Writes land in a temporary file before swapping in atomically so a sudden crash can never corrupt your data.
- **Daily question.** Each day's pick depends on the calendar date and your chosen topics. It stays locked for the whole day while preferring questions you have not seen yet.
- **Links.** Each question maps to dedicated reading in `QuestionLinks` while a single shared `Glossary` powers both the key-term chips and the flashcards. Automated tests verify that every question and card has coverage.
- **Merging.** Both the phone and the server follow the exact same merge rules below so syncing twice never creates duplicates.

  | Data | Rule |
  |---|---|
  | Daily answers | One entry per day where the earliest answer wins |
  | Flashcards | The most recent review wins |
  | Practice rounds with games and lessons plus streak days | Combined cleanly from both sides |
  | XP per day | The higher value wins |

## Project structure

```
app/src/main/java/com/sysdesign/app/
├── MainActivity.kt / SysDesignApp.kt   App entry point and simple dependency container
├── data/
│   ├── ProgressRepository.kt           Single gateway for every progress update
│   ├── content/                        Questions and flashcards plus games and lessons and links
│   ├── local/LocalStore.kt             Atomic JSON persistence on the phone
│   ├── model/Models.kt                 Core data classes
│   └── remote/                         Sync client and merge rules plus roadmap.sh fetcher
├── domain/Logic.kt                     Streaks and SM-2 plus levels and daily picker and review queue
├── notify/                             Local reminders and notifications
├── widget/                             Home-screen widget
├── work/SyncWorker.kt                  Background sync worker
└── ui/                                 Theme and shared components plus navigation and screens

server/                                 Ktor sync server with database migrations and Dockerfile
docs/screenshots/                       README screenshots
```

## Development

```bash
./gradlew :app:testDebugUnitTest   # app logic and content tests
./gradlew :server:test             # server tests
./gradlew :app:installDebug        # install a debug build on the connected phone
```

All study content lives inside `data/content/` and you can extend each area in the files below.

| To add | Edit |
|---|---|
| A question | `QuestionsCoreTopics.kt` or `QuestionsSystemTopics.kt` plus its links in `QuestionLinks.kt` and lesson mapping in `QuestionReading.kt` |
| A flashcard | `FlashcardDeck.kt` plus its link in `Glossary.kt` |
| A key term | `Glossary.kt` |
| A game round | `GameContent.kt` or `EstimationContent.kt` |
| A lesson | `LearnLibrary.kt` |

Correct answers can sit in any slot because options are shuffled deterministically for every question. The test suite also checks total question and card counts so remember to update those numbers whenever you add new entries.

The sync payload schema lives in both the app (`data/remote/Sync.kt`) and the server (`Data.kt`) so be sure to update both files together.

## Content and credits

- All questions and explanations along with flashcards and game rounds plus custom icons are original to this project.
- Learn resources come from [roadmap.sh](https://roadmap.sh/system-design). Because their content is licensed for personal use the app fetches those lists directly on your phone and none of them are stored inside this repository.
- External articles and documentation plus papers belong to their respective authors and the app simply links out to them.

## Limitations and roadmap

- This is a personal project that is debug-signed and not published on the Play Store.
- The sync server is designed for a single user with one shared token.
- External reading links require an internet connection and third-party pages can occasionally move or go offline.
- Next up is hosting the sync server on Google Cloud Run backed by Neon.

## Author

Made by **[Ridzzz0Alam](https://github.com/Ridzzz0Alam)**.
