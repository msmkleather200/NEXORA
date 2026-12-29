"""NEXORA embedded Python runtime smoke test."""
import sys

def runtime_status():
    return {
        "ready": True,
        "python_version": sys.version.split()[0],
        "engine": "NOT_CONNECTED",
    }
