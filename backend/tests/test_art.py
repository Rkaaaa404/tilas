from pathlib import Path
from PIL import Image
import json
import pytest
ROOT=Path(__file__).resolve().parents[2]

@pytest.mark.parametrize('sprite', ['postbird','halimun'])
def test_sprite_frames_are_crisp_and_feet_aligned(sprite):
    manifest=json.loads((ROOT/f'content/sprites/{sprite}.json').read_text())
    image=Image.open(ROOT/f'content/sprites/{sprite}.png').convert('RGBA')
    assert image.size==(96,32)
    assert len(image.getcolors(33))<=32
    assert set(image.getchannel('A').getdata())=={0,255}
    assert manifest['baselineY']==30 and manifest['pivot']==[16,30]
    assert manifest['filter']=='nearest' and manifest['mipmaps'] is False
    for i in range(3):
        frame=image.crop((i*32,0,(i+1)*32,32))
        box=frame.getchannel('A').getbbox()
        assert 0 < box[0] < box[2] < 32
        assert box[3]==30
    for animation in manifest['animations'].values():
        assert 0 < animation['fps'] <= 12
        assert all(0 <= i < 3 for i in animation['frames'])

def test_observation_family_is_complete_and_density_independent():
    for name in ['sign','pillar','flow','edge']:
        image=Image.open(ROOT/f'android/app/src/main/res/drawable-nodpi/observation_{name}.webp')
        assert image.size==(640,320)
        assert image.mode=='RGB'

def test_android_sources_are_utf8_without_replacement_glyphs():
    for path in (ROOT/'android/app/src').rglob('*.kt'):
        text=path.read_text(encoding='utf-8')
        assert '\ufffd' not in text, str(path)
