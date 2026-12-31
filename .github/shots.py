"""Install the APK on a running emulator, take large, tidy screenshots for release pictures."""
import os
import re
import subprocess
import sys
import time

APK, OUT = sys.argv[1], sys.argv[2]
PACKAGE = "com.almadih.al_madih.test"
os.makedirs(OUT, exist_ok=True)
report = []


def adb(*args, check=False):
    return subprocess.run(["adb", *args], capture_output=True, check=check).stdout


def note(line):
    report.append(line)
    print(line, flush=True)


def shot(name):
    with open(f"{OUT}/{name}.png", "wb") as f:
        f.write(adb("exec-out", "screencap", "-p"))


def screen():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    return adb("shell", "cat", "/sdcard/ui.xml").decode("utf-8", "replace")


def tap(label, wait=3):
    """Tap the first node whose text or description is exactly `label`."""
    for node in re.findall(r"<node [^>]*>", screen()):
        if f'text="{label}"' in node or f'content-desc="{label}"' in node:
            x1, y1, x2, y2 = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node).groups())
            adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            time.sleep(wait)
            return True
    note(f"NOT FOUND: {label}")
    return False


def alive(step):
    running = bool(adb("shell", "pidof", PACKAGE).strip())
    note(f"{step}: {'running' if running else 'NOT RUNNING'}")


def first_row():
    """Tap the first card or row that shows a duration."""
    for node in re.findall(r"<node [^>]*>", screen()):
        m = re.search(r'text="\d+:\d\d(:\d\d)?"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if m:
            x1, y1, x2, y2 = map(int, m.groups()[1:])
            adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            return True
    note("NOT FOUND: a track")
    return False


def demo(*extras):
    adb("shell", "am", "broadcast", "-a", "com.android.systemui.demo", "-e", "command", *extras)


def clean_shot(name):
    demo("clock", "-e", "hhmm", "0900")
    demo("notifications", "-e", "visible", "false")
    time.sleep(2)
    shot(name)


adb("install", "-r", APK, check=True)
adb("shell", "pm", "grant", PACKAGE, "android.permission.POST_NOTIFICATIONS")
adb("shell", "settings", "put", "global", "sysui_demo_allowed", "1")
adb("shell", "cmd", "locale", "set-app-locales", PACKAGE, "--locales", "am")
adb("shell", "monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
time.sleep(30)
if PACKAGE not in screen():
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
demo("enter")
demo("battery", "-e", "level", "100", "-e", "plugged", "false")
demo("network", "-e", "wifi", "show", "-e", "level", "4", "-e", "mobile", "hide")
width, height = map(int, re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size").decode()).groups())
time.sleep(10)
clean_shot("home-start")
if first_row():
    time.sleep(30)
    clean_shot("home")
    adb("shell", "input", "tap", str(width // 3), str(int(height * 0.82)))
    time.sleep(8)
    clean_shot("player")
    tap("ወደ ተወዳጅ ጨምር")
    clean_shot("player-liked")
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
tap("ቤተ-መጽሐፍት", wait=6)
clean_shot("favorites")
tap("ማዲሆች", wait=8)
clean_shot("artists")
tap("ግጥም PDF", wait=10)
clean_shot("books")
tap("መገለጫ", wait=8)
clean_shot("profile")
tap("ዋና", wait=5)
adb("shell", "input", "swipe", str(width // 2), str(int(height * 0.7)), str(width // 2), str(int(height * 0.3)), "600")
time.sleep(5)
clean_shot("feed")
with open(f"{OUT}/report.txt", "w") as f:
    f.write("\n".join(report) + "\n")
