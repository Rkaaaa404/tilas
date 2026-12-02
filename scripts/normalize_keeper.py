from pathlib import Path
from PIL import Image
root=Path(__file__).resolve().parents[1]
im=Image.open(root/'art/source/keeper-cutout-generated.png').convert('RGBA')
assert im.getchannel('A').getextrema()[0]==0
im=im.crop(im.getchannel('A').point(lambda v:255 if v>8 else 0).getbbox())
im.thumbnail((504,760),Image.Resampling.LANCZOS)
out=Image.new('RGBA',(512,768));out.alpha_composite(im,((512-im.width)//2,768-im.height))
p=root/'android/app/src/main/res/drawable-nodpi/keeper_halimun.png'
out.save(p,optimize=True)
assert p.stat().st_size < 700000
print(p.stat().st_size)
