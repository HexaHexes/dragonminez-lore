# W1 artifact 2 — id → power-level mapping and derived combat stats (all 618 ids)

Research/proposal artifact for the mob-balance epic (issue #8, **W1**). Every power level
comes from `docs/power_levels.md` (the only permitted source) or is explicitly labeled
**proposed, not in PL table**. No repo file was modified.

Inputs used:

- id list: `C:\Users\kurok\AppData\Local\Temp\opencode\w1_entity_ids.txt` (618 lines: 376
  `dragonminez` + 242 `dmzsparking`; **616 distinct bare ids** — `master_tien` and
  `saga_gogeta_ssj` exist in *both* namespaces, so those two lines repeat a bare id).
- PL table: `C:\Games\Minecraft\Mods\dragonminez-lore\docs\power_levels.md` (§1–§11 plus
  (a) Confidence and (b) Missing).
- Harvest inventory `C:\Users\kurok\AppData\Local\Temp\opencode\inv\` — present: quest KILL
  CSVs (`world_kills.csv` 453 rows, `dmzjar_kills.csv` 122, `sparking_quests_kills.csv` 184,
  `sparking_sidequests_kills.csv`, `dmzjar_sidequests_kills.csv`), rendered tables
  (`world_table.md`, `sparking_side_table.md`), decompiled entity text
  (`dmz\DBSagasEntity.txt`, `sparking\SparkingSagaEntity.txt`, `sparking\SparkingEntities.txt`,
  `dmz_entity_sigs.txt`, `sparking_sigs.txt`, `Attributes.txt`), class trees.
  **Missing from `inv\`:** `entities.json` and the `apothicdmz` TOML were not harvested
  (`inv\apo\` is empty) — both were read read-only from the live instance instead:
  `C:\Users\kurok\curseforge\minecraft\Instances\DBA Micro\config\dragonminez\entities.json`
  (16 entries, `configVersion 2.2.1`) and `...\config\apothicdmz-common.toml`
  (23 `[bosses.*]` entries). The registry dump behind the "583 registered mob ids" figure is
  **not** in `inv\` either — see §5.4.
- Quest *identities* (which era/form an id belongs to) were pinned from the quest file paths
  recorded in those CSVs (e.g. `saga_classic/33_tournament_chiaotzu`, `saga_gt/19_haze_shenron`,
  `saga_movies/27_gokua`, `dmzsparking/quests/saga_movies/41a_the_saiyan_from_exile`).

---

## 1. Method

**Mapping (owner-ruled, not re-litigated):**

```
health = 0.5 x PL      melee = 0.05 x PL      ki = 0.05 x PL
```

**BP check (definition).** DMZ battle power = `maxHp + 5*atk + 5*(armor+toughness) +
5*(ki+autolevel) + 15*speed`. With armor/toughness 0 for these mobs and the speed/autolevel
tail ≈ a constant ~4 points (speed ≈ 0.25), the BP-check column reports
`BP = health + 5*melee + 5*ki` (the part that scales) against PL:

- `= PL` → exact by construction (0.5PL + 5·0.05PL + 5·0.05PL = PL). This holds for every
  mapped id whose PL is an integer that divides cleanly — i.e. effectively all PLs ≥ 1 000.
- `= PL +n` → the rounding rule (below) pushed BP n points over PL; n ≤ 5, and it only ever
  occurs for PLs below ~2 000. Plus the constant ~4-point tail the ruling ignores.
- `= PL −1` → the one row family where melee rounds **down** (PL 322: 16.1 → 16), so BP lands
  1 point under PL — the Ma Junior rows in §4 G16. Reported honestly like the +n cases.

**Rounding rule (proposed, applied consistently): round-half-up on .5, minimum 1.**
Integer forms used everywhere: `health = (PL + 1) // 2`, `melee = ki = max(1, (PL + 10) // 20)`.

- *Where it matters:* only for PLs that are odd or not multiples of 20 — all of them below
  2 000: `saga_oolong`(10), `saga_oolong_transformed`(10), `saga_mr_satan`(12),
  `saga_super_pan`(15), `saga_teen_yamcha`(20), `saga_kid_krillin`(36),
  `saga_tao_pai_pai`/`saga_cl_mercenary_tao`(110), `saga_tambourine`(150),
  `saga_tao_pai_pai_cyborg`/`saga_cl_mercenary_tao2`(210),
  `saga_piccolo_daimao_old`/`saga_cl_king_piccolo`(201), `saga_young_yamcha`(135),
  `saga_jackie_chun`, `saga_jackie_chun_fp`, `saga_cl_jackie_chun2`, `saga_cl_jackie_chun3`,
  `saga_super_roshi`(139), `saga_goku_t23`(416), `saga_ozaru`(9 810), `saga_kid_gohan`(981),
  `saga_krillin`, `evil_clone_krillin`(1 770), `saga_tien_early`, `saga_tien_t23`,
  `saga_super_tien`(1 830), `saga_yajirobe`(970), `saga_cl_chiaotzu2`(610).
  Every other mapped id derives an exact integer (no rounding at all).
- *Where it matters among the decided §4 rows* (§4 tables, this pass): `saga_babidi`(12),
  `dinokid`(50), `mini_buu`(130), `saga_cl_cymbal`(150), `saga_cl_piano`(201), the four
  139-tier G4 ids (`saga_masked_warrior`, `saga_cl_bacterian`, `saga_cl_king_chappa`,
  `saga_cl_pamput`), the eight G8b Pilaf-mecha ids(210), `saga_broly_ssj_restricted`(1 750),
  and the three Ma Junior ids(322 — the only `= PL −1` case, above). Every other decided §4
  PL divides cleanly (no rounding at all).
- The **minimum-1 floor never binds** in this artifact: the lowest mapped PL is 10, which
  gives melee = 1 by the formula itself (0.5 rounds to 1 anyway under half-up).

**Source labels** are inherited verbatim from the PL table row: `official` / `community`
/ `disputed` (community-preferred value shown). Derived rows carry the label of the base row
they were derived from plus the word DERIVED. Rows whose number comes from a *row note*
(range midpoints, absorbed states, component values) are marked **note-derived** — the
number is still in `power_levels.md`, just in the note cell rather than the value cell.

**Mapping tiers** (applied in this order, each row shows which one was used):

| tier | rule |
|---|---|
| T1 direct | exact character + form row exists (any era if it is the only one) |
| T2 cross-era | same character, same form, different era → nearest-era row, era gap noted in the row |
| T3 derived | form has no row → official multiplier (×50 SSJ / ×100 SSJ2 / ×400 SSJ3 / ×10 Ōzaru, §11) applied to a **tabulated base row**; both rows cited |
| T4 flagged | no row for that character+form (untabulated character, DMZ-original, never-numbered state) → §4 with proposed handling. **No canon number is ever invented.** |

State-variant suffixes that do not change the canon form (`_fp`, `_restricted`,
`_noweights`, `_top` with no ToP value, `_t` with no note value…) reuse the row and say so.
Suffixes whose state *does* have a number in the row note (`_powered`, `_fp` for Nuova/Rage,
`_pan`, `_7t`, …) take that note value. Two §11 fusion-reference derivations
(vegeta_gt_ssj/sj2) and two more in §10/§11 are the only T3 rows.

---

## 2. Classification summary

### 2.1 Bucket counts (verification)

Counted against the 618 **lines** of the id file (the two cross-namespace duplicate bare ids
count once per line, as the file presents them):

| bucket | count | of which |
|---|---|---|
| **Combat mobs** | **507** | mapped 325 lines / 324 distinct ids (§3) + flagged 182 (§4) |
| **NPCs** (excluded) | **52** | 51 distinct (`master_tien` appears in both namespaces) |
| **Non-combat** (excluded) | **51** | all distinct |
| **Uncertain** | **8** | all distinct |
| **sum** | **618** | 507 + 52 + 51 + 8 = **618 ✓ verified** |

Distinct-id check: 616 distinct bare ids = 324 mapped + 182 flagged + 51 NPC + 51 NC + 8
Uncertain = **616 ✓**. Every id in `w1_entity_ids.txt` appears in exactly one bucket below
(verified programmatically: no id missing, no id in two buckets). Coverage note: mapping rate
is 325/507 combat ids (64%); 182/507 (36%) could not be mapped and are proposed in §4.

### 2.2 NPCs — excluded from combat stats (52 lines)

- masters (`dragonminez`, 27): `master_babidi`, `master_beerus`, `master_cell`, `master_dende`,
  `master_enma`, `master_frieza`, `master_gero`, `master_gohan`, `master_goku`, `master_grandkai`,
  `master_guru`, `master_kaiosama`, `master_karin`, `master_krillin`, `master_oldkai`,
  `master_otherworld_announcer`, `master_piccolo`, `master_popo`, `master_roshi`, `master_tien`,
  `master_toribot`, `master_trunks`, `master_uranai`, `master_uranai_earth`, `master_vegeta`,
  `master_whis`, `master_yamcha`
- masters (`dmzsparking`, 4): `master_broly`, `master_buu`, `master_tien`, `master_zamasu`
  (`master_tien` is the same bare id in both namespaces = 2 of the 618 lines, listed once here)
- quest/system NPCs (4): `quest_npc`, `time_patroller`, `namek_trader`, `demon_villager`
- residents/civilians (3): `namek_resident`, `saiyan_resident`, `scene_civilian`
- spar partners (3): `frost_spar_partner`, `glind_spar_partner`, `namek_spar_partner`
- fernwelt diorama characters (9): `fernwelt_beerus`, `fernwelt_beerus_feast`, `fernwelt_kami`,
  `fernwelt_moori`, `fernwelt_oracle_fish`, `fernwelt_pybara`, `fernwelt_whis`,
  `fernwelt_yardrati`, `fernwelt_yardrati_gruen`
- Vampa civilians (2): `vampa_cheelai`, `vampa_lemo`

### 2.3 Non-combat — excluded (51)

- `dragonminez` (33): `black_nimbus`, `car`, `flying_nimbus`, `frieza_capsule`, `gete_cable`,
  `gete_scrap`, `gum_ball`, `gum_bind`, `hellzone_grenade`, `hellzone_grenade_orb`, `ki_area`,
  `ki_barrier`, `ki_blast`, `ki_disc`, `ki_explosion`, `ki_explosion_visual`, `ki_laser`,
  `ki_wave`, `kill_driver`, `majin_skill`, `namek_frog`, `porunga`, `porunga_daima`,
  `punch_machine`, `shadow_dummy`, `shenron`, `sp_blue_hurricane`, `sp_dragon_fist`,
  `sp_majin_candy`, `sp_ozaru_fist`, `spacepod`, `tamagami_pillar`, `thrown_tamagami_hammer`
- `dmzsparking` (18): `bardock_ship`, `cc_ship`, `cruise_seat`, `fernwelt_cube`, `own_ship_body`,
  `scene_shenron`, `scene_shenron_ultimate`, `scene_super_shenron`, `scenery_ship`, `ship_hull`,
  `sparking_wave`, `stool_seat`, `test_hull`, `test_hull_pod`, `throne_seat`, `training_post`,
  `travel_pod`, `vehicle_seat`

(projectiles/techniques, vehicles/seats/ships, scenery, training targets, dragon summons,
cutscene entities. `scene_shenron_ultimate` would also be Blocked-by-Missing #5 if it ever
became a combat entity — no credible number exists.)

### 2.4 Uncertain — list explicitly with lean (8)

| id | lean | why |
|---|---|---|
| `cc_namekian` | **combat** | bare "CC Namekian" — villager or warrior? if combat → Namekian warriors (suppressed) 1_000 (§3) |
| `giant_turtle` | **non-combat** | entities.json gives it 40 HP / **0 melee / 0 ki** — passive grazer or mount, not a fighter |
| `mini_janemba_stampede` | **combat** | "stamp/summon" reading vs its entities.json stats (20/2/0) and killable-swarm shape; if combat → no mini-Janemba row → §4 |
| `fighter` (`dmzsparking`) | **NPC** | generic sparring partner alongside `*_spar_partner` |
| `companion` (`dmzsparking`) | **NPC** | generic companion entity |
| `seal_keeper` | **non-combat** | prop/guard marker, no combat stats seen |
| `school_figure` | **non-combat** | scene prop/statue |
| `ship_guest` | **NPC** | visitor on player ships (sits beside the `*_seat` ids, but is not a seat) |

None of these eight receives derived stats in this artifact; owner reclassification is cheap
(two of them, `cc_namekian` and `mini_janemba_stampede`, have obvious mapped rows if flipped
to combat).

---

## 3. Derived table (combat mobs — mapped, 324 distinct ids / 325 lines)

Grouped by the **PL-table section of the cited row** (so every row in a block cites the same
§section). An id's own saga arc can differ from that section — e.g. `saga_super_roshi` (Super
arc) maps to the §1 Jackie Chun row — the `PL row` column is always authoritative.
`saga_gogeta_ssj` is one bare id present in both namespaces (2 lines of the 618); its row is
written once.

### 3.1 §1 Classic (Dragon Ball) — 33 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_a8` | Android 8 (§1) | community | 80 | 40 | 4 | 4 | = PL | - |
| `saga_cl_android8` | Android 8 (§1) | community | 80 | 40 | 4 | 4 | = PL | - |
| `saga_chaoz` | Chiaotzu (young) (§1) | disputed | 100 | 50 | 5 | 5 | = PL | 22nd Budokai (quest 33_tournament_chiaotzu) |
| `saga_cl_chiaotzu` | Chiaotzu (young) (§1) | disputed | 100 | 50 | 5 | 5 | = PL | - |
| `saga_drum` | Drum (§1) | disputed | 200 | 100 | 10 | 10 | = PL | - |
| `saga_piccolo_daimao_old` | King Piccolo (old) (§1) | disputed | 201 | 101 | 10 | 10 | = PL | half-up on 100.5 |
| `saga_cl_king_piccolo` | King Piccolo (old) (§1) | disputed | 201 | 101 | 10 | 10 | = PL | - |
| `saga_piccolo_daimao_young` | King Piccolo (young / rejuvenated) (§1) | official | 260 | 130 | 13 | 13 | = PL | - |
| `saga_cl_king_piccolo2` | King Piccolo (young / rejuvenated) (§1) | official | 260 | 130 | 13 | 13 | = PL | - |
| `giran` | Giran (§1) | official | 100 | 50 | 5 | 5 | = PL | - |
| `saga_giran` | Giran (§1) | official | 100 | 50 | 5 | 5 | = PL | - |
| `saga_nam` | Nam (§1) | official | 100 | 50 | 5 | 5 | = PL | - |
| `saga_jackie_chun` | Jackie Chun (Master Roshi) (§1) | official | 139 | 70 | 7 | 7 | = PL +1 | half-up on 69.5 / 6.95 |
| `saga_jackie_chun_fp` | Jackie Chun (Master Roshi) (§1) | official | 139 | 70 | 7 | 7 | = PL +1 | full-power state: no separate value; same form |
| `saga_cl_jackie_chun2` | Jackie Chun (Master Roshi) (§1) | official | 139 | 70 | 7 | 7 | = PL +1 | no per-tournament value in §1 |
| `saga_cl_jackie_chun3` | Jackie Chun (Master Roshi) (§1) | official | 139 | 70 | 7 | 7 | = PL +1 | no per-tournament value in §1 |
| `saga_cl_master_shen` | Master Shen (Crane) (§1) | official | 120 | 60 | 6 | 6 | = PL | - |
| `saga_young_tien` | Tien (young — 22nd Budokai) (§1) | official | 180 | 90 | 9 | 9 | = PL | quest 35_tournament_tien |
| `saga_kid_krillin` | Krillin (kid — 21st Budokai) (§1) | community | 36 | 18 | 2 | 2 | = PL +2 | §1 note: scale shaky (this list runs ~2x low) |
| `saga_kid_goku` | Kid Goku (mid — 22nd Budokai) (§1) | official | 180 | 90 | 9 | 9 | = PL | entity spans the whole classic arc (quests 08–41); nearest row |
| `saga_goku_t23` | Kid Goku (late — 23rd Budokai) (§1) | community | 416 | 208 | 21 | 21 | = PL +2 | half-up on 20.8 |
| `saga_oolong` | Oolong (§1) | official | 10 | 5 | 1 | 1 | = PL +5 | lowest mapped PL; 0.5 → 1 (half-up) |
| `saga_oolong_transformed` | Oolong (§1) | official | 10 | 5 | 1 | 1 | = PL +5 | transformation adds no canonical power → same row |
| `saga_teen_yamcha` | Yamcha (teen — 21st Budokai) (§1) | community | 20 | 10 | 1 | 1 | = PL | - |
| `saga_young_yamcha` | Yamcha (teen — 21st Budokai) (§1) | community | 135 | 68 | 7 | 7 | = PL +3 | note-derived: §1 note "22nd Budokai ~130–140" → midpoint 135 |
| `saga_tao_pai_pai` | Mercenary Tao (human) (§1) | disputed | 110 | 55 | 6 | 6 | = PL +5 | half-up on 5.5 |
| `saga_cl_mercenary_tao` | Mercenary Tao (human) (§1) | disputed | 110 | 55 | 6 | 6 | = PL +5 | - |
| `saga_tao_pai_pai_cyborg` | Cyborg Tao (§1) | official | 210 | 105 | 11 | 11 | = PL +5 | half-up on 10.5 |
| `saga_cl_mercenary_tao2` | Cyborg Tao (§1) | official | 210 | 105 | 11 | 11 | = PL +5 | - |
| `saga_tambourine` | Tambourine (§1) | disputed | 150 | 75 | 8 | 8 | = PL +5 | half-up on 7.5 |
| `saga_mr_satan` | Hercule / Mr. Satan (§1) | community | 12 | 6 | 1 | 1 | = PL +4 | same 12 restated in §5 |
| `saga_ozaru` | Great Ape Gohan (§1) | community | 9,810 | 4,905 | 491 | 491 | = PL +5 | generic Great Ape entity (quests: Gohan Saiyan 04, Goku classic 05, Turles-arc 09); default = Gohan's ape |
| `saga_super_roshi` | Jackie Chun (Master Roshi) (§1) | official | 139 | 70 | 7 | 7 | = PL +1 | T2 cross-era: ToP-era Roshi untabulated; only Roshi row in the table |

