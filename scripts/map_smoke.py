"""Emulator-only map smoke check. Grants foreground location; does not clear game data."""
import argparse
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

p = argparse.ArgumentParser()
p.add_argument('--adb', required=True)
p.add_argument('--serial', required=True)
p.add_argument('--output', default='docs/evidence-m2')
a = p.parse_args()
if not a.serial.startswith('emulator-'):
    p.error('Use a disposable emulator for synthetic GPS checks')
out = Path(a.output)
out.mkdir(parents=True, exist_ok=True)

def adb(*args):
    return subprocess.check_output([a.adb, '-s', a.serial, *args], text=True, encoding='utf-8', errors='replace', timeout=60)

def tree():
    adb('shell', 'uiautomator', 'dump', '/sdcard/tilas-map.xml')
    return ET.fromstring(adb('shell', 'cat', '/sdcard/tilas-map.xml'))

def click(label):
    for i in range(16):
        for node in tree().iter('node'):
            if node.get('text') == label and node.get('clickable') == 'true':
                b = list(map(int, re.findall(r'\d+', node.get('bounds', ''))))
                if len(b) == 4 and b[3] > b[1]:
                    adb('shell', 'input', 'tap', str((b[0]+b[2])//2), str((b[1]+b[3])//2))
                    time.sleep(2)
                    return
            # Compose often puts click handling on the parent of its text.
            for child in node:
                if child.get('text') == label and node.get('clickable') == 'true':
                    b = list(map(int, re.findall(r'\d+', node.get('bounds', ''))))
                    if len(b) == 4 and b[3] > b[1]:
                        adb('shell', 'input', 'tap', str((b[0]+b[2])//2), str((b[1]+b[3])//2))
                        time.sleep(2)
                        return
        start, end = ('1800', '700') if i < 8 else ('700', '1800')
        adb('shell', 'input', 'swipe', '540', start, '540', end, '300')
    raise AssertionError(label)

pkg = 'id.tilas.demo'
for permission in ['ACCESS_COARSE_LOCATION', 'ACCESS_FINE_LOCATION']:
    adb('shell', 'pm', 'grant', pkg, 'android.permission.' + permission)
adb('shell', 'am', 'force-stop', pkg)
adb('shell', 'am', 'start', '-W', '-n', pkg + '/.MainActivity')
time.sleep(3)
click('Peta & GPS nyata')
adb('emu', 'geo', 'fix', '112.75', '-7.25')
click('Muat peta OSM (internet)')
time.sleep(8)
adb('shell', 'input', 'swipe', '540', '1800', '540', '850', '300')
adb('emu', 'geo', 'fix', '112.75', '-7.25')
root = tree()
ET.ElementTree(root).write(out / '05-osm-map.xml', encoding='utf-8')
adb('shell', 'screencap', '-p', '/sdcard/tilas-map.png')
adb('pull', '/sdcard/tilas-map.png', str(out / '05-osm-map.png'))
texts = [n.get('text', '') for n in root.iter('node')]
assert any('OpenStreetMap contributors' in t for t in texts), texts
assert any('Peta OSM •' in t for t in texts), texts
click('Kembali ke Demo')
print('PASS: map style loaded, attribution shown, return to Demo. Inspect screenshot for tile rendering; emulator GPS is not field validation.')
