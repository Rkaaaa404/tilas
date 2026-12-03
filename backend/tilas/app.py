"""Durable Demo encounter service. Live publication is not enabled; the shared archive (a separate Cloudflare Worker) is postponed."""
import json
import os
from pathlib import Path
import secrets
import sqlite3
from contextlib import contextmanager
from typing import Literal
from uuid import UUID, uuid4

from fastapi import FastAPI, Header, Form, UploadFile, File
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel, ConfigDict
from .narrator import Narrator

CONTENT = Path(__file__).resolve().parents[2] / 'content'
VARIANTS = ['Terbalik + panah', 'Rapi', 'Sayap']
TIERS = ['Perunggu', 'Perak', 'Emas']

def load_content():
    """Chapter templates and the Demo landmark catalog: the same files the app bundles."""
    fixture = json.loads((CONTENT / 'fixtures/surabaya-demo-v2.json').read_text(encoding='utf-8'))
    catalog = json.loads((CONTENT / 'places/surabaya-landmarks.json').read_text(encoding='utf-8'))
    return fixture, {l['id']: l for l in catalog['landmarks']}

def narrative_context(fixture, stage, chapter, place, signal='none'):
    return {'stage':stage,'mode':'demo','place':place['name'],'signal':signal,
            'reference':{'title':chapter['title'],'figure':chapter['figure'],'story':chapter['story']},
            'sources':[s for s in fixture['sources'] if s['id'] in chapter['sourceIds']]}

class ApiError(Exception):
    def __init__(self, status, code, message):
        self.status, self.code, self.message = status, code, message

class Intent(BaseModel):
    model_config = ConfigDict(extra='forbid')
    encounterId: UUID

class Start(Intent):
    placeId: str

class Observe(Intent):
    path: str
    qualityTier: Literal['sketch', 'standard', 'sharp']
    detectedSignal: Literal['aksara', 'pilar', 'arus', 'tepian', 'none']

