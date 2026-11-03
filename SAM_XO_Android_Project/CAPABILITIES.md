# SAM XO capability plan

| Capability | Offline starter | Online / later integration |
|---|---|---|
| Local notes and tasks | Yes | Sync can be added optionally |
| Basic command routing | Yes | More intents can be added |
| Text-to-speech | Usually, with installed TTS data | Cloud voices optional |
| Speech-to-text | Depends on installed Android recognizer/language pack | Online recognizer may be used by Android |
| General AI chat | Not included in starter | Add a user-configured AI API, or add a local model for offline chat |
| Web search/current facts | No | Yes, via a search provider |
| Open supported apps | A few explicit shortcuts | Expand with intents and user permissions |
| Wake phrase while backgrounded | No | Separate foreground-service/wake-word design required |
| Control arbitrary apps/settings | No | Only where Android APIs and permissions permit |

## Suggested hardware approach
Treat the Motorola's RAM Boost as virtual memory, not as equivalent physical RAM. Begin with the starter, then benchmark a small quantized local model. Offer model selection and clear storage requirements; do not automatically download a multi-gigabyte model on mobile data.
