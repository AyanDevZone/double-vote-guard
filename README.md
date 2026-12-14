# Step-up check for the registration table

![arm64](https://img.shields.io/badge/ABI-arm64--v8a-lightgrey) ![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF) ![MIT](https://img.shields.io/badge/license-MIT-green)

## Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Policy reference](#policy-reference)
- [Build and run](#build-and-run)
- [See also](#see-also)

## Overview

Asks a member for a face check only when a risk rule fires, so most sessions are never interrupted.

`RiskRules.needsFace` looks at the event (amount, new device, unusual hour, location jump). If it fires, the `StepUpViewModel` moves to `NeedFace`, runs identify with liveness, and only clears the session when the face matches the account that is signed in.

## Architecture

```
  Event --> RiskRules --> (none) --> Cleared
                    |
                    +--> NeedFace --> identify + liveness --> Cleared / Blocked
```

Files:

- `App.kt`
- `FaceSdk.kt`
- `MainActivity.kt`
- `Policy.kt`
- `RiskRules.kt`
- `StepUpViewModel.kt`
- `Ui.kt`

## Policy reference

| Setting | Value | What it does |
|---|---|---|
| `Policy.MATCH` | 0.82 | similarity needed to count as the same member |
| `Policy.LIVENESS` | 0.55 | liveness score needed before a match is even tried |
| `Policy.COOLDOWN_SEC` | 8 | seconds before the same member can trigger again |
| `Policy.MAX_FAILS` | 3 | failed tries before it hands over to a person |

## Build and run

- **SDK:** Download the Android SDK from the FaceOnLive repo (https://github.com/FaceOnLive/Face-Recognition-SDK-Android) and copy the aar files into `app/libs/`.
- **Licence:** You need a licence key. The machine code comes from `FaceSdk.machineCode(context)`; put the key you get back in `local.properties` as `face.license`.
- **Build:** Import the project in Android Studio. It builds with compileSdk 34 and minSdk 24.
- **Device:** Run it on a real arm64 phone. The emulator camera is not good enough for liveness.
- **Try it:** Press the two buttons: a small action clears at once, the big one from a new device asks for a face check.

## See also

- Built on the on-device FaceOnLive SDK ([Android SDK](https://github.com/FaceOnLive/Face-Recognition-SDK-Android), [liveness SDK](https://github.com/FaceOnLive/Face-Liveness-Detection-SDK-Android)). Nothing is uploaded for the check itself.
- If a face check is only one step in your onboarding (ID scan, liveness, then match), the [idv-agent](https://github.com/faceonlive/idv-agent) repo chains those together on the server side.
