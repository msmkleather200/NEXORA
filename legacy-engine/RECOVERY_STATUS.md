# Legacy engine recovery (NEXORA)

## Recovered from the supplied APK

- `assets/chaquopy/app.imy` is a ZIP container.
- It contains `launcher.pyc` (6,234 bytes) and `accounts.json` (498 bytes).
- `assets/bot.enc` is present (161,413 bytes).
- The APK bundles Chaquopy Python 3.11 runtime assets for arm64-v8a and armeabi-v7a.
- The APK also bundles Android DEX code and Chaquopy native libraries.

## Not yet integrated / verified

- The Python launcher is bytecode (`.pyc`), not editable Python source.
- The encrypted bot payload cannot be executed until its original decryption/key flow is recovered and verified.
- The APK's Java/Kotlin service bridge and runtime initialization have not yet been ported into NEXORA.
- The old APK's account data is intentionally excluded from this repository.
- The current NEXORA Start/Stop/Replace controls are UI placeholders; they do not start a bot process.

## Next engineering steps

1. Recover and understand the old APK's Java service, key handling, and AES-GCM parameters from DEX.
2. Verify that the bot payload can be decrypted using the original app's own logic.
3. Add a compatible Python runtime and bridge to NEXORA, subject to the runtime's licensing and Android ABI requirements.
4. Connect lifecycle-safe Start/Stop/Replace actions and test on-device before enabling them in the UI.

Do not mark the engine connected until the decrypted payload imports successfully and a controlled on-device test passes.
