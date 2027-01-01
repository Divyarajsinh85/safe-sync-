# safe-sync-
safe sync
# SafeSync

SafeSync is a lightweight Android emergency alert app that lets users send quick SOS check-in alerts with their live GPS location via email, complete with home-screen widgets and a Google Apps Script backend.

## Features

- **One-Tap SOS Alerts:** Sends an emergency message with a clickable Google Maps location link (`lat, lng`) to a trusted contact.
- **Home-Screen Widgets:** Includes both standard (`SafeSync box`) and round (`SafeSync round`) widgets for rapid access.
- **Foreground Services:** Dedicated background handling for location tracking (`.Sos`) and remote messaging (`.Receiver`).
- **Rate-Limited Backend:** Built-in Google Apps Script endpoint (`backend/Code.gs`) with daily/per-contact limits, a 30-second cooldown, and temporary 5-minute alert polling.

## Project Structure

```text
safe-sync-/
├── .gitignore
├── README.md
├── AndroidManifest.xml
├── assets/
│   ├── i.ttf
│   └── r.ttf
├── res/
│   ├── drawable/
│   │   ├── icon.png
│   │   └── logo.png
│   ├── layout/
│   │   ├── widget.xml
│   │   └── widget_round.xml
│   ├── raw/
│   │   ├── tap1.wav
│   │   ├── tap2.wav
│   │   └── tap3.wav
│   └── xml/
│       ├── widget_info.xml
│       └── widget_round_info.xml
├── src/
│   └── app/
│       └── safesync/
│           ├── Main.java
│           ├── Receiver.java
│           ├── RoundWidget.java
│           ├── Sos.java
│           ├── Ui.java
│           └── Widget.java
└── backend/
    └── Code.gs
