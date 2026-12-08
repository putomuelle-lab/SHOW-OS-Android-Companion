# SHOW OS Android Companion

Independent native Android companion for the SHOW OS ecosystem.

## Repository boundaries

This is a separate application and repository. It must not share source files, credentials, databases, deployment targets, or release workflows with:

- SHOW OS: https://github.com/putomuelle-lab/Show-OS
- SHOW OS Academy: https://github.com/putomuelle-lab/Academy-Show-OS-

## Purpose

Provide an Android-native, user-controlled companion that can expose explicitly granted accessibility capabilities to an authenticated local controller.

## Safety model

- Accessibility is opt-in and must be enabled by the device owner in Android Settings.
- Explain the exact capabilities before opening Accessibility Settings.
- Never enable Accessibility or screen capture silently.
- Require a visible, per-action approval before performing consequential actions.
- Do not accept arbitrary shell commands, code execution, file deletion, app installation, or hidden background control.
- Bind any local development bridge to loopback only; never expose it to a LAN or the public Internet.
- Keep pairing secrets in Android Keystore where practical; never commit secrets.
- Provide a prominent stop/disconnect control and an auditable action history.
- Screen capture, if implemented, must use Android MediaProjection and its system consent flow.
- Collect the minimum accessibility data needed for the action; do not persist screen text by default.

## Current integration status

The existing Termux Universal Agent at 127.0.0.1:8768 currently provides an authenticated health endpoint. Its desktop screenshot/action endpoints depend on PyAutoGUI and are unavailable on Android. It does **not** yet expose a native Android Accessibility bridge protocol.

The Companion must therefore be developed and tested independently first. A versioned, authenticated, loopback-only protocol between the app and the Termux agent is a later integration milestone; do not assume the current agent can control Android.

## Planned milestones

1. Native Kotlin app shell and build configuration.
2. Permission education screen and explicit link to Accessibility Settings.
3. Accessibility service with read-only diagnostics first.
4. User-confirmed, allowlisted UI actions.
5. Optional screen capture using MediaProjection consent.
6. Versioned local pairing protocol with the Termux agent.
7. Automated tests, security review, and signed release.

## Development

The initial project scaffold is being added incrementally. Build and install instructions will be documented after the Gradle project and Android SDK configuration are in place.
