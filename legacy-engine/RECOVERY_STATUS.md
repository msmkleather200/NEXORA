# Legacy engine recovery (NEXORA)

## Latest source examined: MARUF GLORY (1).apk

The supplied APK was inspected and the encrypted Python payload was successfully decrypted during the recovery audit. See `MARUF_GLORY_ASSET_AUDIT.md` for the evidence and behavior summary.

Confirmed components:
- `assets/bot.enc`: 161,115-byte AES-GCM encrypted payload; decrypted source was 161,087 bytes / 4,030 lines and passed Python AST parsing.
- `assets/chaquopy/app.imy`: ZIP container holding CPython 3.11 `launcher.pyc` and `accounts.json`.
- DEX includes `com.alwaysmaruf.maruftcp.BotService`, `BotKey`, and AES-GCM references.
- The recovery audit found a 32-byte AES-GCM key assembled from two static arrays in the original BotKey class; key material is deliberately not recorded here.
- The decrypted source imports `run_bot`; the bytecode launcher provides Android log/stdout bridging.

## Confirmed behavior and safety boundary

The decrypted payload includes automated guest-account registration, randomized device fingerprints and identity-like headers, anti-abuse challenge/cookie fabrication, private authentication endpoints, and undocumented encrypted game/UDP protocol automation.

That complete engine is not copied into NEXORA or enabled. The safe port provides only:
- Python 3.11 runtime diagnostics;
- a guarded `launcher.py` boundary;
- an empty account example file;
- documentation of the integration boundary.

No original account records, passwords, tokens, AES keys, or decrypted legacy payload are committed.

## Current integration status

- `feature/python311-runtime` contains the Chaquopy 3.11 dependency and Android service runtime initialization.
- `recovery/safe-maruf-integration` adds the safe launcher scaffold and recovery documentation.
- A successful runtime status means only that Python and the scaffold load. It does not mean the legacy bot is connected or operational.
- Android build and on-device lifecycle tests remain required.

## Next safe steps

1. Run the Android CI build and resolve any build errors.
2. Verify Python module import and diagnostic status on a device.
3. If bot functionality is needed, implement it against a documented, authorized API using accounts the operator is authorized to use.
4. Keep credentials outside Git; use secure local storage or a backend secret manager.
