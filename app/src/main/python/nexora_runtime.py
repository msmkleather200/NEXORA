"""NEXORA embedded Python runtime bridge."""
import sys
import launcher

def runtime_status():
    status = launcher.runtime_status()
    status["python_version"] = sys.version.split()[0]
    return status

def start_bot(clan_id, region):
    return launcher.start_bot(clan_id, region)

def stop_bot():
    return launcher.stop_bot()

def send_data(payload):
    return launcher.send_data(payload)
