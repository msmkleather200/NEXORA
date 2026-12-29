# MARUF GLORY — NEXORA safe-port boundary

## Source and confirmed recovery

Source: user-provided `MARUF GLORY (1).apk`.

The APK contains a Chaquopy Python 3.11 payload:
- `assets/chaquopy/app.imy` contains `launcher.pyc` and `accounts.json`.
- `assets/bot.enc` is an encrypted Python payload.
- The Android DEX contains `BotService` and `BotKey` classes and AES-GCM references.

The recovery audit on this branch records successful AES-GCM decryption and Python AST parsing of a 4,030-line payload. The original account data and key are intentionally not copied to this repository.

## Behavior that is not ported

The recovered program includes automated guest-account registration, randomized device fingerprints and identity-like headers, anti-abuse challenge/cookie fabrication, private login endpoints, and undocumented encrypted game/UDP protocol automation.

The full engine is therefore not wired into NEXORA. This repository contains only a safe integration boundary and diagnostic runtime bridge.

## Files added

- `app/src/main/python/launcher.py`: guarded launcher scaffold; refuses to start without a documented authorized API adapter.
- `app/src/main/python/nexora_runtime.py`: Android runtime diagnostics bridge.
- `app/src/main/python/accounts.example.json`: empty example; no real credentials.
- `app/src/main/python/README.md`: usage and security notes.

## Validation boundary

Python syntax and Android build still need to be checked in CI/device testing. A green Python runtime status means only that the embedded interpreter and scaffold load; it does not mean the legacy bot is connected or operational.
