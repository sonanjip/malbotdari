# Malbotdari (말벗다리)

[한국어](README.ko.md)

An on-device chat assistant for Android: no account, no internet, nothing leaves the phone. **말벗** is someone to talk to, **다리** a bridge: the assistant bridges your apps. *My Assistant, Local, Bridging Other Tools · Dialog Across Records & Indexes.*

<p>
<img src="docs/images/demo.gif" width="260" alt="Send a question and expand the Nunsori search result after the answer appears.">
<img src="docs/images/demo-imagegen.gif" width="260" alt="Ask for a watercolor illustration and save the resulting image to the gallery.">
</p>

*Send a question and expand the Nunsori search result after the answer appears.*

Emulator demos with sample model responses and a sample generated image.

| Part | App | What it does |
|---|---|---|
| Chat | **Malbotdari** (this repository) | Conversations, scheduled tasks, approval cards |
| AI model | [OndolSaem](https://github.com/sonanjip/ondolsaem) (required) | Downloads and runs models on the phone: chat (Gemma 4, Qwen3.5, LFM3), decisions, and image generation |
| Your files | [Nunsori](https://github.com/sonanjip/nunsori) (optional) | Indexes photos, documents, audio and video; the assistant searches and reads them through it |
| Your notes | [Jogakbo](https://github.com/sonanjip/jogakbo) (optional) | Memos, saved web pages and videos, recordings with summaries; the assistant searches and reads them through it |

## Features

| Feature | What it does |
|---|---|
| Chat & tools | Per-chat history with pinning, Markdown answers with copy and share, your own instructions, local document, audio and image attachments with pre-copy share review, and on-device image generation (`generate_image`) with inline preview |
| Your files (with Nunsori) | Search and read indexed files, source cards with the Nunsori label and file name under answers, people by the names you gave in Nunsori, "Ask in chat" from Nunsori's search |
| Your notes (with Jogakbo) | Search and read notes and their summaries (`search_notes`, `read_note`); a tap on a found note opens it in Jogakbo |
| Cards you approve | Calendar events and contacts (the system app opens prefilled), moving or trashing files (done by Nunsori) |
| Scheduled tasks | Later, repeatedly or when Nunsori indexes a matching file; results posted to the chat and notified. New files are matched by similarity or, if chosen in Settings, by OndolSaem's decision model (yes/no per file with text, or direct image decision for photos/videos without OCR when using vision models) |
| Privacy | No `INTERNET` permission; the companion apps are reached over Android's on-device IPC |

English and Korean UI, dark mode.

## Requirements

Android 10 or newer (minSdk 29), OndolSaem with a chat model downloaded, Nunsori 0.10.0 or newer for file features, Jogakbo 0.1.0 or newer for notes.

## Build

```sh
source scripts/env.sh
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
```

The SDKs come from JitPack; to build against sibling checkouts see [docs/development.md](docs/development.md).

## Docs

[User guide](docs/user-guide.md) · [Chat](docs/chat.md) · [Architecture](docs/architecture.md) · [Privacy](docs/privacy.md) · [Development](docs/development.md) · [Roadmap](docs/roadmap.md)

## About the name

**말벗다리 (Malbotdari)** joins **말벗** (*malbeot*, someone to talk to, a companion in conversation) and **다리** (*dari*, a bridge). The app is both: an assistant you talk with, and a bridge that reaches into your other apps (files through Nunsori, notes through Jogakbo, models through OndolSaem) to answer from them. *Malbeot* and *dari* were two separate candidates; they were joined so the name is distinctive. The English spelling uses *bot* instead of the standard romanization *beot*: it is easier to read and hints that this is a chat app ("mal-bot-da-ree").

The two parts have their own backronyms: **MALBOT**, My Assistant, Local, Bridging Other Tools, and **DARI**, Dialog Across Records & Indexes.

## License

Apache License 2.0, see [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Files and notes can be attached from Nunsori and Jogakbo. The model searches inside each attachment for relevant passages, and requests image previews with `view_image` (vision model required; two images per question).

Android selected-text actions open a quoted attachment; sharing can open an editable draft with text or up to ten images.

Local files shared or picked in chat can be processed for search: text, PDF, Office/OpenDocument, images (OCR), and audio (transcription). Processing uses OndolSaem models and stays on device; a failed attachment can be retried.

Local attachments are processed automatically; sending waits for processing or for failed imports to be resolved.

Unsent drafts retain their text and selected file or note references when another share opens a chat.

Incoming file shares can be reviewed and selectively excluded before copying; unsupported items and size limits are shown individually.
