# EVENTXU 3.5 APK recovery report

## Input examined
- File: EVENTXU-3.5.apk
- APK size: 687,820 bytes
- DEX: classes.dex, 88,680 bytes
- DEX SHA-256: 85c47e83565090478ce384ad221da33ca8c736e10e7e0098e2558c48b2c3c960

## Confirmed package structure
The APK contains one DEX file and Android resources. No Python/Chaquopy payload or standalone bot source archive was found in the APK file listing.

DEX defines 57 classes and 622 method identifiers. App classes include:
- com.eventxu.panel.LoginActivity
- com.eventxu.panel.VerifyActivity
- com.eventxu.panel.HomeActivity
- com.eventxu.panel.OverlayService
- com.eventxu.panel.SplashActivity
- com.eventxu.panel.Settings-related resources and AboutActivity/TextActivity

## Confirmed feature clues from DEX strings and class/method tables
- Login key entry and verification
- Online key system / device lock / expiry / automatic logout
- Android floating overlay panel and foreground notification service
- Start/stop floating window actions
- Panel switches, location option, theme and sound settings
- Clear cache, display name, privacy/terms and About screens
- Telegram community link and eventxu.com link
- AES/GCM/NoPadding and AndroidKeyStore references
- Network classes (HttpURLConnection, URL, URLConnection)

## Important limitations
- The DEX is release-optimized/obfuscated: several app method names are single letters.
- This inspection recovered class names, method identifiers, resources, and readable strings, not original Java/Kotlin source.
- The exact key-verification protocol, encryption key material, server request/response schema, and switch behaviors have not yet been reconstructed.
- The APK text says the panel does not interact with other apps/games; do not treat its panel switches as a recovered game/bot engine.
- No EVENTXU code has been integrated into NEXORA yet. Reusing the overlay concept may be possible, but implementation requires reconstructing service behavior and permissions, then testing on Android.
- No credentials, login keys, tokens, or private account data were added to this report.

## Next recovery steps
1. Decode AndroidManifest.xml and resource table to record package ID, permissions, exported components, and service declarations.
2. Disassemble DEX with a compatible Android decompiler and map obfuscated methods to the readable strings.
3. Trace LoginActivity/VerifyActivity network flow and OverlayService lifecycle.
4. Reimplement only the authorized, understood UI/overlay behavior in NEXORA; do not copy or hardcode private login keys or server secrets.