def create_app(db_path=None, mode=None, dice=None, narrator=None):
    mode = mode or os.getenv('TILAS_MODE', 'demo')
    if mode not in ('demo', 'live'):
        raise ValueError('TILAS_MODE must be demo or live')
    db_path = Path(db_path or os.getenv('TILAS_DB', 'tilas-demo.sqlite3'))
    db_path.parent.mkdir(parents=True, exist_ok=True)
    roll_die = dice or (lambda: secrets.randbelow(6) + 1)
    fixture, catalog = load_content()
    # No surveyed live catalog has been approved. Fail closed, including on retries.
    places = catalog if mode == 'demo' else {}
    chapters = {c['id']: c for c in fixture['chapters']}
    storyteller = narrator if narrator is not None else Narrator.from_env()
    with sqlite3.connect(db_path) as db:
        db.execute('CREATE TABLE IF NOT EXISTS encounters (id TEXT PRIMARY KEY, owner TEXT NOT NULL, mode TEXT NOT NULL, state TEXT NOT NULL)')
    @contextmanager
    def transaction():
        db = sqlite3.connect(db_path, timeout=10)
        try:
            db.execute('BEGIN IMMEDIATE')
            yield db
            db.commit()
        except Exception:
            db.rollback()
            raise
        finally:
            db.close()
    def read(db, eid, device):
        row = db.execute('SELECT owner,mode,state FROM encounters WHERE id=?', (str(eid),)).fetchone()
        if not row or row[0] != str(device) or row[1] != mode:
            raise ApiError(404, 'encounter_not_found', 'Surat tidak ditemukan.')
        state = json.loads(row[2])
        if state['placeId'] not in places:
            raise ApiError(404, 'place_not_published', 'Titik belum diterbitkan.')
        return state
    def save(db, eid, state):
        db.execute('UPDATE encounters SET state=? WHERE id=?', (json.dumps(state), str(eid)))
    app = FastAPI(title='Tilas Demo', version='0.1.0')
    @app.exception_handler(ApiError)
    async def api_error(request, error):
        return JSONResponse(status_code=error.status, content={'code':error.code, 'message':error.message})
    @app.exception_handler(RequestValidationError)
    async def invalid(request, error):
        return JSONResponse(status_code=422, content={'code':'invalid_request','message':'Periksa bentuk data permintaan.'})
    @app.get('/health')
    def health():
        return {'status':'ok', 'mode':mode, 'contractVersion':2}
    @app.post('/encounter/start')
    async def start(intent: Start, x_device_id: UUID = Header()):
        if intent.placeId not in places:
            raise ApiError(404, 'place_not_published', 'Titik belum diterbitkan.')
        with transaction() as db:
            exists = db.execute('SELECT id FROM encounters WHERE id=?', (str(intent.encounterId),)).fetchone()
            if exists:
                state = read(db, intent.encounterId, x_device_id)
                if state['placeId'] != intent.placeId:
                    raise ApiError(409, 'identity_conflict', 'Identitas surat sudah digunakan.')
                return state['start']
        chapter = chapters[places[intent.placeId]['chapterId']]
        narration = await storyteller.text(narrative_context(fixture,'start',chapter,places[intent.placeId]),chapter['localNarration'])
        with transaction() as db:
            if db.execute('SELECT id FROM encounters WHERE id=?',(str(intent.encounterId),)).fetchone():
                state=read(db,intent.encounterId,x_device_id)
                if state['placeId'] != intent.placeId:
                    raise ApiError(409,'identity_conflict','Identitas surat sudah digunakan.')
                return state['start']
            result = {'encounterId':str(intent.encounterId), 'chapterId':chapter['id'], 'narration':narration}
            state = {'placeId':intent.placeId, 'start':result}
            db.execute('INSERT INTO encounters VALUES (?,?,?,?)', (str(intent.encounterId), str(x_device_id), mode, json.dumps(state)))
            return result
    @app.post('/encounter/observe')
    async def observe(intent: Observe, x_device_id: UUID = Header()):
        with transaction() as db:
            state = read(db, intent.encounterId, x_device_id)
            paths = {p['id'] for p in chapters[state['start']['chapterId']]['prompts']}
            if intent.path not in paths:
                raise ApiError(422, 'invalid_path', 'Jalur tidak tersedia pada bab ini.')
            observation = intent.model_dump(mode='json')
            if 'roll' in state and state['observation'] != observation:
                raise ApiError(409, 'already_rolled', 'Pengamatan sudah dikunci.')
            if state.get('observation') == observation:
                return state['observe']
            chapter=chapters[state['start']['chapterId']]
            prompt=next(p for p in chapter['prompts'] if p['id']==intent.path)
            context=narrative_context(fixture,'observe',chapter,places[state['placeId']],intent.detectedSignal)
            context['path']=intent.path
        comment=await storyteller.text(context,prompt['observation'])
        with transaction() as db:
            state=read(db,intent.encounterId,x_device_id)
            if state.get('observation') == observation:
                return state['observe']
            if 'roll' in state:
                raise ApiError(409,'already_rolled','Pengamatan sudah dikunci.')
            bonus = int(intent.qualityTier == 'sharp' and intent.detectedSignal == intent.path)
            result = {'encounterId':str(intent.encounterId), 'pass':True, 'diceBonus':bonus, 'comment':comment}
            state.update(observation=observation, observe=result)
            save(db, intent.encounterId, state)
            return result
    @app.post('/encounter/roll')
    def roll(intent: Intent, x_device_id: UUID = Header()):
        with transaction() as db:
            state = read(db, intent.encounterId, x_device_id)
            if 'observe' not in state:
                raise ApiError(409, 'observation_required', 'Simpan pengamatan dahulu.')
            if 'roll' not in state:
                base = roll_die()
                if not 1 <= base <= 6:
                    raise ValueError('Invalid server die')
                bonus = state['observe']['diceBonus']
                state['roll'] = {'encounterId':str(intent.encounterId), 'baseRoll':base, 'bonus':bonus, 'roll':min(6,base+bonus), 'rollOrigin':'server'}
                save(db, intent.encounterId, state)
            return state['roll']
    @app.post('/encounter/resolve')
    async def resolve(encounterId: UUID = Form(), shareToArchive: bool = Form(), cardImage: UploadFile | None = File(None), x_device_id: UUID = Header()):
        if cardImage and len(await cardImage.read(51201)) > 51200:
            raise ApiError(413, 'image_too_large', 'Kartu maksimal 50 KB.')
        with transaction() as db:
            state = read(db, encounterId, x_device_id)
            if 'roll' not in state:
                raise ApiError(409, 'roll_required', 'Lempar dadu dahulu.')
            if shareToArchive:
                raise ApiError(409, 'archive_unavailable', 'Arsip bersama belum tersedia; simpan kartu lokal.')
            if 'resolve' not in state:
                value = state['roll']['roll']
                tier = 0 if value <= 2 else 1 if value <= 4 else 2
                card = {'id':str(uuid4()), 'chapterId':state['start']['chapterId'], 'path':state['observation']['path'], 'stampVariant':VARIANTS[tier], 'rarityTier':TIERS[tier], 'evidenceKind':'sketch' if state['observation']['qualityTier']=='sketch' else 'photo', 'archiveUrl':None}
                state['resolve'] = {'encounterId':str(encounterId), 'card':card}
                save(db, encounterId, state)
            return state['resolve']
    return app

