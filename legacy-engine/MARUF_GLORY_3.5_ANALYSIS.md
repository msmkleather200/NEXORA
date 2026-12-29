# MARUF GLORY 3.5 APK — recovery analysis

## Files examined
- APK: `MARUF GLORY (1).apk` (38 MB)
- `classes.dex`: 3,639,260 bytes
- `assets/bot.enc`: 161,115 bytes
- `assets/chaquopy/app.imy`: 3,549 bytes
- Inside app.imy: `launcher.pyc` (6,234 bytes) and `accounts.json` (498 bytes)
- Chaquopy runtime: CPython 3.11 for arm64-v8a and armeabi-v7a.

## Launcher findings
The launcher is CPython 3.11 bytecode, magic `a70d0d0a`; timestamp in its header is 2026-12-27 20:12:45 UTC and recorded source size is 4,241 bytes. The bytecode was parsed for code-object names, constants and strings. It defines:
- `AndroidLog`, a line-buffered output bridge which calls `com.alwaysmaruf.maruftcp.BotService.logFromPython`.
- `run_bot(clan_id, bot_source, region)`.
- It sets up a bot directory and Python path, sets environment variables, handles terminal/color output, and invokes Python execution machinery.
- Environment names found: `FF_BOT_REGION`, `FF_BOT_CLAN`, `FF_BOT_GENERATED`, `FF_BOT_ANDROID_EMBEDDED`.
- The launcher includes an allowed-region set: `VN, BD, ME, SG, SAC, BR, ID, US, TH, EUROPE, RU, TW, IND, PK, NA`; default region constant is `BD`.
- Identifiers include `decryptBotSource` only in DEX, not in the Python launcher.

This is a bytecode-level structural recovery, not a verified line-by-line Python source decompilation.

## DEX findings
App package/class identifiers include:
- `com.alwaysmaruf.maruftcp.BotService`
- `com.alwaysmaruf.maruftcp.BotKey`
- `com.alwaysmaruf.maruftcp.OverlayLogService`

Relevant DEX strings:
- `decryptBotSource`, `startBot`, `runBot`, `run_bot`
- `ACTION_START`, `ACTION_STOP`, `ACTION_STATUS`, `ACTION_LOG`
- `Starting bot for Clan ID:`, `Bot is running`, `Could not start bot:`, `Encrypted bot file is invalid`, `PYTHON EXITED: bot function returned normally`
- Crypto references: `AES/GCM/NoPadding`, `SecretKeySpec`, `GCMParameterSpec`.

The DEX was string/identifier-inspected but not yet decompiled to complete Java/Kotlin method bodies. A search for the literal `onTaskRemoved` did not find it; method-level inspection is still required.

## Excluded data
`accounts.json` was not copied to the repository or printed because it may contain credentials or private account information.

## Integration status
Nothing from this APK has been wired into the NEXORA app yet. The encrypted payload, decryption key flow, Java service bridge and Python runtime integration remain unverified. The NEXORA UI must continue to show the engine as disconnected until a real device test passes.
