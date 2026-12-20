# Sys Design

A personal Android app for practising system design every day. It's built with Kotlin and Jetpack Compose.

- **Question of the day**: 60 original multiple-choice questions across 5 topics (Databases, Infrastructure, APIs, Distributed theory, Product design). Each answer is animated and comes with an explanation and a flow diagram.
- **Streaks**: an animated flame, streak freezes, milestone confetti at 7, 30, 100 and 365 days, and an activity heatmap.
- **Flashcards**: 150 original terms. Spaced repetition (SM-2), a 3D flip, and swiping right for "knew it" or left for "again".
- **Extra practice and a mistakes queue**: 5-question rounds by topic, and a queue of every question whose latest answer was wrong.
- **Learn tab**: a system design curriculum with summaries, key points and flow diagrams. Each topic shows the same free resources as that topic on [roadmap.sh/system-design](https://roadmap.sh/system-design). The app downloads them on the phone from roadmap.sh's open-source repository (their content is licensed for personal use, so it isn't copied into this repo) and keeps a copy for offline use. Topics roadmap.sh doesn't cover (such as RAG and AI agents) use hand-picked links.
- **Read more**: every question links to its Learn topic and its first few free links, right under the explanation.
- **Daily mini-games**: *Match the term* (timed), *Order the request flow* (drag and drop), and *Spot the bottleneck* (20-second rounds).
- **Personal records**: level and XP ring, longest streak, best week, accuracy by topic, charts and answer history.
- **Notifications**: a daily reminder, a "streak at risk" nudge at 8 PM, and a Sunday summary. All are local and need no Firebase. They are rescheduled after a reboot and open the right screen when tapped.
- **Home-screen widget** showing your streak and whether today's question is done.
- **Optional sync to Neon** (serverless Postgres) through a small Ktor server. The app works fully offline without it.

The icons, colours, illustrations, questions and flashcards are all original to this project.

---

## 1. Open and run the app

1. Open **Android Studio**, choose **File → Open**, and pick this `Sys-Design` folder.
2. Let Gradle sync. If Android Studio asks to install the Android SDK, accept.
   The project uses AGP 9.2.1, Kotlin 2.2.10, Gradle 9.4.1, compileSdk 36 and minSdk 26.
3. Plug in your phone with USB debugging on, choose the **app** run configuration, and press ▶.

From a terminal:

```bash
./gradlew :app:assembleDebug      # → app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug       # installs on the connected phone
./gradlew :app:testDebugUnitTest  # logic tests (streaks, SM-2, merge, content)
```

`assembleRelease` is signed with the debug key, so it also produces an installable APK for personal use.

On first launch, go through onboarding: pick your topics and reminder time, then allow notifications.

## 2. (Optional) Sync with Neon

The phone never stores the database password. It talks to a small server in `server/`, and only the server talks to Neon.

1. Create a project at <https://neon.tech>, open **Connect**, and copy the connection string. It looks like
   `postgresql://user:pass@ep-xxx.region.aws.neon.tech/neondb?sslmode=require`.
2. `cp server/.env.example server/.env` and fill in `DATABASE_URL` and an `API_TOKEN`. Generate the token with `openssl rand -hex 32`.
3. Run the server:

   ```bash
   ./gradlew :server:run              # reads server/.env, listens on :8080
   # or build one jar and run it anywhere with Java 17+
   ./gradlew :server:fatJar
   java -jar server/build/libs/sys-design-server.jar   # needs DATABASE_URL and API_TOKEN set in the environment
   # or with Docker (build the jar first)
   docker build -t sys-design-server server && docker run --env-file server/.env -p 8080:8080 sys-design-server
   ```

   On first start, Flyway creates the tables (`server/src/main/resources/db/migration/V1__init.sql`).
4. In the app, go to **Settings → Sync with Neon** and enter the server URL and the same token, then tap **Sync now**.
   - For the Android emulator with the server on your computer, use `http://10.0.2.2:8080`.
   - For a real phone on the same Wi-Fi, use `http://<your-computer-LAN-IP>:8080`.
   - To sync from anywhere, deploy the jar or Docker image to any free-tier host and use its `https://` URL.

After that, the app syncs about 30 seconds after each change, every 6 hours in the background, and when you pull down on the Today screen.

Merge rules (the same on phone and server):
- **Daily answers:** one per day, and the earliest answer wins.
- **Flashcards:** the most recent review wins.
- **Game scores:** combined from both sides.
- **XP per day:** the higher value wins.
- **Streak days:** combined from both sides.

## 3. Project layout

```
app/src/main/java/com/sysdesign/app/
  SysDesignApp.kt, MainActivity.kt      app entry, simple dependency container
  data/model/        data classes (AppState, Question, Flashcard, …)
  data/content/      QuestionBank (60), FlashcardDeck (150), GameContent (flows + bottlenecks)
                     LearnLibrary (Learn topics), RoadmapLinks (Learn topic → roadmap.sh topics),
                     QuestionReading (question → Learn topic)
  data/local/        LocalStore: offline-first JSON state with atomic writes
  data/remote/       SyncApi (Ktor client) + merge logic; RoadmapStore (downloads roadmap.sh resources)
  data/ProgressRepository.kt   every progress change goes through here
  domain/Logic.kt    streaks, freezes, SM-2, levels, daily picker, stats
  notify/            notification channels, AlarmManager reminders, boot receiver
  work/SyncWorker.kt WorkManager background sync
  widget/            Jetpack Glance home-screen widget
  ui/theme/          "Blueprint" colour system and typography
  ui/components/     flame, progress ring, confetti, heatmap, charts, flow diagram, art
  ui/screens/        onboarding, home, question, cards, games, progress, settings
server/              Ktor + Exposed + Flyway + HikariCP server for Neon
```

## 4. Making changes

- **Add questions:** edit `data/content/QuestionBank.kt`. Write the correct answer in any position, because options are shuffled automatically per question.
- **Add flashcards:** add `"Term" to "Definition"` pairs in `FlashcardDeck.kt`.
- **Add game rounds:** edit `GameContent.kt`.
- **Change colours:** edit `ui/theme/Theme.kt` (`Palette`).
