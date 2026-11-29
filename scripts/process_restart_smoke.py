"""Destructive only to Tilas Demo data on the selected test device; explicit opt-in required.

python scripts/process_restart_smoke.py --adb PATH --serial emulator-5554 --clear-demo-data
Run AFTER connectedDebugAndroidTest, with the debug APK installed.
"""
import argparse
import json
from pathlib import Path
import re
import subprocess
import struct
import time
import xml.etree.ElementTree as ET

p = argparse.ArgumentParser()
p.add_argument('--adb', default='adb')
p.add_argument('--serial', required=True)
p.add_argument('--clear-demo-data', action='store_true', required=True)
p.add_argument('--output', default='docs/evidence')
p.add_argument('--large-landscape', action='store_true')
args = p.parse_args()
out = Path(args.output)
out.mkdir(parents=True, exist_ok=True)
package = 'id.tilas.demo'

def adb(*cmd):
    return subprocess.check_output([args.adb, '-s', args.serial, *cmd], text=True, encoding='utf-8', errors='replace', timeout=60).strip()

def hierarchy():
    adb('shell', 'uiautomator', 'dump', '/sdcard/tilas-window.xml')
    return ET.fromstring(adb('shell', 'cat', '/sdcard/tilas-window.xml'))

def find(text, click=False):
    for attempt in range(12):
        root = hierarchy()
        for node in root.iter('node'):
            if node.get('text') == text:
                bounds = list(map(int, re.findall(r'\d+', node.get('bounds', ''))))
                if len(bounds) == 4 and bounds[3] > bounds[1] and node.get('enabled') == 'true':
                    if click:
                        adb('shell', 'input', 'tap', str((bounds[0] + bounds[2]) // 2), str((bounds[1] + bounds[3]) // 2))
                        time.sleep(1)
                    return root
        if attempt > 1:
            bounds = [list(map(int,re.findall(r'\d+', n.get('bounds','')))) for n in root.iter('node')]
            w = max(b[2] for b in bounds if len(b)==4)
            h = max(b[3] for b in bounds if len(b)==4)
            adb('shell', 'input', 'swipe', str(w // 2), str(h * 3 // 4), str(w // 2), str(h // 3), '300')
        time.sleep(1)
    raise AssertionError(f'Cannot find {text!r}')

def visible_roll():
    # A large-font landscape viewport may show the button but not the die above it.
    for _ in range(12):
        root=hierarchy()
        for node in root.iter('node'):
            value=node.get('text','')
            if re.fullmatch('[1-6]',value):
                return value
        bounds=[list(map(int,re.findall(r'\d+',n.get('bounds','')))) for n in root.iter('node')]
        w=max(b[2] for b in bounds if len(b)==4)
        h=max(b[3] for b in bounds if len(b)==4)
        adb('shell','input','swipe',str(w//2),str(h//3),str(w//2),str(h*3//4),'300')
    raise AssertionError('Stored die is not readable')

def launch():
    adb('shell', 'am', 'start', '-W', '-n', package + '/.MainActivity')
    if args.large_landscape:
        adb('shell', 'wm', 'fixed-to-user-rotation', 'enabled')
        adb('shell', 'wm', 'user-rotation', 'lock', '1')
    time.sleep(2)

def restart():
    adb('shell', 'am', 'force-stop', package)
    launch()

def snapshot(name):
    root = hierarchy()
    ET.ElementTree(root).write(out / (name + '.xml'), encoding='utf-8')
    adb('shell', 'screencap', '-p', '/sdcard/tilas-screen.png')
    adb('pull', '/sdcard/tilas-screen.png', str(out / (name + '.png')))
    if args.large_landscape and name != 'failure-state':
        width, height = struct.unpack('>II', (out / (name + '.png')).read_bytes()[16:24])
        assert width > height, f'Expected landscape screenshot, got {width}x{height}'
    return [n.get('text') for n in root.iter('node') if n.get('text')]

if args.large_landscape:
    adb('shell','settings','put','system','font_scale','1.5')
    adb('shell','settings','put','system','accelerometer_rotation','0')
    adb('shell','settings','put','system','user_rotation','1')
try:
    assert adb('shell', 'pm', 'clear', package) == 'Success'
    launch()
    snapshot('00-welcome')
    for label in ['Ambil surat pertama', 'Kontrol Demo', 'Bacaan di luar (Demo)', 'Bacaan di dalam (Demo)', 'Bacaan di dalam (Demo)', 'Buka surat', 'Simpan kata · Cap Aksara', 'Gunakan sketsa ini', 'Lempar dadu']:
        find(label, click=True)
    find('Cap & kirim surat')
    roll = visible_roll()
    before = snapshot('01-roll-before-stop')
    restart()
    find('Cap & kirim surat')
    assert visible_roll() == roll
    after = snapshot('02-roll-after-stop')
    assert roll in after, (before, after)
    find('Cap & kirim surat', click=True)
    find('Surat telah sampai.')
    snapshot('03-completed-card')
    restart()
    find('Surat telah sampai.')
    find('Album (1)', click=True)
    find('Baca kartu', click=True)
    find('Balik kartu', click=True)
    find('Pada sketsa Demo, saya menemukan kata SURABAYA pada sebuah papan.')
    snapshot('04-card-after-process-restart')
    result = {'result': 'PASS', 'device': args.serial, 'largeLandscape': args.large_landscape, 'android': adb('shell', 'getprop', 'ro.build.version.release'), 'rollBeforeAndAfter': int(roll), 'checks': ['clean data to card', 'force-stop after roll preserves result', 'force-stop after resolve preserves card', 'album has exactly one card', 'back of card preserves chosen observation']}
    (out / 'process-restart-result.json').write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(result, indent=2))
except Exception:
    snapshot('failure-state')
    raise
finally:
    if args.large_landscape:
        adb('shell','wm','fixed-to-user-rotation','default')
        adb('shell','wm','user-rotation','free')
        adb('shell','settings','put','system','font_scale','1.0')
        adb('shell','settings','put','system','user_rotation','0')
        adb('shell','settings','put','system','accelerometer_rotation','1')
