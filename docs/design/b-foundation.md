# Postal UI and member B foundation

User confirmed 28 November 2026: Ardhan=B, Rayka=A, use the existing S1–S4 contract. No contract changes are required. UI improvement is explicitly requested. MainActivity receives presentation call-site changes only; Room, repository, ViewModel and sensor adapters remain A-owned and unchanged.

Two shapes considered: (1) rewrite state/navigation with a new framework; (2) keep the current state machine and callbacks, move presentation into ui/, add independent net/ and card/ seams. Choose (2): one owner for persisted state, no new navigation/DI dependencies, narrow integration diff for A.

Visual direction preserves PRODUCT.md's postal/pixel palette. Fixed app chrome, readable display typography, pixel illustration as the landing focal point, one primary action per stage, compact step indicator, collapsible Demo controls, collectible postcard composition. Text is live Compose text, not painted into an image. Illustration is explicitly imagined, not a geographic rendering.

Test seams authorized by the task and existing tickets: public EncounterApi retry/order/errors; backend HTTP request → persisted response; renderer output decode/size/EXIF; existing Room persistence and complete UI flow. Physical GPS/shake/AR remains separate and cannot be certified by these tests. CI gets a clean emulator to avoid the existing local AVD's storage/system crashes.
