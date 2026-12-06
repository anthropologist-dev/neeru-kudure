# 🐴💧 ನೀರು ಕುದುರೆ (Neeru Kudure) — Kannada Water Reminder

An Android app (Android 8.0+) that calls out a cheerful, funny reminder **in Kannada**, by name, to drink one glass of water — every hour from 7 AM to 9 PM by default.

## Features
- 🔊 Kannada voice announcement using the phone's text-to-speech (Google TTS)
- 🙋 Says your name, e.g. *"ಹಲೋ ಸುವ್ರತ್! ನಿಮ್ಮ ಕಿಡ್ನಿ ಈಗಷ್ಟೇ ಫೋನ್ ಮಾಡಿತ್ತು. ಅರ್ಜೆಂಟ್ ಆಗಿ ಒಂದು ಲೋಟ ನೀರು ಬೇಕಂತೆ!"*
- 😄 25 built-in lines (special good-morning line for the first reminder, good-night line for the last), never the same line twice in a row
- ✍️ Add your own lines in the app (use `{name}` where the name should go)
- ⏰ Configurable: start time, end time, every 30/45/60/90/120 min, days of the week
- ✅ Notification with a **"ಕುಡಿದೆ ✓ Drank"** button and a daily glass counter
- 🔕 Stays quiet when the phone is on silent (unless you turn on "speak even when silent")
- 🔁 Survives reboot, app update and time-zone changes

## Get the APK

**Option A — GitHub (no setup):** push this folder to a GitHub repo. The included workflow
(`.github/workflows/build-apk.yml`) builds the APK automatically. Open the **Actions** tab → latest run →
download **NeeruKudure-apk**, unzip, and install `app-debug.apk` on the phone (allow "Install unknown apps").

**Option B — Android Studio:** File → Open → this folder → wait for Gradle sync → Run ▶ (or Build → Build APK).

## First-time setup on the phone
1. Open the app, allow notifications.
2. Type your name **in Kannada letters** (e.g. ಸುವ್ರತ್) — English spelling may be pronounced oddly.
3. Tap **Test voice now**. If it says the Kannada voice is missing, tap **Install Kannada voice** →
   Google Text-to-speech → Install voice data → ಕನ್ನಡ → download.
   (Get *Speech Services by Google* from the Play Store if your phone doesn't have it.)
4. Tap **Save & start reminders**.
5. On Xiaomi / Oppo / Vivo / Realme / Samsung: open **Battery settings** and set the app to *No restrictions*,
   otherwise the phone may kill the reminders.

## Changing the jokes
Edit `app/src/main/java/com/neerukudi/reminder/Messages.kt` — `MORNING`, `REGULAR`, `NIGHT` lists.

## Code map
| File | What it does |
|---|---|
| `MainActivity.kt` | Settings screen |
| `Scheduler.kt` | Works out the next slot and sets an exact alarm |
| `Receivers.kt` | Alarm fires → notification + voice; "Drank" button; reboot re-scheduling |
| `ReminderService.kt` | Short foreground service that keeps the app alive while speaking |
| `Speaker.kt` | Kannada text-to-speech, audio ducking, voice check |
| `Messages.kt` | All Kannada reminder lines |
| `Prefs.kt` | Saved settings and glass counter |
