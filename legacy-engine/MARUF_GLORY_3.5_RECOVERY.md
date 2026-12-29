# MARUF GLORY APK recovery notes (NEXORA)

Source inspected: `MARUF GLORY (1).apk` (uploaded in this conversation).

## Confirmed package contents

- APK size: 687,820 bytes.
- One DEX file: `classes.dex` (3,639,260 bytes).
- `assets/bot.enc`: 161,115 bytes (encrypted payload; SHA-256 `f0e29f130644864146d7717da706ac52b6719cc94f07b14c5079c6d912668298`).
- `assets/chaquopy/app.imy`: 3,549 bytes; ZIP container holding `launcher.pyc` (6,234 bytes) and `accounts.json` (498 bytes). Account data is intentionally not copied.
- Chaquopy Python 3.11 runtime is bundled, including arm64-v8a and armeabi-v7a native libraries and runtime/stdlib/requirements archives.
- DEX identifiers include `com.alwaysmaruf.maruftcp.BotService`, `BotKey`, `OverlayLogService`, `ACTION_START`, `ACTION_STOP`, `run_bot`, `bot.enc`, and `AES/GCM/NoPadding`.
- User-facing strings include Clan ID validation and region display text.

## What this proves

The APK contains a Python launcher bytecode file, an encrypted bot payload, a Chaquopy runtime, and Android-side bot/service classes. It is substantially more than a visual-only app.

## What is not yet recovered or ported

- The original Python source is not present as plain `.py`; `launcher.pyc` is CPython 3.11 bytecode.
- The bot payload remains encrypted. The key/IV/tag derivation and exact decryption flow have not yet been recovered and validated.
- DEX string/identifier inspection is not a decompilation of method bodies. The full implementations of `BotService`, `BotKey`, and the Python bridge have not yet been extracted.
- No verified proof yet that swiping the task from Recents invokes a stop path. The DEX string scan did not find an `onTaskRemoved` identifier; that absence alone is not conclusive.
- NEXORA's current manifest has no bot service declaration, and its current Start/Stop/Replace handlers are placeholders which explicitly report that the engine is missing.
- No runtime has been integrated and no device test has been performed.

## NEXORA integration plan

1. Decompile the DEX method bodies and map the original service lifecycle, key/decryption logic, and Chaquopy bridge.
2. Recover the authorized bot payload using the original app's own verified decryption flow.
3. Port only the required service/runtime bridge into NEXORA, without Overlay permission or floating UI.
4. Implement foreground notification + explicit Stop, and test task-removal behavior on the target Android version.
5. Enable Start only after the payload imports and a controlled on-device run succeeds.

Do not commit `accounts.json`, login keys, tokens, or other account secrets. Do not label the engine connected until runtime tests pass.
