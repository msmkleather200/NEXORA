# Legacy engine recovery (NEXORA)

## Latest source examined: MARUF GLORY (1).apk

The supplied APK was inspected directly. Findings are recorded in `MARUF_GLORY_3.5_ANALYSIS.md`.

Confirmed payloads and runtime:
- `assets/bot.enc`: 161,115 bytes; encrypted bot payload.
- `assets/chaquopy/app.imy`: ZIP container holding `launcher.pyc` (6,234 bytes) and `accounts.json` (498 bytes).
- `launcher.pyc` is CPython 3.11 bytecode. Its metadata and code-object names were inspected; no plaintext Python source was recovered.
- Chaquopy Python 3.11 runtime assets are bundled for arm64-v8a and armeabi-v7a.
- DEX contains app classes `com.alwaysmaruf.maruftcp.BotService`, `BotKey`, and `OverlayLogService`.

Confirmed code identifiers / behavior markers:
- `BotService`, `BotKey`, `decryptBotSource`, `startBot`, `runBot`, `run_bot`.
- Service actions: `ACTION_START`, `ACTION_STOP`, `ACTION_STATUS`, `ACTION_LOG`.
- Python launcher environment names: `FF_BOT_REGION`, `FF_BOT_CLAN`, `FF_BOT_GENERATED`, `FF_BOT_ANDROID_EMBEDDED`.
- Region allow-list found in launcher bytecode: `VN, BD, ME, SG, SAC, BR, ID, US, TH, EUROPE, RU, TW, IND, PK, NA`.
- Launcher references Android log bridge `com.alwaysmaruf.maruftcp.BotService.logFromPython`.
- DEX includes `AES/GCM/NoPadding`, `SecretKeySpec`, and `GCMParameterSpec` references.

## What is not recovered yet

- The encrypted `bot.enc` payload has not been decrypted.
- The actual key/IV derivation and complete `BotKey` implementation have not been recovered.
- The original `BotService` Java/Kotlin method bodies have not yet been decompiled and ported.
- The original launcher is bytecode, not source. Its code-object names and constants were inspected, but a verified source reconstruction is not available.
- No evidence of an `onTaskRemoved` handler was found in the extracted DEX strings. This alone does not prove what happens on a swipe-away; it requires method-level decompilation and device testing.
- The old APK's `accounts.json` is intentionally excluded because it may contain private account data.
- No bot runtime has been integrated into NEXORA and no bot start has been verified.

## Earlier source examined

The earlier supplied APK in `NEXORA_old_project.zip` also contained a Chaquopy Python 3.11 runtime, `launcher.pyc`, and an encrypted `bot.enc`. It remains a separate source build and has not been merged blindly with MARUF GLORY 3.5.

## NEXORA current state

NEXORA's current Start/Stop/Replace controls are still UI placeholders. They do not start the original bot. Do not mark the engine connected until the payload is decrypted with the original authorized key flow, the Python bridge is integrated, and controlled on-device tests pass.

## Next steps

1. Decompile the app DEX at method level and inspect `BotService` and `BotKey`.
2. Reconstruct and verify the original AES-GCM decryption flow without bypassing account/key authorization.
3. Recover or recreate the Python 3.11 launcher in readable source and identify the required Python packages.
4. Integrate the compatible runtime and service bridge into NEXORA.
5. Implement the requested no-overlay foreground service lifecycle and test Home/background/swipe/force-stop behavior on a device.
