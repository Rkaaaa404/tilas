"""Original four-second postal chime; no sampled or third-party audio."""
from pathlib import Path
import math
import struct
import wave

rate, duration = 22050, 4.2
notes = [(0.12, 523.25), (0.62, 659.25), (1.12, 783.99), (2.05, 659.25), (2.65, 1046.5)]
samples = []
for i in range(int(rate * duration)):
    t = i / rate
    value = 0.0
    for start, frequency in notes:
        age = t - start
        if age >= 0:
            envelope = min(age / .025, 1) * math.exp(-age * 2.3)
            value += .17 * envelope * (math.sin(2*math.pi*frequency*age) + .22*math.sin(2*math.pi*2*frequency*age))
    # Warm, quiet chord underneath; gentle attack and release, no hard cut.
    pad = min(t/.6, 1) * min((duration-t)/.7, 1)
    value += .022 * pad * sum(math.sin(2*math.pi*f*t) for f in (261.63, 329.63, 392.0))
    value *= min((duration-t)/.5, 1)
    assert abs(value) < .95
    samples.append(int(value * 32767))
path = Path(__file__).resolve().parents[1] / 'android/app/src/main/res/raw/letter_delivery.wav'
path.parent.mkdir(parents=True, exist_ok=True)
with wave.open(str(path), 'wb') as output:
    output.setparams((1, 2, rate, len(samples), 'NONE', 'not compressed'))
    output.writeframes(struct.pack('<' + 'h'*len(samples), *samples))
assert samples[0] == 0 and abs(samples[-1]) < 5
print(f'{path}: {len(samples)/rate}s, peak={max(abs(v) for v in samples)/32767:.3f}')
