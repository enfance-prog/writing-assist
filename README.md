# enfance Writing Assist

[日本語版 README](./README.ja.md)

**enfance Writing Assist** is an Android app that rewrites your text on your phone — privately, without sending it to the cloud.

Choose a preset (proofreading, email, summary, and more) or write your own instruction. The AI runs entirely on your device after you download a language model once.

Repository: [github.com/enfance-prog/writing-assist](https://github.com/enfance-prog/writing-assist)

## What you can do

- Fix typos and polish Japanese or English text
- Turn notes into bullet-point summaries or meeting minutes
- Draft friendly emails in Japanese or natural American English
- Translate, shorten for social posts, or apply a custom style
- Send text from another app (select text → open Writing Assist → paste the result back)

All processing happens **on your phone**. Your text is not uploaded to a server for rewriting.

## Requirements

| Item | Recommendation |
|------|----------------|
| Android version | Android 12 or later |
| RAM | 6 GB or more (8 GB+ for the larger model) |
| Storage | About 3–6 GB free for the AI model (one-time download) |
| Internet | Needed only for the first model download (Wi-Fi recommended) |

## Install the app

### Option A — Install a release APK (easiest)

When a release is published on [GitHub Releases](https://github.com/enfance-prog/writing-assist/releases), download the APK to your phone and open it. Allow installation from unknown sources if your device asks.

### Option B — Build from source (developers)

1. Install [Android Studio](https://developer.android.com/studio)
2. Clone this repository
3. Open the project in Android Studio
4. Connect your phone with USB debugging enabled
5. Run **Run ▶ app**

```bash
git clone https://github.com/enfance-prog/writing-assist.git
cd writing-assist
# Open in Android Studio, or:
./gradlew assembleDebug
```

The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Set up the AI model (first launch)

On first launch you will be asked to download an AI model.

| Model | Size | Best for |
|-------|------|----------|
| **Gemma 4 E2B** (recommended) | ~2.6 GB | Most phones, good speed |
| **Gemma 4 E4B** (optional) | ~3.7 GB | Higher quality, needs more RAM |

1. Tap **Download and set up** for E2B (recommended)
2. Wait for the download to finish (Wi-Fi is strongly recommended)
3. When the main screen appears, you are ready

You can switch models later from **Model settings** in the app.

### Install models with a computer (optional)

If you already have `.litertlm` files on your PC, you can copy them to the phone with [ADB](https://developer.android.com/tools/adb):

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk

adb push gemma-4-E2B-it.litertlm /data/local/tmp/
adb shell run-as com.enfance.mushroomai mkdir -p files/models
adb shell run-as com.enfance.mushroomai cp /data/local/tmp/gemma-4-E2B-it.litertlm files/models/
```

Repeat for `gemma-4-E4B-it.litertlm` if you want the larger model.

Model files are **not** stored in this Git repository because they are very large.

## How to use

### From the app directly

1. Open **enfance Writing Assist**
2. Type or paste text in the input area
3. Tap a preset (e.g. **Proofread**, **Email (EN)**) or enter a custom instruction
4. Tap **Rewrite with AI**
5. Copy, share, or edit the result

### From another app (recommended for keyboards & notes)

1. In any app, **long-press to select** the text you want to rewrite (use confirmed text, not half-finished input)
2. Open the **⋮** or **Share** menu
3. Choose **enfance Writing Assist** (or **Process text**)
4. Pick a preset and run the rewrite
5. Tap **Replace selected text** to send the result back (when available)

## Presets (examples)

| Preset | Use case |
|--------|----------|
| Proofread | Fix spelling and grammar |
| Bullet summary | Topic line + up to 5 bullets + details |
| Email (JA / EN) | Polite, easy-to-reply messages |
| To English / To Japanese | Natural translation |
| Summary, Casual, SNS, Minutes, Title ideas | Common writing tasks |

For special requests, use **Custom prompt** (e.g. “make it Kansai dialect”).

## Model settings

Open **Model settings** from the main screen:

- **CPU** (default) — works on most devices
- **GPU** — faster on supported phones only
- Switch between E2B and E4B if both are installed

## Privacy

- Text is processed **on device** by the downloaded model
- No account is required
- Network is used for the initial model download and optional Hugging Face URLs configured in the app

## License

This project is licensed under the [MIT License](./LICENSE).

## Acknowledgments

- [Gemma](https://ai.google.dev/gemma) by Google
- [LiteRT-LM](https://ai.google.dev/edge/litert-lm) for on-device inference
- Model weights: [litert-community on Hugging Face](https://huggingface.co/litert-community)
