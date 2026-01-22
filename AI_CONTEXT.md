# AI_CONTEXT.md

## Application Goal

The purpose of this application is to provide a **simple, highly visible interval training timer** designed primarily for use on an Android tablet placed on the floor or a table during workouts.

The application focuses on:

* Station-based training
* Clear visual feedback visible from distance
* Minimal interaction during workouts
* Reliable timing and state transitions

It is intentionally **offline**, **lightweight**, and **single‑purpose**, avoiding unnecessary complexity.

---

## Version 1 — Implemented Features

### General

* Android application built with **Jetpack Compose**
* Designed specifically for **landscape tablet usage**
* No account, no persistence, no network usage
* Configuration is kept only while the app is running

---

### Setup Screen

* Initial configuration screen with modern wheel selectors

* Parameters:

    * **Rounds** (default: 3)
    * **Stations** (default: 6)
    * **Rest time (seconds)** (default: 18)
    * **Training time (seconds)** (default: 30)

* Number selection via native **NumberPicker wheels**

* Large fonts and spacing optimized for tablet screens

* Two‑column layout

* Configuration logic:

    * Values can be freely modified
    * Settings are only committed when pressing **Start**
    * Last used values are restored when returning from workout
    * App restart resets to defaults

---

### Workout Flow Logic

Workout sequence:

```
REST → TRAINING → REST → TRAINING → ... → FINISHED
```

Rules:

* Workout always starts with a **Rest phase**
* Each training phase corresponds to one station
* After completing all stations:

    * Next round begins
* Workout ends immediately after:

    * Last training phase of the final round
* No rest period after the final training

---

### Runtime Display

* Extremely large countdown timer visible from distance

* Large phase indicator text:

    * REST
    * TRAINING
    * FINISHED

* Top information bar:

    * `Round x / total`
    * `Station x / total`

---

### Color System (Distance‑Friendly)

| Phase                 | Background Color |
| --------------------- | ---------------- |
| Training              | Red              |
| Rest                  | Green            |
| Rest (last 3 seconds) | Yellow           |
| Finished              | Dark / black     |

Design goals:

* Immediate understanding from far away
* Each color has exactly one semantic meaning
* No ambiguous color reuse

---

### Audio Feedback

* Vibration disabled (tablet usage)
* Sound enabled using `ToneGenerator`

Sound rules:

* Short beep at:

    * 3 seconds remaining
    * 2 seconds remaining
    * 1 second remaining

* Long beep (~1 second) when phase changes

Same sounds are used for both rest and training transitions.

---

### System Behavior

* Screen is forced to stay on during workout
* Automatic cleanup when leaving workout screen
* Pause / Resume support
* Manual Stop returns to setup screen

---

## Version 2 — Planned Features

### Functional Enhancements

* Persist configuration using `DataStore` or `SharedPreferences`
* Optional vibration toggle
* Optional sound on/off toggle
* Separate sounds for:

    * Rest → Training
    * Training → Rest
    * Workout completed

---

### UI / UX Improvements

* Full immersive mode (hide system bars)
* Optional “no buttons” workout mode
* Tap anywhere to pause/resume
* Animated transitions between phases
* Optional progress indicators

---

### Training Features

* Countdown display in `mm:ss` for durations > 60 seconds
* Optional preparation countdown before first rest
* Custom station names
* Variable station durations

---

### Technical Improvements

* Split code into separate files:

    * Navigation
    * Setup UI
    * Workout UI
    * Timer engine

* Introduce a dedicated workout state machine

* Improve timer accuracy using monotonic time

---

## Design Philosophy

* **Clarity over features**
* **Visibility over decoration**
* **Reliability over animation**
* **One screen, one purpose**

The application is meant to function as a digital training clock —
not as a fitness platform.

---

*End of context document.*
