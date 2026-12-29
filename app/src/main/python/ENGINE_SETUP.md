# NEXORA engine setup

## Included now
- Python runtime diagnostics and the Android Start/Stop bridge.
- IPv4/IPv6 validation for the server access allowlist.
- Example allowlist entry: `37.111.215.243`.
- Account display metadata example: serial `Rifat/6474`, bio `Rifat/boss`.
- Fail-closed sender boundary: no outbound request is sent without a documented, authorized BD service adapter.

## Deployment distinction
This allowlist file is configuration data only. A mobile app cannot enforce who may connect to a remote server. To actually allow this address, the operator must apply it to the backend server's firewall/API gateway allowlist. If the mobile carrier changes the public IP, update the backend allowlist.

## Local configuration
Copy `nexora_config.example.json` to `nexora_config.json` in the app's writable Python files directory and edit it there. Do not put passwords, access tokens, private keys, or session cookies in the public repository.

## Still required for real sending
The official/documented BD API base URL, authentication method, request schema, and permission to use it are still required. Until then, the engine intentionally reports `AUTHORIZED_API_NOT_CONFIGURED`. The recovered APK's private registration and undocumented protocol are not used.
