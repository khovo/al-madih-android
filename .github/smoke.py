"""Install the APK on a running emulator, walk the main screens, keep screenshots and logs."""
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
    """Tap the first list row that shows a duration."""
    for node in re.findall(r"<node [^>]*>", screen()):
        m = re.search(r'text="\d+:\d\d(:\d\d)?"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if m:
            adb("shell", "input", "tap", str(int(m.group(4)) + 40), str(int(m.group(3))))
            return True
    note("NOT FOUND: a track row")
    return False


adb("install", "-r", APK, check=True)
adb("shell", "pm", "grant", PACKAGE, "android.permission.POST_NOTIFICATIONS")
adb("logcat", "-c")
adb("shell", "monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
time.sleep(25)
# A battery-optimisation request may cover the app on first start.
if PACKAGE not in screen():
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
shot("1-home")
alive("home")
if first_row():
    time.sleep(30)
    shot("2-playing")
    alive("after tapping a track")
    state = adb("shell", "dumpsys", "media_session").decode("utf-8", "replace")
    note("media session: " + ", ".join(sorted(set(re.findall(r"state=PlaybackState \{state=(\w+\(?\d?\)?)", state)))))
    size = re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size").decode())
    width, height = int(size.group(1)), int(size.group(2))
    # The mini player sits at the bottom; tapping it opens the full player.
    adb("shell", "input", "tap", str(width // 3), str(int(height * 0.90)))
    time.sleep(5)
    shot("3-player")
    alive("full player")
    tap("ወደ ተወዳጅ ጨምር")
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
tap("ተወዳጅ")
shot("4-favorites")
tap("መጽሐፍት", wait=8)
shot("5-books")
alive("books")
for node in re.findall(r"<node [^>]*>", screen()):
    if 'text="PDF"' in node:
        x1, y1, x2, y2 = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node).groups())
        adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
        time.sleep(30)
        break
shot("6-reader")
alive("reading a book")
adb("shell", "input", "keyevent", "BACK")
time.sleep(3)
tap("መለያ")
shot("7-account")
alive("account")

log = adb("logcat", "-d").decode("utf-8", "replace")
crashes = [line for line in log.splitlines() if "AndroidRuntime" in line or "FATAL EXCEPTION" in line]
note(f"crash lines: {len(crashes)}")
with open(f"{OUT}/crash.txt", "w") as f:
    f.write("\n".join(crashes[:400]))
with open(f"{OUT}/playback.txt", "w") as f:
    wanted = re.compile(r"MusicPlayer|StreamResolver|InnerTube|PoToken|BotGuard|ExoPlayer|403|Playback", re.I)
    f.write("\n".join([line for line in log.splitlines() if wanted.search(line)][-600:]))
with open(f"{OUT}/report.txt", "w") as f:
    f.write("\n".join(report) + "\n")
