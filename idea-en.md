# Tilas — Mobile Programming Final Project Proposal

> Versi Bahasa Indonesia: [idea-id.md](idea-id.md)
>
> **Topic title:** *Tilas: A Location-Based Augmented Reality Adventure Game that Introduces Indonesian Heroes and Legends through GPS, Camera, Accelerometer and an AI Narrator.*
>
> Formerly *Jelajah Nusantara*. Name origins and trademark notes are in [§13.3](#133-name-and-trademark).

## 1. Summary
**Tilas** ("Traces") is a location-based adventure game for Android with a **pixel-art** style. The story: *Sang Lupa* (the spirit of forgetting) spreads *Halimun* (the forgetting mist) that erases the memory of **Indonesian heroes and regional legends** from the places tied to them. The player is a **Lelana** (a wanderer who keeps memory) who walks to real places nearby to:
- meet historical heroes and legend figures as **2D pixel-art sprites standing in Augmented Reality (AR)**,
- talk with them in stories narrated by **AI (text generation)**,
- **observe and photograph real-world traces at the location with the camera** (verified **on-device** via OCR and sharpness/edge analysis to save AI tokens, then compressed and stamped with a Tilas Postcard watermark for the **Shared Location Archive**),
- **shake the phone to roll dice** (accelerometer) and press a **haptic stamp** onto the postcard with tiered stamp rarity.

Its standout GPS mechanic: **almost every Indonesian city has streets and monuments named after national heroes** (Jalan Diponegoro, Jalan Sudirman, Monumen Pattimura...). The game turns those names into story points.

The tone is **semi-playful with a light edge of menace**. A mascot companion brings the humor, and the fog creatures bring tension. There are no ghosts and no horror.

The app uses **three device sensors that drive gameplay directly: GPS, camera and accelerometer**, together with maps, AR and AI.

## 2. Background and Urgency

### 2.1 Course requirement
The final project asks for a real app that uses **GPS and maps** and **at least three sensors**, with extra credit for **camera and AI**.

### 2.2 People know the stories, but rarely visit the places
Official figures from BPS *Statistik Sosial Budaya 2024* (Susenas MSBP 2024, population aged 5+) [[1]](#references):

| Indicator (BPS 2024) | All ages 5+ | Youth 16–30 |
|---|---|---|
| Know Indonesian folk tales or legends | **79.36%** | **88.63%** |
| Watched an art performance or exhibition in the last 3 months (directly or indirectly) | **75.46%** | **81.77%** |
| Watched in person | 47.56% | 52.33% |
| **Visited a historical or cultural-heritage site in the last year** | **15.59%** | **18.24%** |
| Took part as a performer or supporter in the last 3 months | 3.47% | — |

The total watching share is 100% minus the 24.54% who never watched (youth: 18.22%). Some press articles print 75.64%, which is a typo.

What the data shows:
- **The audience and the familiarity exist.** Almost 9 in 10 young people already know the legends, and 8 in 10 consume art and performance.
- **Modern formats win.** Music (52.55%) and film (50.74%) are the most-watched art types [[1]](#references). Theater/wayang (8.69%) and traditional performances such as reog or kuda lumping (20.32%) lag far behind [[2]](#references).
- **The gap is physical visits.** Only **15.59%** visited a heritage site in a year, and only 18.24% of youth. At a national-level presentation, BPS also reported that cultural tourism is only **~13.19%** of commercial tourism trips, below nature tourism [[3]](#references).

**The point:** people don't need to be taught that the culture exists. They need a reason to **go to the places**, in the format they already enjoy (mobile and interactive). A location-based game does exactly that.

### 2.3 Indonesians play on mobile, but mostly foreign games
- Indonesia's games market is worth about **Rp30 trillion**, the largest in Southeast Asia and 15th in the world. Yet only about **2.5%** goes to local developers (Indonesian Game Association/AGI, late 2025) [[4]](#references). An Agate white paper (2025) puts foreign developers' share at **99.5%** [[5]](#references).
- The market is **mobile-first**: market reports estimate around 150 million players, with mobile making up roughly three quarters of revenue [[6]](#references) [[7]](#references).
- Internet penetration reached **80.66%** (229 million people) in 2025, and **87.8% among Gen Z** [[8]](#references).

### 2.4 Location-based games have been proven, with foreign content
- Pokémon GO earned an estimated **US$520 million** from in-app purchases in 2024. In 2025, Niantic's games division was sold to Scopely for **US$3.5 billion** [[9]](#references).
- No large location-based game is built on Indonesian history or legends.

### 2.5 History in schools doesn't cover everyone
Research on history education found that **not every national hero appears in school textbooks** [[10]](#references). That leaves many heroes who give their names to local streets almost unknown to the residents. The game fills this gap by placing each hero's story on the street or monument named after them.

> Note: we found **no national survey** showing that "Gen Z doesn't know its heroes", and historians warn against that generalization [[11]](#references). The proposal doesn't make that claim.

## 3. Objectives
1. Build a fully working Android app with GPS and maps at the core of the gameplay.
2. Use at least **three sensors (GPS, camera, accelerometer)**, each of which changes the game's outcome.
3. Raise visits to heritage places and familiarity with Indonesian heroes and legends, as a step toward a product that could be published and registered as intellectual property (HKI).

## 4. Game Concept

**Premise:** *Sang Lupa* spreads *Halimun*. Wherever the mist touches, the memory of the heroes and legends tied to that place fades. A street named "Jalan Diponegoro" becomes just a name with no story. The player, a **Lelana**, parts the mist and restores those memories, guided by a mascot companion.

**Tone and characters:**
| Element | Examples | Feel |
|---|---|---|
| **Pahlawan** (historical heroes, the main allies) | Diponegoro, Cut Nyak Dhien, Pattimura, Gajah Mada, Sultan Hasanuddin, Kartini, Ki Hajar Dewantara | Respectful and inspiring |
| **Tokoh Legenda** (legend figures, for variety) | Timun Mas, Sangkuriang, Roro Jonggrang, Lutung Kasarung, Malin Kundang | Magical and adventurous |
| **Halimun** (antagonists) | Mist creatures, minions of *Sang Lupa* | A little eerie, never gory or ghostly |
| **Companion** | A mascot (design to be decided) | Comic relief |

**Core loop:**
1. **Open the map** → points appear on real places nearby.
2. **Walk to a point** → once within ~30–50 meters, the interaction unlocks.
3. **AR encounter** → a pixel-art figure stands on the real floor through the camera, surrounded by fog.
4. **AI dialogue + Forge Supply/Relic (camera + Vision AI) + Dice Duel (accelerometer) + QTEs**.
5. **Outcome** → the fog lifts, the figure's memory is restored and saved in the **Codex**, and the player earns an heirloom.

## 5. Main Features

### 5.1 Map & GPS: "Titik Ingatan" (Memory Points)
Game points are placed on **real places from OpenStreetMap data**:

| Point type | Real-world location | Content |
|---|---|---|
| **Kisah Pahlawan** (hero story) | Streets, monuments, museums **named after a hero**, plus university/school/library buildings (*archetype fallback*) | That hero's story chapter |
| **Legenda** (legend) | Lakes, mountains, beaches, rivers, parks | A regional legend figure |
| **Pusaka** (heirloom) | Markets, shops, food stalls, canteens | Heirloom items and loot |

- **Hero-name matching:** the app reads place names from OSM, strips prefixes/titles such as "Jalan", "Monumen", "Dr.", "Ir.", and matches them to the hero table (including spelling variants such as *Dipanegara* or *Cut Nyak Dien*, and historical event markers such as *Sepuluh Nopember* → Battle of Surabaya heroes). Every city gets story content without anyone placing points by hand.
- **Place-archetype fallback:** in areas like a university campus where internal roads aren't named after heroes, educational buildings and libraries (`amenity=university|library`, `building=university`) map to scholar/education or local heroes so campus testing remains rich with story points.
- Interactions unlock only when the player is physically near the point (*geofence*).
- If an area still has little place data, the app adds generated filler points so it stays playable.

### 5.2 AI Narrator
- When the player arrives, the AI narrates **based on that real place** and the figure tied to it, kept short and light. Example: *"The fog over Jalan Pattimura grows thick. In the distance, a figure in a red headband looks like he has forgotten why he's standing there..."*
- The AI plays each figure using a **reference sheet** (region, era, key facts, sources). The player can persuade, make an offering, or challenge.
- **The server decides each encounter's outcome** (stats and dice rolls), and the AI only narrates, so it can't be "talked into" granting a win.
- Its memory of the player's choices and allies carries the story across encounters. This part builds on our previous project, [NarpatiQuest](https://github.com/Rkaaaa404/NarpatiQuest).

### 5.3 Accelerometer: "Dadu Takdir" (Dice of Fate)
Duels against the fog creatures use **dice that the player rolls by shaking the phone**.

1. The *"Kocok dadu!"* (shake the dice) prompt appears and the dice start rattling on screen.
2. The app reads the **accelerometer** (`TYPE_LINEAR_ACCELERATION` / `TYPE_ACCELEROMETER`). A shake counts when the acceleration goes above a threshold at least 3 times within ~1 second. Walking or a single bump doesn't count.
3. When the shake stops, the app sends "rolled" to the server. **The server draws the number**, and the dice animation lands on that number with a vibration.
4. The shake's intensity only affects animation and sound, never the result.
5. **Fallback:** a "tap to roll" button for accessibility and for devices without the sensor.

### 5.4 AR: "Mata Ingatan" (Memory Eye)
- Figures appear as **2D pixel-art sprites** standing on the real floor through ARCore, with a shadow underneath so they look like they're really standing there (see §7.1).
- **AR QTEs:** in a duel, fog creatures' attacks and glowing sigils appear around the figure, and the player taps them within a time limit. The score adds a bonus to the dice result.
- **AR heirlooms:** heirloom items appear on the ground and are collected by walking up and tapping them.

### 5.5 Camera + On-Device Verification & Shared Archive: "Postcard Observation Traces"
- At each story point, the player chooses an observation angle (e.g., **Script/Word Path** to photograph public inscriptions/signs, or **Form/Pillar/Flow Path** to photograph monument silhouettes, architectural lines, or water edges).
- **Verification runs on-device (0 AI tokens):** the app checks image quality (brightness, anti-blur sharpness) and path alignment using **On-Device OCR (ML Kit Text Recognition)** for the script path and **contour/edge-density analysis** for the form path. This is instant, free, requires no specialized landmark dataset, and saves AI token quota strictly for text narration and dialogue.
- A sharp, valid photo grants a **+1 bonus to the dice roll** (raising the chance of earning a gold *Winged Stamp*).
- Validated photos are stripped of EXIF metadata, compressed (`≤50 KB`), framed with the **Tilas Postcard Watermark** (including the rolled stamp variant), and can be shared to the location's **Shared Archive Board** so other players visiting that spot can browse watermarked postcards left by previous Lelana.

### 5.6 Collection & Progression
- **Codex:** 15–20 figures, each with a pixel sprite, region of origin, a short story, sources, and the **real places** where the player met them.
- **Heirloom inventory:** items that change duel odds.
- Player levels and stats.

## 6. Gap Analysis: Similar Work

| Category | Examples | What's missing |
|---|---|---|
| Global location-based games | Pokémon GO, Monster Hunter Now, Pikmin Bloom (Scopely, formerly Niantic) [[9]](#references) | Foreign content; no Indonesian history |
| Indonesian folklore games | DreadOut, Pamali, Dread Eye, Kejora [[12]](#references) [[13]](#references) | Almost all **horror**; played on PC or console at home |
| Cultural/wayang games | *Wayang Tarung* [[14]](#references), wayang action-adventure game (UGM thesis, 2025) [[15]](#references) | Not location-based; mostly research prototypes |
| Heritage location AR apps | Surabaya heritage tour, Taman Ayun Temple, Prambanan [[16]](#references) | Information or tour guides; no story or game loop |

**The gap:** we found no released game that combines **(1) location-based gameplay that ties heroes to the streets and monuments named after them + (2) regional legends at nature spots + (3) AI narration that adapts to the place + (4) a playful, non-horror tone**. Before claiming novelty in the final presentation, search the Play Store directly.

## 7. Architecture & Technology

```
[Android App] ──HTTPS──> [Backend] ──> [AI Service (text + vision)]
  Map, GPS, AR,              │
  camera, accelerometer,     └──> [Database: OSM places, hero table, player progress]
  local data
```

| Component | Technology |
|---|---|
| Mobile app | Kotlin + Jetpack Compose (native Android) |
| AR | ARCore via SceneView |
| Map | MapLibre / osmdroid with OpenStreetMap-based maps |
| Location & geofence | Fused Location Provider |
| Camera | AR session camera / CameraX |
| Accelerometer | Android `SensorManager` (shake detection) |
| Networking & local data | Retrofit, Room |
| Backend | FastAPI / Supabase / Firebase Functions |
| AI | A language model with image (vision) support and structured JSON output |
| Pixel art | Aseprite / LibreSprite / Piskel (sprite sheets in PNG) |

**Security note:** the AI API key is stored on the backend and never inside the app.

### 7.1 Pixel art in AR: how it works
AR doesn't require 3D models. We use **2D sprites inside the 3D scene**:

1. **Flat plane:** each figure is a rectangular plane with a transparent PNG sprite as its texture, anchored on a detected floor.
2. **Keeping pixels sharp:** set the texture filter to **nearest-neighbor**, so the pixel art stays crisp when the camera moves closer.
3. **Animation:** use a *sprite sheet* (4–8 frames for idle, attack and hit) and swap frames by shifting the texture's UV offset (*flipbook* animation).
4. **Facing:** *billboarding*, so the sprite always turns to face the camera, rotating on the vertical axis only, so the figure never leans.
5. **Shadow:** a second, darker, semi-transparent plane laid flat on the floor under the feet.
6. **"Semi-pixel" option:** sprites drawn at 64–128 px, plus soft lighting and particles (fog, sparks).

**Advantages over 3D:** much faster asset production, smaller APKs, the art style stays consistent across the map, UI and AR, and the 2D fallback mode (camera without ARCore) can use the exact same assets.

## 8. Minimum Viable Product (MVP) Scope
1. Map with the player's position and Kisah Pahlawan/Legenda/Pusaka points on real places, including hero-name matching.
2. AR encounters with 3–5 pixel-art figures (at least 2 heroes and 1 legend) and AI narrator dialogue.
3. Dice Duel with shake detection (accelerometer) and server-side rolls.
4. Camera Relic/Supply Forging judged by Vision AI (granting duel bonuses) and AR QTEs.
5. Codex and inventory that persist.
6. Location simulation mode for indoor demos.

**Further development (if time allows):** more figures, region-specific figures, heirloom animations in AR, a leaderboard.

## 9. Team Roles (3–4 People)
| Role | Responsibilities |
|---|---|
| Member 1 | Map, GPS, geofence, OSM data processing and hero-name matching |
| Member 2 | AR scene: sprite planes, flipbook animation, QTEs, heirloom pickup |
| Member 3 | Backend: AI narrator, encounter and dice resolver, Offering judging, figure reference sheets |
| Member 4 | Dice Duel (accelerometer), Codex and inventory, pixel art, demo mode |

## 10. Work Plan (~4 Weeks)
| Week | Target |
|---|---|
| 1 | Project setup, check ARCore support on team phones, extract place data + hero table, basic map + GPS, art style guide + first sprite |
| 2 | AR scene with one sprite figure, AI narrator on the backend, geofence, shake-detection prototype |
| 3 | QTEs, Dice Duel end to end, camera Offering + vision AI, Codex and inventory, remaining sprites |
| 4 | Integration, demo mode, field testing, fixes, presentation prep |

## 11. Testing Plan
- **Data test:** place data for the campus city loads, categories map to the correct point types, and hero-name matching works on real street names (including spelling variants).
- **Field test:** walk to real points around campus, complete encounters, and confirm the Codex is saved.
- **AR test:** floor detection, sprite placement and sharpness, QTEs and Offering image capture on every team phone.
- **Sensor test:** tune the shake threshold on every team phone. Walking or putting the phone in a pocket must not count as a roll. The tap fallback must work.
- **Fairness test:** the dice result always comes from the server, and the app cannot change it.
- **Demo test:** indoor location simulation mode, and fallback stories when the AI service fails.
- **Security test:** confirm no API key is present in the APK file.

## 12. Risks & Mitigation
| Risk | Mitigation |
|---|---|
| Phone doesn't support ARCore | Checked in week 1; a 2D camera mode with the same sprites is available |
| AI service slow or failing during the demo | Prepared fallback narration |
| Classroom demo (no walking) | Location simulation mode |
| Public map data servers are slow | Place data is downloaded once and stored on our own backend |
| Shakes misread | Threshold + minimum peak count, tested on each phone; tap fallback |
| Disrespectful or inaccurate portrayal of heroes | Reference sheet with sources per figure, AI guardrails, a light tone carried by the companion (not the heroes), review by a lecturer before release |
| Sensitive figures | Religious figures and historically contested figures are not used; antagonists are abstract, never a nation or an ethnic group |

## 13. Impact and Intellectual Property (HKI)

### 13.1 Expected impact
- Turns the familiarity people already have (79% know the legends) into **real visits** to heritage places (currently 15.59%).
- Introduces the heroes behind the street names people pass every day.
- A local game rooted in culture, in a market where 97.5% of revenue goes to foreign developers.

### 13.2 What can be registered
| Item | Route | Note |
|---|---|---|
| App source code | **Copyright: computer program** via e-Hak Cipta DJKI (hakcipta.dgip.go.id) | Upload a cover, the program and a user manual |
| The game as a whole | **Copyright: video game** | Among the 19 protected work types in Art. 40(1) of Law 28/2014 |
| Pixel sprites, illustrations, scripts | Copyright: artwork or writing | Our designs and portrayals belong to us |
| Name and logo | **Trademark** (separate application, paid) | See §13.3 |

- **Cost:** in late October 2026 the government announced a **Rp0 fee** for recording 19 types of works, including computer programs and video games [[17]](#references). Sources differ on the start date, so check dgip.go.id before submitting. The free fee applies to copyright only, not trademarks.
- Many universities have an **IP center (Sentra HKI)** that helps students submit. Ask the faculty.
- **Limits:** copyright protects the *expression* (code, art, writing), not the *idea* or game mechanics.
- **Historical figures vs. folk tales:**
  - Historical figures are real people, not traditional cultural expressions. Our portrayals and stories about them are our own work, but they must be accurate and respectful.
  - **Folk tales and legends are traditional cultural expressions** whose copyright is **held by the state** (Art. 38 of Law 28/2014). Their use must respect the values of the communities they come from [[18]](#references). We can own our art and our retelling, not the stories themselves.

### 13.3 Name and trademark
The former name, "Jelajah Nusantara", is too generic (widely used by TV programs and tourism campaigns) to register as a trademark. The new name uses old words:

| Name | Origin and meaning | Role |
|---|---|---|
| **Tilas** | Javanese: *trace, footprint*. From *napak tilas*, retracing a historical route | Main title |
| **Halimun** | Old Sundanese/Malay word for *mist*; here the forgetting mist spread by *Sang Lupa* | Antagonist (formerly *Kabut Lupa*) |
| **Lelana** | Javanese: *wanderer* | Player role (formerly *Penjaga Ingatan*) |

**Before registering:** check the meanings against KBBI and an Old Javanese dictionary (Zoetmulder), then search PDKI (pdki-indonesia.dgip.go.id) for "Tilas". Fallbacks if taken: *Eling*, *Dwipantara*, *Babad Halimun*.

---

## References
1. BPS, *Statistik Sosial Budaya 2024* (Susenas MSBP 2024; released 28 May 2025), Chapter 5 "Partisipasi pada Kebudayaan": Table 5.1, Table 5.12, Sections 5.1, 5.2, 5.8. https://www.bps.go.id/id/publication/2025/05/28/1b5cdf50f49c754c3b581bd2/statistik-sosial-budaya-2024.html
2. GoodStats, "Pertunjukan Musik Jadi Pertunjukan Favorit Warga Indonesia" (2025), citing BPS Figure 5.1 (art-type breakdown). https://data.goodstats.id/statistic/pertunjukan-musik-jadi-pertunjukan-favorit-warga-indonesia-RZlTi
3. detikNews, "Kemenbud Gandeng BPS Perkuat Pemajuan Kebudayaan Berbasis Data" (April 2026), BPS presentation "Kebudayaan dalam Data Statistik". https://news.detik.com/berita/d-8433683/kemenbud-gandeng-bps-perkuat-pemajuan-kebudayaan-berbasis-data
4. detikInet, "Duit Industri Game RI Rp 30 Triliun, tapi 97,5% Lari ke Luar Negeri" (2025). https://inet.detik.com/law-and-policy/d-7923644/duit-industri-game-ri-rp-30-triliun-tapi-97-5-lari-ke-luar-negeri
5. Bisnis.com, "99,5% Pangsa Pasar Gim Indonesia Dikuasai Pengembang Asing" (2025). https://teknologi.bisnis.com/read/20250925/84/1914731/995-pangsa-pasar-gim-indonesia-dikuasai-pengembang-asing-pemain-lokal-gigit-jari
6. Ken Research, Indonesia Video Game Market (2025). https://www.kenresearch.com/indonesia-video-game-market
7. Antom, Indonesia Gaming Payment Trends Report (2025). https://knowledge.antom.com/indonesia-gaming-payment-trends-report-mobile-only-nation-community-driven-play-and-a-new-generation-of-paying-gamers
8. Bisnis.com, "Data APJII: Pengguna Internet di Indonesia Tembus 229,43 Juta Orang pada 2025"; GoodStats, Internet penetration by generation 2025. https://teknologi.bisnis.com/read/20250806/101/1899997/data-apjii-pengguna-internet-di-indonesia-tembus-22943-juta-orang-pada-2025 · https://data.goodstats.id/statistic/penetrasi-internet-indonesia-menurut-generasi-2025-milenial-dan-gen-z-terdepan-jw8fn
9. TechCrunch, "Pokémon Go maker Niantic is selling its games division to Scopely for $3.5B" (2025); The Hollywood Reporter (2025). https://techcrunch.com/2025/03/12/pokemon-go-maker-niantic-is-selling-its-games-division-to-scopely-for-3-5b · https://www.hollywoodreporter.com/business/digital/pokemon-go-studio-niantic-sold-scopely-1236161480/
10. Indonesian Journal of History Education (Unnes), "Students' Knowledge and Perceptions of Heroic Values in History Education". https://journal.unnes.ac.id/journals/ijhe/article/view/9934
11. NU Online, "Sejarawan: Jangan Generalisir Gen Z sebagai Golongan yang Tidak Kenal para Pahlawan". https://www.nu.or.id/nasional/sejarawan-jangan-generalisir-gen-z-sebagai-golongan-yang-tidak-kenal-para-pahlawan-96FYY
12. Kemenparekraf, "Top 10 Indonesian Horror Games". https://kemenparekraf.go.id/en/articles/top-10-indonesian-horror-games-that-are-exciting-and-thrilled
13. Good News From Indonesia, "5 Game Horor Karya Anak Bangsa" (2025). https://www.goodnewsfromindonesia.id/2025/08/15/5-game-horor-karya-anak-bangsa-yang-mengguncang-dunia-gaming
14. Journal of Games, Game Art and Gamification (Binus), *Wayang Tarung* (2021). https://journal.binus.ac.id/index.php/jggag/article/download/7922/4367/42803
15. UGM ETD repository, wayang action-adventure game thesis (2025). https://etd.repository.ugm.ac.id/home/detail_pencarian_downloadfiles/1499610
16. Inform (Unitomo), "Tourism Guide Application for Heritage Sites in Surabaya Based on AR and GPS Gamification". https://ejournal.unitomo.ac.id/index.php/inform/article/view/8317
17. IDX Channel, "Kemenkum Gratiskan 19 Jenis Layanan Hak Cipta" (2026); DDTCNews (2026). https://www.idxchannel.com/news/kemenkum-gratiskan-19-jenis-layanan-hak-cipta-ini-rinciannya/all · https://news.ddtc.co.id/berita/nasional/1823601/kemenkum-gratiskan-19-jenis-hak-cipta-begini-strategi-jaga-pnbp
18. Law No. 28 of 2014 on Copyright, Art. 38 and Art. 40; IUS QUIA IUSTUM journal (UII) on traditional cultural expressions. https://jdih.kemenkeu.go.id/download/0751e9af-b7ce-4d05-87e0-6bd95b373ea7/28TAHUN2014UU.pdf · https://journal.uii.ac.id/IUSTUM/article/download/7630/6648/13919

---

## Appendix: Initial Ideas
The three original brainstorm ideas. The proposal above merges ideas 1 and 2.

1. An AI narrated text based RPG Game (like my past project, or you could take a different path or twist: https://github.com/Rkaaaa404/NarpatiQuest) with quick time event utilizing AR and lootboxes or items being scattered in real world map
2. A Pokémon Go-like game, but the twist is that the characters and the mechanism will use Indonesian culture or Nusantara culture as a base.
3. An interactive web GIS app that utilizes point of interest data to clusterize and make visualization or analysis of each area or kecamatan in Indonesia and then adds an agentic AI feature to help the user pick a point of interest area to go to (or even do real-time analysis using the data and manipulating the backend)
