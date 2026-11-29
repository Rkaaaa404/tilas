"""Slice and normalize the imagegen source; never synthesizes creative imagery."""
import json
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parents[1]
source = Image.open(root/'art/source/halimun-generated.png').convert('RGBA')
assert source.width == source.height * 3
cells = [source.crop((i*source.height, 0, (i+1)*source.height, source.height)) for i in range(3)]
boxes = [c.getchannel('A').point(lambda a: 255 if a >= 128 else 0).getbbox() for c in cells]
scale = min(28/max(b[2]-b[0] for b in boxes), 28/max(b[3]-b[1] for b in boxes))
sheet = Image.new('RGBA', (96, 32))
for index, (cell, box) in enumerate(zip(cells, boxes)):
    frame = cell.crop(box)
    frame = frame.resize((round(frame.width*scale), round(frame.height*scale)), Image.Resampling.NEAREST)
    frame.putalpha(frame.getchannel('A').point(lambda a: 255 if a >= 128 else 0))
    sheet.paste(frame, (index*32+(32-frame.width)//2, 30-frame.height))
alpha = sheet.getchannel('A')
sheet = sheet.convert('RGB').quantize(colors=15, dither=Image.Dither.NONE).convert('RGBA')
sheet.putalpha(alpha)
sheet.putdata([(r,g,b,a) if a else (0,0,0,0) for r,g,b,a in sheet.getdata()])
sheet.save(root/'content/sprites/halimun.png', optimize=True)
manifest = dict(schemaVersion=1,id='halimun',sheet='halimun.png',frameWidth=32,frameHeight=32,
                columns=3,frameCount=3,baselineY=30,pivot=[16,30],filter='nearest',mipmaps=False,
                alpha='cutout',animations={'idle':{'frames':[0,1,2,1],'fps':4,'loop':True}},
                source='art/source/halimun-generated.png',license='AI-generated original; project asset',
                technical_checks_passed=False)
(root/'content/sprites/halimun.json').write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
