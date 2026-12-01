"""Optional local-only Ollama smoke; uses an already installed model, never downloads one."""
import argparse
import asyncio
import json
from pathlib import Path
import sys
import time

root=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(root/'backend'))
from tilas.app import load_content, narrative_context
from tilas.narrator import Narrator, OllamaProvider

parser=argparse.ArgumentParser()
parser.add_argument('--model',required=True)
args=parser.parse_args()
fixture,catalog=load_content()
chapter=fixture['chapters'][0]
context=narrative_context(fixture,'start',chapter,catalog['tugu-pahlawan'])
start=time.monotonic()
text=asyncio.run(Narrator(OllamaProvider(args.model)).text(context,chapter['localNarration']))
print(json.dumps({'model':args.model,'result':'fallback' if text==chapter['localNarration'] else 'generated',
                  'seconds':round(time.monotonic()-start,3),'text':text},ensure_ascii=False,indent=2))
