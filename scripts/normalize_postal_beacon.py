"""Resize the original transparent image without repainting its artwork."""
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[1]
source = root / 'art/source/postal-beacon-generated.png'
target = root / 'android/app/src/main/res/drawable-nodpi/postal_beacon.png'
image = Image.open(source).convert('RGBA')
assert image.getchannel('A').getextrema()[0] == 0, 'Source must have real transparency'
image = image.crop(image.getbbox())
image.thumbnail((120, 152), Image.Resampling.LANCZOS)
canvas = Image.new('RGBA', (128, 160))
canvas.alpha_composite(image, ((128-image.width)//2, (160-image.height)//2))
canvas.save(target, optimize=True)
print(f'{target}: {target.stat().st_size} bytes')
