"""Builds content/maps/surabaya-mask.geojson: a paper sheet over everything outside Surabaya.

The city outline is the union of the 31 kecamatan in surabaya-kecamatan.geojson (OSM, ODbL). The mask is a
rectangle well past the city minus that outline, so the app can draw it as one opaque FillLayer.
Run from the repo root: py scripts/make_surabaya_mask.py
"""
import json
from pathlib import Path

from shapely.geometry import box, mapping, shape
from shapely.ops import unary_union

root = Path(__file__).resolve().parent.parent / "content" / "maps"
src = json.loads((root / "surabaya-kecamatan.geojson").read_text(encoding="utf-8"))
# A tiny buffer closes slivers between neighbouring kecamatan before the union.
city = unary_union([shape(f["geometry"]).buffer(0.0002) for f in src["features"]]).buffer(-0.0002).simplify(0.0003)
minx, miny, maxx, maxy = city.bounds
mask = box(minx - 1.5, miny - 1.5, maxx + 1.5, maxy + 1.5).difference(city)
out = {
    "type": "FeatureCollection",
    "metadata": {"license": "ODbL", "source": "union of surabaya-kecamatan.geojson (© OpenStreetMap contributors)",
                 "cityBounds": [round(v, 5) for v in (minx, miny, maxx, maxy)]},
    "features": [{"type": "Feature", "properties": {}, "geometry": mapping(mask)}],
}
text = json.dumps(out, separators=(",", ":"))
(root / "surabaya-mask.geojson").write_text(json.dumps(json.loads(text, parse_float=lambda s: round(float(s), 5)), separators=(",", ":")), encoding="utf-8")
print(mask.geom_type, "city bounds", out["metadata"]["cityBounds"], "bytes", (root / "surabaya-mask.geojson").stat().st_size)