### 3.2 §2 Saiyan — 27 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_raditz` | Raditz (§2) | official | 1,500 | 750 | 75 | 75 | = PL | - |
| `saga_saibaman1` | Saibamen (each) (§2) | official | 1,200 | 600 | 60 | 60 | = PL | - |
| `saga_saibaman2` | Saibamen (each) (§2) | official | 1,200 | 600 | 60 | 60 | = PL | - |
| `saga_saibaman3` | Saibamen (each) (§2) | official | 1,200 | 600 | 60 | 60 | = PL | - |
| `saga_saibaman4` | Saibamen (each) (§2) | official | 1,200 | 600 | 60 | 60 | = PL | - |
| `saga_saibaman5` | Saibamen (each) (§2) | official | 1,200 | 600 | 60 | 60 | = PL | - |
| `saga_saibaman6` | Saibamen (each) (§2) | official | 1,200 | 600 | 60 | 60 | = PL | - |
| `saga_nappa` | Nappa (§2) | official | 4,000 | 2,000 | 200 | 200 | = PL | - |
| `saga_vegeta` | Vegeta (base) (§2) | official | 18,000 | 9,000 | 900 | 900 | = PL | - |
| `saga_ozaruvegeta` | Great Ape Vegeta (§2) | official | 180,000 | 90,000 | 9,000 | 9,000 | = PL | - |
| `saga_goku_early` | Goku (base, post-King Kai) (§2) | official | 8,000 | 4,000 | 400 | 400 | = PL | "early" = early Z per quest usage (`saga_saiyan/07_lookout_sparring` with `saga_yamcha`/`saga_tien_early`) |
| `saga_goku_early_noweights` | Goku (base, post-King Kai) (§2) | official | 8,000 | 4,000 | 400 | 400 | = PL | weights-off variant: no separate value → same row |
| `saga_kid_gohan` | Gohan (battle point) (§2) | official | 981 | 491 | 49 | 49 | = PL | half-up on 490.5; 49.05 → 49 |
| `saga_krillin` | Krillin (battle point) (§2) | official | 1,770 | 885 | 89 | 89 | = PL +5 | also used by a ToP quest (old 5.84M HP) — quest override there |
| `saga_tien_early` | Tien (battle point) (§2) | official | 1,830 | 915 | 92 | 92 | = PL +5 | half-up on 91.5 |
| `saga_yamcha` | Yamcha (battle point) (§2) | official | 1,480 | 740 | 74 | 74 | = PL | generic Yamcha; also used by a classic quest (`dbball/03`) |
| `saga_yajirobe` | Yajirobe (§2) | official | 970 | 485 | 49 | 49 | = PL +5 | half-up on 48.5 |
| `saga_piccolo` | Piccolo (battle point) (§2) | official | 3,500 | 1,750 | 175 | 175 | = PL | generic Piccolo (Nail-fused = §3, Kami-fused = §4 have their own ids) |
| `saga_cl_chiaotzu2` | Chiaotzu (battle point) (§2) | official | 610 | 305 | 31 | 31 | = PL +5 | T2: second Chiaotzu read as the later-era one |
| `saga_tien_t23` | Tien (battle point) (§2) | official | 1,830 | 915 | 92 | 92 | = PL +5 | T2 cross-era: 23rd Budokai Tien untabulated |
| `saga_yamcha_t23` | Yamcha (battle point) (§2) | official | 1,480 | 740 | 74 | 74 | = PL | T2 cross-era: 23rd Budokai Yamcha untabulated |
| `evil_clone_goku` | Goku (base, post-King Kai) (§2) | official | 8,000 | 4,000 | 400 | 400 | = PL | clone = template base form (judgment; no clone row) |
| `evil_clone_krillin` | Krillin (battle point) (§2) | official | 1,770 | 885 | 89 | 89 | = PL +5 | clone = template (judgment) |
| `evil_clone_nappa` | Nappa (§2) | official | 4,000 | 2,000 | 200 | 200 | = PL | clone = template (judgment) |
| `evil_clone_piccolo` | Piccolo (battle point) (§2) | official | 3,500 | 1,750 | 175 | 175 | = PL | clone = template (judgment) |
| `evil_clone_vegeta` | Vegeta (base) (§2) | official | 18,000 | 9,000 | 900 | 900 | = PL | clone = template (judgment) |
| `saga_super_tien` | Tien (battle point) (§2) | official | 1,830 | 915 | 92 | 92 | = PL +5 | T2 cross-era: ToP-era Tien untabulated |

### 3.3 §3 Namek / Frieza — 28 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_cui` | Cui (§3) | official | 18,000 | 9,000 | 900 | 900 | = PL | - |
| `saga_dodoria` | Dodoria (§3) | official | 22,000 | 11,000 | 1,100 | 1,100 | = PL | - |
| `saga_zarbon` | Zarbon (base) (§3) | official | 23,000 | 11,500 | 1,150 | 1,150 | = PL | quest `05_defeat_zarbon` = base form |
| `saga_zarbont1` | Zarbon (monster form) (§3) | community | 30,000 | 15,000 | 1,500 | 1,500 | = PL | quest `05~a_zarbon_transformed` — t1 is the monster form |
| `saga_vegeta_namek` | Vegeta (arrival on Namek) (§3) | official | 24,000 | 12,000 | 1,200 | 1,200 | = PL | later states in the row note (~30k vs Recoome, 250k post-Recoome) |
| `saga_guldo` | Guldo (§3) | community | 10,000 | 5,000 | 500 | 500 | = PL | - |
| `saga_recoome` | Recoome (§3) | community | 40,000 | 20,000 | 2,000 | 2,000 | = PL | official range 30k–60k; community-preferred 40k |
| `saga_burter` | Burter (§3) | community | 45,000 | 22,500 | 2,250 | 2,250 | = PL | - |
| `saga_jeice` | Jeice (§3) | community | 45,000 | 22,500 | 2,250 | 2,250 | = PL | - |
| `saga_ginyu` | Captain Ginyu (§3) | official | 120,000 | 60,000 | 6,000 | 6,000 | = PL | - |
| `saga_ginyu_goku` | Captain Ginyu (§3) | official | 23,000 | 11,500 | 1,150 | 1,150 | = PL | row note: in Goku's body 23_000 (quest `11_defeat_ginyu_goku`) |
| `saga_frieza_first` | Frieza (1st form) (§3) | official | 530,000 | 265,000 | 26,500 | 26,500 | = PL | - |
| `saga_frieza_second` | Frieza (2nd form) (§3) | official | 1,000,000 | 500,000 | 50,000 | 50,000 | = PL | - |
| `saga_frieza_third` | Frieza (3rd form) (§3) | community | 2,000,000 | 1,000,000 | 100,000 | 100,000 | = PL | official only bounds it 1M–3M |
| `saga_frieza_base` | Frieza (final form, initial) (§3) | community | 3,000,000 | 1,500,000 | 150,000 | 150,000 | = PL | "base" = final form, initial |
| `saga_frieza_fp` | Frieza (final form, 100%) (§3) | disputed | 120,000,000 | 60,000,000 | 6,000,000 | 6,000,000 | = PL | "fp" = full power = 100% |
| `saga_friezasoldier01` | Frieza's soldiers (rank-and-file) (§3) | official | 1,500 | 750 | 75 | 75 | = PL | ceiling 1_500 |
| `saga_friezasoldier02` | Frieza's soldiers (rank-and-file) (§3) | official | 1,500 | 750 | 75 | 75 | = PL | ceiling 1_500 |
| `saga_friezasoldier03` | Frieza's soldiers (rank-and-file) (§3) | official | 1,500 | 750 | 75 | 75 | = PL | ceiling 1_500 |
| `saga_nail` | Nail (§3) | official | 42,000 | 21,000 | 2,100 | 2,100 | = PL | - |
| `namek_warrior` | Namekian warriors (suppressed) (§3) | official | 1,000 | 500 | 50 | 50 | = PL | full power 3_000 in row note |
| `saga_goku_mid_base` | Goku (base, post-Zenkai) (§3) | official | 3,000,000 | 1,500,000 | 150,000 | 150,000 | = PL | mid = Namek/Cell; Cell-era base untabulated — BoG 70M (§9) is the next base row |
| `saga_goku_mid_ssj` | Goku (Super Saiyan) (§3) | official | 150,000,000 | 75,000,000 | 7,500,000 | 7,500,000 | = PL | Namek SSJ |
| `saga_cooler` | Cooler (4th form) (§3) | disputed | 130,000,000 | 65,000,000 | 6,500,000 | 6,500,000 | = PL | row carries an implied 60M–120M band |
| `saga_cooler_5ta` | Cooler (5th form / Super Evolution) (§3) | official | 470,000,000 | 235,000,000 | 23,500,000 | 23,500,000 | = PL | V-Jump 2004 (community-preferred) |
| `saga_salza` | Cooler's squadron: Salza / Neiz / Dore (§3) | official | 170,000 | 85,000 | 8,500 | 8,500 | = PL | Salza = 170_000 |
| `saga_neiz` | Cooler's squadron: Salza / Neiz / Dore (§3) | official | 163,000 | 81,500 | 8,150 | 8,150 | = PL | Neiz = 163_000 |
| `saga_dore` | Cooler's squadron: Salza / Neiz / Dore (§3) | official | 185,000 | 92,500 | 9,250 | 9,250 | = PL | Dore = 185_000 |

### 3.4 §4 Android / Cell — 24 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_a19` | Android 19 (§4) | community | 70,000,000 | 35,000,000 | 3,500,000 | 3,500,000 | = PL | Confidence #4 |
| `saga_drgero` | Android 20 (Dr. Gero) (§4) | community | 80,000,000 | 40,000,000 | 4,000,000 | 4,000,000 | = PL | - |
| `saga_a16` | Android 16 (bonus) (§4) | community | 400,000,000 | 200,000,000 | 20,000,000 | 20,000,000 | = PL | - |
| `saga_a17` | Android 17 (§4) | community | 320,000,000 | 160,000,000 | 16,000,000 | 16,000,000 | = PL | - |
| `saga_a18` | Android 18 (§4) | community | 280,000,000 | 140,000,000 | 14,000,000 | 14,000,000 | = PL | - |
| `saga_a18_gt` | Android 18 (§4) | community | 280,000,000 | 140,000,000 | 14,000,000 | 14,000,000 | = PL | T2 cross-era: GT-era 18 unchanged (no GT row) |
| `saga_super_a18_party` | Android 18 (§4) | community | 280,000,000 | 140,000,000 | 14,000,000 | 14,000,000 | = PL | T2 cross-era (GT party spar) |
| `saga_super_a18_top` | Android 18 (§4) | community | 280,000,000 | 140,000,000 | 14,000,000 | 14,000,000 | = PL | T2 cross-era: ToP 18 untabulated |
| `saga_piccolo_kami` | Piccolo (fused with Kami) (§4) | community | 300,000,000 | 150,000,000 | 15,000,000 | 15,000,000 | = PL | - |
| `saga_cell_imperfect` | Imperfect Cell (initial) (§4) | community | 250,000,000 | 125,000,000 | 12,500,000 | 12,500,000 | = PL | after-absorption state 400M in row note (no id) |
| `saga_cell_semiperfect` | Semi-Perfect Cell (§4) | community | 800,000,000 | 400,000,000 | 40,000,000 | 40,000,000 | = PL | - |
| `saga_cell_perfect` | Perfect Cell (Cell Games) (§4) | community | 3,500,000,000 | 1,750,000,000 | 175,000,000 | 175,000,000 | = PL | Confidence #4 |
| `saga_cell_jr` | Cell Jr. (each) (§4) | community | 2,500,000,000 | 1,250,000,000 | 125,000,000 | 125,000,000 | = PL | identity anchor for §4 G3's `bio_cell_jr` |
| `saga_cell_superperfect` | Super Perfect Cell (§4) | community | 8,000,000,000 | 4,000,000,000 | 400,000,000 | 400,000,000 | = PL | - |
| `saga_gohan_mid_ssj` | Gohan (Super Saiyan, post-RoSaT) (§4) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | mid = Cell era — **era confirmed** (tournament configs + tags + display `Teen Gohan (Mid)`) |
| `saga_gohan_mid_ssj2` | Gohan (Super Saiyan 2) (§4) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | - |
| `saga_gohan_end_ssj` | Gohan (Super Saiyan, post-RoSaT) (§4) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | T2 cross-era (Buu-era SSJ Gohan untabulated) — **era confirmed: Buu** (tournament configs + tags + display `Gohan (End)`) |
| `saga_gohan_end_ssj2` | Gohan (Super Saiyan 2) (§4) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | T2 cross-era (Buu-era SSJ2 Gohan untabulated) — era confirmed: Buu (same evidence as `saga_gohan_end_ssj`) |
| `saga_goku_end_ssj` | Goku (Super Saiyan, Cell Games) (§4) | community | 3,000,000,000 | 1,500,000,000 | 150,000,000 | 150,000,000 | = PL | T2 cross-era: last tabulated SSJ1 Goku; §5 has no SSJ1 row |
| `saga_vegeta_mid_ssj` | Vegeta (Super Saiyan, post-RoSaT) (§4) | community | 800,000,000 | 400,000,000 | 40,000,000 | 40,000,000 | = PL | **era confirmed: Cell** (tournament configs + tags + display `Vegeta (Mid)`) |
| `saga_vegeta_mid_ssg2` | Vegeta (Super Saiyan Grade 2 / Ascended) (§4) | community | 1,200,000,000 | 600,000,000 | 60,000,000 | 60,000,000 | = PL | **identity confirmed: SSJ Grade 2 (Ascended), not SSJ2** — display `Super Vegeta (Mid)`; decided value = the tabulated Grade-2 row 1_200_000_000 (§4), not Majin-Vegeta SSJ2 12B |
| `saga_vegeta_end_ssj` | Vegeta (Super Saiyan, post-RoSaT) (§4) | community | 800,000,000 | 400,000,000 | 40,000,000 | 40,000,000 | = PL | T2 cross-era (Buu-era SSJ1 Vegeta untabulated) |
| `saga_super_vegeta` | Vegeta (Super Saiyan, post-RoSaT) (§4) | community | 800,000,000 | 400,000,000 | 40,000,000 | 40,000,000 | = PL | U6/Black-arc SSJ; T2 cross-era (quests `03_sparring`, `03_trunks_resolve`) |
| `saga_ftrunks_ssg3` | Trunks (Super Saiyan Grade 3 / Ultra) (§4) | community | 2,100,000,000 | 1,050,000,000 | 105,000,000 | 105,000,000 | = PL | id read as "ss g3" = Grade 3 (Cell era vs Perfect Cell) |

### 3.5 §5 Buu — 20 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_shin` | Supreme Kai (Shin) (§5) | community | 2,500,000,000 | 1,250,000,000 | 125,000,000 | 125,000,000 | = PL | - |
| `saga_puipui` | Pui Pui (§5) | community | 2,000,000 | 1,000,000 | 100,000 | 100,000 | = PL | - |
| `saga_yakon` | Yakon (§5) | community | 800,000,000 | 400,000,000 | 40,000,000 | 40,000,000 | = PL | official 800 kiri; kiri→PL is a fan convention |
| `saga_dabura` | Dabura (§5) | community | 5,000,000,000 | 2,500,000,000 | 250,000,000 | 250,000,000 | = PL | official ">4_000 kili" reading |
| `saga_buufat` | Majin Buu (Fat, initial) (§5) | community | 16,000,000,000 | 8,000,000,000 | 800,000,000 | 800,000,000 | = PL | - |
| `saga_evilbuu` | Evil Buu (grey) (§5) | community | 40,000,000,000 | 20,000,000,000 | 2,000,000,000 | 2,000,000,000 | = PL | - |
| `saga_superbuu` | Super Buu (base) (§5) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | - |
| `saga_superbuu_gotenks` | Super Buu (Gotenks absorbed / Buutenks) (§5) | community | 130,000,000,000 | 65,000,000,000 | 6,500,000,000 | 6,500,000,000 | = PL | - |
| `saga_superbuu_gohan` | Super Buu (Gohan absorbed / Buuhan) (§5) | community | 150,000,000,000 | 75,000,000,000 | 7,500,000,000 | 7,500,000,000 | = PL | - |
| `saga_gotenks` | Gotenks (base) (§5) | community | 8,000,000,000 | 4,000,000,000 | 400,000,000 | 400,000,000 | = PL | Confidence #3 |
| `saga_gotenks_ssj` | Gotenks (Super Saiyan) (§5) | community | 20,000,000,000 | 10,000,000,000 | 1,000,000,000 | 1,000,000,000 | = PL | - |
| `saga_gotenks_ssj3` | Gotenks (Super Saiyan 3) (§5) | community | 70,000,000,000 | 35,000,000,000 | 3,500,000,000 | 3,500,000,000 | = PL | Confidence #3 (breaks official ×400) |
| `saga_gohan_end_ultimate` | Ultimate Gohan (§5) | community | 90,000,000,000 | 45,000,000,000 | 4,500,000,000 | 4,500,000,000 | = PL | - |
| `saga_kidbuu` | Kid Buu (§5) | community | 50,000,000,000 | 25,000,000,000 | 2,500,000,000 | 2,500,000,000 | = PL | - |
| `saga_vegetto_base` | Vegetto (base) (§5) | community | 200,000,000,000 | 100,000,000,000 | 10,000,000,000 | 10,000,000,000 | = PL | Confidence #3 |
| `saga_vegetto_ssj` | Vegetto (Super Saiyan) (§5) | community | 500,000,000,000 | 250,000,000,000 | 25,000,000,000 | 25,000,000,000 | = PL | Confidence #3 |
| `saga_vegeta_majin` | Majin Vegeta (Super Saiyan 2) (§5) | community | 12,000,000,000 | 6,000,000,000 | 600,000,000 | 600,000,000 | = PL | Final Explosion 30B in row note (no id) |
| `saga_vegeta_end_ssj2` | Majin Vegeta (Super Saiyan 2) (§5) | community | 12,000,000,000 | 6,000,000,000 | 600,000,000 | 600,000,000 | = PL | row note: "= Super Saiyan 2 Goku" — arc value |
| `saga_goku_end_ssj2` | Majin Vegeta (Super Saiyan 2) (§5) | community | 12,000,000,000 | 6,000,000,000 | 600,000,000 | 600,000,000 | = PL | via row note "= Super Saiyan 2 Goku" |
| `saga_goku_end_ssj3` | Goku (Super Saiyan 3) (§5) | community | 48,000,000,000 | 24,000,000,000 | 2,400,000,000 | 2,400,000,000 | = PL | Confidence #3 |

### 3.6 §6 Future / Trunks — 4 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_fgohan_base` | Future Gohan (base) (§6) | community | 2,300,000 | 1,150,000 | 115,000 | 115,000 | = PL | - |
| `saga_fgohan_ssj` | Future Gohan (Super Saiyan) (§6) | community | 115,000,000 | 57,500,000 | 5,750,000 | 5,750,000 | = PL | Confidence #9 |
| `saga_ftrunks_base` | Future Trunks (base, debut in the past) (§6) | community | 3,200,000 | 1,600,000 | 160,000 | 160,000 | = PL | - |
| `saga_ftrunks_ssj` | Future Trunks (Super Saiyan, debut) (§6) | community | 160,000,000 | 80,000,000 | 8,000,000 | 8,000,000 | = PL | Confidence #9 |

