import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def load(path):
    return json.loads((ROOT / 'content' / path).read_text(encoding='utf-8'))


def test_demo_content_cross_references_resolve_and_claim_no_survey():
    data = load('fixtures/surabaya-demo-v2.json')
    catalog = load('places/surabaya-landmarks.json')
    assert data['schemaVersion'] == 2 and data['mode'] == 'demo'
    assert catalog['mode'] == 'demo' and catalog['snapshot']['license'] == 'ODbL'
    chapters = {c['id']: c for c in data['chapters']}
    sources = {s['id'] for s in data['sources']}
    assert set(chapters) == {'suara-tertinggal', 'dua-bayang', 'sudut-kota'}
    for chapter in chapters.values():
        assert set(chapter['sourceIds']) <= sources
        assert len({p['id'] for p in chapter['prompts']}) == 2
        assert chapter['localNarration'].strip()
    ids = [l['id'] for l in catalog['landmarks']]
    assert len(ids) == len(set(ids)) >= 40
    for landmark in catalog['landmarks']:
        assert landmark['chapterId'] in chapters
        assert (ROOT / 'content/dialogue' / f"{landmark['dialogueId']}.json").is_file()
        assert landmark['surveyed'] is False and landmark['sources']
