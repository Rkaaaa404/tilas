from uuid import uuid4
from fastapi.testclient import TestClient
from tilas.app import create_app

def test_complete_retry_and_reopen(tmp_path):
    db=tmp_path/'demo.db'
    device=str(uuid4()); eid=str(uuid4()); headers={'X-Device-Id':device}
    def client(): return TestClient(create_app(db_path=db, mode='demo', dice=lambda:6))
    with client() as c:
        start={'encounterId':eid,'placeId':'demo-tugu-pahlawan'}
        first=c.post('/encounter/start',json=start,headers=headers)
        assert first.status_code==200
        assert c.post('/encounter/start',json=start,headers=headers).json()==first.json()
        assert c.post('/encounter/roll',json={'encounterId':eid},headers=headers).status_code==409
        observed=c.post('/encounter/observe',json={'encounterId':eid,'path':'aksara','qualityTier':'sharp','detectedSignal':'aksara'},headers=headers)
        assert observed.json()['diceBonus']==1
        roll=c.post('/encounter/roll',json={'encounterId':eid},headers=headers).json()
        assert roll=={'encounterId':eid,'baseRoll':6,'bonus':1,'roll':6,'rollOrigin':'server'}
    with client() as c:
        assert c.post('/encounter/roll',json={'encounterId':eid},headers=headers).json()==roll
        card=c.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'},headers=headers)
        assert card.status_code==200
        assert card.json()['card']['stampVariant']=='Sayap'
        assert c.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'},headers=headers).json()==card.json()
        assert c.post('/encounter/roll',json={'encounterId':eid},headers={'X-Device-Id':str(uuid4())}).status_code==404
import pytest
from concurrent.futures import ThreadPoolExecutor


@pytest.mark.parametrize('place,path', [
    ('demo-tugu-pahlawan','aksara'), ('demo-tugu-pahlawan','pilar'),
    ('demo-taman-sejarah','arus'), ('demo-taman-sejarah','tepian'),
])
@pytest.mark.parametrize('value,variant,rarity', [(1,'Terbalik + panah','Perunggu'),(3,'Rapi','Perak'),(6,'Sayap','Emas')])
def test_each_demo_path_resolves_all_stamp_variants(tmp_path,place,path,value,variant,rarity):
    db=tmp_path/'variants.db'
    h={'X-Device-Id':str(uuid4())}; eid=str(uuid4())
    with TestClient(create_app(db_path=db,mode='demo',dice=lambda:value)) as c:
        start=c.post('/encounter/start',json={'encounterId':eid,'placeId':place},headers=h)
        assert start.status_code==200
        observed=c.post('/encounter/observe',json={'encounterId':eid,'path':path,'qualityTier':'sketch','detectedSignal':'none'},headers=h)
        assert observed.status_code==200
        assert observed.json()['diceBonus']==0
        assert c.post('/encounter/roll',json={'encounterId':eid},headers=h).json()['roll']==value
        result=c.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'},headers=h)
        assert result.status_code==200
        card=result.json()['card']
        assert (card['path'],card['stampVariant'],card['rarityTier'])==(path,variant,rarity)
        assert card['chapterId']==start.json()['chapterId']
        assert card['evidenceKind']=='sketch'
    with TestClient(create_app(db_path=db,mode='demo',dice=lambda:2)) as reopened:
        assert reopened.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'},headers=h).json()==result.json()

@pytest.mark.parametrize('tier,signal,bonus', [('sketch','aksara',0),('standard','aksara',0),('sharp','none',0),('sharp','pilar',0),('sharp','aksara',1)])
def test_bonus_and_locked_observation(tmp_path,tier,signal,bonus):
    with TestClient(create_app(db_path=tmp_path/'test.db',mode='demo',dice=lambda:1)) as c:
        h={'X-Device-Id':str(uuid4())}; eid=str(uuid4())
        c.post('/encounter/start',json={'encounterId':eid,'placeId':'demo-tugu-pahlawan'},headers=h)
        observation={'encounterId':eid,'path':'aksara','qualityTier':tier,'detectedSignal':signal}
        assert c.post('/encounter/observe',json=observation,headers=h).json()['diceBonus']==bonus
        assert c.post('/encounter/roll',json={'encounterId':eid},headers=h).json()['roll']==1+bonus
        assert c.post('/encounter/observe',json=observation,headers=h).status_code==200
        assert c.post('/encounter/observe',json={**observation,'path':'pilar'},headers=h).status_code==409
        resolved=c.post('/encounter/resolve',data={'encounterId':eid,'shareToArchive':'false'},headers=h).json()
        assert resolved['card']['stampVariant']=='Terbalik + panah'

def test_reject_invalid_and_unpublished(tmp_path):
    with TestClient(create_app(db_path=tmp_path/'live.db',mode='live')) as c:
        r=c.post('/encounter/start',json={'encounterId':str(uuid4()),'placeId':'demo-tugu-pahlawan'},headers={'X-Device-Id':str(uuid4())})
        assert r.status_code==404
        assert set(r.json())=={'code','message'}
    with TestClient(create_app(db_path=tmp_path/'demo.db',mode='demo')) as c:
        assert c.post('/encounter/roll',json={'encounterId':'bad'}).status_code==422
        assert c.post('/encounter/roll',json={'encounterId':str(uuid4()),'roll':6},headers={'X-Device-Id':str(uuid4())}).status_code==422

def test_conflict_concurrent_retry_and_upload_limit(tmp_path):
    calls=[]
    def dice():
        calls.append(1)
        return 3
    with TestClient(create_app(db_path=tmp_path/'demo.db',mode='demo',dice=dice)) as c:
        h={'X-Device-Id':str(uuid4())}; eid=str(uuid4()); intent={'encounterId':eid}
        c.post('/encounter/start',json={**intent,'placeId':'demo-tugu-pahlawan'},headers=h)
        assert c.post('/encounter/start',json={**intent,'placeId':'demo-taman-sejarah'},headers=h).status_code==409
        assert c.post('/encounter/observe',json={**intent,'path':'arus','qualityTier':'sharp','detectedSignal':'arus'},headers=h).status_code==422
        assert c.post('/encounter/resolve',data={**intent,'shareToArchive':'false'},headers=h).status_code==409
        c.post('/encounter/observe',json={**intent,'path':'aksara','qualityTier':'sketch','detectedSignal':'none'},headers=h)
        with ThreadPoolExecutor(max_workers=6) as pool:
            rolls=list(pool.map(lambda _:c.post('/encounter/roll',json=intent,headers=h).json(),range(12)))
        assert all(r==rolls[0] for r in rolls)
        assert len(calls)==1
        assert c.post('/encounter/resolve',data={**intent,'shareToArchive':'false'},files={'cardImage':('x.jpg',b'x'*51201,'image/jpeg')},headers=h).status_code==413
        assert c.post('/encounter/resolve',data={**intent,'shareToArchive':'true'},headers=h).status_code==409
        assert c.post('/encounter/resolve',data={**intent,'shareToArchive':'false'},headers=h).status_code==200