### 3.7 §7 Movies — 26 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_turles` | Turles (base) (§7) | official | 19,000 | 9,500 | 950 | 950 | = PL | Movie 3 pamphlet; fruit-amped >300_000 / 380_000 in row note (no id) |
| `worldboss_turles` | Turles (base) (§7) | community | 190,000 | 95,000 | 9,500 | 9,500 | = PL | world boss = 10 x `saga_turles` 19,000 (rule: 10x story counterpart, 2026-12-12; fruit-amped 380,000 retired) |
| `saga_slug` | Lord Slug (youthful) (§7) | community | 2,600,000 | 1,300,000 | 130,000 | 130,000 | = PL | Confidence #7 (375× spread) |
| `saga_slug_giant` | Lord Slug (giant form) (§7) | community | 5,200,000 | 2,600,000 | 260,000 | 260,000 | = PL | Confidence #7 |
| `saga_dr_wheelo` | Dr. Wheelo (§7) | official | 39,000 | 19,500 | 1,950 | 1,950 | = PL | - |
| `saga_bioman` | Dr. Wheelo (§7) | official | 5,900 | 2,950 | 295 | 295 | = PL | note-derived: Bio-warrior trio 7_000 / 7_500 / 4_300 → midpoint 5_900 (which bio-warrior is unconfirmed) |
| `saga_bojack` | Bojack (base) (§7) | community | 2,700,000,000 | 1,350,000,000 | 135,000,000 | 135,000,000 | = PL | - |
| `saga_bojack_fp` | Bojack (transformed) (§7) | community | 4,320,000,000 | 2,160,000,000 | 216,000,000 | 216,000,000 | = PL | - |
| `saga_bujin` | Bojack's crew (Bujin/Bido/Zangya/Kogu) (§7) | community | 1,295,000,000 | 647,500,000 | 64,750,000 | 64,750,000 | = PL | note-derived midpoint of 1_240_000_000–1_350_000_000 (range row) |
| `saga_bido` | Bojack's crew (Bujin/Bido/Zangya/Kogu) (§7) | community | 1,295,000,000 | 647,500,000 | 64,750,000 | 64,750,000 | = PL | note-derived midpoint (range row) |
| `saga_gokua` | Bojack's crew (Bujin/Bido/Zangya/Kogu) (§7) | community | 1,295,000,000 | 647,500,000 | 64,750,000 | 64,750,000 | = PL | Gokua = Kogu (same crew row; quest `27_gokua`, sidequest `gokua_at_full_power`) |
| `saga_zangya` | Bojack's crew (Bujin/Bido/Zangya/Kogu) (§7) | community | 1,295,000,000 | 647,500,000 | 64,750,000 | 64,750,000 | = PL | note-derived midpoint (range row) |
| `saga_janemba_fat` | Janemba (fat) (§7) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | - |
| `worldboss_janemba_fat` | Janemba (fat) (§7) | community | 150,000,000,000 | 75,000,000,000 | 7,500,000,000 | 7,500,000,000 | = PL | world boss = 10 x `saga_janemba_fat` (rule: 10x story counterpart, 2026-12-12) |
| `saga_super_janemba` | Janemba (Super) (§7) | community | 75,000,000,000 | 37,500,000,000 | 3,750,000,000 | 3,750,000,000 | = PL | - |
| `worldboss_super_janemba` | Janemba (Super) (§7) | community | 750,000,000,000 | 375,000,000,000 | 37,500,000,000 | 37,500,000,000 | = PL | world boss = 10 x `saga_super_janemba` (rule: 10x story counterpart, 2026-12-12) |
| `saga_hirudegarn` | Hirudegarn (complete / 1st form) (§7) | community | 30,000,000,000 | 15,000,000,000 | 1,500,000,000 | 1,500,000,000 | = PL | Confidence #6 (~300× spread) |
| `saga_hirudegarn_incomplete1` | Hirudegarn (half — upper or lower) (§7) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | Confidence #6; row covers upper OR lower half |
| `saga_hirudegarn_incomplete2` | Hirudegarn (half — upper or lower) (§7) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | Confidence #6; the two halves are one row |
| `saga_super_hirudegarn` | Hirudegarn (super / 2nd form) (§7) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | Confidence #6 |
| `saga_broly_base` | Broly (Movie 8, base) (§7) | community | 17,500,000 | 8,750,000 | 875,000 | 875,000 | = PL | quest `23_broly_base` (Movie 8 arc) |
| `saga_broly_ssj` | Broly (Movie 8, Super Saiyan) (§7) | community | 875,000,000 | 437,500,000 | 43,750,000 | 43,750,000 | = PL | ×50 of base ✓; id also reused by Movie 10 quest `30` — **ruled (W1 finalize): shared row STAYS Movie 8; Movie-10 quests override explicitly at layer 3** with §7 Movie 10 SSJ 3_125_000_000 |
| `saga_broly_lssj` | Broly (Movie 8, Legendary Super Saiyan) (§7) | official | 1,400,000,000 | 700,000,000 | 70,000,000 | 70,000,000 | = PL | Confidence #5; also reused by Movie 10 quest `32` — **ruled (W1 finalize): shared row STAYS Movie 8; layer-3 override with Movie 10 LSSJ 5_000_000_000; the layer-4 `apothicdmz` boss uses that Movie-10 value (§5.3)** |
| `saga_bio_broly` | Bio-Broly (§7) | community | 2,500,000,000 | 1,250,000,000 | 125,000,000 | 125,000,000 | = PL | - |
| `saga_bio_broly_giant` | Bio-Broly (§7) | community | 3,125,000,000 | 1,562,500,000 | 156,250,000 | 156,250,000 | = PL | giant form 3_125_000_000 from row note |
| `saga_gogeta_ssj` | Gogeta (Movie 12, Super Saiyan) (§7) | official | 2,500,000,000 | 1,250,000,000 | 125,000,000 | 125,000,000 | = PL | Confidence #2; **one bare id in both namespaces** (dragonminez + dmzsparking = 2 lines of the 618), one value for both |

