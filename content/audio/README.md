# Audio

All Tilas audio is generated for this project. No third-party recordings are included. (The earlier user-supplied `theme.mp3` was removed on 2026-12-09. It remains in older git history.)

## Music (`content/audio/`, served as assets)

Generator: Google Lyria 3.5 (`lyria-3.5`, Gemini API, paid tier), 2026-12-08. Output carries Google's SynthID watermark. Each track was picked by ear from 4 candidates, then cut to a bar-aligned seamless loop (beat tracking, a half-beat equal-power crossfade), normalised to -16 LUFS / -1.5 dBTP, and saved as Vorbis 44.1 kHz.

| File | Use | Loop | Prompt (core) |
|---|---|---|---|
| `theme_map.ogg` | Map | 32 bars, 63.8 s, ~120 BPM | Cozy pixel-art overworld theme; Javanese gamelan (bonang, saron, gender, kempul, gong) + Sundanese angklung + gentle chiptune pulse bass; bright, bouncy, slendro-flavoured; "lighter and whimsical, music-box-like gender lead, angklung chords on the off-beat"; instrumental |
| `theme_calm.ogg` | Album, dialogue, tutorial | 24 bars, 72.0 s, ~80 BPM | Calm postcard-album theme; soft gamelan (gender, slenthem, bonang), suling, angklung shimmer, soft chiptune pad; "angklung-led lullaby feel with warm chiptune pad underneath"; instrumental |

Playback: looping, game audio focus, foreground only, follows the sound setting. Suspended during the envelope scene (which has its own cue) and the camera.

## Sound effects (`android/app/src/main/res/raw/sfx_*.ogg`)

Generator: ElevenLabs Sound Effects (`eleven_text_to_sound_v3`, via the ElevenLabs CLI), 2026-12-08, free plan: non-commercial use with attribution ("Sound effects: ElevenLabs"). Each one was picked by ear from 1–3 variants, trimmed of silence, set to mono, normalised to about -4 dBFS peak, and saved as Vorbis.

Cues: `tap`, `pin_select`, `envelope_open`, `dialogue_blip`, `shutter`, `photo_ok`, `photo_retake`, `shake_rattle`, `stamp_thud`, `card_reveal`, `card_slam`, `fog_whoosh`, `fog_chime`, `album_flip`.

`letter_delivery.wav` (the envelope cue) predates this set and is unchanged.

## SHA-256

```
496bc207c0c925eb291eada4f087ea8822c1d9657df69928150afe74ada883b3  content/audio/theme_map.ogg
f7dc4e18739bd4c0ac2c1e8afdbad72a5783c289b781dd75b6dfa0fa74e06a03  content/audio/theme_calm.ogg
20e1d0d2ab56b40934126c8d2e5cf58c89e383cefcac42022895909abc980956  sfx_album_flip.ogg
f7aaf4955dfe64318559b26e77d2cb423beb253384d8d9bbdbcb28c5e4a6150d  sfx_card_reveal.ogg
abc156fb8664c25f6d9c0929c695a39a9aa959f882dacaece66f9a610a554ed6  sfx_card_slam.ogg
e5bdd6996ef9f5e4f31eb77bab96495381d8e91e9f17a19fb864e6b141b64f0d  sfx_dialogue_blip.ogg
395c2286e9408bb7c47a31dcb67bd23e03113641938346f7073c1fbea4a98d22  sfx_envelope_open.ogg
7e45f026e7172dc585402c66b3dcd210e84935eb64a4675e356d776d01a740cd  sfx_fog_chime.ogg
5c6239b4d9805dd0ac4645ee331a406489653cdb72abf6d350d4d46b9df2f982  sfx_fog_whoosh.ogg
a382dd7f70ba5dbe1161bc939cf777ed23ee28ce37e0e6f13840552237bfc733  sfx_photo_ok.ogg
3e66242c7bf4c5694ae7d0377acdac61eac6a5f8cf0df7251f47de35fe120704  sfx_photo_retake.ogg
dd2ffe194b7240d7097b9b33dd2c9d8fd19c5da4c8e003e7a862426a7a467338  sfx_pin_select.ogg
44f07985919af96b5c78082dbdc0f7b2e99c08c6eff11c56376a5270c54f5df3  sfx_shake_rattle.ogg
4c99dff8c69800978577b930f50268e3afefaf4693d5ecde09a20ec2f188560e  sfx_shutter.ogg
ac17bf1143ef384862f388a16747be5dced721e3e9b7aa18531d781daee06ed0  sfx_stamp_thud.ogg
583fad0de9b4a1ef9674d87b63cb18e34852b1a062ae62896479b56a29207645  sfx_tap.ogg
```
