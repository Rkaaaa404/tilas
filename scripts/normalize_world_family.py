"""Slice the four generated miniatures, preserving alpha and bottom pivots."""
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[1]
source = Image.open(root / 'art/source/world-family-generated.png').convert('RGBA')
w, h = source.size
for index, name in enumerate(('garden', 'bridge', 'tower', 'archive')):
    x, y = index % 2, index // 2
    tile = source.crop((x*w//2, y*h//2, (x+1)*w//2, (y+1)*h//2))
    assert tile.getchannel('A').getextrema()[0] == 0
    # Ignore near-invisible generated specks when finding the object bounds.
    bounds = tile.getchannel('A').point(lambda value: 255 if value > 16 else 0).getbbox()
    assert bounds is not None
    tile = tile.crop(bounds)
    tile.thumbnail((120, 152), Image.Resampling.LANCZOS)
    output = Image.new('RGBA', (128, 160))
    output.alpha_composite(tile, ((128-tile.width)//2, 156-tile.height))
    path = root / f'android/app/src/main/res/drawable-nodpi/world_{name}.png'
    output.save(path, optimize=True)
    assert path.stat().st_size < 49152
    print(name, path.stat().st_size)

