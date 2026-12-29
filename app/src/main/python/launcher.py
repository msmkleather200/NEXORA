"""NEXORA safe launcher scaffold.

This file is an integration boundary, not a port of the legacy game bot.
It deliberately does not create accounts, spoof device identity, bypass
anti-abuse challenges, or call undocumented/private game endpoints.
"""
from __future__ import annotations

import sys
from typing import Any


def runtime_status() -> dict[str, Any]:
    """Return diagnostics consumed by the Android BotService."""
    return {
        "ready": True,
        "python_version": sys.version.split()[0],
        "engine": "SAFE_SCAFFOLD_ONLY",
        "legacy_payload_connected": False,
        "authorized_api_configured": False,
    }


def run_bot(clan_id: str, region: str, config: dict[str, Any] | None = None) -> dict[str, Any]:
    """Refuse to start until a documented, authorized API adapter is supplied.

    This prevents the app from accidentally treating the recovered legacy
    payload as an enabled engine.
    """
    del config
    if not str(clan_id).strip().isdigit():
        return {"started": False, "code": "INVALID_CLAN_ID"}
    if not str(region).strip():
        return {"started": False, "code": "REGION_REQUIRED"}
    return {
        "started": False,
        "code": "AUTHORIZED_API_NOT_CONFIGURED",
        "message": (
            "The safe launcher is installed, but no documented and authorized "
            "service adapter has been configured."
        ),
    }
