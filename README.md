# 📸 SnapNag

> Tap. Snap. Nag. — the lazy way to delegate chores to your favourite person.

Open the app, hit the big button, take a photo of the thing that needs doing,
and it flies straight to one pre-chosen person on WhatsApp. No typing, no
"can you pleeease", just a picture and a cheeky one-liner for your own
amusement.

## What it does

- **One-tap snap → send.** Big round shutter button. Snap a photo and the app
  hands it straight to WhatsApp, pre-aimed at your chosen contact.
- **Pick your target once.** In Settings, choose a person from your contacts.
  It's remembered, so next time it's just: open → snap → done.
- **A different look every single launch.** The background colour is generated
  from the exact moment you open the app (down to the millisecond), and the
  hex code is shown on screen — `today's vibe: #A3F0B1`.
- **30 funny acknowledgement quips.** When you fire off a snap, the app shows a
  random cheeky line in a bubble ("Consider them officially nagged. You're
  welcome."). These are **shown locally only — never sent** to anyone.
- **Custom logo** — a little camera with a nagging speech bubble. 🟠

## Sending: one tap, or genuinely zero extra taps

WhatsApp has no public API to send a message, so SnapNag opens the chat with the
photo already attached. There are two modes:

**Default (no special permission):**

> Snap → WhatsApp opens **in your person's chat with the photo attached** → you
> tap Send once.

**One-tap auto-send (optional):** Turn on **SnapNag Auto-Send** in Settings (it
opens Android's Accessibility settings). SnapNag then taps WhatsApp's **Send**
button for you, so the only thing you touch is the shutter.

> This uses Android's Accessibility Service — the same mechanism the "auto-call
> on WhatsApp" apps use. It's a "robot finger" that simulates the tap; there is
> no official API for it. It only acts **inside WhatsApp**, and only in a short
> window **right after you snap**. It can break if WhatsApp changes its UI, in
> which case you just tap Send yourself (the default flow still works).

The contact pre-selection uses WhatsApp's `jid` mechanism, which works best when
the saved contact number includes the full international code (e.g. `+9198...`).
If WhatsApp can't resolve the number it falls back to its own contact picker.

## 📥 Getting the APK (no Android Studio needed)

This repo builds the APK for you on **GitHub Actions**:

1. Push to any branch (already configured).
2. Open the **Actions** tab → the latest **Build SnapNag APK** run.
3. Download `SnapNag-debug-apk` from the run's **Artifacts**, *or* grab it from
   the auto-created **Release** (`build-<number>`).
4. Copy `app-debug.apk` to your phone and install it (you'll need to allow
   "install from unknown sources").

> It's a **debug-signed** APK — perfect for personal use. For Play Store
> distribution you'd swap in a release signing key.

## 🛠 Building locally (optional)

Requires the Android SDK + JDK 17:

```bash
./gradlew assembleDebug
# output: app/build/outputs/apk/debug/app-debug.apk
```

## Tech

- Kotlin, Android Views, minSdk 26, target/compileSdk 34
- AndroidX (core, appcompat, activity, constraintlayout) + Material 3
- Gradle 8.7, Android Gradle Plugin 8.5.2

## Permissions

- **Camera** — to take the snap.
- **Contacts** — only to let you pick who to nag (read once, stored locally).
- **Accessibility (optional)** — only if you enable one-tap auto-send; used
  solely to tap WhatsApp's Send button for you.

Everything stays on your phone; SnapNag has no server.
