# NEXORA Python integration

- `nexora_runtime.py` is the diagnostics bridge called by Android `BotService`.
- `launcher.py` is a safe launcher boundary. It validates basic input but does not start the recovered legacy bot.
- `accounts.example.json` is an empty example only. Never commit real account passwords, tokens, or private account records.

The legacy APK payload was found to automate account registration and use device-identity simulation, anti-abuse challenge/cookie fabrication, private authentication endpoints, and undocumented game-protocol actions. That behavior is intentionally not ported.

A future implementation must use a documented, authorized API and accounts the operator is authorized to use.