### 3.8 §8 GT — 57 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_baby` | Baby (infant parasite) (§8) | community | 200,000,000 | 100,000,000 | 10,000,000 | 10,000,000 | = PL | - |
| `saga_baby_vegeta` | Baby Vegeta (base) (§8) | community | 250,000,000,000 | 125,000,000,000 | 12,500,000,000 | 12,500,000,000 | = PL | - |
| `saga_baby_golden_ozaru` | Baby (Golden Great Ape) (§8) | community | 40,000,000,000,000 | 20,000,000,000,000 | 2,000,000,000,000 | 2,000,000,000,000 | = PL | - |
| `saga_super_baby_vegeta` | Baby (Strongest Form 1) (§8) | community | 1,000,000,000,000 | 500,000,000,000 | 50,000,000,000 | 50,000,000,000 | = PL | - |
| `saga_super_baby_vegeta2` | Baby (Strongest Form 2) (§8) | community | 4,000,000,000,000 | 2,000,000,000,000 | 200,000,000,000 | 200,000,000,000 | = PL | - |
| `saga_gt_baby_ssj` | Baby Vegeta (Super Saiyan) (§8) | community | 500,000,000,000 | 250,000,000,000 | 25,000,000,000 | 25,000,000,000 | = PL | - |
| `saga_gt_baby_ssj2` | Baby (Strongest Form 1) (§8) | community | 1,000,000,000,000 | 500,000,000,000 | 50,000,000,000 | 50,000,000,000 | = PL | also 2× of 500B (SSJ2 rule) — agrees with the row |
| `saga_gt_baby2` | Baby (Strongest Form 2) (§8) | community | 4,000,000,000,000 | 2,000,000,000,000 | 200,000,000,000 | 200,000,000,000 | = PL | - |
| `saga_gt_baby_oozaru` | Baby (Golden Great Ape) (§8) | community | 40,000,000,000,000 | 20,000,000,000,000 | 2,000,000,000,000 | 2,000,000,000,000 | = PL | quest `12_the_golden_great_ape` |
| `saga_rilldo` | General Rilldo (base) (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | - |
| `saga_metal_rilldo` | Meta Rilldo (§8) | community | 120,000,000,000 | 60,000,000,000 | 6,000,000,000 | 6,000,000,000 | = PL | - |
| `saga_hyper_rilldo` | Hyper Meta Rilldo (§8) | community | 100,000,000,000 | 50,000,000,000 | 5,000,000,000 | 5,000,000,000 | = PL | - |
| `saga_gt_rilldo_meta` | Meta Rilldo (§8) | community | 120,000,000,000 | 60,000,000,000 | 6,000,000,000 | 6,000,000,000 | = PL | - |
| `saga_super_17` | Super 17 (§8) | community | 40,000,000,000,000 | 20,000,000,000,000 | 2,000,000,000,000 | 2,000,000,000,000 | = PL | absorbed-up-to 80T in row note (no id) |
| `saga_ledgic` | Ledgic (§8) | community | 6,000,000,000 | 3,000,000,000 | 300,000,000 | 300,000,000 | = PL | - |
| `saga_luud` | Luud (§8) | community | 6,000,000,000 | 3,000,000,000 | 300,000,000 | 300,000,000 | = PL | full power 12B in row note |
| `saga_gt_luud_fp` | Luud (§8) | community | 12,000,000,000 | 6,000,000,000 | 600,000,000 | 600,000,000 | = PL | note-derived: full power 12_000_000_000 |
| `saga_bon_para` | Para Para brothers (Bon/Don/Son) (§8) | community | 2,000 | 1,000 | 100 | 100 | = PL | single weak source; alt lists 4–10 (Confidence addendum) |
| `saga_don_para` | Para Para brothers (Bon/Don/Son) (§8) | community | 2,000 | 1,000 | 100 | 100 | = PL | single weak source |
| `saga_son_para` | Para Para brothers (Bon/Don/Son) (§8) | community | 2,000 | 1,000 | 100 | 100 | = PL | single weak source |
| `saga_goku_gt` | Goku (base, start of GT) (§8) | community | 2,000,000,000 | 1,000,000,000 | 100,000,000 | 100,000,000 | = PL | - |
| `saga_goku_gt_ssj` | Goku (Super Saiyan) (§8) | community | 100,000,000,000 | 50,000,000,000 | 5,000,000,000 | 5,000,000,000 | = PL | [GT row] Baby-saga value |
| `saga_goku_gt_ssj3` | Goku (Super Saiyan 3) (§8) | community | 800,000,000,000 | 400,000,000,000 | 40,000,000,000 | 40,000,000,000 | = PL | [GT row] |
| `saga_goku_gt_ssj4` | Goku (Super Saiyan 4) (§8) | community | 40,000,000,000,000 | 20,000,000,000,000 | 2,000,000,000,000 | 2,000,000,000,000 | = PL | [GT row] Baby saga; 60T later in the arc (no id) |
| `saga_vegeta_gt` | Vegeta (base, GT) (§8) | community | 1,600,000,000 | 800,000,000 | 80,000,000 | 80,000,000 | = PL | - |
| `saga_vegeta_gt_ssj` | Vegeta (base, GT) (§8) | community | 80,000,000,000 | 40,000,000,000 | 4,000,000,000 | 4,000,000,000 | = PL | **DERIVED ×50** (SSJ rule, §11) from the tabulated GT base — §8 has no GT-SSJ row |
| `saga_vegeta_gt_ssj2` | Vegeta (base, GT) (§8) | community | 160,000,000,000 | 80,000,000,000 | 8,000,000,000 | 8,000,000,000 | = PL | **DERIVED ×100** (SSJ2 rule, §11) from the tabulated GT base |
| `saga_vegeta_gt_ssj4` | Vegeta (Super Saiyan 4) (§8) | community | 120,000,000,000,000 | 60,000,000,000,000 | 6,000,000,000,000 | 6,000,000,000,000 | = PL | - |
| `saga_uub` | Uub (start of GT) (§8) | community | 50,000,000,000 | 25,000,000,000 | 2,500,000,000 | 2,500,000,000 | = PL | - |
| `saga_majuub` | Majuub (§8) | community | 2,000,000,000,000 | 1,000,000,000,000 | 100,000,000,000 | 100,000,000,000 | = PL | - |
| `saga_pan` | Pan (GT) (§8) | community | 1,500,000,000 | 750,000,000 | 75,000,000 | 75,000,000 | = PL | - |
| `saga_liang_xing_long` | Haze Shenron (§8) | community | 20,000,000 | 10,000,000 | 1,000,000 | 1,000,000 | = PL | **identity confirmed: Haze (Two-Star)** — DMZ quest `32` title "The Two-Star Dragon", Sparking parity `19_haze_shenron`, Kanzenshuu star chart (values unchanged; §7 item 2 hypothesis CONFIRMED) |
| `saga_wu_xing_long` | Rage Shenron (§8) | community | 5,000,000 | 2,500,000 | 250,000 | 250,000 | = PL | **identity confirmed: Rage (Five-Star)** — quest `33` "The Five-Star Dragon" vs `dmzsparking/20_rage_shenron`, star chart |
| `saga_wu_xing_long_transformed` | Rage Shenron (§8) | community | 50,000,000,000,000 | 25,000,000,000,000 | 2,500,000,000,000 | 2,500,000,000,000 | = PL | note-derived: Electric Slime giant form 50_000_000_000_000 (`dmzsparking/21_rage_shenron_charged`) |
| `saga_liu_xing_long` | Oceanus Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | **identity confirmed: Oceanus (Six-Star)** — quest `34` "The Six-Star Dragon" vs `dmzsparking/22_oceanus_shenron`, star chart |
| `saga_liu_xing_long_transformed` | Oceanus Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | true form has no separate value in §8 → same row |
| `saga_qi_xing_long` | Naturon Shenron (§8) | community | 7,000,000 | 3,500,000 | 350,000 | 350,000 | = PL | **identity confirmed: Naturon (Seven-Star)** — quest `35` "The Seven-Star Dragon" vs `dmzsparking/24_naturon_shenron`, star chart |
| `saga_qi_xing_long_transformed` | Naturon Shenron (§8) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | note-derived: Pan-absorbed 70_000_000_000_000 — **resolved**: one `_transformed` id on this side → taken as the devourer state, matching Sparking `saga_gt_dragon7pan` (quest `25_naturon_the_devourer`); the non-Pan state (35B) exists only as `saga_gt_dragon7t` (quest 26) |
| `saga_neo_shenron` | Nuova Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | **identity confirmed: Nuova (Four-Star)** — display "Neo Shenron" is a mangling; quest `36` "The Four-Star Dragon" vs `dmzsparking/27_nuova_shenron`, star chart |
| `saga_neo_shenron_transformed` | Nuova Shenron (§8) | community | 60,000,000,000,000 | 30,000,000,000,000 | 3,000,000,000,000 | 3,000,000,000,000 | = PL | note-derived: true form 60_000_000_000_000 |
| `saga_eis_shenron` | Eis Shenron (§8) | community | 30,000,000,000,000 | 15,000,000,000,000 | 1,500,000,000,000 | 1,500,000,000,000 | = PL | **identity confirmed: Eis (Three-Star)** — quest `37` "The Three-Star Dragon", star chart (values unchanged) |
| `saga_syn_shenron` | Syn Shenron (§8) | community | 100,000,000,000,000 | 50,000,000,000,000 | 5,000,000,000,000 | 5,000,000,000,000 | = PL | **identity confirmed: Syn (One-Star)** — quest `38` "The One-Star Dragon", star chart (values unchanged) |
| `saga_omega_shenron` | Omega Shenron (§8) | community | 1,000,000,000,000,000 | 500,000,000,000,000 | 50,000,000,000,000 | 50,000,000,000,000 | = PL | **identity confirmed: Omega** — quest `39` "Omega Shenron"; = 10× Syn (GT Perfect Files rule) |
| `saga_gogeta_ssj4` | Super Saiyan 4 Gogeta (§8) | community | 12,000,000,000,000,000 | 6,000,000,000,000,000 | 600,000,000,000,000 | 600,000,000,000,000 | = PL | - |
| `saga_gt_dragon2` | Haze Shenron (§8) | community | 20,000,000 | 10,000,000 | 1,000,000 | 1,000,000 | = PL | quest `19_haze_shenron` |
| `saga_gt_dragon3` | Eis Shenron (§8) | community | 30,000,000,000,000 | 15,000,000,000,000 | 1,500,000,000,000 | 1,500,000,000,000 | = PL | quest `29_eis_shenron` |
| `saga_gt_dragon4` | Nuova Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | quest `27_nuova_shenron` |
| `saga_gt_dragon4fp` | Nuova Shenron (§8) | community | 60,000,000,000,000 | 30,000,000,000,000 | 3,000,000,000,000 | 3,000,000,000,000 | = PL | note-derived true form (quest `28_nuova_shenron_unbound`) |
| `saga_gt_dragon5` | Rage Shenron (§8) | community | 5,000,000 | 2,500,000 | 250,000 | 250,000 | = PL | quest `20_rage_shenron` |
| `saga_gt_dragon5fp` | Rage Shenron (§8) | community | 50,000,000,000,000 | 25,000,000,000,000 | 2,500,000,000,000 | 2,500,000,000,000 | = PL | note-derived Electric Slime form (quest `21_rage_shenron_charged`) |
| `saga_gt_dragon6` | Oceanus Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | quest `22_oceanus_shenron` |
| `saga_gt_dragon6t` | Oceanus Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | true form (quest `23_..._true_form`): no separate value → same row |
| `saga_gt_dragon7` | Naturon Shenron (§8) | community | 7,000,000 | 3,500,000 | 350,000 | 350,000 | = PL | quest `24_naturon_shenron` |
| `saga_gt_dragon7pan` | Naturon Shenron (§8) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | note-derived Pan-absorbed (quest `25_naturon_the_devourer`) |
| `saga_gt_dragon7t` | Naturon Shenron (§8) | community | 35,000,000,000 | 17,500,000,000 | 1,750,000,000 | 1,750,000,000 | = PL | note-derived mole-absorbed (quest `26_naturon_laid_bare`) — **resolved by quest-title parity**: `25_naturon_the_devourer` = Pan-absorbed 70T (`saga_gt_dragon7pan`), `26_naturon_laid_bare` = the non-Pan absorbed state 35B (here) |
| `saga_gt_omega` | Omega Shenron (§8) | community | 1,000,000,000,000,000 | 500,000,000,000,000 | 50,000,000,000,000 | 50,000,000,000,000 | = PL | - |
| `saga_gt_syn` | Syn Shenron (§8) | community | 100,000,000,000,000 | 50,000,000,000,000 | 5,000,000,000,000 | 5,000,000,000,000 | = PL | - |

### 3.9 §9 Super — 61 ids

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_goku_end_base` | Goku (base, Battle of Gods) (§9) | community | 70,000,000 | 35,000,000 | 3,500,000 | 3,500,000 | = PL | T2 cross-era: Buu-era base untabulated; chronologically nearest base row (dbpl scale) |
| `saga_vegeta_end_base` | Vegeta (base, ToP) (§9) | community | 110,000,000 | 55,000,000 | 5,500,000 | 5,500,000 | = PL | T2 cross-era: Buu-era base untabulated; 12B SSJ2 ÷100 = 120M — agrees |
| `saga_beerus` | Beerus (§9) | community | 10,000,000,000,000,000,000,000 | 5,000,000,000,000,000,000,000 | 500,000,000,000,000,000,000 | 500,000,000,000,000,000,000 | = PL | Confidence #1 (dbpl sextillion vs quintillion, ~1000×) |
| `saga_whis` | Whis (§9) | community | 15,000,000,000,000,000,000,000 | 7,500,000,000,000,000,000,000 | 750,000,000,000,000,000,000 | 750,000,000,000,000,000,000 | = PL | Confidence #1 |
| `saga_super_champa` | Champa (§9) | community | 9,600,000,000,000,000,000 | 4,800,000,000,000,000,000 | 480,000,000,000,000,000 | 480,000,000,000,000,000 | = PL | Confidence #1 (dbpl places him ~1000× below Beerus) |
| `saga_super_vados` | Vados (§9) | community | 15,400,000,000,000,000,000 | 7,700,000,000,000,000,000 | 770,000,000,000,000,000 | 770,000,000,000,000,000 | = PL | Confidence #1 (same internal inconsistency vs Whis); **digit-count corrected to `power_levels.md` during W1 finalize** (row had 1.54e18, source is 1.54e19) |
| `saga_super_grand_priest` | Grand Priest (§9) | community | 100,000,000,000,000,000,000,000 | 50,000,000,000,000,000,000,000 | 5,000,000,000,000,000,000,000 | 5,000,000,000,000,000,000,000 | = PL | dbpl 100 sextillion; no official value |
| `saga_goku_black` | Goku Black (base) (§9) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | - |
| `saga_goku_black_rose` | Goku Black (Super Saiyan Rosé) (§9) | community | 9,500,000,000,000 | 4,750,000,000,000 | 475,000,000,000 | 475,000,000,000 | = PL | - |
| `saga_zamasu` | Zamasu (Future, base) (§9) | community | 7,700,000,000 | 3,850,000,000 | 385,000,000 | 385,000,000 | = PL | - |
| `saga_zamasu_fused` | Fused Zamasu (initial / powered up) (§9) | community | 95,000,000,000,000 | 47,500,000,000,000 | 4,750,000,000,000 | 4,750,000,000,000 | = PL | full power 130T in row note (no id) |
| `saga_zamasu_mutated` | Fused Zamasu (mutated / corrupted) (§9) | community | 130,000,000,000,000 | 65,000,000,000,000 | 6,500,000,000,000 | 6,500,000,000,000 | = PL | - |
| `saga_hit` | Hit (§9) | community | 10,000,000,000,000 | 5,000,000,000,000 | 500,000,000,000 | 500,000,000,000 | = PL | U6-saga full power 8T in row note |
| `saga_hit_top` | Hit (§9) | community | 10,000,000,000,000 | 5,000,000,000,000 | 500,000,000,000 | 500,000,000,000 | = PL | no separate ToP value → same row |
| `saga_jiren` | Jiren (base / suppressed) (§9) | community | 12,000,000,000,000 | 6,000,000,000,000 | 600,000,000,000 | 600,000,000,000 | = PL | - |
| `saga_jiren_fp` | Jiren (full power) (§9) | community | 14,000,000,000,000 | 7,000,000,000,000 | 700,000,000,000 | 700,000,000,000 | = PL | - |
| `saga_tk_toppo` | Toppo (§9) | community | 5,500,000,000,000 | 2,750,000,000,000 | 275,000,000,000 | 275,000,000,000 | = PL | - |
| `saga_tk_toppo_god` | Toppo (God of Destruction form) (§9) | community | 10,500,000,000,000 | 5,250,000,000,000 | 525,000,000,000 | 525,000,000,000 | = PL | - |
| `saga_tk_dyspo` | Dyspo (§9) | community | 4,000,000,000,000 | 2,000,000,000,000 | 200,000,000,000 | 200,000,000,000 | = PL | - |
| `saga_tk_caulifla` | Caulifla (base) (§9) | community | 93,000,000 | 46,500,000 | 4,650,000 | 4,650,000 | = PL | row notes: SSJ 4_650_000_000 / SSJ2 9_300_000_000 |
| `saga_tk_kale` | Kale (base) (§9) | community | 30,000,000 | 15,000,000 | 1,500,000 | 1,500,000 | = PL | row notes: LSSJ 15B / LSSJ2 45B |
| `saga_tk_kale_berserk` | Kale (base) (§9) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | note-derived: LSSJ 15_000_000_000 (berserk = LSSJ state) |
| `saga_tk_kefla` | Kefla (base) (§9) | community | 12,000,000,000 | 6,000,000,000 | 600,000,000 | 600,000,000 | = PL | row note: LSSJ2 Kefla 12_000_000_000_000 — use for her SSB-tier fight if wanted |
| `saga_u11_kahseral` | Kahseral (§9) | community | 120,000 | 60,000 | 6,000 | 6,000 | = PL | - |
| `saga_u6_botamo` | Botamo (§9) | community | 25,000,000 | 12,500,000 | 1,250,000 | 1,250,000 | = PL | - |
| `saga_u6_cabba` | Cabba (Universe 6) (§9) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | row notes: SSJ 4.5B / SSJ2 9B |
| `saga_u6_cabba_ssj` | Cabba (Universe 6) (§9) | community | 4,500,000,000 | 2,250,000,000 | 225,000,000 | 225,000,000 | = PL | note-derived: SSJ 4_500_000_000 |
| `saga_u6_cabba_top` | Cabba (Universe 6) (§9) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | no ToP value → base row reused |
| `saga_u6_frost` | Frost (final form, U6) (§9) | community | 3,000,000,000 | 1,500,000,000 | 150,000,000 | 150,000,000 | = PL | row note: 100% = 6B |
| `saga_u6_frost_final` | Frost (final form, U6) (§9) | community | 3,000,000,000 | 1,500,000,000 | 150,000,000 | 150,000,000 | = PL | 100% state = 6B in row note (no id) |
| `saga_u6_frost_top` | Frost (final form, U6) (§9) | community | 3,000,000,000 | 1,500,000,000 | 150,000,000 | 150,000,000 | = PL | no ToP value → same row |
| `saga_u6_magetta` | Magetta (§9) | community | 3,400,000,000 | 1,700,000,000 | 170,000,000 | 170,000,000 | = PL | - |
| `saga_u6_magetta_top` | Magetta (§9) | community | 3,400,000,000 | 1,700,000,000 | 170,000,000 | 170,000,000 | = PL | no ToP value → same row |
| `saga_u6_pilina` | Saonel / Pilina (U6 Namekians) (§9) | community | 3,500,000,000 | 1,750,000,000 | 175,000,000 | 175,000,000 | = PL | Pilina = 3_500_000_000 |
| `saga_u6_saonel` | Saonel / Pilina (U6 Namekians) (§9) | community | 2,500,000,000 | 1,250,000,000 | 125,000,000 | 125,000,000 | = PL | Saonel = 2_500_000_000 |
| `saga_rof_golden_frieza` | Frieza (Golden) (§9) | community | 11,000,000,000,000 | 5,500,000,000,000 | 550,000,000,000 | 550,000,000,000 | = PL | dbpl RoF/ToP value; PPL RoF figure is a different scale |
| `saga_mv_broly_base` | Broly (DBS, base) (§9) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | PPL wiki (DBS:Broly / Super Hero scale) |
| `saga_mv_broly_wrath` | Broly (DBS, Wrathful) (§9) | community | 112,000,000,000,000,000,000 | 56,000,000,000,000,000,000 | 5,600,000,000,000,000,000 | 5,600,000,000,000,000,000 | = PL | - |
| `saga_mv_broly_ssj` | Broly (DBS, Super Saiyan) (§9) | community | 7,000,000,000,000,000,000,000 | 3,500,000,000,000,000,000,000 | 350,000,000,000,000,000,000 | 350,000,000,000,000,000,000 | = PL | - |
| `saga_mv_broly_lssj` | Broly (DBS, Legendary / Full Power) (§9) | community | 11,200,000,000,000,000,000,000,000 | 5,600,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000 | = PL | 11.2 septillion; **digit-count corrected to `power_levels.md` during W1 finalize** (row had 1.12e28, source is 1.12e25) |
| `saga_mv_cell_max` | Cell Max (full power) (§9) | community | 12,000,000,000,000,000,000,000,000 | 6,000,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000 | = PL | initial 46e18 / self-destruct 36e19 in row note; **digit-count corrected to `power_levels.md` during W1 finalize** (row had 1.2e28, source is 1.2e25) |
| `saga_mv_gamma1` | Gamma 1 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | peak vs Cell Max (starts at 200_000_000_000_000) |
| `saga_mv_gamma2` | Gamma 2 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | - |
| `saga_super_broly` | Broly (DBS, base) (§9) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | quest `41a_the_saiyan_from_exile` = first (base) state |
| `saga_super_broly_ikari` | Broly (DBS, Wrathful) (§9) | community | 112,000,000,000,000,000,000 | 56,000,000,000,000,000,000 | 5,600,000,000,000,000,000 | 5,600,000,000,000,000,000 | = PL | quest `41b/c` = ikari/wrath state |
| `saga_super_broly_ssj` | Broly (DBS, Super Saiyan) (§9) | community | 7,000,000,000,000,000,000,000 | 3,500,000,000,000,000,000,000 | 350,000,000,000,000,000,000 | 350,000,000,000,000,000,000 | = PL | quest `41d_unstoppable` |
| `saga_super_broly_lssj` | Broly (DBS, Legendary / Full Power) (§9) | community | 11,200,000,000,000,000,000,000,000 | 5,600,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000 | = PL | quest `41e_gogeta`; **digit-count corrected to `power_levels.md` during W1 finalize** (row had 1.12e28, source is 1.12e25) |
| `saga_super_cell_max` | Cell Max (full power) (§9) | community | 12,000,000,000,000,000,000,000,000 | 6,000,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000 | = PL | same value as `saga_mv_cell_max` (two ids, one row); **digit-count corrected to `power_levels.md` during W1 finalize** |
| `saga_super_gamma1` | Gamma 1 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | same value as `saga_mv_gamma1` |
| `saga_super_gamma2` | Gamma 2 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | same value as `saga_mv_gamma2` |
| `saga_super_gohan_beast` | Gohan (Beast) (§9) | community | 21,528,000,000,000,000,000,000,000 | 10,764,000,000,000,000,000,000,000 | 1,076,400,000,000,000,000,000,000 | 1,076,400,000,000,000,000,000,000 | = PL | PPL wiki; row note also gives Orange Piccolo 12.05e24; **digit-count corrected to `power_levels.md` during W1 finalize** (row had 2.1528e28, source is 2.1528e25) |
| `saga_super_gohan_ssj` | Gohan (Super Saiyan, post-RoSaT) (§9) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | T2 cross-era (Super-era SSJ Gohan untabulated) |
| `saga_super_gohan_top` | Gohan (Super Saiyan, post-RoSaT) (§9) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | T2 cross-era (ToP SSJ Gohan untabulated) |
| `saga_super_piccolo_orange` | Orange Piccolo (§9) | community | 12,050,000,000,000,000,000,000,000 | 6,025,000,000,000,000,000,000,000 | 602,500,000,000,000,000,000,000 | 602,500,000,000,000,000,000,000 | = PL | note-derived: value from the Gohan (Beast) row note (12_050_000_000_000_000_000_000_000 = 12.05e24); **digit-count corrected to `power_levels.md` during W1 finalize** (row had 1.205e27) |
| `saga_super_pan` | Pan (Super Hero, age 3) (§9) | community | 15 | 8 | 1 | 1 | = PL +3 | single weak source (Confidence addendum); quest `42a_pans_training`; half-up on 7.5 |
| `saga_super_goku` | Goku (base, Battle of Gods) (§9) | community | 70,000,000 | 35,000,000 | 3,500,000 | 3,500,000 | = PL | **identity confirmed: base form** (Battle of Gods scene figure, display "Goku"); decided 70_000_000 — the `_farmer`/`_sab`/`_whis` variants inherit it (§4 G16) |
| `saga_super_goku_ssg` | Goku (Super Saiyan God) (§9) | community | 1,400,000,000,000 | 700,000,000,000 | 70,000,000,000 | 70,000,000,000 | = PL | BoG row (SSG = 1.4T) |
| `saga_super_goku_ssb` | Goku (Super Saiyan Blue, U6 tournament) (§9) | community | 7,650,000,000,000 | 3,825,000,000,000 | 382,500,000,000 | 382,500,000,000 | = PL | chronologically first SSB row; ToP SSB = 11T (no ToP-variant id) |
| `saga_super_vegeta_ssb` | Vegeta (Super Saiyan Blue) (§9) | community | 11,000,000,000,000 | 5,500,000,000,000 | 550,000,000,000 | 550,000,000,000 | = PL | - |
| `saga_super_vegito_ssb` | Vegetto (base, Goku Black arc) (§9) | community | 1,080,000,000,000,000 | 540,000,000,000,000 | 54,000,000,000,000 | 54,000,000,000,000 | = PL | note-derived: Blue 1_080_000_000_000_000 from the row note |
| `vampa_broly` | Broly (DBS, base) (§9) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | Vampa-training Broly = base form |

### 3.10 §10 Daima — 36 ids

Header note (**identity resolved, W1 finalize**): the two id families are *different bodies*:

- `saga_goku_mini*` / `saga_vegeta_mini*` = the **mini (child)** forms → §10 mini rows, unchanged.
- `saga_goku_daima*` / `saga_vegeta_daima*` = the **ADULT** forms — pre-shrink opening +
  restored finale (Sparking scene aliases `goku_dm_big`/`vegeta_dm_big`, `DaimaArc.class`;
  sidequest `daima_goku_full_power` is post-finale: "With Gomah gone…"). §10 tabulates only
  the mini forms, so **Missing #4** applies. **Decided mapping — GT-continuity** (Daima's
  finale sets up GT): §8's GT rows where they exist, official multipliers ×50/×100/×400 (§11)
  applied to those GT bases elsewhere. Every one of the nine rows below is labeled
  ***proposed, derived — adult Daima → GT-continuity, Missing #4***. The previous mapping put
  the `*_daima*` family on the mini rows — wrong body — and is corrected below (the mini
  values it wrongly used were 90M/4.5B/9B/180B/9T for Goku and 84M/4.2B/8.4B/86B for Vegeta).

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_goku_daima` | Goku (base, start of GT) (§8) | community | 2,000,000,000 | 1,000,000,000 | 100,000,000 | 100,000,000 | = PL | ***proposed, derived — adult Daima → GT-continuity, Missing #4*** (was mini 90M — wrong body); quest `daima/daima_goku_full_power` (post-finale adult spar) |
| `saga_goku_daima_ssj` | Goku (Super Saiyan) (§8) | community | 100,000,000,000 | 50,000,000,000 | 5,000,000,000 | 5,000,000,000 | = PL | ***proposed, derived — adult Daima → GT-continuity, Missing #4*** — §8 GT SSJ row, ×50 of the GT base ✓ (was mini 4.5B — wrong body) |
| `saga_goku_daima_ssj2` | Goku (base, start of GT) (§8) | community | 200,000,000,000 | 100,000,000,000 | 10,000,000,000 | 10,000,000,000 | = PL | **DERIVED ×100** (SSJ2 rule §11) of the §8 GT base — ***proposed, derived — adult Daima → GT-continuity, Missing #4*** (was mini 9B — wrong body) |
| `saga_goku_daima_ssj3` | Goku (Super Saiyan 3) (§8) | community | 800,000,000,000 | 400,000,000,000 | 40,000,000,000 | 40,000,000,000 | = PL | ***proposed, derived — adult Daima → GT-continuity, Missing #4*** — §8 GT SSJ3 row (×400 ✓; was mini 180B — wrong body) |
| `saga_goku_daima_ssj4` | Goku (Super Saiyan 4) (§8) | community | 40,000,000,000,000 | 20,000,000,000,000 | 2,000,000,000,000 | 2,000,000,000,000 | = PL | ***proposed, derived — adult Daima → GT-continuity, Missing #4*** — Missing #4's adult SSJ4 has no community entry; value = §8 GT SSJ4 (was mini 9T — wrong body) |
| `saga_goku_mini` | Goku (mini, base) (§10) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | - |
| `saga_goku_mini_ssj` | Goku (mini, Super Saiyan) (§10) | community | 4,500,000,000 | 2,250,000,000 | 225,000,000 | 225,000,000 | = PL | - |
| `saga_goku_mini_ssj2` | Goku (mini, base) (§10) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | **DERIVED ×100** (SSJ2 rule §11) |
| `saga_goku_mini_ssj3` | Goku (mini, Super Saiyan 3) (§10) | community | 180,000,000,000 | 90,000,000,000 | 9,000,000,000 | 9,000,000,000 | = PL | Confidence #8 |
| `saga_goku_mini_ssj4` | Goku (mini, Super Saiyan 4) (§10) | community | 9,000,000,000,000 | 4,500,000,000,000 | 450,000,000,000 | 450,000,000,000 | = PL | - |
| `saga_vegeta_daima` | Vegeta (base, GT) (§8) | community | 1,600,000,000 | 800,000,000 | 80,000,000 | 80,000,000 | = PL | ***proposed, derived — adult Daima → GT-continuity, Missing #4*** (was mini 84M — wrong body) |
| `saga_vegeta_daima_ssj` | Vegeta (base, GT) (§8) | community | 80,000,000,000 | 40,000,000,000 | 4,000,000,000 | 4,000,000,000 | = PL | **DERIVED ×50** (SSJ rule §11) of the GT base — ***proposed, derived — adult Daima → GT-continuity, Missing #4*** (was mini 4.2B — wrong body) |
| `saga_vegeta_daima_ssj2` | Vegeta (base, GT) (§8) | community | 160,000,000,000 | 80,000,000,000 | 8,000,000,000 | 8,000,000,000 | = PL | **DERIVED ×100** — agrees with §3.8's `saga_vegeta_gt_ssj2` ✓ — ***proposed, derived — adult Daima → GT-continuity, Missing #4*** (was mini 8.4B — wrong body) |
| `saga_vegeta_daima_ssj3` | Vegeta (base, GT) (§8) | community | 640,000,000,000 | 320,000,000,000 | 32,000,000,000 | 32,000,000,000 | = PL | **DERIVED ×400** (SSJ3 rule §11) — Missing #4's adult SSJ3 has no community entry — ***proposed, derived — adult Daima → GT-continuity, Missing #4*** (was mini 86B — wrong body) |
| `saga_vegeta_mini` | Vegeta (mini, base) (§10) | community | 84,000,000 | 42,000,000 | 4,200,000 | 4,200,000 | = PL | - |
| `saga_vegeta_mini_ssj` | Vegeta (mini, Super Saiyan) (§10) | community | 4,200,000,000 | 2,100,000,000 | 210,000,000 | 210,000,000 | = PL | - |
| `saga_vegeta_mini_ssj2` | Vegeta (mini, Super Saiyan 2) (§10) | community | 8,400,000,000 | 4,200,000,000 | 420,000,000 | 420,000,000 | = PL | - |
| `saga_vegeta_mini_ssj3` | Vegeta (mini, Super Saiyan 3) (§10) | community | 86,000,000,000 | 43,000,000,000 | 4,300,000,000 | 4,300,000,000 | = PL | - |
| `saga_tamagami_1` | Tamagami #1 (§10) | community | 40,000,000,000 | 20,000,000,000 | 2,000,000,000 | 2,000,000,000 | = PL | row value = full power; suppressed 15–20B state exists in the row note (not applied) |
| `saga_tamagami_1_powered` | Tamagami #1 (§10) | community | 40,000,000,000 | 20,000,000,000 | 2,000,000,000 | 2,000,000,000 | = PL | powered = the row's full power |
| `saga_tamagami_2` | Tamagami #2 (§10) | community | 8,200,000,000 | 4,100,000,000 | 410,000,000 | 410,000,000 | = PL | Daima scale — Confidence #8 context |
| `saga_tamagami_2_powered` | Tamagami #2 (§10) | community | 135,000,000,000 | 67,500,000,000 | 6,750,000,000 | 6,750,000,000 | = PL | note-derived: Neva-boosted 135_000_000_000 |
| `saga_tamagami_3` | Tamagami #3 (§10) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | Confidence #8 (single source spans 75M–8.5B) |
| `saga_tamagami_3_powered` | Tamagami #3 (§10) | community | 562,500,000 | 281,250,000 | 28,125,000 | 28,125,000 | = PL | note-derived: serious-with-hammer 562_500_000 |
| `saga_majin_kuu` | Majin Kuu (§10) | community | 1,500,000,000 | 750,000,000 | 75,000,000 | 75,000,000 | = PL | - |
| `saga_majin_duu` | Majin Duu (§10) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | - |
| `saga_gomah_mini` | Gomah (base) (§10) | community | 2,000,000,000 | 1,000,000,000 | 100,000,000 | 100,000,000 | = PL | quest `16_king_gomah` = pre-third-eye state |
| `saga_gomah_third_eye` | Gomah (Third Eye, suppressed) (§10) | community | 150,000,000,000 | 75,000,000,000 | 7,500,000,000 | 7,500,000,000 | = PL | quest `17_the_demon_eye`; full power 18T reserved for `worldboss_gomah` |
| `saga_glorio` | Glorio (§10) | community | 37,500,000 | 18,750,000 | 1,875,000 | 1,875,000 | = PL | full magic 7_500_000_000 in row note |
| `worldboss_gomah` | Gomah (Third Eye, giant / full power) (§10) | community | 1,500,000,000,000 | 750,000,000,000 | 75,000,000,000 | 75,000,000,000 | = PL | world boss = 10 x `saga_gomah_third_eye` (rule: 10x story counterpart, 2026-12-12; the 18T full-power premium retired) |
| `worldboss_tamagami_1` | Tamagami #1 (§10) | community | 400,000,000,000 | 200,000,000,000 | 20,000,000,000 | 20,000,000,000 | = PL | world boss = 10 x `saga_tamagami_1` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_tamagami_1_powered` | Tamagami #1 (§10) | community | 400,000,000,000 | 200,000,000,000 | 20,000,000,000 | 20,000,000,000 | = PL | world boss = 10 x `saga_tamagami_1_powered` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_tamagami_2` | Tamagami #2 (§10) | community | 82,000,000,000 | 41,000,000,000 | 4,100,000,000 | 4,100,000,000 | = PL | world boss = 10 x `saga_tamagami_2` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_tamagami_2_powered` | Tamagami #2 (§10) | community | 1,350,000,000,000 | 675,000,000,000 | 67,500,000,000 | 67,500,000,000 | = PL | world boss = 10 x `saga_tamagami_2_powered` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_tamagami_3` | Tamagami #3 (§10) | community | 900,000,000 | 450,000,000 | 45,000,000 | 45,000,000 | = PL | world boss = 10 x `saga_tamagami_3` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_tamagami_3_powered` | Tamagami #3 (§10) | community | 5,625,000,000 | 2,812,500,000 | 281,250,000 | 281,250,000 | = PL | world boss = 10 x `saga_tamagami_3_powered` (rule: 10x story counterpart, 2026-12-12) |

### 3.11 §11 Fusion-multiplier reference — 8 ids

These are the only T3 rows besides §8's `vegeta_gt_ssj/sj2` and §10's `goku_*_ssj2`
(derivations are shown in the notes; both citing rows are given).

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_goten` | Gotenks (base) vs components (§11) | community | 9,500,000 | 4,750,000 | 475,000 | 475,000 | = PL | component row: Goten 9_500_000 (§11 note) |
| `saga_goten_ssj` | Gotenks (base) vs components (§11) | community | 475,000,000 | 237,500,000 | 23,750,000 | 23,750,000 | = PL | **DERIVED** 9_500_000 ×50 (SSJ rule §11) |
| `saga_kid_trunks` | Gotenks (base) vs components (§11) | community | 10,000,000 | 5,000,000 | 500,000 | 500,000 | = PL | component row: Trunks 10_000_000 (§11 note) |
| `saga_kid_trunks_ssj` | Gotenks (base) vs components (§11) | community | 500,000,000 | 250,000,000 | 25,000,000 | 25,000,000 | = PL | **DERIVED** 10_000_000 ×50 (SSJ rule §11) |
| `saga_ftrunks_kid_base` | Gotenks (base) vs components (§11) | community | 10,000,000 | 5,000,000 | 500,000 | 500,000 | = PL | kid Trunks component |
| `saga_ftrunks_kid_ssj` | Gotenks (base) vs components (§11) | community | 500,000,000 | 250,000,000 | 25,000,000 | 25,000,000 | = PL | **DERIVED** 10_000_000 ×50 (SSJ rule §11) |
| `saga_super_goten` | Gotenks (base) vs components (§11) | community | 9,500,000 | 4,750,000 | 475,000 | 475,000 | = PL | T2 cross-era: adult Goten untabulated; only tabulated Goten |
| `saga_super_trunks` | Gotenks (base) vs components (§11) | community | 10,000,000 | 5,000,000 | 500,000 | 500,000 | = PL | T2 cross-era: adult Trunks untabulated; only tabulated Trunks |

---

## 4. Unmapped / flagged (combat bucket — no usable PL row, 182 ids)

Every id below is a **combat-bucket** id for which `power_levels.md` has no row for that
character/form (T4). Each id sits in exactly one group; the group states the why.

**Status after the W1 finalize pass (owner ruling 1):** best-effort was granted for *all* of
G1–G21 — every id below now carries a **decided** value (or a decided **exclude**), taken from
the group's own suggested anchors/band and computed with the §1 mapping (`0.5·PL / 0.05·PL /
0.05·PL`). Every decided value stays labeled ***proposed, not in PL table*** — decided, but a
proposal until the owner signs off. Where a group offered "value or exclude" the call is made
per id with a one-line reason in the last column; where a group says **exclude**, the id is
excluded: it keeps whatever value its quests already set and receives no derived stats. Where a
number is derived it comes from a *row note* of a named row, is arithmetically inverted from a
named row, or is the group's own band/anchor — never presented as canon.

*Parsing note:* four §4 sentences backtick **§3-mapped ids as references** — `saga_super_goku`
and `saga_super_vegeta` (G16's inherit decisions), `saga_ozaru` (G6's default-ape rule) and
`saga_super_piccolo_orange` (G16's value parity) — they are mapped ids, not flagged ids.
Section 4 therefore holds 186 backticked id tokens but exactly **182 bucket members**, and no
id is a member of both §3 and §4.

#### G1 — DMZ-original beasts/animals (6)

**Why:** dino/sabertooth/giant_fish are pack-original prehistoric fauna with no canon
counterpart anywhere in `power_levels.md`.
**Decided handling (values below are *proposed, not in PL table*):** nearest-canon-analog tier =
**Giran 100 (§1)** ("prehistoric monster", the only dinosaur-class row) → health 50 / melee 5 /
ki 5 for the whole family; `dinokid` = **half the family tier (50)** per the owner's spec.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `dino1` | 100 | 50 / 5 / 5 | = PL | G1 family tier (Giran §1); old quest 2_200/40/0 (wilderness training) |
| `dino2` | 100 | 50 / 5 / 5 | = PL | G1 family tier (Giran §1) |
| `dino3` | 100 | 50 / 5 / 5 | = PL | G1 family tier (Giran §1) |
| `dinokid` | 50 | 25 / 3 / 3 | = PL +5 | owner spec: half the family tier; 2.5 → 3 (half-up, §1 rounding); config 30/4 but id typed `Dino1Entity` (harvest digest) |
| `giant_fish` | 100 | 50 / 5 / 5 | = PL | G1 family tier (Giran §1); quest `saga_classic/01_giant_fish`, old 100/4/0 |
| `sabertooth` | 100 | 50 / 5 / 5 | = PL | G1 family tier (Giran §1); config 30/5 |

#### G2 — DMZ-original Red Ribbon / machines (6)

**Why:** no rank-and-file Red Ribbon or "CC-series" number exists; the only Red Ribbon-era
row in the table is Android 8.
**Decided handling (values below are *proposed, not in PL table*):** nearest-canon-analog tier =
**Android 8 80 (§1)** → health 40 / melee 4 / ki 4 for all six — the group's primary suggestion
taken uniformly (the optional rank spread grunts 20 → metalls 80 is *not* taken: it would need
a second anchor the group does not have, and uniform 80 matches §5.1's existing layer-2
proposals).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `red_ribbon_soldier` | 80 | 40 / 4 / 4 | = PL | G2 tier (Android 8 §1); config 40/5, no override rows carry stats |
| `robot1` | 80 | 40 / 4 / 4 | = PL | G2 tier (Android 8 §1); config 120/15, sidequest `the_three_machines` |
| `robot2` | 80 | 40 / 4 / 4 | = PL | G2 tier; config 120/15; old quest 1_040_000 HP (scaled quest) |
| `robot3` | 80 | 40 / 4 / 4 | = PL | G2 tier; config 120/15; old quest 80_000 HP |
| `robotxv` | 80 | 40 / 4 / 4 | = PL | G2 tier; "Xenoverse Robot" display, no stats anywhere in `inv\` |
| `cc576` | 80 | 40 / 4 / 4 | = PL | G2 tier; named in the issue brief as a DMZ-original ("Capsule Corp. 576"), no stats anywhere |

#### G3 — identity-critical one-offs (4)

| id | why no row | decided handling (**proposed, not in PL table**) |
|---|---|---|
| `bandit` | DMZ-original desert bandit | **ruled PL 20** (owner): nearest-canon-analog = **Yamcha (teen — 21st Budokai) 20 (§1)** → 10/1/1 ("mundane armed human"); note current config 75/10 implies BP ≈125 (between Nam 100 and Tambourine 150) — the 20 tier wins per ruling |
| `bio_cell_jr` | "bio" prefix unexplained (Bio-Broly-movie android? DMZ-original?) | **ruled: Cell Jr.** — display "Cell Jr" confirms the identity → **Cell Jr. (each) 2_500_000_000 (§4)** → 1.25B/125M/125M |
| `mini_buu` | no "mini Buu" row (Daima table has no Buu row; Fat Buu 16B is absurd here) | **decided PL 130** → 65/7/7 (BP = PL +5): no canon anchor exists and Fat Buu 16B is rejected by the group's own note — so the shipped config's implied battle power is kept (60 + 5·8 + 5·6 = 130, between Nam 100 and Tambourine 150); it is a common Sacred-Kai biome spawn (`sacredkai_monsters.json`) and a daily-quest target, not a real Buu |
| `namek_frog_ginyu` | Ginyu-in-frog-body has no row | **decided: body option, animal tier PL 100** → 50/5/5 — the mod itself classifies it as fauna (tag `entities_animal`, spawns via the `namek_fauna` biome modifier) and canon gives the frog body no power (Body Change takes the *new* body's power; the Ginyu-frog is helpless), so the identity option (Captain Ginyu 120_000 §3) is rejected |

#### G4 — classic tournament / Baba's monster fillers (14)

**Why:** 21st–23rd Budokai and Fortuneteller Baba filler fighters; `power_levels.md`
tabulates only the named participants (Yamcha/Krillin/Tien/Chiaotzu/Giran/Nam/Jackie Chun/
Tao/King Piccolo).
**Decided handling (values below are *proposed, not in PL table*):** the group's tournament
band, anchored on the tabulated rows — Baba's monster filler **100** (Giran/Nam/Chiaotzu §1),
round-winning Budokai humans and Baba's final champion **139** (Jackie Chun §1; the 180
young-Tien top of the band is deliberately *not* used — every G4 fighter loses to a named
participant who sits at or below 180), pure innocents **exclude**.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_akkuman` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier (Giran/Nam §1); display "Akkuman" (Devil Man) |
| `saga_dracula` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier; display "Fangs the Vampire" |
| `saga_invisible_man` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier |
| `saga_mummy` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier; display "Mummy" |
| `saga_masked_warrior` | 139 | 70 / 7 / 7 | = PL +1 | Baba's **final champion** (quest `28_baba_masked_warrior`) — top of her roster → Jackie Chun tier §1; 69.5/6.95 → half-up |
| `saga_cl_vampire` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier; display "Fangs the Vampire" |
| `saga_cl_mummy` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier; display "Bandages the Mummy" |
| `saga_cl_devil` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier; display "Spike the Devil Man" |
| `saga_cl_man_wolf` | 100 | 50 / 5 / 5 | = PL | Baba's monster roster tier; display "Man-Wolf" |
| `saga_cl_king_chappa` | 139 | 70 / 7 / 7 | = PL +1 | 22nd Budokai round-winner who loses to young Tien (180) → Jackie tier §1 (below the band's 180 top) |
| `saga_cl_pamput` | 139 | 70 / 7 / 7 | = PL +1 | 22nd Budokai round-winner, same reasoning as King Chappa |
| `saga_cl_bacterian` | 139 | 70 / 7 / 7 | = PL +1 | 21st Budokai semi-finalist (lost to Jackie Chun) → Jackie tier §1 |
| `saga_cl_grandpa_gohan` | **EXCLUDE** | — | — | pure innocent per the group (story actor; quest actors keep quest-set values; no derived stats) |
| `saga_cl_fortuneteller_baba` | **EXCLUDE** | — | — | pure innocent per the group (quest actor; she summons the fillers above but has no combat row) |

#### G5 — Red Ribbon Army characters (classic arc) (17)

**Why:** the Red Ribbon arc has no numbers at all (the §1 Kid Goku note says the whole
Red Ribbon–Korin era is officially unnumbered); Metallitron/Buyon/Officer Black are
untabulated anime-manga villains.
**Decided handling (values below are *proposed, not in PL table*):** the group's band taken
literally — rank-and-file soldiers/bazookamen **20** (Yamcha-teen tier §1) → every officer,
robot, metall and battle-jacket **80** (Android 8 tier §1, the band's officer/metall anchor;
the band has no mid step, so officers and machines share the 80 anchor). Buyon gets 80 as the
band's top (no better anchor exists).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_colonel_silver` | 80 | 40 / 4 / 4 | = PL | G5 officer tier (Android 8 §1) |
| `saga_general_blue` | 80 | 40 / 4 / 4 | = PL | G5 officer tier |
| `saga_general_red` | 80 | 40 / 4 / 4 | = PL | G5 officer tier (display "General Red") |
| `saga_general_black_robot` | 80 | 40 / 4 / 4 | = PL | G5 metall/machine tier (Android 8 §1); display "General Black's Robot" |
| `saga_ninja_murasaki` | 80 | 40 / 4 / 4 | = PL | G5 officer tier (Muscle Tower guardian) |
| `saga_sergeant_metallic` | 80 | 40 / 4 / 4 | = PL | G5 metall/machine tier (Android 8 §1) |
| `saga_cl_colonel_violet` | 80 | 40 / 4 / 4 | = PL | G5 officer tier |
| `saga_cl_commander_red` | 80 | 40 / 4 / 4 | = PL | G5 officer tier (band has no lower officer step) |
| `saga_cl_general_blue` | 80 | 40 / 4 / 4 | = PL | G5 officer tier |
| `saga_cl_general_white` | 80 | 40 / 4 / 4 | = PL | G5 officer tier (Muscle Tower commander) |
| `saga_cl_officer_black` | 80 | 40 / 4 / 4 | = PL | G5 officer tier |
| `saga_cl_officer_black2` | 80 | 40 / 4 / 4 | = PL | G5 battle-jacket/machine tier (Android 8 §1); display "Staff Officer Black (Battle Jacket)" |
| `saga_cl_major_metallitron` | 80 | 40 / 4 / 4 | = PL | G5 metall/machine tier (Android 8 §1) |
| `saga_cl_buyon` | 80 | 40 / 4 / 4 | = PL | G5 band top (the Muscle Tower electric monster; no anchor above Android 8 exists) |
| `saga_cl_red_ribbon_soldier_bazooka` | 20 | 10 / 1 / 1 | = PL | G5 grunt tier (Yamcha-teen §1) |
| `saga_cl_red_ribbon_soldier_gunner` | 20 | 10 / 1 / 1 | = PL | G5 grunt tier (Yamcha-teen §1) |
| `saga_cl_ninja_murasaki` | 80 | 40 / 4 / 4 | = PL | G5 officer tier (dmzsparking copy of Ninja Murasaki) |

#### G6 — generic Saiyan warriors (5)

**Why:** no row for rank-and-file/elite Saiyans (only Raditz/Nappa/Vegeta/Saibamen are
numbered); the `cl_saiyan1/2` pendulum-room warriors are likewise unnamed.
**Decided handling (values below are *proposed, not in PL table*):** the group's own suggestions
taken as given — grunts **Saibamen 1_200 (§2)**, elite **Raditz 1_500 (§2)**, and the ape =
the *grunt* base ×10 (§11 Ōzaru rule) = **12_000** (generic ape → generic soldier, mirroring
§3's rule that the generic `saga_ozaru` entity defaults to the generic user's ape).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_saiyan_soldier` | 1,200 | 600 / 60 / 60 | = PL | G6 grunt anchor (Saibamen §2) |
| `saga_saiyan_elite` | 1,500 | 750 / 75 / 75 | = PL | G6 elite anchor (Raditz §2) |
| `saga_saiyan_oozaru` | 12,000 | 6,000 / 600 / 600 | = PL | grunt base 1_200 ×10 (Ōzaru rule §11) per the group's "12_000/15_000" — 12_000 taken because the id is generic (soldier-tier ape) |
| `saga_cl_saiyan1` | 1,200 | 600 / 60 / 60 | = PL | G6 grunt anchor (Saibamen §2); display "Saiyan Raider" |
| `saga_cl_saiyan2` | 1,200 | 600 / 60 / 60 | = PL | G6 grunt anchor (Saibamen §2); display "Saiyan Raider" |

#### G7 — King Piccolo's sons (2)

**Why:** only Tambourine and Drum of KP's sons are numbered.
**Decided handling (values below are *proposed, not in PL table*):** the group's two anchors
taken literally — **Piano ≈ King Piccolo (old) 201 (§1)** (the KP-family anchor the group
names; within a point of Drum 200, i.e. top of the sons band), **Cymbal ≈ Tambourine 150
(§1)** (mid band).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_cl_piano` | 201 | 101 / 10 / 10 | = PL | G7 anchor: KP (old) 201 §1 — the sons-band floor the group names; 100.5 → 101 (half-up), melee 10.05 → 10 keeps BP exact |
| `saga_cl_cymbal` | 150 | 75 / 8 / 8 | = PL +5 | G7 anchor: Tambourine 150 §1; 7.5 → 8 (half-up) |

#### G8 — civilians / non-combat story actors (23)

**Why:** no rows exist for Bulma/Chi-Chi/Videl/Gine/Pilaf's gang/Launch/Mai/Puar/announcers/
Paragus; the owner's prefix rule puts `saga_*` in the combat bucket, but there is nothing to
derive.
**Decided handling: EXCLUDE — all 23 ids below** (owner ruling 1: where a group says
"exclude", decide exclude). They stay quest actors with whatever values quests already set —
several are KILL targets purely as spars, e.g. `saga_videl` in `saga_buu/08~a_tournament_videl`
— and receive no derived stats and no layer-2/3 rewrite. The Mr. Satan 12 (§1) floor was the
group's fallback "if any must be killable"; none do. Note `saga_paragus`/`saga_mv_paragus` are
combat-capable Saiyan elites in canon but are story actors here (he never fights on screen) —
excluded on the same rule.

`saga_bulma`, `saga_chichi`, `saga_videl`, `saga_world_tournament_announcer`, `saga_gine`,
`saga_paragus`, `saga_mv_paragus`, `saga_cl_launch`, `saga_cl_mai`, `saga_cl_pilaf`,
`saga_cl_puar`, `saga_cl_shu`, `saga_cl_tournament_announcer`, `saga_bulma_android`,
`saga_bulma_buu`, `saga_bulma_classic`, `saga_bulma_gt`, `saga_bulma_namek`,
`saga_super_bulma_ski`, `saga_super_future_mai`, `saga_super_mai`, `saga_super_pilaf`,
`saga_super_shu`

#### G8b — Pilaf-gang mecha/robot variants (8)

**Why:** the Pilaf mecha is untabulated (it predates every numbered tech in §1 except
Cyborg Tao, a different character).
**Decided handling (values below are *proposed, not in PL table*):** the group's suggested
anchor taken — **Cyborg Tao 210 (§1)** "scale for a piloted mecha" for all eight (the
exclude-like-G8 alternative is *not* taken: four of these are live quest KILL targets —
`saga_pilaf_robot`/`saga_shu_robot`/`saga_mai_robot` in `saga_classic/42_pilaf_gang_robots`
and `saga_pilaf_robot_fused` in `43_fused_pilaf_robot` — so they need rows). The fused
machine shares the row (one anchor only, no fusion premium is sanctioned).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_shu_robot` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor (Cyborg Tao §1); 10.5 → 11 (half-up); quest 42 target |
| `saga_pilaf_robot` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor; quest 42 target |
| `saga_mai_robot` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor; quest 42 target |
| `saga_pilaf_robot_fused` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor; fused machine shares the row; quest 43 target |
| `saga_cl_pilaf_mecha` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor (dmzsparking copy) |
| `saga_cl_pilaf_mecha_combined` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor; combined machine shares the row |
| `saga_cl_shu_mecha` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor (dmzsparking copy) |
| `saga_cl_mai_mecha` | 210 | 105 / 11 / 11 | = PL +5 | G8b anchor (dmzsparking copy) |

#### G9 — untabulated special/one-off characters (16)

**Why:** none of these has a row; two of them (`saga_super_zeno`, `saga_super_future_zeno`)
are explicitly **Missing #2** (no finite value anywhere — dbpl marks Zeno "∞").
**Decided handling (per id below; every value is *proposed, not in PL table*):**

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_babidi` | 12 | 6 / 1 / 1 | = PL +4 | feeble-caster **floor** anchor (G9): Mr. Satan 12 §1 — Babidi has no physical battle power (his magic is not measurable as PL); 0.6 → 1 (half-up) |
| `saga_kibito` | 2,000,000 | 1,000,000 / 100,000 / 100,000 | = PL | Buu-arc attendant tier = **Pui Pui 2,000,000 (§5)** — the only other numbered Buu-arc attendant row; G9 itself flags Shin's 2.5B as "likely far above him", so the attendant-to-attendant anchor wins over the master row |
| `saga_ogre_blue` | 300 | 150 / 15 / 15 | = PL | no canon number exists for Yemma's ogres; the shipped config's implied battle power is kept as the decided PL (200 + 5·20 + 5·0 = 300, ≈ KP-young 260 tier) and is now formula-consistent |
| `saga_ogre_red` | 300 | 150 / 15 / 15 | = PL | same as `saga_ogre_blue` (config-implied BP 300 kept) |
| `saga_spopovitch` | 2,000,000 | 1,000,000 / 100,000 / 100,000 | = PL | the group's own proposal decided: **Pui Pui 2,000,000 (§5)** — the only other numbered Babidi-attendant row |
| `saga_bubbles` | **EXCLUDE** | — | — | King Kai's pet, comic relief — the group's exclude call (quest actor keeps quest-set values) |
| `saga_gregory` | **EXCLUDE** | — | — | King Kai's pet, comic relief — the group's exclude call |
| `saga_cl_kami` | 420 | 210 / 21 / 21 | = PL | Guardian-of-Earth lineage = **Dende 420 (§3)** — the only other Guardian row in the table; G9 rejects the fused Piccolo 3_500 row ("a fusion, not him") and the split-half KP 260 was the alternative anchor |
| `saga_king_vegeta` | 18,000 | 9,000 / 900 / 900 | = PL | the group's stated lineage anchor taken as-is: **Vegeta (base) 18,000 (§2)** (royal Saiyan base tier; no sub-value exists anywhere, so the anchor is used directly) |
| `saga_super_gowasu` | 2,500,000,000 | 1,250,000,000 / 125,000,000 / 125,000,000 | = PL | the group's own proposal decided: **Supreme Kai (Shin) 2,500,000,000 (§5)** — nearest Kai row; Gowasu is a Kai of the same order |
| `saga_super_zuno` | **EXCLUDE** | — | — | non-combat librarian — the group's own "likely exclude" call |
| `saga_super_monaka` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | ToP-adjacent novice civilian → the G15 tabulated-minor band **floor** (Tupper/Zoire/Cocotte 42,000 §9) |
| `saga_super_jaco` | 120,000 | 60,000 / 6,000 / 6,000 | = PL | trained Galactic Patrolman → the G15 tabulated-minor band **top** (Kahseral 120,000 §9) |
| `saga_super_zeno` | **EXCLUDE** | — | — | **Missing #2** — no finite value exists anywhere (dbpl "∞"); the group's exclude call |
| `saga_super_future_zeno` | **EXCLUDE** | — | — | **Missing #2** — same |
| `saga_super_zeno_guard` | **EXCLUDE** | — | — | scene attendants of an unnumbered master — no finite value exists; exclude with their master (quest actors keep quest-set values) |

#### G10 — Namek/Frieza untabulated (2)

| id | decided PL | health / melee / ki | BP check | reasoning (***proposed, not in PL table***) |
|---|---|---|---|---|
| `saga_mecha_frieza` | 140,000,000 | 70,000,000 / 7,000,000 / 7,000,000 | = PL | **better anchor than the group's**: 140,000,000 is *in the table* — the §6 Future Trunks (SSJ, debut) row note ("he kills Mecha Frieza at 140_000_000 ✓") — note-derived, so no off-table invention is needed; the group's 60M/120M Frieza-form anchors are fallbacks |
| `saga_king_cold` | 120,000,000 | 60,000,000 / 6,000,000 / 6,000,000 | = PL | the group's stated anchor set (Frieza's forms §3) taken at its top: **Frieza (final form, 100%) 120,000,000** — father at his daughter's peak tier; no King Cold row exists (killed alongside Mecha Frieza by Trunks) |

#### G11 — movies & variants untabulated (16)

**Why / decided handling (per id; every value is *proposed, not in PL table*):**

| id | decided PL | health / melee / ki | BP check | why no row / reasoning |
|---|---|---|---|---|
| `saga_a13` | 400,000,000 | 200,000,000 / 20,000,000 / 20,000,000 | = PL | movie Androids 13/14/15 untabulated — the group's anchor taken: **Android 16 400,000,000 (§4)** |
| `saga_a14` | 400,000,000 | 200,000,000 / 20,000,000 / 20,000,000 | = PL | same anchor (Android 16 §4); no in-table spread exists for the trio |
| `saga_a15` | 400,000,000 | 200,000,000 / 20,000,000 / 20,000,000 | = PL | same anchor |
| `saga_super_a13` | 400,000,000 | 200,000,000 / 20,000,000 / 20,000,000 | = PL | fused Super 13 shares the Android-16 anchor — the fusion premium has no number anywhere |
| `saga_garlick_jr` | 1,000,000 | 500,000 / 50,000 / 50,000 | = PL | Dead Zone has no numbers → nearest-era anchor **Piccolo (fused with Nail) 1,000,000 (§3)**: the strongest fighter Garlic Jr. overpowers on screen |
| `saga_garlick_jr_transformed` | 3,000,000 | 1,500,000 / 150,000 / 150,000 | = PL | powered-up state jumps a Namek-arc tier to **Frieza (final form, initial) 3,000,000 (§3)** — no Dead Zone number exists; both values are proposals |
| `saga_paikuhan` | 3,500,000,000 | 1,750,000,000 / 175,000,000 / 175,000,000 | = PL | Otherworld fighter untabulated; the group's Pui Pui 2M floor is "weaker than him in story" → **Perfect Cell 3,500,000,000 (§4)**: the anime's Otherworld filler puts Pikkon above Cell (he dominates Cell in Hell) |
| `saga_slug_soldier` | 1,000 | 500 / 50 / 50 | = PL | the group's conditional anchor decided: Slug's minions are his Namekian crew (display "Slug's Soldier") → **Namekian warriors (suppressed) 1,000 (§3)** (full power 3,000 in the row note) |
| `saga_gete_robot` | 80 | 40 / 4 / 4 | = PL | Big Gete Star units untabulated → the group's anchor **Android 8 tier 80 (§1)** (machine-grunt tier) |
| `saga_metal_cooler` | 1,000,000,000 | 500,000,000 / 50,000,000 / 50,000,000 | = PL | **Missing #6** (only single-fan-list values exist) → the group's own stopgap accepted: dbzeta Meta-Cooler 1,000,000,000, labeled proposal |
| `saga_metal_cooler_core` | 13,000,000 | 6,500,000 / 650,000 / 650,000 | = PL | **Missing #6** → the group's stopgap: dbzeta Core 13,000,000, labeled proposal |
| `worldboss_metal_cooler` | 10,000,000,000 | 5,000,000,000 / 500,000,000 / 500,000,000 | = PL | world boss = 10 x `saga_metal_cooler` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_metal_cooler_copy` | 10,000,000,000 | 5,000,000,000 / 500,000,000 / 500,000,000 | = PL | world boss = 10 x `saga_metal_cooler` (rule: 10x story counterpart, 2026-12-12; copies share the row) |
| `worldboss_metal_cooler_core` | 130,000,000 | 65,000,000 / 6,500,000 / 6,500,000 | = PL | world boss = 10 x `saga_metal_cooler_core` (rule: 10x story counterpart, 2026-12-12) |
| `worldboss_mini_janemba` | 15,000,000,000 | 7,500,000,000 / 750,000,000 / 750,000,000 | = PL | **exempt from the 10x story rule (2026-12-12)**: no `saga_mini_janemba` row exists, so there is no story counterpart to scale. Held at the group's nearer anchor **Janemba (fat) 15,000,000,000 (§7)** (the other offered anchor, Super Janemba 75B, is a strictly stronger state) |
| `saga_broly_ssj_restricted` | 1,750 | 875 / 88 / 88 | = PL +5 | **ruled PL 1,750** (owner): the §7 row note's controlled-state figure — the only tabulated restricted-state number (Broly Movie 8 base note, "controlled state 1_750"); 87.5 → 88 (half-up) |

#### G12 — base-form gaps (3)

**Why:** these characters' *base* forms in that era were never tabulated (only their SSJ
forms are), and the tier rules only allow multiplying a tabulated **base** row upward —
dividing an SSJ row down is not sanctioned, so it is offered as a proposal.
**Decided handling — owner-ruled values (ruled in W1 finalize; still *proposed, not in PL
table*):**

| id | decided PL | health / melee / ki | BP check | ruling |
|---|---|---|---|---|
| `saga_gohan_end_base` (Buu-era) | 80,000,000 | 40,000,000 / 4,000,000 / 4,000,000 | = PL | **owner-fixed**: Cell-era base carried into the Buu era — no dividable Buu-era SSJ row exists (option (b) of the group's pair, applied here with the era caveat); era confirmed: Buu (tournament configs + tags + display `Gohan (End)`) |
| `saga_gohan_mid_base` (Cell-era) | 80,000,000 | 40,000,000 / 4,000,000 / 4,000,000 | = PL | **owner-fixed**: Gohan SSJ 4,000,000,000 (§4) ÷50 = 80,000,000; era confirmed: Cell (tournament configs + tags + display `Teen Gohan (Mid)`) |
| `saga_vegeta_mid_base` (Cell-era) | 16,000,000 | 8,000,000 / 800,000 / 800,000 | = PL | **owner-fixed**: Vegeta SSJ 800,000,000 (§4) ÷50 = 16,000,000; era confirmed: Cell (tournament configs + tags + display `Vegeta (Mid)`) |

#### G13 — GT children (9)

**Why:** §8 tabulates GT Goku/Vegeta/Pan/Uub but no GT-era Gohan/Goten/Trunks row.
**Decided handling (values below are *proposed, not in PL table*):** the group's own recipe —
pick bases inside the bracket **Pan (GT) 1,500,000,000 (§8) … Goku (base, start of GT)
2,000,000,000 (§8)**, derive `_ssj` ×50 (§11), and put `_baby` at Baby's host tier
(**Baby Vegeta (base) 250,000,000,000 (§8)**). Base spread: Gohan (the adult ace) at the
bracket top, Goten/Trunks (GT teenagers who stopped training) at the bracket midpoint.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_gohan_gt` | 2,000,000,000 | 1,000,000,000 / 100,000,000 / 100,000,000 | = PL | bracket top — adult ace at Goku (base, start of GT) 2B §8 |
| `saga_gohan_gt_ssj` | 100,000,000,000 | 50,000,000,000 / 5,000,000,000 / 5,000,000,000 | = PL | **DERIVED ×50** (§11) of the decided base — equals §8's tabulated GT-SSJ Goku row ✓ |
| `saga_gohan_gt_baby` | 250,000,000,000 | 125,000,000,000 / 12,500,000,000 / 12,500,000,000 | = PL | G13's "_baby ≈ Baby's host tier" recipe: Baby Vegeta (base) 250B §8 (display "Gohan (Possessed by Baby)") |
| `saga_goten_gt` | 1,750,000,000 | 875,000,000 / 87,500,000 / 87,500,000 | = PL | bracket **midpoint** (Pan 1.5B … Goku 2B) — the artifact's midpoint convention |
| `saga_goten_gt_ssj` | 87,500,000,000 | 43,750,000,000 / 4,375,000,000 / 4,375,000,000 | = PL | **DERIVED ×50** (§11) of the decided base |
| `saga_goten_gt_baby` | 250,000,000,000 | 125,000,000,000 / 12,500,000,000 / 12,500,000,000 | = PL | G13 host-tier recipe (Baby Vegeta base §8) |
| `saga_trunks_gt` | 1,750,000,000 | 875,000,000 / 87,500,000 / 87,500,000 | = PL | bracket midpoint, same as Goten (the pair is interchangeable in GT) |
| `saga_trunks_gt_ssj` | 87,500,000,000 | 43,750,000,000 / 4,375,000,000 / 4,375,000,000 | = PL | **DERIVED ×50** (§11) of the decided base |
| `saga_trunks_gt_baby` | 250,000,000,000 | 125,000,000,000 / 12,500,000,000 / 12,500,000,000 | = PL | G13 host-tier recipe (Baby Vegeta base §8) |

#### G14 — no-row forms of tabulated characters (3)

| id | decided PL | health / melee / ki | BP check | reasoning (***proposed, not in PL table***) |
|---|---|---|---|---|
| `saga_superbuu_piccolo` | 95,000,000,000 | 47,500,000,000 / 4,750,000,000 / 4,750,000,000 | = PL | story position between Super Buu (base) 60B and Buutenks 130B (§5) → the group's bracket **midpoint 95B** (the artifact's midpoint convention; above the group's 60B floor proposal so the Piccolo absorption reads as a power-up) |
| `saga_super_a17_ranger` | 320,000,000 | 160,000,000 / 16,000,000 / 16,000,000 | = PL | the group's stated nearest analog taken: **Android 17 320,000,000 (§4)** (display "Android 17" — the Hell Fighter is an Android-17 recreation); the group's GT-scale caveat stands: a GT-scale amplification has no number anywhere, so the analog is used as-is |
| `saga_super_broly_giant` | 112,000,000,000,000,000,000 | 56,000,000,000,000,000,000 / 5,600,000,000,000,000,000 / 5,600,000,000,000,000,000 | = PL | identity resolved from the asset: display **"Broly (Wrath)"** pins the state → the group's own **Wrathful 112,000,000,000,000,000,000 (§9)** candidate (the infant Great Ape 100,000 candidate rejected — wrong body; the id is the DBS-Broly boss-kit `saga_super_broly_giant`) |

#### G15 — Tournament of Power fighters with no row (22)

**Why:** §9 numbers only Kahseral (120_000), the U11 trio (42_000/60_000/43_200), Kettle
(86_400_000), Vewon (1.2B) and K'nsi (3.5T); every U2/U3/U4/U9/U10 fighter and the two
generic `top_*` ids is untabulated.
**Decided handling (values below are *proposed, not in PL table*):** the group's band built on
the *tabulated* ToP-minor ladder — rank-and-file **42_000** (Tupper/Zoire/Cocotte floor §9),
individually-fought non-leaders **86_400_000** (Kettle §9), team leaders **1_200_000_000**
(the next rung of the same tabulated ladder: Vewon §9 — the group's "above that band" slot).
Transformed/giant states (`_true`, `_giant`) share their character's value: no separate number
exists anywhere (§1 state-variant rule).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_u2_harmira` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U2 rank-and-file (band floor, Tupper §9) |
| `saga_u2_prum` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U2 rank-and-file |
| `saga_u2_rabanra` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U2 rank-and-file |
| `saga_u2_ribrianne` | 1,200,000,000 | 600,000,000 / 60,000,000 / 60,000,000 | = PL | **team leader** (the group's "above the band" slot): Vewon 1.2B §9, the ladder rung above Kettle |
| `saga_u2_roasie` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U2 rank-and-file (band floor) — this id is the one the quest-correction pass fixes `dmzsparking:saga_u2_rozie` to (§5.4); `rozie` does not exist in the registry/lang/geo |
| `saga_u2_zarbuto` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U2 rank-and-file |
| `saga_u2_zirloin` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U2 rank-and-file |
| `saga_u3_agnilasa` | 1,200,000,000 | 600,000,000 / 60,000,000 / 60,000,000 | = PL | **team leader** slot: Vewon 1.2B §9 |
| `saga_u4_dercori` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U4 rank-and-file |
| `saga_u4_ganos` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | individually-fought U4 fighter → Kettle tier §9 |
| `saga_u4_ganos_true` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | transformed state shares the character's value (no separate number exists) |
| `saga_u4_majora` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | individually-fought U4 fighter → Kettle tier §9 |
| `saga_u4_monna` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | individually-fought U4 fighter → Kettle tier §9 |
| `saga_u4_shosa` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | individually-fought U4 fighter → Kettle tier §9 |
| `saga_u6_geppuman` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | U6 rank-and-file (band floor) |
| `saga_u9_basil` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | Wolf Brother with solo fights → Kettle tier §9 |
| `saga_u9_bergamo` | 1,200,000,000 | 600,000,000 / 60,000,000 / 60,000,000 | = PL | **team leader** slot: Vewon 1.2B §9 |
| `saga_u9_bergamo_giant` | 1,200,000,000 | 600,000,000 / 60,000,000 / 60,000,000 | = PL | giant state shares the leader's value (no separate number exists) |
| `saga_u9_lavender` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | Wolf Brother with solo fights → Kettle tier §9 |
| `saga_u10_dium` | 1,200,000,000 | 600,000,000 / 60,000,000 / 60,000,000 | = PL | **team leader** slot (the group names Dium): Vewon 1.2B §9 |
| `saga_top_assassin` | 86,400,000 | 43,200,000 / 4,320,000 / 4,320,000 | = PL | named U9 specialist (display "Assassin of Universe 9") → Kettle tier §9 |
| `saga_top_student` | 42,000 | 21,000 / 2,100 / 2,100 | = PL | generic `top_*` id in the group's band floor (display "Tien's Student"; quest `09_bewitched_pupils`) |

#### G16 — unresolved identity / unresolved form (14)

| id | why no row | decided handling (**proposed, not in PL table**) |
|---|---|---|
| `saga_majunia`, `saga_majunia_giant` | identity was unconfirmed — quest evidence (`50_tournament_piccolo` / `51_giant_piccolo`) implies Ma Junior | **identity confirmed: Ma Junior (Piccolo Jr., 23rd Budokai)** — quest title "Tournament: Piccolo" ("King Piccolo's reincarnation has entered the tournament"); **ruled PL 322** (owner): the official Raditz-era scouter reading (ch.199), the closest official anchor to the tournament → 161 / 16 / 16 (BP = PL −1: melee 16.1 → 16 rounds down, §1) |
| `saga_cl_giant_piccolo` | 23rd-Budokai giant Piccolo Jr untabulated (same problem, dmzsparking side) | same as above: **Ma Junior, ruled PL 322** → 161 / 16 / 16 (BP = PL −1); display "Giant Piccolo Jr." confirms |
| `saga_super_gohan` (plain) | form was unspecified (base or SSJ?) | **form decided: base** — the id set has explicit `_ssj`, `_beast` and `_top` siblings (geo `dmzsparking_gohan_ssj` / `_beast` / `_top`), so the plain id is the base body → **80,000,000** = Gohan SSJ 4,000,000,000 (§4) ÷50, the same inversion G12 uses → 40M / 4M / 4M |
| `saga_super_goku_farmer`, `saga_super_goku_sab`, `saga_super_goku_whis` | scene/variant suffixes (`farmer`, `sab`, `whis`) don't name a form | **ruled: inherit 70,000,000** (owner) — `saga_super_goku` is confirmed base (Battle of Gods scene figure, display "Goku"), so all three variants take 70,000,000 → 35M / 3.5M / 3.5M each |
| `saga_super_vegeta_jacke`, `saga_super_vegeta_whis` | weighted-jacket / Whis-training variants of `saga_super_vegeta` | **decided: inherit `saga_super_vegeta` (§4, SSJ 800,000,000)** — no form change (displays are plain "Vegeta") → 400M / 40M / 40M each |
| `saga_super_piccolo_giant` | Super-Hero giant Piccolo vs Orange Piccolo unclear | **identity resolved from the asset: display "Orange Piccolo"** → Orange Piccolo's value from the §9 Gohan (Beast) row note **12,050,000,000,000,000,000,000,000** (same value as §3's `saga_super_piccolo_orange` row = 12.05e24; the giant form has no separate number → same row; the triple is that row's 6,025,000,000,000,000,000,000,000 / 602,500,000,000,000,000,000,000 / 602,500,000,000,000,000,000,000) |
| `saga_gogeta_base`, `saga_gogeta_blue`, `saga_super_gogeta`, `saga_super_gogeta_ssb` | no base or Blue Gogeta row anywhere (§7 has only Movie-12 **SSJ** Gogeta; §8 only SSJ4) | **decided on §11's "modern material calls Gogeta and Vegito equals" rule**: base Gogeta = **Vegetto (base, Goku Black arc) 10,800,000,000,000 (§9)** → 5.4T / 540B / 540B; Blue Gogeta = **Vegito Blue 1,080,000,000,000,000 (§9 row note)** → 540T / 54T / 54T. `saga_super_gogeta` is the plain-id = base convention (same as `saga_super_goku`), `saga_super_gogeta_ssb` is the second Blue id — both pairs share their value. The §7 Movie-12 inversion (2.5B ÷50 = 50M) stays unused: it is not a sanctioned derivation and would contradict the equals rule |

`saga_majunia`, `saga_majunia_giant`, `saga_cl_giant_piccolo`, `saga_super_gohan`,
`saga_super_goku_farmer`, `saga_super_goku_sab`, `saga_super_goku_whis`,
`saga_super_vegeta_jacke`, `saga_super_vegeta_whis`, `saga_super_piccolo_giant`,
`saga_gogeta_base`, `saga_gogeta_blue`, `saga_super_gogeta`, `saga_super_gogeta_ssb`

#### G17 — Fusion Reborn's Hell ogres (2)

**Why:** Goz/Mez (Hölle) are untabulated.
**Decided handling (values below are *proposed, not in PL table*):** the group's own anchor —
the `saga_ogre_blue/red` group (G9) → **PL 300** (the shipped config's implied battle power
for DMZ's ogres, now formula-consistent), applied here too.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `hoelle_goz` | 300 | 150 / 15 / 15 | = PL | G17's stated anchor = the G9 ogre decision (config-implied BP 300); no canon number exists for Goz/Mez either |
| `hoelle_mez` | 300 | 150 / 15 / 15 | = PL | same |

#### G18 — Planet Vampa creatures / youth rampage (4)

**Why:** Vampa wildlife has no rows; `vampa_broly_rampage` is either the child's berserk
state or an adult Wrathful state.
**Decided handling (values below are *proposed, not in PL table*):** the rampage id resolves
to the **adult** reading (asset evidence below) → §9 Wrathful; the three creatures take the
group's animal-tier option.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `vampa_broly_rampage` | 112,000,000,000,000,000,000 | 56,000,000,000,000,000,000 / 5,600,000,000,000,000,000 / 5,600,000,000,000,000,000 | = PL | the group's *adult Wrathful state* reading confirmed by assets: the entity class is `BrolyRampage` (registered MONSTER) inside the **adult** Vampa spar module (`Vampa.class`, "after 30 seconds he loses control") → **Wrathful 112,000,000,000,000,000,000 (§9)**; the infant reading (Movie 20 note 920–10_000 / Great Ape 100_000) is rejected — wrong body |
| `vampa_ba` | 100 | 50 / 5 / 5 | = PL | the group's animal-tier option (G1 tier, Giran §1) — Vampa wildlife, not a quest KILL target |
| `vampa_beast` | 100 | 50 / 5 / 5 | = PL | animal tier (G1, Giran §1) — Vampa wildlife (the great beast of the pits) |
| `vampa_goliamite` | 100 | 50 / 5 / 5 | = PL | animal tier (G1, Giran §1) — the pit beasts (`VampaBeasts.class`); no Vampa creature rows exist |

#### G19 — DBS-manga Moro arc (1)

**Decided handling (value below is *proposed, not in PL table*):** the Moro arc is outside
every section of `power_levels.md`, so the nearest-canon-analog is by **role**: a
rank-and-file alien soldier → **Frieza's soldiers (rank-and-file) 1,500 (§3)**.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_morosoldier` | 1,500 | 750 / 75 / 75 | = PL | role anchor: rank-and-file alien soldier (display "Moro's Soldier") → Frieza's soldiers §3; tagged `entities_monster`, no quest KILL rows |

#### G20 — Gomah's soldiers (2)

**Decided handling (values below are *proposed, not in PL table*):** the group's band
**Panzy 2,500,000 (§10) … Gomah (base) 2,000,000,000 (§10)** → the artifact's midpoint
convention gives **1,001,250,000** (both ids share it — the two soldiers are identical
"Gomah Soldier" grunts, display-confirmed).

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_gomah_soldier_1` | 1,001,250,000 | 500,625,000 / 50,062,500 / 50,062,500 | = PL | G20 band midpoint (2.5M + 2B) / 2 — exact midpoint, all integers (divisible by 20) |
| `saga_gomah_soldier_2` | 1,001,250,000 | 500,625,000 / 50,062,500 / 50,062,500 | = PL | identical soldier — same row |

#### G21 — Resurrection F minor cast (3)

**Decided handling (values below are *proposed, not in PL table*):** the group's anchors —
Sorbet at the rank-and-file commander tier, and the two named elites on the Ginyu-Force ladder
(the only tabulated "strong soldier" rows), since RoF itself has no section.

| id | decided PL | health / melee / ki | BP check | reasoning |
|---|---|---|---|---|
| `saga_rof_sorbet` | 1,500 | 750 / 75 / 75 | = PL | the group's anchor: ≈ Frieza's soldiers 1,500 §3 (commander tier of the rank-and-file; "barely a fighter") |
| `saga_rof_shisami` | 40,000 | 20,000 / 2,000 / 2,000 | = PL | named elite with no plausible row → the Ginyu-Force ladder's entry rung **Recoome 40,000 (§3)** (subordinate elite) |
| `saga_rof_tagoma` | 120,000 | 60,000 / 6,000 / 6,000 | = PL | "story-strong" per the group → the ladder's top **Captain Ginyu 120,000 (§3)**: the only tabulated strong-soldier anchor (Frieza's current right-hand) |

---

## 5. Per-layer application

### 5.1 Layer 2 — `config/dragonminez/entities.json` (16 entries)

Provenance: read from the live instance (`DBA Micro\config\dragonminez\entities.json`,
`configVersion 2.2.1`, `defaultEntityStats`). This config wins over registry defaults, so
these 16 rows are the only nature-mob values that need changing today.

| id | old health/melee/ki | new health/melee/ki | basis |
|---|---|---|---|
| `dragonminez:bandit` | 75 / 10 / 0 | **decided 10 / 1 / 1** | G3 **ruled PL 20** (Yamcha teen 20, §1) — *proposed, not in PL table* |
| `dragonminez:saga_ogre_blue` | 200 / 20 / 0 | **decided 150 / 15 / 15** | G9 decided PL 300 = config-implied BP (200 + 5·20 + 5·0) — *proposed, not in PL table* (no canon number exists) |
| `dragonminez:saga_ogre_red` | 200 / 20 / 0 | **decided 150 / 15 / 15** | G9 decided PL 300 — *proposed, not in PL table* |
| `dragonminez:dino1` | 100 / 8 / 0 | **decided 50 / 5 / 5** | G1 animal tier (Giran 100, §1) — *proposed, not in PL table* |
| `dragonminez:dino2` | 150 / 12 / 0 | **decided 50 / 5 / 5** | G1 — *proposed, not in PL table* |
| `dragonminez:dino3` | 75 / 10 / 0 | **decided 50 / 5 / 5** | G1 — *proposed, not in PL table* |
| `dragonminez:dinokid` | 30 / 4 / 0 | **decided 25 / 3 / 3** | G1 half tier (PL 50, owner spec) — *proposed, not in PL table* (2.5 → 3, half-up) |
| `dragonminez:sabertooth` | 30 / 5 / 0 | **decided 50 / 5 / 5** | G1 — *proposed, not in PL table* |
| `dragonminez:giant_fish` | 80 / 8 / 0 | **decided 50 / 5 / 5** | G1 — *proposed, not in PL table* |
| `dragonminez:giant_turtle` | 40 / 0 / 0 | **unchanged (excluded)** | §2.4 Uncertain — lean non-combat |
| `dragonminez:red_ribbon_soldier` | 40 / 5 / 0 | **decided 40 / 4 / 4** | G2 tier (Android 8 80, §1) — *proposed, not in PL table* |
| `dragonminez:robot1` | 120 / 15 / 0 | **decided 40 / 4 / 4** | G2 — *proposed, not in PL table* (current 120 HP implies BP ≈195 vs. tier 80) |
| `dragonminez:robot2` | 120 / 15 / 0 | **decided 40 / 4 / 4** | G2 — *proposed, not in PL table* |
| `dragonminez:robot3` | 120 / 15 / 0 | **decided 40 / 4 / 4** | G2 — *proposed, not in PL table* |
| `dragonminez:mini_buu` | 60 / 8 / 6 | **decided 65 / 7 / 7** | G3 decided PL 130 = config-implied BP (60 + 5·8 + 5·6) — *proposed, not in PL table* (Fat-Buu 16B rejected: it is a common Sacred-Kai biome spawn) |
| `dragonminez:mini_janemba_stampede` | 20 / 2 / 0 | **unchanged (excluded)** | §2.4 Uncertain — lean stamp/summon |

Note on the two ogres: the digest's claim that `entities.json` holds "16 nature-mob entries"
holds, but only 11 of the 16 are nature mobs; the other 5 are the two ogres, `mini_buu`, the
stampede and the turtle. After the finalize pass only **two** rows above stay non-derived
(the stampede and the turtle — both excluded by §2.4); the ogres and `mini_buu` now carry
decided PLs (300 / 130, config-implied battle power), so every layer-2 row is either derived
or explicitly excluded.

### 5.2 Layer 3 — quest KILL objectives

**Rewrite rule (fixed values, W2 scaling out of scope):** *every* quest KILL objective's
`hp` / `melee` / `ki` is replaced by the **derived fixed triple of the target id's row**
(§3 table above), i.e. `0.5·PL / 0.05·PL / 0.05·PL`, rounded as in §1 — regardless of which
saga the quest sits in. Quest rows whose target has no §3 row are **left untouched** (or
dropped to the registry default): §4 now carries decided values for every one of those ids
(all *proposed, not in PL table*), but wiring §4 triples into layer 3 is deferred to the
landing pass (W1 is values-only — whether §4 targets get rewritten too is a landing-plan
call). Rows with empty hp/melee/ki (e.g.
`dmzsparking/sidequests/combat/bandits_in_the_hills.json`,
`sidequests/combat/yamcha_desert_bandit.json`) already fall through to layer 1 and stay
untouched.

**Layer-3 observation (rank oddity, note only):** in today's shipped quest rows Haze
Shenron's KILL HP (1_571_000, `saga_gt/32`) *exceeds* the base HP of Rage / Oceanus /
Naturon / Nuova (839k–975k) even though Haze (Two-Star) is canonically the weakest shadow
dragon. The rewrite replaces both sides with derived triples (Haze 10M / Rage 2.5M /
Naturon 3.5M / Oceanus 30B / Nuova 30B), which fixes the Oceanus/Nuova inversion but still
reads Haze above Rage and Naturon — that comes straight from §8's own mixed sourcing (PPL
gives Haze 20M while Rage is 5M and Naturon 7M; Confidence #10), so it is a PL-table issue,
not a mapping one. Recorded here per the owner's layer-3 note request; no value changes.

Ten old→new examples spanning classic → Tournament of Power (old values from
`inv\world_kills.csv` / `inv\sparking_quests_kills.csv`):

| quest / target | arc | old hp / melee / ki | new hp / melee / ki (PL) |
|---|---|---|---|
| `saga_classic/04_bandit_yamcha` → `dragonminez:saga_teen_yamcha` | classic | 260 / 10 / 8 | **10 / 1 / 1** (PL 20, §1) |
| `saga_classic/08_kame_house_sparring` → `dragonminez:saga_kid_goku` | classic | 340 / 10 / 8 | **90 / 9 / 9** (PL 180, §1) |
| `saga_saiyan/01_defeat_raditz` → `dragonminez:saga_raditz` | saiyan | 1,800 / 90 / 140 | **750 / 75 / 75** (PL 1,500, §2) |
| `saga_saiyan/11_face_vegeta` → `dragonminez:saga_vegeta` | saiyan | 3,800 / 150 / 200 | **9,000 / 900 / 900** (PL 18,000, §2) |
| `saga_frieza` → `dragonminez:saga_frieza_first` | frieza | 20,000 / 500 / 450 | **265,000 / 26,500 / 26,500** (PL 530,000, §3) |
| `saga_android` → `dragonminez:saga_cell_perfect` | android | 156,240 / 6,260 / 5,750 | **1,750,000,000 / 175,000,000 / 175,000,000** (PL 3.5B, §4) |
| `saga_buu/34_destroy_kid_buu` → `dragonminez:saga_kidbuu` | buu | 582,750 / 24,570 / 22,190 | **25,000,000,000 / 2,500,000,000 / 2,500,000,000** (PL 50B, §5) |
| `saga_gt/44_gogeta_super_saiyan_4` → `dragonminez:saga_gogeta_ssj4` | gt | 2,845,000 / 119,540 / 108,180 | **6,000,000,000,000,000 / 600,000,000,000,000 / 600,000,000,000,000** (PL 12 quadrillion, §8) |
| `dmzsparking/quests/saga_beerus/02_god_of_destruction` → `dmzsparking:saga_beerus` | super (BoG) | 3,400,000 / 140,000 / 127,000 | **5,000,000,000,000,000,000,000 / 500,000,000,000,000,000,000 / 500,000,000,000,000,000,000** (PL 10²², §9 — Confidence #1) |
| `dmzsparking/quests/saga_top/23_the_mightiest` → `dmzsparking:saga_jiren_fp` | ToP | 6,230,000 / 279,000 / 253,890 | **7,000,000,000,000 / 700,000,000,000 / 700,000,000,000** (PL 14 trillion, §9) |

Scale note: classic/saiyan ladders barely move (the old ladder was roughly PL-shaped);
from Namek onward the canonical scale is orders of magnitude harsher than today's — that is
the intended effect of ground-up rebalancing and must land together with W2 scaling and
DMZ player growth (w1map.md's calibration pass).

### 5.3 Layer 4 — `apothicdmz` bosses (23)

Provenance: `DBA Micro\config\apothicdmz-common.toml` `[bosses.*]` — "base max health
before Apotheosis rarity modifiers". apothicdmz writes `MAX_HEALTH ← health`,
`ATTACK_DAMAGE ← meleeDamage`, `KI_BLAST_DAMAGE ← kiDamage` at entity join (HIGHEST), then
Apotheosis rarity modifiers apply on top. New triple = derived health/melee/ki.

| boss id | old base hp / melee / ki | new base hp / melee / ki | PL |
|---|---|---|---|
| `saga_raditz` | 225 / 11 / 20 | 750 / 75 / 75 | 1,500 (§2) |
| `saga_nappa` | 488 / 30 / 46 | 2,000 / 200 / 200 | 4,000 (§2) |
| `saga_vegeta` | 780 / 46 / 69 | 9,000 / 900 / 900 | 18,000 (§2) |
| `saga_ozaruvegeta` | 1,625 / 91 / 91 | 90,000 / 9,000 / 9,000 | 180,000 (§2) |
| `saga_ginyu` | 3,536 / 188 / 167 | 60,000 / 6,000 / 6,000 | 120,000 (§3) |
| `saga_frieza_first` | 4,641 / 232 / 214 | 265,000 / 26,500 / 26,500 | 530,000 (§3) |
| `saga_frieza_second` | 6,393 / 364 / 311 | 500,000 / 50,000 / 50,000 | 1,000,000 (§3) |
| `saga_frieza_third` | 9,393 / 464 / 411 | 1,000,000 / 100,000 / 100,000 | 2,000,000 (§3) |
| `saga_frieza_base` | 15,470 / 719 / 625 | 1,500,000 / 150,000 / 150,000 | 3,000,000 (§3) |
| `saga_frieza_fp` | 18,785 / 884 / 750 | 60,000,000 / 6,000,000 / 6,000,000 | 120,000,000 (§3) |
| `saga_a17` | 61,250 / 2,550 / 2,720 | 160,000,000 / 16,000,000 / 16,000,000 | 320,000,000 (§4) |
| `saga_a18` | 52,500 / 2,100 / 1,870 | 140,000,000 / 14,000,000 / 14,000,000 | 280,000,000 (§4) |
| `saga_cell_imperfect` | 54,250 / 2,175 / 1,955 | 125,000,000 / 12,500,000 / 12,500,000 | 250,000,000 (§4) |
| `saga_cell_semiperfect` | 73,500 / 2,850 / 2,635 | 400,000,000 / 40,000,000 / 40,000,000 | 800,000,000 (§4) |
| `saga_cell_perfect` | 108,500 / 4,350 / 3,995 | 1,750,000,000 / 175,000,000 / 175,000,000 | 3.5B (§4) |
| `saga_cell_superperfect` | 143,500 / 5,850 / 5,270 | 4,000,000,000 / 400,000,000 / 400,000,000 | 8B (§4) |
| `saga_vegeta_majin` | 168,000 / 7,050 / 6,375 | 6,000,000,000 / 600,000,000 / 600,000,000 | 12B (§5) |
| `saga_buufat` | 218,750 / 9,150 / 8,330 | 8,000,000,000 / 800,000,000 / 800,000,000 | 16B (§5) |
| `saga_superbuu` | 253,750 / 10,650 / 9,690 | 30,000,000,000 / 3,000,000,000 / 3,000,000,000 | 60B (§5) |
| `saga_superbuu_gohan` | 306,250 / 12,900 / 11,730 | 75,000,000,000 / 7,500,000,000 / 7,500,000,000 | 150B (§5) |
| `saga_kidbuu` | 385,000 / 16,200 / 14,620 | 25,000,000,000 / 2,500,000,000 / 2,500,000,000 | 50B (§5) |
| `saga_broly_lssj` | 647,500 / 27,300 / 24,650 | **2,500,000,000 / 250,000,000 / 250,000,000** | 5,000,000,000 (§7 **Movie 10** — owner-ruled layer-4 choice; old 647,500 kept as the "old" column) |
| `saga_super_janemba` | 612,500 / 25,800 / 23,460 | 37,500,000,000 / 3,750,000,000 / 3,750,000,000 | 75B (§7) |

**Boss-order note (updated by the owner's W1 ruling 3):** the layer-4 Broly boss is **not**
the Movie-8 official row — it is Movie-10 LSSJ **PL 5,000,000,000 → health 2,500,000,000**,
which lands the boss between Perfect Cell (1.75B) and Buu-tier bosses, exactly where §7's
Movie-10 row puts it, and clears the Confidence #5 inversion *for layer 4*. The shared entity
rows `saga_broly_ssj`/`saga_broly_lssj` in §3 stay Movie 8 (875M / 1.4B) — only the boss
config takes the Movie-10 value, and Movie-10 quests (`saga_movies/30`, `32`) override
explicitly at layer 3 (§3.7 notes). Nothing about the mapping or Confidence #5 changed.

### 5.4 Layer 1 — registry defaults (code)

**Statement:** registry defaults (`DBSagasEntity` 300/15/20, `SparkingSagaEntity` 200/20,
~30 special classes, EvilClone 1800/90/140, saibamen 80, ogres 200/20 …) are *fallbacks*.
Any explicit value in layers 2–4 **supersedes** them for that id, and after this artifact the
landing plan (w1digest.md) is that a correction table feeds layers 2–4 for **every** id that
matters — so the registry defaults only ever serve ids nobody wrote down. No code change is
proposed here (W1 is values-only; the registry is code and stays untouched).

**Reconciling 618 (this artifact) vs the harvest's "583 registered mob ids":**

- The 618-line W1 list covers **both namespaces and all entity kinds** (mobs, NPCs,
  projectiles, seats, scenery, summons): 507 combat + 52 NPC + 51 non-combat + 8 uncertain.
- The 583 figure came from a registry harvest whose dump is **not present in `inv\`**
  (the folder holds quest CSVs, decompiled entity text and class trees only), so the delta
  of 35 cannot be closed line-by-line from available evidence. Identified components:
  1. **2 cross-namespace duplicate bare ids** — `master_tien` and `saga_gogeta_ssj` each
     occupy 2 of the 618 lines; a registry harvest keyed on the bare id would count them
     once (618 → 616).
  2. **"mob" scope vs "all entity" scope** — a mob-only count would drop most of the 51
     non-combat ids (projectiles, seats, scenery), while an all-registered-types count would
     add vanilla-namespace ids the W1 list doesn't carry; the two inventories were clearly
     built with different scopes (the 583 figure is neither 616 nor 507).
  3. **Quest-side drift** — proof the inventories differ in content, not just scope:
     `world_kills.csv` targets `dmzsparking:saga_u2_rozie`, which does **not** exist in
     `w1_entity_ids.txt` (the list has `saga_u2_roasie`), and quest rows also carry pseudo
     targets (`#dragonminez:saibamen`, `#dragonminez:red_ribbon_robots`,
     `#dragonminez:frieza_soldiers`). **Resolved (W1 ruling 4):** `saga_u2_rozie` is a
     quest-side typo of `saga_u2_roasie` — sidequest "Ribbons and Light" carries it at world
     file line 26 (`sidequests\combat\dmzsparking_top_ribbons_and_light.json`) *and* in the
     Sparking jar copy (`dmzsparking/sidequests/combat/top_ribbons_and_light.json`), while
     only `roasie` exists in the registry, lang (`entity.dmzsparking.saga_u2_roasie` =
     "Roasie") and geo. **W1's quest-correction pass fixes the id to `saga_u2_roasie`**;
     `saga_u2_roasie` itself gets its normal G15 band decision (42,000, §4 G15).
- **Ask for sign-off:** owner to attach the registry dump (or the harvest command) so the
  35-id delta can be closed exactly; nothing in this artifact depends on the number — all
  618 lines are classified above regardless.

---

## 6. End-to-end worked examples

**Example 1 — `saga_raditz` (T1 direct, official).**
PL 1,500 (Raditz, §2, official — Daizenshuu 7 / Weekly Jump 1991 / Movie 3 pamphlet).
health = 1,500 × 0.5 = **750**; melee = ki = 1,500 × 0.05 = **75**.
BP check = 750 + 5·75 + 5·75 = 750 + 375 + 375 = **1,500 = PL ✓** (+ the constant ~4-point
speed tail the ruling ignores). *Why it's right:* matches w1map.md's approved anchor row
(1,800/90/140 → 750/75/75) and the number is official; DMZ battle power is now literally
Raditz's canon power level, so `/bp` displays, lightmans drops and W2 scaling all read the
same figure.

**Example 2 — `saga_goku_mini_ssj2` (T3 derived).**
§10 has no mini-SSJ2 row, so the form is derived from the tabulated base
**Goku (mini, base) 90,000,000 (§10)** with the official **×100 SSJ2 rule (§11)** →
PL = 9,000,000,000. health = 4,500,000,000; melee = ki = 450,000,000.
BP = 4.5B + 5·450M + 5·450M = 4.5B + 2.25B + 2.25B = **9B = PL ✓**.
*Why it's right:* both citing rows are in the table (§10 base row + §11 multiplier row), the
SSJ ×50 check also holds (90M → 4.5B matches the tabulated SSJ row exactly), and the note
records Confidence #8 — the source blog's own SSJ2/SSJ3 values break these rules, which is
exactly why the derivation (not the blog's numbers) is used.

**Example 3 — `saga_super_pan` (tiny PL, rounding visible).**
PL 15 — **Pan (Super Hero, age 3), §9, community** (Ultra Dragon Ball wiki only; listed in
Confidence's "also single-source weak" line). health = 7.5 → half-up **8**; melee = ki =
0.75 → half-up **1** (min-1 never binds). BP = 8 + 5 + 5 = **18 = PL +3**.
*Why it's right:* it is the only tabulated value for her (quest `42a_pans_training` targets
her), and the +3 delta is the documented, unavoidable cost of rounding half-up on integers
below PL 40 — it is 0.03% and shows up honestly in the BP column instead of being hidden.

**Example 4 — `saga_broly_lssj` (official row that conflicts with the ladder).**
PL 1,400,000,000 — **Broly (Movie 8, Legendary Super Saiyan), §7, official** (V-Jump 2004).
health = 700,000,000; melee = ki = 70,000,000. BP = 700M + 350M + 350M = **1.4B = PL ✓**.
*Why it's right (and how the layer-4 conflict was resolved):* the number is official and the
mapping is exact, but Confidence #5 says this value cannot be reconciled with community
Cell/Buu scaling. The artifact keeps the **shared entity row at Movie 8** (875M / 1.4B — the
canon row, reused by Movie-10 quests that override at layer 3), and per the owner's W1
ruling 3 the **layer-4 `apothicdmz` boss takes Movie-10 LSSJ PL 5,000,000,000 → health
2,500,000,000** (§5.3) — one row choice, not a formula change, and it puts the boss between
Perfect Cell (1.75B) and the Buu bosses. The restricted state is decided separately:
`saga_broly_ssj_restricted` = 1_750 (§4 G11).

**Example 5 — `saga_gt_dragon5fp` (note-derived state value).**
Identity first: `dmzsparking/saga_gt/21_rage_shenron_charged` targets
`saga_gt_dragon5fp` → this is **Rage Shenron**, and the charged state is the row note's
"Electric Slime giant form 50_000_000_000_000" → PL 50,000,000,000,000 (§8, community —
PPL wiki). health = 25T; melee = ki = 2.5T. BP = 25T + 12.5T + 12.5T = **50T = PL ✓**.
*Why it's right:* the number is physically in `power_levels.md` (row note of Rage Shenron),
the identity is pinned by a quest file name in `inv\`, and the sibling rows agree
(`saga_wu_xing_long` base 5M ↔ dmzsparking `saga_gt_dragon5` base 5M).

---

## 7. Top issues for owner review (in priority order) — status after the W1 finalize pass

1. **Ōzaru ×40 in the brief vs ×10 in the table — doc-side RESOLVED; the brief itself still
   needs a one-line correction (external, owner action).** `power_levels.md` §11 says
   **×10 (official, manga ch.233)** and the table's own Great Ape rows (Goku 10→100, Vegeta
   18k→180k, Gohan 981→9_810) confirm ×10; the artifact used the table (only permitted
   source). **No number in this artifact changes either way** — every ape id maps to a
   tabulated row, and the one new ape value (`saga_saiyan_oozaru` 12_000, §4 G6) uses the
   table's own ×10 rule. Nothing in this document depends on the brief's ×40.
2. **GT shadow-dragon identities (9 rows) — RESOLVED: identity confirmed.** The
   quest-sequence-parity hypothesis is **CONFIRMED** by three independent sources: DMZ quest
   titles 32–39 ("The Two-Star Dragon" … "Omega Shenron"), Sparking quest parity
   (`19_haze_shenron` … `31`) and the Kanzenshuu star chart — all eight match canon exactly,
   no contradictions (`liang` = Haze/Two-Star, `wu` = Rage/Five-Star, `liu` =
   Oceanus/Six-Star, `qi` = Naturon/Seven-Star, `neo` = Nuova/Four-Star — display "Neo" is a
   mangling, `eis` = Eis/Three-Star, `syn` = Syn/One-Star, `omega` = Omega). Values unchanged;
   "identity confirmed" notes added in §3.8; the two absorbed-state questions are resolved by
   quest-title parity (`25_naturon_the_devourer` = Pan-absorbed 70T,
   `26_naturon_laid_bare` = 35B; the dragonminez-side single `qi_xing_long_transformed` takes
   the devourer state).
3. **Movie 8 vs Movie 10 Broly reuse (4 rows) + the Confidence #5 boss inversion — RESOLVED
   by owner ruling 3.** The shared entity rows stay Movie 8 (875M / 1.4B, §3.7), Movie-10
   quests (`saga_movies/30`, `32`) override explicitly at layer 3, the layer-4 `apothicdmz`
   boss takes Movie-10 LSSJ **PL 5,000,000,000 → health 2,500,000,000** (§5.3; the old
   647,500 stays in the old column), and `saga_broly_ssj_restricted` is decided **1_750**
   (§4 G11). Confidence #5 itself (the table's official 1.4B) is unchanged and stays flagged
   in `power_levels.md`, where it belongs.
4. **182 of 507 combat ids (36%) have no PL row — RESOLVED: every id in §4 G1–G21 now has a
   decided value or a decided exclude** (owner ruling 1 granted best-effort for all groups).
   The 10 layer-2-blocking `entities.json` entries all carry decided triples (§5.1), so
   nothing blocks layer 2; 31 ids are decided **exclude** as quest actors (G8's 23
   civilians, G4's two innocents, G9's pets/Zenos/Zuno/guards) and keep their quest-set
   values; the other 151 carry decided PLs. The §3/§4 coverage split is unchanged (no id
   moved sections) — every decided value stays labeled *proposed, not in PL table* pending
   sign-off of this pass.
5. **Inventory reconciliation + identity stragglers.**
   (a) **STILL OPEN (owner action) — the only genuinely open item in this document:** 618 vs
       583 cannot be closed without the registry dump (§5.4). The `saga_u2_rozie` drift that
       illustrated the disagreement is resolved: the quest-correction pass fixes the typo to
       `saga_u2_roasie` (§5.4), which takes its normal G15 band value.
   (b) **RESOLVED — identity calls:** `saga_majunia` / `saga_majunia_giant` /
       `saga_cl_giant_piccolo` = Ma Junior (Piccolo Jr., 23rd Budokai), **ruled PL 322**;
       `saga_goku_daima*` / `saga_vegeta_daima*` = **adult** forms (scene aliases
       `goku_dm_big`/`vegeta_dm_big`) → GT-continuity values, Missing #4 (§3.10);
       `saga_super_goku` = base 70M with `_farmer`/`_sab`/`_whis` inheriting; 
       `saga_vegeta_mid_ssg2` = SSJ Grade 2 → 1.2B; `bio_cell_jr` = Cell Jr. → 2.5B.
   (c) **RESOLVED — base-form gaps, owner-ruled:** `gohan_end_base` 80M (Cell-era base
       carried into the Buu era), `gohan_mid_base` 80M, `vegeta_mid_base` 16M (§4 G12).
   (d) **RESOLVED — remaining form/identity calls settled in this pass:** `saga_super_gohan`
       = base (sibling `_ssj`/`_beast`/`_top` ids) → 80M; `saga_super_piccolo_giant` =
       Orange Piccolo (display) → 12.05e24; the Gogeta base/Blue pairs on §11's
       Gogeta = Vegito rule (§4 G16); era confirmations for `gohan_end` (Buu),
       `gohan_mid` and `vegeta_mid` (Cell) added to the §3 rows (tournament configs + tags +
       displays).
   (e) **STILL OPEN (owner classification) — unchanged by this pass:** the 8 Uncertain-bucket
       ids in §2.4 (`cc_namekian`, `giant_turtle`, `mini_janemba_stampede`, `fighter`,
       `companion`, `seal_keeper`, `school_figure`, `ship_guest`) await owner
       reclassification; none of them receives derived stats either way.
6. **Found & fixed during re-verification — seven §3 rows carried digit-count errors vs
   `power_levels.md`** (the only permitted source): `saga_super_vados` (1.54e18 →
   1.54e19), `saga_mv_broly_lssj` + `saga_super_broly_lssj` (1.12e28 → 1.12e25 = the
   "11.2 septillion" the row's own note claims), `saga_mv_cell_max` + `saga_super_cell_max`
   (1.2e28 → 1.2e25), `saga_super_gohan_beast` (2.1528e28 → 2.1528e25) and
   `saga_super_piccolo_orange` (1.205e27 → 1.205e25 = the 12.05e24 its own note claims).
   Each row's health/melee/ki had been computed consistently from the *wrong* PL; all seven
   are corrected in place with the correction marked in the row note, and §4 G16's
   `saga_super_piccolo_giant` follows the corrected Orange row. Every other §3 row was
   re-checked against `power_levels.md` title-for-title: 272 rows now match exactly, and the
   remaining 52 are note-derived / split-multi-value / derived rows whose offsets are all
   documented in their own notes (midpoints, row-note states, ×50/×100 derivations).

*Method, counts and every number above are reproducible from `power_levels.md` + the
`inv\` CSVs; proposals are labeled where they appear.*

## 8. Expandedworlds worldboss roster - 17 ids (issue #67, owner sign-off 2026-12-18)

Companion to expandedworlds#21; the sign-off table lives in `power_levels.md` §12.1. Each
provisional roster id derives from its mapped canon row through the §1 mapping
(`health = 0.5 x PL`, `melee = ki = 0.05 x PL`, half-up), `BP = PL`, no boss override.

| id | source row (§section) | PL | health / melee / ki | BP check | notes |
|---|---|---|---|---|---|
| `dragonminez_expandedworlds:perfect_cell` | `saga_cell_perfect` (§4) | 3,500,000,000 | 1,750,000,000 / 175,000,000 / 175,000,000 | = PL | phase → Super Perfect (8,000,000,000 signed for DMZ's id) |
| `dragonminez_expandedworlds:frieza_final` | `saga_frieza_base` (§3) | 3,000,000 | 1,500,000 / 150,000 / 150,000 | = PL | final form, initial (100% = 120,000,000) |
| `dragonminez_expandedworlds:majin_buu` | `saga_buufat` (§5) | 16,000,000,000 | 8,000,000,000 / 800,000,000 / 800,000,000 | = PL | fat, initial |
| `dragonminez_expandedworlds:nappa` | `saga_nappa` (§2) | 4,000 | 2,000 / 200 / 200 | = PL | phase → Great Ape: no signed row (own sign-off only if a separate id ships) |
| `dragonminez_expandedworlds:emperor_pilaf` | `saga_pilaf_robot` (G8b) | 210 | 105 / 11 / 11 | = PL +5 | Cyborg Tao 210 mecha anchor; on-foot Pilaf is a G8 story-actor exclusion (no row) |
| `dragonminez_expandedworlds:tao_pai_pai` | `saga_tao_pai_pai` (§1) | 110 | 55 / 6 / 6 | = PL +5 | phase → Cyborg Tao (210 signed for DMZ's id) |
| `dragonminez_expandedworlds:android_13` | `saga_a13` (G11) | 400,000,000 | 200,000,000 / 20,000,000 / 20,000,000 | = PL | Android 16 anchor (movie androids untabulated) |
| `dragonminez_expandedworlds:omega_shenron` | `saga_omega_shenron` (§8) | 1,000,000,000,000,000 | 500,000,000,000,000 / 50,000,000,000,000 / 50,000,000,000,000 | = PL | - |
| `dragonminez_expandedworlds:cell_max` | `saga_mv_cell_max` (§9) | 12,000,000,000,000,000,000,000,000 | 6,000,000,000,000,000,000,000,000 / 600,000,000,000,000,000,000,000 / 600,000,000,000,000,000,000,000 | = PL | mv/super ids share the value (two ids, one row) |
| `dragonminez_expandedworlds:goku_black` | `dmzsparking:saga_goku_black` (§9) | 90,000,000 | 45,000,000 / 4,500,000 / 4,500,000 | = PL | base; phase → fused form: no signed row |
| `dragonminez_expandedworlds:jiren` | `dmzsparking:saga_jiren` (§9) | 12,000,000,000,000 | 6,000,000,000,000 / 600,000,000,000 / 600,000,000,000 | = PL | base / suppressed (full power 14,000,000,000,000) |
| `dragonminez_expandedworlds:hirudegarn` | `saga_hirudegarn` (§7) | 30,000,000,000 | 15,000,000,000 / 1,500,000,000 / 1,500,000,000 | = PL | complete / 1st form; phase → Super 60,000,000,000 |
| `dragonminez_expandedworlds:super_17` | `saga_super_17` (§8) | 40,000,000,000,000 | 20,000,000,000,000 / 2,000,000,000,000 / 2,000,000,000,000 | = PL | - |
| `dragonminez_expandedworlds:dr_wheelo` | `saga_dr_wheelo` (§7) | 39,000 | 19,500 / 1,950 / 1,950 | = PL | - |
| `dragonminez_expandedworlds:garlic_jr` | `saga_garlick_jr` (G11) | 1,000,000 | 500,000 / 50,000 / 50,000 | = PL | phase → transformed 3,000,000 |
| `dragonminez_expandedworlds:lord_slug` | `saga_slug` (§7) | 2,600,000 | 1,300,000 / 130,000 / 130,000 | = PL | phase → giant 5,200,000 |
| `dragonminez_expandedworlds:bojack` | `saga_bojack` (§7) | 2,700,000,000 | 1,350,000,000 / 135,000,000 / 135,000,000 | = PL | phase → transformed 4,320,000,000 |





