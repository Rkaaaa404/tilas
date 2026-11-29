# Pemeriksaan implementasi M1 + fondasi M2

What this change does: Adds a complete debug-only Demo letter and persistent postcard. Adds OSM rendering, foreground GPS, surveyed-catalog validation and a shake trigger with tap fallback.

Expected load: one player, one bundled Demo chapter and a small curated catalog. The change does not provide a production multiplayer/backend service.

Review followed the repository ponytail-review skill. Traced MainActivity → ViewModel → repository → Room, arrival and shake adapters → pure rules, catalog parsing → map sources, and lifecycle registration/disposal. The small-radius accuracy defect found during review received a failing regression test and a fix that caps accepted accuracy at min(25 m, radius).

Local outcomes are guarded by BuildConfig.DEBUG; release UI does not instantiate the Demo repository. No credential patterns were found in the new source/content/scripts. Device coordinates are not posted to an application backend; OSM tile requests disclose viewed map area and this is stated in the UI. Demo does not require map loading or location permission.

Persistence uses transactions, unique constraints and no destructive migration. Roll and resolve are idempotent. Tests cover invalid phase transitions, reopen, repeated resolution, catalog quarantine, arrival freshness/accuracy/mock handling and one shake event per arm. Native sensor listeners stop on pause/disposal; map lifecycle calls are paired.

No remaining must-fix code findings identified for this debug foundation. See test-results-m2.md for executed checks and actual results.

Not checked: physical-device sensor/GPS calibration, camera/AR compatibility (not implemented), surveyed location safety and production backend security. The field-validation ticket remains open; this review does not certify full M2 field completion.
