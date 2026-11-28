import json
from pathlib import Path


def test_v2_demo_has_valid_references_and_no_live_claims():
    root=Path(__file__).resolve().parents[2]
    v1=json.loads((root/'content/fixtures/surabaya-demo.json').read_text(encoding='utf-8'))
    data=json.loads((root/'content/fixtures/surabaya-demo-v2.json').read_text(encoding='utf-8'))
    assert data['schemaVersion']==2 and data['mode']=='demo'
    chapters={c['id']:c for c in data['chapters']}
    sources={s['id'] for s in data['sources']}
    assert len(chapters)==len(data['chapters'])==2
    assert len({p['id'] for p in data['places']})==len(data['places'])==2
    assert data['places'][0]==v1['place']
    assert data['chapters'][0]==v1['chapter']
    for place in data['places']:
        assert place['chapterId'] in chapters
        assert place['publishedLive'] is False
        assert place['lat'] is None and place['lon'] is None and place['surveyedAt'] is None
    for chapter in chapters.values():
        assert set(chapter['sourceIds']) <= sources
        assert len({p['id'] for p in chapter['prompts']})==2
        assert chapter['localNarration'].strip()

