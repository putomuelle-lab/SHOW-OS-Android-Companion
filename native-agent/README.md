# SHOW OS Android Companion — shared native-agent contract

This app is the Android user-consent and local-device companion for SHOW OS TINYFISH · BY MUELLE. It is not a remote-control backdoor and does not provide general unrestricted Android automation.

## Shared protocol
- Protocol ID: `showos-agent/v1`
- Contract snapshot: `native-agent/contract.json`
- Companion is a separate application and repository; it does not share app credentials, databases, secrets or release pipelines with SHOW OS or Academy.

## Current Android behaviour
- Connects only to the fixed Termux loopback bridge at `127.0.0.1:8768`.
- Health check is authenticated using the local agent token.
- Accessibility service remains passive and opt-in.
- No screen content is collected, no clicks or typing are executed, and no screen capture is performed.
- Token is held in memory only, can be cleared with the visible disconnect control, and is also cleared when the Activity is destroyed.
- Accessibility disclosure is shown before opening Android Settings; the current service remains passive and cannot retrieve window content.

## Equipment domains
The shared contract enumerates LX, SO, VIDEO and INFRA protocol families. This is a compatibility roadmap, not a claim that the phone controls all devices. The Android app can later present approved actions and notifications; physical equipment control must be implemented in separate model/firmware-specific adapters and approved by the operator.

## Safety
Never expose the local bridge beyond loopback. Never bypass Android consent screens. Screen capture requires Android MediaProjection consent. Accessibility must be opt-in, disclosed and scoped. Every consequential action must be approved visibly by the device owner. Emergency stop and disconnect must remain available.
