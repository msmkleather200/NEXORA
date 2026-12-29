# MARUF GLORY — decrypted engine review

Source: user-provided `MARUF GLORY (1).apk`
Review branch: `feature/python311-runtime`

## Recovery result
- Extracted `assets/bot.enc` and the Chaquopy `app.imy` archive.
- Recovered `launcher.pyc` (CPython 3.11 bytecode).
- Recovered the 32-byte AES-GCM key from the original `BotKey` class's two static byte arrays (the arrays are combined at runtime); the key itself is deliberately not recorded here.
- AES-GCM authentication/decryption succeeded using the first 12 bytes of `bot.enc` as the nonce.
- Decrypted payload: 161,087 bytes, 4,030 lines of Python source; Python AST syntax parse passed.
- `launcher.pyc` imports the `run_bot` entry point and provides an Android log/stdout bridge.
- `accounts.json` was not copied, displayed, or committed.

## Behavior found in decrypted source
- The normal startup path calls `generate_accounts()` before loading `accounts.json`.
- It creates guest accounts through private game-service registration/token endpoints.
- It generates random device fingerprints (model, OS, CPU/GPU, MAC-like value, device ID), randomized DataDome cookie values, randomized headers, and sometimes randomized `X-Forwarded-For` values.
- It rotates among multiple HTTP client implementations for registration requests.
- It then uses private login endpoints and custom encrypted UDP/game protocol code.
- Runtime features include clan join requests, team-invite acceptance, friend-request acceptance, chat, and match/session actions.

## Integration decision
The recovered program is not a simple Clan-ID client. Its startup depends on automated guest-account creation, device-identity simulation, anti-abuse challenge/cookie fabrication, private authentication endpoints, and undocumented game-protocol automation. Packaging and wiring that full flow into NEXORA would enable account farming and evasion of platform anti-abuse controls, so this engine is **not integrated or enabled**.

## Safe next step
NEXORA can retain the already-built Python 3.11 runtime and its UI/service lifecycle. A safe replacement should use an authorized, documented API and accounts the user controls, without automated account creation, spoofed device identity, challenge fabrication, or private-protocol automation. No credentials, account database, decrypted source, or AES key are stored in this repository.
