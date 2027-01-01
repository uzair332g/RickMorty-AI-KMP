# AI Proxy

A small Ktor server that lets the app use AI models without shipping an API key. It runs on Google Cloud Run.

The live server uses **Groq**. Gemini is supported too, but turned off because it needs a paid plan for public apps in the EU.

## Why It Exists

Any key inside an app can be extracted, even from a release build. The proxy keeps the keys on the server, so anyone can clone or install the app and use the chat right away.

It only forwards model calls. The agent, its tools, and the choice of which model to try next stay in the shared app code, so the app only needed a different base URL.

## How It's Protected

- **Only known models:** requests for any model the app doesn't use are refused before they reach a provider
- **Cost per call:** one answer per call and at most 4,096 output tokens, so a single request can't burn the quota
- **Limits:** a maximum request size, a per-minute limit per client, and daily limits per client and in total
- **No leaked errors:** provider error texts can contain the API key, so the app only gets the status code, and only that is logged
- **Spoofed addresses:** clients are counted by the address Cloud Run adds itself, not by values a caller can make up. An IPv6 /64 network counts as one client
- **Least privilege:** keys are stored in Secret Manager, and the server's account only has access to the ones it uses

A rejected key or a provider outage reaches the app as a server error, so it can switch to the next model by itself.

## Endpoints

| Endpoint | Purpose |
| --- | --- |
| `GET /health` | Health check |
| `POST /groq/v1/chat/completions` | Forwards to Groq |
| `POST /gemini/v1beta/models/{model}:generateContent` | Forwards to Gemini |

Only the app's models are allowed, a call must ask for one answer, and its output is capped at 4096 tokens (`max_completion_tokens` / `maxOutputTokens`). Other calls get `400` and cost nothing.

## Configuration

Set with environment variables. A provider without a key answers `503`, and the app skips it.

| Variable | Default | Purpose |
| --- | --- | --- |
| `GROQ_API_KEY` | none | Turns on Groq |
| `GEMINI_API_KEY` | none | Turns on Gemini |
| `CALLS_PER_CLIENT_PER_DAY` | 30 | Model calls per client; a question usually takes 2-3 |
| `CALLS_PER_DAY` | 200 | Model calls in total |
| `CALLS_PER_CLIENT_PER_MINUTE` | 10 | Stops one client from using its day in a burst |
| `PORT` | 8080 | Set by Cloud Run |

Numbers must be positive whole numbers; anything else stops the server at start with a message naming the variable.

## Run And Test

From the project root:

```shell
GROQ_API_KEY=your_key ./gradlew -p server run
./gradlew -p server test
```

To use it from the desktop app, put `AI_PROXY_URL=http://localhost:8080` in `local.properties` and rebuild. The tests start a real server and mock only the AI providers.

## Deploy

With the key in Secret Manager as `groq-api-key`, and a service account that can read it:

```shell
gcloud run deploy ai-proxy \
  --source server \
  --region europe-west1 \
  --service-account ai-proxy@PROJECT_ID.iam.gserviceaccount.com \
  --set-secrets GROQ_API_KEY=groq-api-key:latest \
  --max-instances 1 \
  --allow-unauthenticated
```

Then set the service URL as `AI_PROXY_URL` in `gradle.properties`.

## Trade-offs

- **Limits are kept in memory.** That's simple and needs no database, but they reset when the server restarts and only work with one instance. A shared store such as Redis or Firestore would fix both.
- **There is no login.** People behind the same IP address share a limit. Anonymous sign-in would be the next step.
- **No app attestation.** App Check would block other clients, but also anyone who builds this project from source.
- **It's a separate Gradle build.** It shares almost no code with the app, and this way it builds without the Android SDK.
