# Privacy

Rick & Morty AI is a portfolio project. It has no accounts, no analytics and no ads.

## What leaves your device

| When | What is sent | To whom |
| --- | --- | --- |
| Browsing episodes and characters | Normal web requests for data and images | The public [Rick and Morty API](https://rickandmortyapi.com/) |
| Asking the AI chat | Your question and the earlier messages in the chat | This app's [proxy server](server/README.md) on Google Cloud Run in the EU (Belgium) |
| The proxy answering | The same messages, plus the data the app looked up for the answer | An AI provider, currently [Groq](https://groq.com/privacy-policy/) |

Every service on this list sees your IP address, as with any web request.

## What is kept

- **On your device:** nothing. The chat is cleared when you leave it or close the app.
- **On the proxy:** your questions are not saved or logged. To enforce its limits, it counts requests per IP address in memory; the counts reset every day and whenever the server restarts. Its own logs contain only the AI provider's status codes.
- **Google Cloud:** Cloud Run keeps standard request logs (time, IP address, status and similar metadata, not the content) for up to 30 days.
- **The AI provider:** handles requests under its own privacy policy, linked above.

Don't share personal information in the chat.

## Builds with your own key

If you build the app with your own API key and no proxy, as described in the [README](README.md#use-your-own-ai-key), questions go straight from your device to Groq or Google, under their privacy policies.

## Contact

Questions: [uzair332@gmail.com](mailto:uzair332@gmail.com)
