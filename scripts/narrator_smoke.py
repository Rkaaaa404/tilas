"""Optional local-only Ollama smoke; uses an already installed model, never downloads one."""
import argparse
import asyncio
import json
from pathlib import Path
import sys
import time

root=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(root/'backend'))
from tilas.narrator import Narrator, OllamaProvider

parser=argparse.ArgumentParser()
parser.add_argument('--model',required=True)
args=parser.parse_args()
fixture=json.loads((root/'content/fixtures/surabaya-demo-v2.json').read_text(encoding='utf-8'))
chapter=fixture['chapters'][0]
context={'stage':'start','mode':'demo','place':fixture['places'][0]['name'],'signal':'none',
         'reference':{'title':chapter['title'],'figure':chapter['figure'],'story':chapter['story']},
         'sources':[s for s in fixture['sources'] if s['id'] in chapter['sourceIds']]}
start=time.monotonic()
text=asyncio.run(Narrator(OllamaProvider(args.model)).text(context,chapter['localNarration']))
print(json.dumps({'model':args.model,'result':'fallback' if text==chapter['localNarration'] else 'generated',
                  'seconds':round(time.monotonic()-start,3),'text':text},ensure_ascii=False,indent=2))
