import asyncio
import json
from uuid import uuid4

from fastapi.testclient import TestClient
from tilas.app import create_app
from tilas.narrator import Narrator
from tilas.narrator import OllamaProvider
import httpx
import pytest


def test_generated_text_is_persisted_and_cannot_change_dice(tmp_path):
    calls=[]
    async def provider(context):
        calls.append(context)
        return json.dumps({'text':'Burung Pos menjaga jejak Demo yang kamu temukan.'})
    with TestClient(create_app(db_path=tmp_path/'n.db',mode='demo',dice=lambda:3,narrator=Narrator(provider))) as client:
        h={'X-Device-Id':str(uuid4())}; eid=str(uuid4())
        intent={'encounterId':eid,'placeId':'demo-tugu-pahlawan'}
        first=client.post('/encounter/start',json=intent,headers=h)
        assert first.status_code==200
        assert first.json()['narration']=='Burung Pos menjaga jejak Demo yang kamu temukan.'
        assert client.post('/encounter/start',json=intent,headers=h).json()==first.json()
        observation={'encounterId':eid,'path':'aksara','qualityTier':'sketch','detectedSignal':'none'}
        note=client.post('/encounter/observe',json=observation,headers=h)
        assert note.json()['comment']=='Burung Pos menjaga jejak Demo yang kamu temukan.'
        assert client.post('/encounter/observe',json=observation,headers=h).json()==note.json()
        assert len(calls)==2
        assert calls[1]['signal']=='none'
        assert 'sources' in calls[0] and 'reference' in calls[0]
        assert eid not in json.dumps(calls) and h['X-Device-Id'] not in json.dumps(calls)
        roll=client.post('/encounter/roll',json={'encounterId':eid},headers=h).json()
        assert (roll['baseRoll'],roll['bonus'],roll['roll'])==(3,0,3)


@pytest.mark.parametrize('response', ['not JSON','{}','{"text":""}','{"text":"   "}',
    json.dumps({'text':'x'*361}), '{"text":"Hadiah","bonus":99}', '{"text":"<script>"}',
    '{"text":"https://example.com"}'])
def test_invalid_generation_falls_back_without_changing_outcome(tmp_path,response):
    async def provider(context): return response
    with TestClient(create_app(db_path=tmp_path/'invalid.db',mode='demo',dice=lambda:1,narrator=Narrator(provider))) as c:
        eid=str(uuid4()); h={'X-Device-Id':str(uuid4())}
        start=c.post('/encounter/start',json={'encounterId':eid,'placeId':'demo-tugu-pahlawan'},headers=h)
        assert start.status_code==200 and 'Burung pos mematuk' in start.json()['narration']
        observed=c.post('/encounter/observe',json={'encounterId':eid,'path':'pilar','qualityTier':'sketch','detectedSignal':'none'},headers=h)
        assert observed.json()['comment']=='Pada sketsa Demo, saya menemukan garis tegak pada siluet monumen.'
        assert c.post('/encounter/roll',json={'encounterId':eid},headers=h).json()['roll']==1
        assert c.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'},headers=h).status_code==200


def test_timeout_cancels_provider_and_failure_uses_local_text():
    cancelled=[]
    async def slow(context):
        try: await asyncio.sleep(10)
        finally: cancelled.append(True)
    async def broken(context): raise OSError('service down')
    async def scenario():
        assert await Narrator(slow,timeout=.02).text({},'fallback')=='fallback'
        assert cancelled==[True]
        assert await Narrator(broken).text({},'fallback')=='fallback'
    asyncio.run(scenario())


def test_ollama_wire_format_contains_only_text_and_checks_envelope():
    seen=[]
    def handler(request):
        payload=json.loads(request.content); seen.append(payload)
        assert request.url.path=='/api/generate'
        return httpx.Response(200,json={'done':True,'response':'{"text":"Surat Demo siap diantar."}'})
    provider=OllamaProvider('local-test-model',transport=httpx.MockTransport(handler))
    assert asyncio.run(Narrator(provider).text({'stage':'start'},'fallback'))=='Surat Demo siap diantar.'
    assert set(seen[0])=={'model','system','prompt','stream','format','options'}
    assert seen[0]['stream'] is False
    assert seen[0]['format']['additionalProperties'] is False
    assert 'Halimun' in seen[0]['system']


@pytest.mark.parametrize('envelope', [{'done':False,'response':'{"text":"unfinished"}'}, {'done':True,'response':'x'*17000}])
def test_ollama_rejects_incomplete_or_oversize_reply(envelope):
    provider=OllamaProvider('local-test',transport=httpx.MockTransport(lambda _:httpx.Response(200,json=envelope)))
    assert asyncio.run(Narrator(provider).text({},'fallback'))=='fallback'


@pytest.mark.parametrize('url', ['https://example.com','http://user:password@localhost:11434','file:///tmp/model'])
def test_provider_rejects_nonlocal_or_credential_urls(url):
    with pytest.raises(ValueError):
        OllamaProvider('local-test',url)


def test_slow_observation_cannot_overwrite_a_roll_that_finished_while_waiting(tmp_path):
    async def scenario():
        waiting=asyncio.Event(); release=asyncio.Event()
        async def provider(context):
            if context.get('path')=='pilar':
                waiting.set()
                await release.wait()
            return '{"text":"Jejak Demo tersimpan."}'
        app=create_app(db_path=tmp_path/'race.db',mode='demo',dice=lambda:3,narrator=Narrator(provider))
        h={'X-Device-Id':str(uuid4())}; eid=str(uuid4())
        async with httpx.AsyncClient(transport=httpx.ASGITransport(app=app),base_url='http://test',headers=h) as c:
            await c.post('/encounter/start',json={'encounterId':eid,'placeId':'demo-tugu-pahlawan'})
            observation={'encounterId':eid,'path':'aksara','qualityTier':'sketch','detectedSignal':'none'}
            await c.post('/encounter/observe',json=observation)
            pending=asyncio.create_task(c.post('/encounter/observe',json={**observation,'path':'pilar'}))
            await asyncio.wait_for(waiting.wait(),1)
            try:
                roll=await asyncio.wait_for(c.post('/encounter/roll',json={'encounterId':eid}),1)
                assert roll.status_code==200
            finally:
                release.set()
            assert (await pending).status_code==409
            card=await c.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'})
            assert card.json()['card']['path']=='aksara'
    asyncio.run(scenario())
