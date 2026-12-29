# MARUF GLORY asset audit (first integration pass)

Source APK: `MARUF GLORY (1).apk`

## Extracted engine assets
- `assets/bot.enc` — 161,115 bytes; SHA-256: `f0e29f130644864146d7717da706ac52b6719cc94f07b14c5079c6d912668298`
- `assets/chaquopy/app.imy` — 3,549 bytes; SHA-256: `92c516d0770e4ff0c6a38d20d000a6d2f1a35be9befa8246523c3691022397b5`
- `app.imy` contains `launcher.pyc` (6,234 bytes) and `accounts.json` (498 bytes).
- `launcher.pyc` SHA-256: `4f609673442ccd7be2b37faa45ff7e4abf2810a8021f74b3f68cbc7009f750cb`
- Python bytecode magic: `a70d0d0a` (CPython 3.11 family).
- Bytecode module names include `os`, `sys`, `traceback`, `threading`, `AndroidLog`, and `run_bot`.

## Security handling
- `accounts.json` is intentionally excluded from extraction and integration.
- No account credentials or runtime secrets are copied into NEXORA.

## Integration status
- Asset extraction and identity checks completed.
- The encrypted payload is not yet runnable in NEXORA: the original APK's exact key/decryption bridge still needs to be verified against its DEX implementation.
- Do not report the bot as connected until AES-GCM decryption, Python module loading, and a controlled run/stop test all pass.
