"""NEXORA safe launcher and authorized sender boundary.

No account registration, device spoofing, anti-abuse bypass, private game API,
or undocumented game protocol is implemented here. A documented adapter must
be supplied before any outbound data transmission can be enabled.
"""
from __future__ import annotations
import sys
from typing import Any
_running = False
_active_clan = ""
_active_region = ""

def runtime_status() -> dict[str, Any]:
    return {"ready": True, "python_version": sys.version.split()[0],
            "engine": "SAFE_SENDER_BRIDGE", "running": _running,
            "clan_id": _active_clan, "region": _active_region,
            "legacy_payload_connected": False, "authorized_api_configured": False}

def start_bot(clan_id: str, region: str, config: dict[str, Any] | None = None) -> dict[str, Any]:
    """Fail closed until the documented BD API adapter and payload schema are supplied."""
    global _running, _active_clan, _active_region
    del config
    clan = str(clan_id).strip()
    selected_region = str(region).strip().upper()
    if not clan.isdigit():
        return {"started": False, "code": "INVALID_CLAN_ID", "message": "Clan ID must contain digits only."}
    if not selected_region:
        return {"started": False, "code": "REGION_REQUIRED", "message": "A region is required."}
    _active_clan, _active_region = clan, selected_region
    _running = False
    return {"started": False, "code": "AUTHORIZED_API_NOT_CONFIGURED",
            "message": "Start/Stop and log bridge are connected. Automatic sending is waiting for the documented BD service API and payload schema."}

def stop_bot() -> dict[str, Any]:
    global _running, _active_clan, _active_region
    was_running = _running
    _running, _active_clan, _active_region = False, "", ""
    return {"stopped": True, "was_running": was_running, "message": "Sender bridge stopped."}

def send_data(payload: dict[str, Any], config: dict[str, Any] | None = None) -> dict[str, Any]:
    """Safe sender entry point; refuses to send to an unknown endpoint."""
    del payload, config
    return {"sent": False, "code": "AUTHORIZED_API_NOT_CONFIGURED",
            "message": "No documented authorized sender adapter is configured."}
