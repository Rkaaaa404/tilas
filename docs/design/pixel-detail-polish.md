# Landmark sheet polish — 2026-12-03

Based on Rayka's merged v2 work at `eb698e7` and the user's two phone screenshots. Keep the existing pixel sprites, cream/green/red palette, Fraunces headings and map.

Two options considered: add more decoration and movement to the map, or first improve the selected landmark's reading order. Chose the second: it preserves the team's direction and makes the existing artwork easier to see without competing with the map.

- Frame the original sprite on a cream field; keep its crisp pixel rendering.
- Give the description full width rather than squeezing it beside the sprite.
- Group location status into one inset. Show distance progress only with a position fix.
- Keep the Demo and unsurveyed-point warning visible.
- Add a labelled 48 dp close control and scroll the sheet on smaller screens.

No asset replacement, new dependency, encounter rule, database migration, map style or audio change. Existing slide/fade motion remains. Device acceptance checks dismissal and the complete offline postcard journey; physical GPS, camera and AR still need phone validation.
