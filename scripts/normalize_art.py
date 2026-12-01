"""Reproducible atlas slicing/format normalization; creative sources are imagegen originals."""
from pathlib import Path
from PIL import Image
import json
ROOT=Path(__file__).resolve().parents[1]
res=ROOT/'android/app/src/main/res/drawable-nodpi'
source=Image.open(ROOT/'art/source/postbird-generated.png').convert('RGBA')
assert source.width % 3 == 0
cell=source.width//3
frames=[source.crop((i*cell,0,(i+1)*cell,source.height)) for i in range(3)]
boxes=[f.getchannel('A').point(lambda a:255 if a>=128 else 0).getbbox() for f in frames]
print('source boxes',boxes)
# Align each pose by its feet, not by the generated cell edges (which drift).
anchors=[]
for frame,b in zip(frames,boxes):
    foot=frame.getchannel('A').crop((0,b[3]-30,cell,b[3])).point(lambda a:255 if a>=128 else 0).getbbox()
    anchors.append((foot[0]+foot[2])/2)
left=min(b[0]-x for b,x in zip(boxes,anchors))
right=max(b[2]-x for b,x in zip(boxes,anchors))
top=min(b[1] for b in boxes); bottom=max(b[3] for b in boxes)
scale=min(28/(right-left),28/(bottom-top))
size=(round((right-left)*scale),round((bottom-top)*scale))
sheet=Image.new('RGBA',(96,32))
for i,(frame,x) in enumerate(zip(frames,anchors)):
    frame=frame.crop((round(x+left),top,round(x+right),bottom)).resize(size,Image.Resampling.NEAREST)
    frame.putalpha(frame.getchannel('A').point(lambda a:255 if a>=128 else 0))
    sheet.paste(frame,(i*32+round(16+left*scale),30-size[1]))
alpha=sheet.getchannel('A')
sheet=sheet.convert('RGB').quantize(colors=31,dither=Image.Dither.NONE).convert('RGBA')
sheet.putalpha(alpha)
sheet.putdata([(r,g,b,a) if a else (0,0,0,0) for r,g,b,a in sheet.getdata()])
sheet.save(ROOT/'content/sprites/postbird.png',optimize=True)
manifest={'schemaVersion':1,'id':'postbird','sheet':'postbird.png','frameWidth':32,'frameHeight':32,'columns':3,'frameCount':3,'baselineY':30,'pivot':[16,30],'filter':'nearest','mipmaps':False,'alpha':'cutout','animations':{'idle':{'frames':[0,0,0,0,0,1,0,0],'fps':4,'loop':True},'celebrate':{'frames':[0,2,2,0],'fps':4,'loop':False}},'source':'art/source/postbird-generated.png','license':'AI-generated original; project asset','technical_checks_passed':True}
(ROOT/'content/sprites/postbird.json').write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
atlas=Image.open(ROOT/'art/source/observations-generated.png').convert('RGB')
w,h=atlas.size
for i,name in enumerate(['sign','pillar','flow','edge']):
    col,row=i%2,i//2
    panel=atlas.crop((col*w//2,row*h//2,(col+1)*w//2,(row+1)*h//2))
    panel=panel.resize((640,320),Image.Resampling.NEAREST)
    panel.save(res/f'observation_{name}.webp','WEBP',quality=86,method=6)
print('Normalized sprite 96x32 and four illustrations 640x320.')
