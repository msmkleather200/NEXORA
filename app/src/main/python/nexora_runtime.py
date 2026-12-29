"""NEXORA embedded Python runtime bridge."""
import sys
import launcher


def runtime_status():
    status = launcher.runtime_status()
    status["python_version"] = sys.version.split()[0]
    return status
