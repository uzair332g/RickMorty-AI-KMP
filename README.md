# RickMorty-AI-KMP

[![CI](https://github.com/uzair332g/RickMorty-AI-KMP/actions/workflows/ci.yml/badge.svg)](https://github.com/uzair332g/RickMorty-AI-KMP/actions/workflows/ci.yml)

One Kotlin codebase for **Android, iOS and desktop**, with an **AI chat that looks up its answers in a real API**. Ask "Which Ricks are dead?" and an AI agent finds out by calling the app's own Kotlin functions.

[LinkedIn](https://www.linkedin.com/in/uzaira/) · [uzair332@gmail.com](mailto:uzair332@gmail.com)

<img src="docs/screenshots/hero.png" width="100%" alt="The app on three platforms: Pilot episode details on Android, the episode list on desktop, and the shared AI chat answering which Ricks are dead, with links to five of them"/>

- **Shared code:** UI, ViewModels, data layer and AI agent
- **AI agent:** 6 lookup tools + `give_answer`, and automatic fallback between models
- **Backend:** a Ktor proxy on Google Cloud Run, so no API key ships in the app
- **Tests:** 75 unit, 22 UI and 16 screenshot tests on each platform; none call a real AI model

## How the AI chat works

<p align="center">
  <img src="docs/RickMorty-chat-demo.gif" width="280" alt="Asking for 5 dead Ricks on Android: the agent searches characters, answers with links, and a tap opens Adjudicator Rick"/>
</p>

1. The app sends the question to a model through the proxy, which adds the API key.
2. The model is instructed to look facts up, so it asks the app to run a tool, such as a search for characters named "Rick" with the status "dead". If it answers before looking anything up, the app sends the answer back once and tells it to look first.
3. The app runs that search through the same data layer as its other screens.
4. The model finishes by calling a `give_answer` tool with the answer and the IDs of the characters and episodes it names. The app links only IDs that a tool actually returned, so a link can't point to something the model invented.

Earlier turns are sent as separate user and assistant messages, so follow-up questions like "Which of them appears most?" work.

If a model is out of quota, down or too slow, the app asks the next one. The user sees live progress, can stop or retry, and gets a specific message for each type of error. Opening the chat wakes the proxy, so the first question doesn't wait for it to start.

## By the numbers

| | |
| --- | --- |
| Shared code | **98%** of app code is in `commonMain` (platform folders hold only entry points) |
| Android release APK | **3.6 MB** with R8, down from 20.7 MB without it |
| AI answer | **1.2–1.7 s** for questions that need 1–2 tool calls, end to end through the proxy |
| Proxy round trip | **~0.17 s** when warm; about 3 s on a cold start, since it scales to zero |
| AI API keys in the app | **0**; the proxy adds them on the server |

Answer and proxy times were measured from Europe against the live server with a handful of requests, so treat them as typical, not as benchmarks.

## Architecture

<img src="docs/architecture.svg" width="100%" alt="Architecture diagram: Android, iOS (Swift) and Desktop (JVM) shells share Kotlin Multiplatform code in commonMain (Compose UI, ViewModels, Use cases, Repositories, and a Koog AI agent with 6 lookup tools plus give_answer). Repositories call the Rick and Morty API over REST. The Koog agent calls a Ktor proxy on Cloud Run with no API key; the proxy reads keys from Secret Manager and forwards to Groq (GPT-OSS 120B primary, 20B fallback), with Gemini off (paid tier required in EU)."/>

The agent's tools call the same use cases as the screens, so an AI answer and the episode list can't disagree about the data.

## Engineering decisions

**An API key in the logs, traced to its cause.**
*Before:* the Gemini key showed up in logcat when a request timed out. The library sent it in the URL, and the HTTP client put that URL in its error message.
*After:* the key goes in a header, the app masks secrets in its own logs, and tests cover both. Because any key inside an app can be extracted, I then built the proxy, so release builds contain no key at all.

**One tool call instead of many.**
*Before:* "Who from season 2 is dead?" meant one lookup per episode. Season 2 has 10 episodes and 167 different characters, and each episode lookup returned at most 20 character IDs, so the agent ran out of steps and still missed characters.
*After:* one tool does it with one episode search and one batch request: 2 API calls, no missed characters.

**A public proxy with limits on abuse and cost.** The [server](server/README.md) accepts only the app's models, a single answer per call and at most 4,096 output tokens. It limits request size, calls per minute and calls per day, and never passes on provider error texts, which can contain a key. It doesn't fix the prompt on the server, so the limits cap what misuse can cost rather than prevent it.

**A release build that is shrunk and quiet.** R8 cut the APK from 20.7 MB to 3.6 MB; I checked the shrunk build on an emulator, including a full AI answer. Request logging runs only in debug builds, and all HTTP clients share one connection pool.

**Structured answers despite a provider limit.** Groq can't combine a JSON response format with tool calls, so the model ends each question by calling a `give_answer` tool. Its arguments carry the text and the IDs to link, with no extra request. If a model replies in plain text instead, the app falls back to matching names.

**AI code that can be tested.** The tools are plain Kotlin and run against fake repositories, the agent runs with a scripted mock model, and the proxy tests start a real server with only the AI providers mocked.

## Try it

The desktop app is the quickest way, and the chat works without an API key. You need JDK 17 or 21 and the Android SDK (installed with Android Studio; on the command line, set `ANDROID_HOME`).

```shell
git clone https://github.com/uzair332g/RickMorty-AI-KMP.git
cd RickMorty-AI-KMP
./gradlew :composeApp:run
```

- **Android** (8.0 or newer): run `androidApp` from Android Studio
- **iOS** (needs a Mac with Xcode): open `iosApp/iosApp.xcodeproj` and run it on a simulator

Chat questions go through the proxy to Groq; nothing is saved and there is no tracking. See [PRIVACY.md](PRIVACY.md).

The chat uses a free AI plan shared by everyone who tries the app. If the daily limit is used up, try again the next day or [use your own key](#use-your-own-ai-key). The first question can take a few seconds longer while the server starts.

## Tech stack

| Area | Tools |
| --- | --- |
| App | Kotlin Multiplatform, Compose Multiplatform, Material 3, type-safe navigation |
| Architecture | Data, domain, presentation and UI layers; ViewModel, StateFlow, Coroutines, Koin |
| Build | AGP 9 (`com.android.kotlin.multiplatform.library`), Gradle 9.3, built-in Kotlin |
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
androidApp/                  Android entry point
iosApp/                      iOS entry point
server/                      AI proxy, a separate Ktor project
```

## Tests

```shell
./gradlew :composeApp:jvmTest       # unit and UI tests on desktop
./gradlew -p server test            # proxy tests
./gradlew spotlessCheck detekt      # static analysis
./gradlew :androidApp:assembleRelease  # shrunk Android build with R8
```

GitHub Actions runs the tests for Android, iOS and desktop on every pull request and every push to `main`, and also builds the R8 release APK and the proxy's Docker image. See [docs/testing.md](docs/testing.md) for running each platform and updating the reference screenshots.

## Trade-offs and next steps

- **AI quality evaluation.** Tests cover the agent with a scripted model. Next: a set of real questions run against the live models, scoring tool choice and grounding.
- **Streaming answers.** Answers arrive in 1–2 s with live progress per tool call, so streaming was left for later; longer answers would benefit from it.
- **Offline cache.** Data is loaded fresh each time; SQLDelight would add an offline episode list and saved chats.

## Use your own AI key

Add this to `local.properties` in the project root and rebuild. One key is enough, from [Groq](https://console.groq.com/keys) or [Google AI Studio](https://aistudio.google.com/apikey).

```properties
AI_PROXY_URL=
GROQ_API_KEY=your_key_here
GEMINI_API_KEY=your_key_here
```

The empty `AI_PROXY_URL=` turns the proxy off. Your keys are then compiled into the app, so don't share those builds. If both keys are set, Groq runs first and Gemini is used as the fallback. If there is neither a proxy nor a key, the chat says the assistant isn't available, and the log says which setting is missing.

Debug builds, and the desktop app started with `./gradlew :composeApp:run`, log network requests; release builds don't.

## License

[MIT](LICENSE)

## Credits

Data and images come from the public [Rick and Morty API](https://rickandmortyapi.com/). This is an unofficial fan project. Rick and Morty belongs to its respective owners.
