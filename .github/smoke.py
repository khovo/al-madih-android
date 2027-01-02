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
    """Tap the first card or row that shows a duration."""
    for node in re.findall(r"<node [^>]*>", screen()):
        m = re.search(r'text="\d+:\d\d(:\d\d)?"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if m:
            x1, y1, x2, y2 = map(int, m.groups()[1:])
            adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            return True
    note("NOT FOUND: a track")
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
shot("0-first-start")
alive("first start")
time.sleep(8)
shot("0b-welcome")
tap("Continue as guest", wait=8)
# A new install starts in English; the rest of the walk is in Amharic.
adb("shell", "cmd", "locale", "set-app-locales", PACKAGE, "--locales", "am")
time.sleep(10)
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
    def notification_shown(step):
        dump = adb("shell", "dumpsys", "notification", "--noredact").decode("utf-8", "replace")
        note(f"{step}: notification {'shown' if f'pkg={PACKAGE}' in dump else 'MISSING'}")

    def media_state(step):
        dump = adb("shell", "dumpsys", "media_session").decode("utf-8", "replace")
        at = dump.find(f"package={PACKAGE}")
        found = re.search(r"state=PlaybackState \{state=(\w+\(?\d*\)?)", dump[at:]) if at >= 0 else None
        note(f"{step}: playback {found.group(1) if found else 'none'}")

    # A phone call that lasts half a minute: the audio must pause and stay paused.
    notification_shown("before the call")
    media_state("before the call")
    adb("emu", "gsm", "call", "0911000000")
    time.sleep(10)
    media_state("ringing")
    adb("emu", "gsm", "accept", "0911000000")
    time.sleep(25)
    adb("emu", "gsm", "cancel", "0911000000")
    time.sleep(10)
    media_state("after the call")
    notification_shown("after the call")
    adb("shell", "monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(5)
    # The mini player sits at the bottom; tapping it opens the full player.
    adb("shell", "input", "tap", str(width // 3), str(int(height * 0.80)))
    time.sleep(5)
    shot("3-player")
    alive("full player")
    tap("ወደ ተወዳጅ ጨምር")
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
tap("መገለጫ", wait=8)
shot("4-profile")
alive("profile")
tap("ቤተ-መጽሐፍት")
shot("4-favorites")
tap("ማዲሆች", wait=5)
shot("4-artists")
alive("artists")
tap("ማውረዶች", wait=5)
shot("4-downloads")
alive("downloads")
tap("ግጥም PDF", wait=8)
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
tap("ዋና")
shot("7-feed")
adb("shell", "input", "swipe", "160", "450", "160", "150", "400")
time.sleep(3)
shot("8-feed-scrolled")
adb("shell", "input", "swipe", "160", "150", "160", "500", "200")
time.sleep(2)
# Long press on the first card opens the song menu.
for node in re.findall(r"<node [^>]*>", screen()):
    m = re.search(r'text="\d+:\d\d(:\d\d)?"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
    if m:
        x1, y1, x2, y2 = map(int, m.groups()[1:])
        x, y = str((x1 + x2) // 2), str((y1 + y2) // 2)
        adb("shell", "input", "swipe", x, y, x, y, "900")
        time.sleep(4)
        break
shot("11-song-menu")
tap("ቅልቅል ጀምር", wait=8)
time.sleep(3)
alive("song menu")
tap("ምናሌ")
shot("9-quick-actions")
tap("ቅንብሮች", wait=6)
shot("12-settings")
for number, label in enumerate(["ገጽታ", "ድምፅ", "ማከማቻና ምትኬ", "ስለ app ው"]):
    if tap(label, wait=5):
        shot(f"13-settings-{number}")
        alive(f"settings page {number}")
        if label == "ድምፅ":
            for part in range(1, 4):
                adb("shell", "input", "swipe", "160", "500", "160", "150", "600")
                time.sleep(2)
                shot(f"13-audio-more-{part}")
        adb("shell", "input", "keyevent", "BACK")
        time.sleep(3)
alive("settings")
adb("shell", "input", "keyevent", "BACK")
time.sleep(3)
tap("ምናሌ")
tap("መለያ")
shot("10-account")
alive("account")
adb("shell", "input", "keyevent", "BACK")
time.sleep(2)
# Switch to English and look again.
tap("ምናሌ")
tap("ቅንብሮች", wait=6)
tap("ስለ app ው", wait=5)
tap("የ app ቋንቋ", wait=5)
shot("14-languages")
if tap("English", wait=4):
    for label in ["እሺ", "Apply", "OK", "Done", "Save", "Confirm"]:
        if f'text="{label}"' in screen():
            tap(label, wait=3)
            break
    time.sleep(8)
    shot("15-english")
    alive("english")
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(2)
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
    shot("16-english-home")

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
