"""NEXORA authorized sender launcher.

Validates public configuration and local account labels. It does not register
guest accounts, spoof devices, bypass anti-abuse systems, or use undocumented
game protocols. Sending stays disabled until an official documented adapter
is configured.
"""
from __future__ import annotations
import ipaddress
import json
import os
import sys
from pathlib import Path
from typing import Any

_running = False
_active_clan = ""
_active_region = ""
_last_error = ""
BASE_DIR = Path(__file__).resolve().parent
CONFIG_PATH = Path(os.environ.get("NEXORA_CONFIG", str(BASE_DIR / "nexora_config.json")))


def _load_config() -> dict[str, Any]:
    if not CONFIG_PATH.is_file():
        return {}
    try:
        value = json.loads(CONFIG_PATH.read_text(encoding="utf-8"))
        return value if isinstance(value, dict) else {}
    except (OSError, json.JSONDecodeError):
        return {}


def _valid_ip_list(values: Any) -> list[str]:
    if not isinstance(values, list):
        return []
    valid: list[str] = []
    for item in values:
        try:
            address = str(ipaddress.ip_address(str(item).strip()))
            if address not in valid:
                valid.append(address)
        except ValueError:
            continue
    return valid


def runtime_status() -> dict[str, Any]:
    allowlist = _valid_ip_list(_load_config().get("server_access_allowlist", []))
    return {
        "ready": True, "python_version": sys.version.split()[0],
        "engine": "NEXORA_AUTHORIZED_SENDER", "running": _running,
        "clan_id": _active_clan, "region": _active_region,
        "legacy_payload_connected": False, "authorized_api_configured": False,
        "server_allowlist_entries": len(allowlist), "server_allowlist": allowlist,
        "last_error": _last_error,
    }


def start_bot(clan_id: str, region: str, config: dict[str, Any] | None = None) -> dict[str, Any]:
    """Validate controls; fail closed until an official adapter is configured."""
    global _running, _active_clan, _active_region, _last_error
    settings = config if isinstance(config, dict) else _load_config()
    clan, selected_region = str(clan_id).strip(), str(region).strip().upper()
    if not clan.isdigit():
        _last_error = "Clan ID must contain digits only."
        return {"started": False, "code": "INVALID_CLAN_ID", "message": _last_error}
    if not selected_region:
        _last_error = "A region is required."
        return {"started": False, "code": "REGION_REQUIRED", "message": _last_error}
    allowlist = _valid_ip_list(settings.get("server_access_allowlist", []))
    _active_clan, _active_region, _running = clan, selected_region, False
    if not allowlist:
        _last_error = "No valid server access allowlist is configured."
        return {"started": False, "code": "ALLOWLIST_NOT_CONFIGURED", "message": _last_error}
    _last_error = "Allowlist loaded. Sending is disabled until the documented BD service API adapter is configured."
    return {"started": False, "code": "AUTHORIZED_API_NOT_CONFIGURED",
            "message": _last_error, "server_allowlist_entries": len(allowlist)}


def stop_bot() -> dict[str, Any]:
    global _running, _active_clan, _active_region, _last_error
    was_running = _running
    _running, _active_clan, _active_region, _last_error = False, "", "", ""
    return {"stopped": True, "was_running": was_running, "message": "NEXORA engine stopped."}


def send_data(payload: dict[str, Any], config: dict[str, Any] | None = None) -> dict[str, Any]:
    """Refuse outbound traffic until an official adapter and schema are supplied."""
    del payload, config
    return {"sent": False, "code": "AUTHORIZED_API_NOT_CONFIGURED",
            "message": "No documented authorized sender adapter is configured."}
