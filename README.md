# RickMortyKMP

[![CI](https://github.com/uzair332g/RickMortyKMP/actions/workflows/ci.yml/badge.svg)](https://github.com/uzair332g/RickMortyKMP/actions/workflows/ci.yml)

A Kotlin Multiplatform app for **Android, iOS and desktop** with one shared Compose UI and an **AI chat that looks up its answers in a real API**. Ask "Which Ricks are dead?" and an AI agent finds out by calling the app's own Kotlin functions.

Built by **Uzair Ahmed** · [LinkedIn](https://www.linkedin.com/in/uzaira/) · [uzair332@gmail.com](mailto:uzair332@gmail.com)

- One Kotlin codebase for three platforms: UI, ViewModels, data layer and AI agent
- An AI agent with 6 typed tools and automatic fallback between models
- A Ktor proxy on Google Cloud Run, so no API key ships in the app
- 61 unit tests, 20 UI tests and 16 screenshot tests; none call a real AI model

| Desktop: AI chat | Desktop: episodes |
| --- | --- |
| <img src="docs/screenshots/desktop-chat.png" width="420" alt="AI chat on desktop answering which Ricks are dead, with a link to each character"/> | <img src="docs/screenshots/desktop-episodes.png" width="420" alt="Episodes grouped by season in a wide desktop window"/> |

| Android: episodes | iOS: episode details | iOS: AI chat |
| --- | --- | --- |
| <img src="docs/screenshots/android-episodes.png" width="260" alt="Episodes grouped by season on Android"/> | <img src="docs/screenshots/ios-episode-detail.png" width="260" alt="Pilot episode on iOS with its 19 characters and their status"/> | <img src="docs/screenshots/ios-chat.png" width="260" alt="AI chat on iOS naming three dead Ricks, with a link to each character"/> |

<sub>The real app with live data: desktop, an Android phone and the iOS simulator.</sub>

## Try it

The desktop app is the quickest way, and the chat works without an API key. You need JDK 17 or 21 and the Android SDK (installed with Android Studio; on the command line, set `ANDROID_HOME`).

```shell
git clone https://github.com/uzair332g/RickMortyKMP.git
cd RickMortyKMP
./gradlew :composeApp:run
```

- **Android** (8.0 or newer): run `composeApp` from Android Studio
- **iOS** (needs a Mac with Xcode): open `iosApp/iosApp.xcodeproj` and run it on a simulator

The chat uses a free AI plan shared by everyone who tries the app. If the daily limit is used up, try again the next day or [use your own key](#use-your-own-ai-key). The first question can take a few seconds longer while the server starts.

## How the AI chat works

1. The app sends the question to a model through the proxy, which adds the API key.
2. The model is instructed to look facts up, so it asks the app to run a tool, such as a search for characters named "Rick" with the status "dead".
3. The app runs that search through the same data layer as its other screens.
4. The model writes the answer from the result. The app links characters and episodes only if a tool actually returned them, so a link can't point to something the model invented.

If a model is out of quota, down or too slow, the app asks the next one. The user sees live progress, can stop or retry, and gets a specific message for each type of error.

## Engineering decisions

**An API key in the logs, traced to its cause.** The Gemini key showed up in logcat when a request timed out: the library sent it in the URL, and the HTTP client put that URL in its error message. I moved the key to a header, masked secrets in the app's own logs and covered both with tests. Because any key inside an app can be extracted, I then built the proxy.

**A public proxy with limits.** The [server](server/README.md) accepts only the models the app uses, limits request size and daily use, and never passes on provider error texts, which can contain a key. App builds that use the proxy leave local keys out automatically.

**One tool call instead of many.** Season 2 has 167 different characters. Looking them up episode by episode made the agent run out of steps, so one tool answers "Who from season 2 is dead?" with one episode search and one batch request.

**AI code that can be tested.** The tools are plain Kotlin and run against fake repositories, the agent runs with a scripted mock model, and the proxy tests start a real server with only the AI providers mocked.

## Tech stack

| Area | Tools |
| --- | --- |
| App | Kotlin Multiplatform, Compose Multiplatform, Material 3, type-safe navigation |
| Architecture | Data, domain, presentation and UI layers; ViewModel, StateFlow, Coroutines, Koin |
| Networking and images | Ktor Client, kotlinx.serialization, Coil 3 |
| AI | [Koog](https://github.com/JetBrains/koog) agent; Groq (GPT-OSS) on the live server, Gemini also supported |
| Backend | Ktor Server, Docker, Google Cloud Run, Secret Manager |
| Testing | kotlin.test, Ktor MockEngine, Koog agents-test, Compose UI tests, Roborazzi, Robolectric |
| Code quality | ktlint with Compose rules, Detekt, GitHub Actions |

## Project structure

```text
composeApp/src/commonMain/   Shared app code
  data/                      API client, DTOs, mappers, repositories
  domain/                    Models, repository contracts, use cases
  ai/                        Agent, tools, model fallback, answer links
  presentation/              ViewModels and UI state
  ui/                        Screens, components, navigation, theme
  di/                        Koin modules
iosApp/                      iOS entry point
server/                      AI proxy, a separate Ktor project
```

## Tests

```shell
./gradlew :composeApp:jvmTest       # unit, UI and screenshot-render tests on desktop
./gradlew -p server test            # proxy tests
./gradlew spotlessCheck detekt      # static analysis
```

GitHub Actions runs the tests for Android, iOS and desktop on every pull request and every push to `main`. See [docs/testing.md](docs/testing.md) for running each platform and updating the reference screenshots.

## Limitations and next steps

- Answers appear all at once; streaming is a possible next step
- No offline cache yet
- The proxy's daily limits are kept in memory, so they reset when the server restarts

## Use your own AI key

Add this to `local.properties` in the project root and rebuild. One key is enough, from [Groq](https://console.groq.com/keys) or [Google AI Studio](https://aistudio.google.com/apikey).

```properties
AI_PROXY_URL=
GROQ_API_KEY=your_key_here
GEMINI_API_KEY=your_key_here
```

The empty `AI_PROXY_URL=` turns the proxy off. Your keys are then compiled into the app, so don't share those builds.

## Credits

Data and images come from the public [Rick and Morty API](https://rickandmortyapi.com/). This is an unofficial fan project for learning and portfolio use. Rick and Morty belongs to its respective owners.
