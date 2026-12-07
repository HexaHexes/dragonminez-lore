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
| `saga_cell_jr` | Cell Jr. (each) (§4) | community | 2,500,000,000 | 1,250,000,000 | 125,000,000 | 125,000,000 | = PL | - |
| `saga_cell_superperfect` | Super Perfect Cell (§4) | community | 8,000,000,000 | 4,000,000,000 | 400,000,000 | 400,000,000 | = PL | - |
| `saga_gohan_mid_ssj` | Gohan (Super Saiyan, post-RoSaT) (§4) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | mid = Cell era |
| `saga_gohan_mid_ssj2` | Gohan (Super Saiyan 2) (§4) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | - |
| `saga_gohan_end_ssj` | Gohan (Super Saiyan, post-RoSaT) (§4) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | T2 cross-era (Buu-era SSJ Gohan untabulated) |
| `saga_gohan_end_ssj2` | Gohan (Super Saiyan 2) (§4) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | T2 cross-era |
| `saga_goku_end_ssj` | Goku (Super Saiyan, Cell Games) (§4) | community | 3,000,000,000 | 1,500,000,000 | 150,000,000 | 150,000,000 | = PL | T2 cross-era: last tabulated SSJ1 Goku; §5 has no SSJ1 row |
| `saga_vegeta_mid_ssj` | Vegeta (Super Saiyan, post-RoSaT) (§4) | community | 800,000,000 | 400,000,000 | 40,000,000 | 40,000,000 | = PL | - |
| `saga_vegeta_mid_ssg2` | Vegeta (Super Saiyan Grade 2 / Ascended) (§4) | community | 1,200,000,000 | 600,000,000 | 60,000,000 | 60,000,000 | = PL | id read as "ss g2" = Grade 2 (Cell era); if SSJ2 is meant → §5 Majin Vegeta 12B |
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
| `worldboss_turles` | Turles (base) (§7) | community | 380,000 | 190,000 | 19,000 | 19,000 | = PL | note-derived: row note PPL wiki 1st fruit 380_000 — world boss = fruit state |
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
| `worldboss_janemba_fat` | Janemba (fat) (§7) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | - |
| `saga_super_janemba` | Janemba (Super) (§7) | community | 75,000,000,000 | 37,500,000,000 | 3,750,000,000 | 3,750,000,000 | = PL | - |
| `worldboss_super_janemba` | Janemba (Super) (§7) | community | 75,000,000,000 | 37,500,000,000 | 3,750,000,000 | 3,750,000,000 | = PL | - |
| `saga_hirudegarn` | Hirudegarn (complete / 1st form) (§7) | community | 30,000,000,000 | 15,000,000,000 | 1,500,000,000 | 1,500,000,000 | = PL | Confidence #6 (~300× spread) |
| `saga_hirudegarn_incomplete1` | Hirudegarn (half — upper or lower) (§7) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | Confidence #6; row covers upper OR lower half |
| `saga_hirudegarn_incomplete2` | Hirudegarn (half — upper or lower) (§7) | community | 15,000,000,000 | 7,500,000,000 | 750,000,000 | 750,000,000 | = PL | Confidence #6; the two halves are one row |
| `saga_super_hirudegarn` | Hirudegarn (super / 2nd form) (§7) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | Confidence #6 |
| `saga_broly_base` | Broly (Movie 8, base) (§7) | community | 17,500,000 | 8,750,000 | 875,000 | 875,000 | = PL | quest `23_broly_base` (Movie 8 arc) |
| `saga_broly_ssj` | Broly (Movie 8, Super Saiyan) (§7) | community | 875,000,000 | 437,500,000 | 43,750,000 | 43,750,000 | = PL | ×50 of base ✓; id also reused by Movie 10 quest `30` (row: Movie 10 SSJ 3_125_000_000) — quest override advised |
| `saga_broly_lssj` | Broly (Movie 8, Legendary Super Saiyan) (§7) | official | 1,400,000,000 | 700,000,000 | 70,000,000 | 70,000,000 | = PL | Confidence #5; also reused by Movie 10 quest `32` (row: Movie 10 LSSJ 5_000_000_000) |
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
| `saga_liang_xing_long` | Haze Shenron (§8) | community | 20,000,000 | 10,000,000 | 1,000,000 | 1,000,000 | = PL | identity by quest order (`saga_gt/32` vs `dmzsparking/19_haze_shenron`); star suffix does NOT match GT canon — owner confirm |
| `saga_wu_xing_long` | Rage Shenron (§8) | community | 5,000,000 | 2,500,000 | 250,000 | 250,000 | = PL | quest `33` vs `dmzsparking/20_rage_shenron` |
| `saga_wu_xing_long_transformed` | Rage Shenron (§8) | community | 50,000,000,000,000 | 25,000,000,000,000 | 2,500,000,000,000 | 2,500,000,000,000 | = PL | note-derived: Electric Slime giant form 50_000_000_000_000 (`dmzsparking/21_rage_shenron_charged`) |
| `saga_liu_xing_long` | Oceanus Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | quest `34` vs `dmzsparking/22_oceanus_shenron` |
| `saga_liu_xing_long_transformed` | Oceanus Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | true form has no separate value in §8 → same row |
| `saga_qi_xing_long` | Naturon Shenron (§8) | community | 7,000,000 | 3,500,000 | 350,000 | 350,000 | = PL | quest `35` vs `dmzsparking/24_naturon_shenron` |
| `saga_qi_xing_long_transformed` | Naturon Shenron (§8) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | note-derived: Pan-absorbed 70_000_000_000_000 (alt: mole-absorbed 35_000_000_000) — owner confirm |
| `saga_neo_shenron` | Nuova Shenron (§8) | community | 60,000,000,000 | 30,000,000,000 | 3,000,000,000 | 3,000,000,000 | = PL | "Neo" = Nuova; quest `36` vs `dmzsparking/27_nuova_shenron` |
| `saga_neo_shenron_transformed` | Nuova Shenron (§8) | community | 60,000,000,000,000 | 30,000,000,000,000 | 3,000,000,000,000 | 3,000,000,000,000 | = PL | note-derived: true form 60_000_000_000_000 |
| `saga_eis_shenron` | Eis Shenron (§8) | community | 30,000,000,000,000 | 15,000,000,000,000 | 1,500,000,000,000 | 1,500,000,000,000 | = PL | - |
| `saga_syn_shenron` | Syn Shenron (§8) | community | 100,000,000,000,000 | 50,000,000,000,000 | 5,000,000,000,000 | 5,000,000,000,000 | = PL | - |
| `saga_omega_shenron` | Omega Shenron (§8) | community | 1,000,000,000,000,000 | 500,000,000,000,000 | 50,000,000,000,000 | 50,000,000,000,000 | = PL | = 10× Syn (GT Perfect Files rule) |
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
| `saga_gt_dragon7t` | Naturon Shenron (§8) | community | 35,000,000,000 | 17,500,000,000 | 1,750,000,000 | 1,750,000,000 | = PL | note-derived mole-absorbed (quest `26_naturon_laid_bare`) — owner confirm which absorbed state is which |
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
| `saga_super_vados` | Vados (§9) | community | 1,540,000,000,000,000,000 | 770,000,000,000,000,000 | 77,000,000,000,000,000 | 77,000,000,000,000,000 | = PL | Confidence #1 (same internal inconsistency vs Whis) |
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
| `saga_mv_broly_lssj` | Broly (DBS, Legendary / Full Power) (§9) | community | 11,200,000,000,000,000,000,000,000,000 | 5,600,000,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000,000 | = PL | 11.2 septillion |
| `saga_mv_cell_max` | Cell Max (full power) (§9) | community | 12,000,000,000,000,000,000,000,000,000 | 6,000,000,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000,000 | = PL | initial 46e18 / self-destruct 36e19 in row note |
| `saga_mv_gamma1` | Gamma 1 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | peak vs Cell Max (starts at 200_000_000_000_000) |
| `saga_mv_gamma2` | Gamma 2 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | - |
| `saga_super_broly` | Broly (DBS, base) (§9) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | quest `41a_the_saiyan_from_exile` = first (base) state |
| `saga_super_broly_ikari` | Broly (DBS, Wrathful) (§9) | community | 112,000,000,000,000,000,000 | 56,000,000,000,000,000,000 | 5,600,000,000,000,000,000 | 5,600,000,000,000,000,000 | = PL | quest `41b/c` = ikari/wrath state |
| `saga_super_broly_ssj` | Broly (DBS, Super Saiyan) (§9) | community | 7,000,000,000,000,000,000,000 | 3,500,000,000,000,000,000,000 | 350,000,000,000,000,000,000 | 350,000,000,000,000,000,000 | = PL | quest `41d_unstoppable` |
| `saga_super_broly_lssj` | Broly (DBS, Legendary / Full Power) (§9) | community | 11,200,000,000,000,000,000,000,000,000 | 5,600,000,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000,000 | 560,000,000,000,000,000,000,000,000 | = PL | quest `41e_gogeta` |
| `saga_super_cell_max` | Cell Max (full power) (§9) | community | 12,000,000,000,000,000,000,000,000,000 | 6,000,000,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000,000 | 600,000,000,000,000,000,000,000,000 | = PL | same value as `saga_mv_cell_max` (two ids, one row) |
| `saga_super_gamma1` | Gamma 1 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | same value as `saga_mv_gamma1` |
| `saga_super_gamma2` | Gamma 2 (§9) | community | 95,000,000,000,000,000,000,000 | 47,500,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | 4,750,000,000,000,000,000,000 | = PL | same value as `saga_mv_gamma2` |
| `saga_super_gohan_beast` | Gohan (Beast) (§9) | community | 21,528,000,000,000,000,000,000,000,000 | 10,764,000,000,000,000,000,000,000,000 | 1,076,400,000,000,000,000,000,000,000 | 1,076,400,000,000,000,000,000,000,000 | = PL | PPL wiki; row note also gives Orange Piccolo 12.05e24 |
| `saga_super_gohan_ssj` | Gohan (Super Saiyan, post-RoSaT) (§9) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | T2 cross-era (Super-era SSJ Gohan untabulated) |
| `saga_super_gohan_top` | Gohan (Super Saiyan, post-RoSaT) (§9) | community | 4,000,000,000 | 2,000,000,000 | 200,000,000 | 200,000,000 | = PL | T2 cross-era (ToP SSJ Gohan untabulated) |
| `saga_super_piccolo_orange` | Orange Piccolo (§9) | community | 1,205,000,000,000,000,000,000,000,000 | 602,500,000,000,000,000,000,000,000 | 60,250,000,000,000,000,000,000,000 | 60,250,000,000,000,000,000,000,000 | = PL | note-derived: value from the Gohan (Beast) row note |
| `saga_super_pan` | Pan (Super Hero, age 3) (§9) | community | 15 | 8 | 1 | 1 | = PL +3 | single weak source (Confidence addendum); quest `42a_pans_training`; half-up on 7.5 |
| `saga_super_goku` | Goku (base, Battle of Gods) (§9) | community | 70,000,000 | 35,000,000 | 3,500,000 | 3,500,000 | = PL | plain id read as base; if SSJ is meant use §4 SSJ 3_000_000_000 |
| `saga_super_goku_ssg` | Goku (Super Saiyan God) (§9) | community | 1,400,000,000,000 | 700,000,000,000 | 70,000,000,000 | 70,000,000,000 | = PL | BoG row (SSG = 1.4T) |
| `saga_super_goku_ssb` | Goku (Super Saiyan Blue, U6 tournament) (§9) | community | 7,650,000,000,000 | 3,825,000,000,000 | 382,500,000,000 | 382,500,000,000 | = PL | chronologically first SSB row; ToP SSB = 11T (no ToP-variant id) |
| `saga_super_vegeta_ssb` | Vegeta (Super Saiyan Blue) (§9) | community | 11,000,000,000,000 | 5,500,000,000,000 | 550,000,000,000 | 550,000,000,000 | = PL | - |
| `saga_super_vegito_ssb` | Vegetto (base, Goku Black arc) (§9) | community | 1,080,000,000,000,000 | 540,000,000,000,000 | 54,000,000,000,000 | 54,000,000,000,000 | = PL | note-derived: Blue 1_080_000_000_000_000 from the row note |
| `vampa_broly` | Broly (DBS, base) (§9) | community | 70,000,000,000,000 | 35,000,000,000,000 | 3,500,000,000,000 | 3,500,000,000,000 | = PL | Vampa-training Broly = base form |

### 3.10 §10 Daima — 36 ids

Header note: §10 tabulates only the **mini (child)** forms of Goku/Vegeta. Both id families
(`saga_goku_daima*` / `saga_goku_mini*`, `saga_vegeta_daima*` / `saga_vegeta_mini*`) carry
exactly the mini form set (Goku base/SSJ/SSJ2/SSJ3/SSJ4, Vegeta base/SSJ/SSJ2/SSJ3), so both
are mapped to the mini rows. If the `*_daima_*` family is meant to be the **adult** Daima
forms, Missing #4 applies (adult Goku SSJ4 / adult Vegeta SSJ3 have no community entries) —
owner call.

| id | PL row (title, §section) | source | PL | health | melee | ki | BP check | notes |
|---|---|---|---|---|---|---|---|---|
| `saga_goku_daima` | Goku (mini, base) (§10) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | quest `daima/daima_goku_full_power` |
| `saga_goku_daima_ssj` | Goku (mini, Super Saiyan) (§10) | community | 4,500,000,000 | 2,250,000,000 | 225,000,000 | 225,000,000 | = PL | - |
| `saga_goku_daima_ssj2` | Goku (mini, base) (§10) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | **DERIVED ×100** (SSJ2 rule §11) — no mini-SSJ2 row; Confidence #8 (blog's own values break the rules) |
| `saga_goku_daima_ssj3` | Goku (mini, Super Saiyan 3) (§10) | community | 180,000,000,000 | 90,000,000,000 | 9,000,000,000 | 9,000,000,000 | = PL | Confidence #8 (breaks ×400: 90M ×400 = 36B) |
| `saga_goku_daima_ssj4` | Goku (mini, Super Saiyan 4) (§10) | community | 9,000,000,000,000 | 4,500,000,000,000 | 450,000,000,000 | 450,000,000,000 | = PL | - |
| `saga_goku_mini` | Goku (mini, base) (§10) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | - |
| `saga_goku_mini_ssj` | Goku (mini, Super Saiyan) (§10) | community | 4,500,000,000 | 2,250,000,000 | 225,000,000 | 225,000,000 | = PL | - |
| `saga_goku_mini_ssj2` | Goku (mini, base) (§10) | community | 9,000,000,000 | 4,500,000,000 | 450,000,000 | 450,000,000 | = PL | **DERIVED ×100** (SSJ2 rule §11) |
| `saga_goku_mini_ssj3` | Goku (mini, Super Saiyan 3) (§10) | community | 180,000,000,000 | 90,000,000,000 | 9,000,000,000 | 9,000,000,000 | = PL | Confidence #8 |
| `saga_goku_mini_ssj4` | Goku (mini, Super Saiyan 4) (§10) | community | 9,000,000,000,000 | 4,500,000,000,000 | 450,000,000,000 | 450,000,000,000 | = PL | - |
| `saga_vegeta_daima` | Vegeta (mini, base) (§10) | community | 84,000,000 | 42,000,000 | 4,200,000 | 4,200,000 | = PL | - |
| `saga_vegeta_daima_ssj` | Vegeta (mini, Super Saiyan) (§10) | community | 4,200,000,000 | 2,100,000,000 | 210,000,000 | 210,000,000 | = PL | ×50 of base — agrees |
| `saga_vegeta_daima_ssj2` | Vegeta (mini, Super Saiyan 2) (§10) | community | 8,400,000,000 | 4,200,000,000 | 420,000,000 | 420,000,000 | = PL | ×100 of base — agrees |
| `saga_vegeta_daima_ssj3` | Vegeta (mini, Super Saiyan 3) (§10) | community | 86,000,000,000 | 43,000,000,000 | 4,300,000,000 | 4,300,000,000 | = PL | - |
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
| `worldboss_gomah` | Gomah (Third Eye, giant / full power) (§10) | community | 18,000,000,000,000 | 9,000,000,000,000 | 900,000,000,000 | 900,000,000,000 | = PL | world boss = full-power state (beats mini SSJ4 9T per row note) |
| `worldboss_tamagami_1` | Tamagami #1 (§10) | community | 40,000,000,000 | 20,000,000,000 | 2,000,000,000 | 2,000,000,000 | = PL | mirrors `saga_tamagami_1` |
| `worldboss_tamagami_1_powered` | Tamagami #1 (§10) | community | 40,000,000,000 | 20,000,000,000 | 2,000,000,000 | 2,000,000,000 | = PL | mirrors `saga_tamagami_1_powered` |
| `worldboss_tamagami_2` | Tamagami #2 (§10) | community | 8,200,000,000 | 4,100,000,000 | 410,000,000 | 410,000,000 | = PL | mirrors `saga_tamagami_2` |
| `worldboss_tamagami_2_powered` | Tamagami #2 (§10) | community | 135,000,000,000 | 67,500,000,000 | 6,750,000,000 | 6,750,000,000 | = PL | mirrors `saga_tamagami_2_powered` |
| `worldboss_tamagami_3` | Tamagami #3 (§10) | community | 90,000,000 | 45,000,000 | 4,500,000 | 4,500,000 | = PL | mirrors `saga_tamagami_3` |
| `worldboss_tamagami_3_powered` | Tamagami #3 (§10) | community | 562,500,000 | 281,250,000 | 28,125,000 | 28,125,000 | = PL | mirrors `saga_tamagami_3_powered` |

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
character/form (T4). Each id sits in exactly one group; the group states the why and the
proposed handling. **All proposals are labeled: proposed, not in PL table** — owner sign-off
decides. Where I give a derived-looking number it is either taken from a *row note* of a
named row or arithmetically inverted from a named row, and it is marked as a proposal, never
as canon.

*Parsing note:* two §4 sentences backtick `saga_super_goku` and `saga_super_vegeta` as
**references** to §3 rows (G16's "inherit" proposals) — they are mapped ids, not flagged ids.
Section 4 therefore holds 184 backticked id tokens but exactly **182 bucket members**, and no
id belongs to both §3 and §4.

#### G1 — DMZ-original beasts/animals (6)

**Why:** dino/sabertooth/giant_fish are pack-original prehistoric fauna with no canon
counterpart anywhere in `power_levels.md`.
**Proposed handling (proposed, not in PL table):** nearest-canon-analog tier =
**Giran 100 (§1)** ("prehistoric monster", the only dinosaur-class row) → health 50 /
melee 5 / ki 5 for the whole family; `dinokid` may warrant half that — owner call.

| id | notes |
|---|---|
| `dino1` | old quest 2_200/40/0 (wilderness training) |
| `dino2` | - |
| `dino3` | - |
| `dinokid` | config 30/4 but id typed `Dino1Entity` (harvest digest) |
| `giant_fish` | quest `saga_classic/01_giant_fish`, old 100/4/0 |
| `sabertooth` | config 30/5 |

#### G2 — DMZ-original Red Ribbon / machines (6)

**Why:** no rank-and-file Red Ribbon or "CC-series" number exists; the only Red Ribbon-era
row in the table is Android 8.
**Proposed handling (proposed, not in PL table):** nearest-canon-analog tier =
**Android 8 80 (§1)** → health 40 / melee 4 / ki 4; a full rank spread (grunts 20 →
metalls/robots 80) would need an owner set.

| id | notes |
|---|---|
| `red_ribbon_soldier` | config 40/5; no override rows carry stats |
| `robot1` | config 120/15; sidequest `the_three_machines` |
| `robot2` | config 120/15; old quest 1_040_000 HP (scaled quest) |
| `robot3` | config 120/15; old quest 80_000 HP |
| `robotxv` | no stats anywhere in `inv\` |
| `cc576` | named in the issue brief as a DMZ-original; no stats anywhere |

#### G3 — identity-critical one-offs (4)

| id | why no row | proposed handling (**proposed, not in PL table**) |
|---|---|---|
| `bandit` | DMZ-original desert bandit | nearest-canon-analog = **Yamcha (teen — 21st Budokai) 20 (§1)** → 10/1/1 ("mundane armed human"); note current config 75/10 implies BP ≈125 (between Nam 100 and Tambourine 150) — owner picks the tier |
| `bio_cell_jr` | "bio" prefix unexplained (Bio-Broly-movie android? DMZ-original?) | if it is a Cell Jr.: **Cell Jr. (each) 2_500_000_000 (§4)** → 1.25B/125M/125M; else **needs owner value** — identity first |
| `mini_buu` | no "mini Buu" row (Daima table has no Buu row; Fat Buu 16B is absurd here) | **needs owner value**; if a real Buu spawn → Majin Buu (Fat, initial) 16_000_000_000 (§5); current config 60/8/6 |
| `namek_frog_ginyu` | Ginyu-in-frog-body has no row | **needs owner value**: identity option **Captain Ginyu 120_000 (§3)** vs body option animal tier — owner picks |

#### G4 — classic tournament / Baba's monster fillers (14)

**Why:** 21st–23rd Budokai and Fortuneteller Baba filler fighters; `power_levels.md`
tabulates only the named participants (Yamcha/Krillin/Tien/Chiaotzu/Giran/Nam/Jackie Chun/
Tao/King Piccolo).
**Proposed handling (proposed, not in PL table):** **needs owner value**; suggested
tournament-tier band anchored on the tabulated rows: 100 (Giran/Nam/Chiaotzu §1) →
139 (Jackie Chun §1) → 180 (young Tien §1); pure innocents (`cl_fortuneteller_baba`,
`cl_grandpa_gohan`) may be **exclude** instead.

`saga_akkuman`, `saga_dracula`, `saga_invisible_man`, `saga_mummy`, `saga_masked_warrior`,
`saga_cl_vampire`, `saga_cl_mummy`, `saga_cl_devil`, `saga_cl_man_wolf`,
`saga_cl_king_chappa`, `saga_cl_pamput`, `saga_cl_bacterian`, `saga_cl_grandpa_gohan`,
`saga_cl_fortuneteller_baba`

#### G5 — Red Ribbon Army characters (classic arc) (17)

**Why:** the Red Ribbon arc has no numbers at all (the §1 Kid Goku note says the whole
Red Ribbon–Korin era is officially unnumbered); Metallitron/Buyon/Officer Black are
untabulated anime-manga villains.
**Proposed handling (proposed, not in PL table):** **needs owner value**; suggested band
built from the one Red Ribbon-era row — grunts/bazookamen **20** (Yamcha-teen tier §1) →
officers 80 → metalls/battle-jackets **Android 8 80 (§1)**.

`saga_colonel_silver`, `saga_general_blue`, `saga_general_red`, `saga_general_black_robot`,
`saga_ninja_murasaki`, `saga_sergeant_metallic`, `saga_cl_colonel_violet`,
`saga_cl_commander_red`, `saga_cl_general_blue`, `saga_cl_general_white`,
`saga_cl_officer_black`, `saga_cl_officer_black2`, `saga_cl_major_metallitron`,
`saga_cl_buyon`, `saga_cl_red_ribbon_soldier_bazooka`, `saga_cl_red_ribbon_soldier_gunner`,
`saga_cl_ninja_murasaki`

#### G6 — generic Saiyan warriors (5)

**Why:** no row for rank-and-file/elite Saiyans (only Raditz/Nappa/Vegeta/Saibamen are
numbered); the `cl_saiyan1/2` pendulum-room warriors are likewise unnamed.
**Proposed handling (proposed, not in PL table):** **needs owner value**; suggested:
grunts ≈ **Saibamen 1_200 (§2)**, elites ≈ **Raditz 1_500 (§2)**; the `saga_saiyan_oozaru`
ape would then be the chosen base ×10 (§11 Ōzaru rule) — e.g. 12_000/15_000.

`saga_saiyan_soldier`, `saga_saiyan_elite`, `saga_saiyan_oozaru`, `saga_cl_saiyan1`,
`saga_cl_saiyan2`

#### G7 — King Piccolo's sons (2)

**Why:** only Tambourine and Drum of KP's sons are numbered.
**Proposed handling (proposed, not in PL table):** **needs owner value**; suggested band
below Drum: **Piano** ≈ King Piccolo (old) 201 (§1) floor, **Cymbal** ≈ Tambourine 150 (§1).

`saga_cl_piano`, `saga_cl_cymbal`

#### G8 — civilians / non-combat story actors (23)

**Why:** no rows exist for Bulma/Chi-Chi/Videl/Gine/Pilaf's gang/Launch/Mai/Puar/announcers/
Paragus; the owner's prefix rule puts `saga_*` in the combat bucket, but there is nothing to
derive.
**Proposed handling (proposed, not in PL table):** **exclude** (keep them as quest actors
with whatever values quests already set — several are KILL targets purely as spars, e.g.
`saga_videl` in `saga_buu/08~a_tournament_videl`); if any must be killable, **needs owner
value** (nearest anchors: Mr. Satan 12 §1 as the "powerless human" floor).

`saga_bulma`, `saga_chichi`, `saga_videl`, `saga_world_tournament_announcer`, `saga_gine`,
`saga_paragus`, `saga_mv_paragus`, `saga_cl_launch`, `saga_cl_mai`, `saga_cl_pilaf`,
`saga_cl_puar`, `saga_cl_shu`, `saga_cl_tournament_announcer`, `saga_bulma_android`,
`saga_bulma_buu`, `saga_bulma_classic`, `saga_bulma_gt`, `saga_bulma_namek`,
`saga_super_bulma_ski`, `saga_super_future_mai`, `saga_super_mai`, `saga_super_pilaf`,
`saga_super_shu`

#### G8b — Pilaf-gang mecha/robot variants (8)

**Why:** the Pilaf mecha is untabulated (it predates every numbered tech in §1 except
Cyborg Tao, a different character).
**Proposed handling (proposed, not in PL table):** **needs owner value**; suggested anchor
= Cyborg Tao 210 (§1) scale for a piloted mecha, or simply **exclude** like G8.

`saga_shu_robot`, `saga_pilaf_robot`, `saga_mai_robot`, `saga_pilaf_robot_fused`,
`saga_cl_pilaf_mecha`, `saga_cl_pilaf_mecha_combined`, `saga_cl_shu_mecha`,
`saga_cl_mai_mecha`

#### G9 — untabulated special/one-off characters (16)

**Why:** none of these has a row; two of them (`saga_super_zeno`, `saga_super_future_zeno`)
are explicitly **Missing #2** (no finite value anywhere — dbpl marks Zeno "∞").
**Proposed handling (proposed, not in PL table):** per-id:

| id | proposed handling |
|---|---|
| `saga_babidi` | **needs owner value**; anchors: feeble-caster floor Mr. Satan 12 (§1/§5) vs his minion Pui Pui 2_000_000 (§5) |
| `saga_kibito` | **needs owner value**; anchor Supreme Kai (Shin) 2_500_000_000 (§5) is his master (likely far above him) |
| `saga_ogre_blue`, `saga_ogre_red` | **needs owner value** (Yemma's Otherworld ogres; config 200/20 today) |
| `saga_spopovitch` | **proposed: Pui Pui 2_000_000 (§5)** — the only other numbered Babidi-attendant row |
| `saga_bubbles`, `saga_gregory` | **exclude** (King Kai's pets, comic relief) |
| `saga_cl_kami` | **needs owner value** (Guardian of Earth; his power is untabulated — nearest lineage row Piccolo (battle point) 3_500 §2 is a fusion, not him) |
| `saga_king_vegeta` | **needs owner value**; lineage anchor only: Vegeta (base) 18_000 (§2) |
| `saga_super_gowasu` | **proposed: Supreme Kai (Shin) 2_500_000_000 (§5)** as the nearest Kai row — owner confirm |
| `saga_super_zuno`, `saga_super_monaka`, `saga_super_jaco` | **needs owner value** (no row; Zuno is a non-combat librarian → likely exclude) |
| `saga_super_zeno`, `saga_super_future_zeno` | **exclude** — Missing #2 (no finite number exists) |
| `saga_super_zeno_guard` | **needs owner value** or exclude |

#### G10 — Namek/Frieza untabulated (2)

| id | proposed handling |
|---|---|
| `saga_mecha_frieza` | **needs owner value**; anchors: Frieza (final form, 50%) 60_000_000 or (100%) 120_000_000 (§3) — community lists usually put Mecha Frieza ≈ 140M, which is **not** in the table |
| `saga_king_cold` | **needs owner value**; the table has no King Cold row at all (anchor: Frieza's forms §3 only) |

#### G11 — movies & variants untabulated (16)

**Why / proposed handling (proposed, not in PL table), per sub-group:**

| ids | why | proposed |
|---|---|---|
| `saga_a13`, `saga_a14`, `saga_a15`, `saga_super_a13` | movie Androids 13/14/15 (+ fused Super 13) untabulated — exactly the case named in the issue brief | **needs owner value**; nearest untabulated-Android anchor **Android 16 400_000_000 (§4)** |
| `saga_garlick_jr`, `saga_garlick_jr_transformed` | Dead Zone has no numbers | **needs owner value** (no plausible row: nothing in §3 bounds him) |
| `saga_paikuhan` | Otherworld fighter, untabulated | **needs owner value**; anchor Pui Pui 2_000_000 (§5) is weaker than him in story |
| `saga_slug_soldier` | Slug's minions untabulated | **needs owner value**; if they are his Namekian crew: Namekian warriors (suppressed) 1_000 (§3) |
| `saga_gete_robot` | Big Gete Star units untabulated | **needs owner value**; anchor Android 8 tier 80 (§1) |
| `saga_metal_cooler`, `saga_metal_cooler_core`, `worldboss_metal_cooler`, `worldboss_metal_cooler_copy`, `worldboss_metal_cooler_core` | **Missing #6** — only single-fan-list values exist (dbzeta Meta-Cooler 1_000_000_000 / Core 13_000_000), no official or cross-checked number | **needs owner value**; if the owner accepts the single-list values as a stopgap: Meta-Cooler 1_000_000_000 / Core 13_000_000 — labeled proposal |
| `worldboss_mini_janemba` | no "mini Janemba" row | **needs owner value**; anchors Janemba (fat) 15B / (Super) 75B (§7) |
| `saga_broly_ssj_restricted` | a *restricted/controlled* state has no number; §7's note gives the controlled **base** state 1_750 only | **proposed: same row as the form (Broly Movie 8 SSJ 875_000_000 §7) at reduced power**, or the note's controlled-base 1_750 (§7) — owner picks |

`saga_a13`, `saga_a14`, `saga_a15`, `saga_super_a13`, `saga_garlick_jr`,
`saga_garlick_jr_transformed`, `saga_paikuhan`, `saga_slug_soldier`, `saga_gete_robot`,
`saga_metal_cooler`, `saga_metal_cooler_core`, `worldboss_metal_cooler`,
`worldboss_metal_cooler_copy`, `worldboss_metal_cooler_core`, `worldboss_mini_janemba`,
`saga_broly_ssj_restricted`

#### G12 — base-form gaps (3)

**Why:** these characters' *base* forms in that era were never tabulated (only their SSJ
forms are), and the tier rules only allow multiplying a tabulated **base** row upward —
dividing an SSJ row down is not sanctioned, so it is offered as a proposal.
**Proposed handling (proposed, not in PL table), per id:**

| id | proposed |
|---|---|
| `saga_gohan_end_base` (Buu-era) | **needs owner value**; options: (a) analog **Future Gohan (base) 2_300_000 (§6)** (same character, other timeline), (b) proposal-by-inversion: Gohan SSJ 4_000_000_000 (§4) ÷50 = 80_000_000 |
| `saga_gohan_mid_base` (Cell-era) | **needs owner value**; proposal-by-inversion: 4_000_000_000 (§4) ÷50 = 80_000_000 |
| `saga_vegeta_mid_base` (Cell-era) | **needs owner value**; proposal-by-inversion: Vegeta SSJ 800_000_000 (§4) ÷50 = 16_000_000 |

#### G13 — GT children (9)

**Why:** §8 tabulates GT Goku/Vegeta/Pan/Uub but no GT-era Gohan/Goten/Trunks row.
**Proposed handling (proposed, not in PL table):** **needs owner value**; bracket anchors =
Pan (GT) 1_500_000_000 (§8) … Goku (base, start of GT) 2_000_000_000 (§8); once a base
value is chosen the `_ssj` variants derive ×50 (§11) and `_baby` variants ≈ Baby's host tier.

`saga_gohan_gt`, `saga_gohan_gt_ssj`, `saga_gohan_gt_baby`, `saga_goten_gt`,
`saga_goten_gt_ssj`, `saga_goten_gt_baby`, `saga_trunks_gt`, `saga_trunks_gt_ssj`,
`saga_trunks_gt_baby`

#### G14 — no-row forms of tabulated characters (3)

| id | proposed |
|---|---|
| `saga_superbuu_piccolo` | **needs owner value**; story position between Super Buu (base) 60B and Buutenks 130B (§5) — floor proposal 60_000_000_000 |
| `saga_super_a17_ranger` | **needs owner value**; nearest analog Android 17 320_000_000 (§4) — but the Hell Fighter is a different unit on the GT scale |
| `saga_super_broly_giant` | **needs owner value**; three candidates in-table: Wrathful 112_000_000_000_000_000_000 (§9), LSSJ Full Power 1.12e25 (§9), or the official infant Great Ape 100_000 (§9 note) — which state is "giant" is an owner call |

#### G15 — Tournament of Power fighters with no row (22)

**Why:** §9 numbers only Kahseral (120_000), the U11 trio (42_000/60_000/43_200), Kettle
(86_400_000), Vewon (1.2B) and K'nsi (3.5T); every U2/U3/U4/U9/U10 fighter and the two
generic `top_*` ids is untabulated.
**Proposed handling (proposed, not in PL table):** **needs owner value**; suggested band
from the tabulated ToP minors: fodder **42_000–120_000** (Tupper/Zoire/Cocotte/Kahseral §9),
mid **86_400_000** (Kettle §9); team leaders (Ribrianne, Dium, Bergamo, Agnilasa) get
owner-set values above that band.

`saga_u2_harmira`, `saga_u2_prum`, `saga_u2_rabanra`, `saga_u2_ribrianne`,
`saga_u2_roasie`, `saga_u2_zarbuto`, `saga_u2_zirloin`, `saga_u3_agnilasa`,
`saga_u4_dercori`, `saga_u4_ganos`, `saga_u4_ganos_true`, `saga_u4_majora`,
`saga_u4_monna`, `saga_u4_shosa`, `saga_u6_geppuman`, `saga_u9_basil`,
`saga_u9_bergamo`, `saga_u9_bergamo_giant`, `saga_u9_lavender`, `saga_u10_dium`,
`saga_top_assassin`, `saga_top_student`

#### G16 — unresolved identity / unresolved form (14)

| id | why no row | proposed handling (**proposed, not in PL table**) |
|---|---|---|
| `saga_majunia`, `saga_majunia_giant` | identity unconfirmed — quest evidence (`50_tournament_piccolo` / `51_giant_piccolo`) implies **Ma Junior (Piccolo Jr, 23rd Budokai)**, but no row exists for him | confirm identity first; if Ma Junior: nearest anchors **Piccolo (battle point) 3_500 (§2)** or **King Piccolo (young) 260 (§1)** — owner picks |
| `saga_cl_giant_piccolo` | 23rd-Budokai giant Piccolo Jr untabulated (same problem as above, dmzsparking side) | same anchors as `saga_majunia` |
| `saga_super_gohan` (plain) | form unspecified (base or SSJ?) | if SSJ → **Gohan (Super Saiyan, post-RoSaT) 4_000_000_000 (§4)**; if base → Future Gohan (base) 2_300_000 (§6) or inversion 80_000_000 — owner confirms form |
| `saga_super_goku_farmer`, `saga_super_goku_sab`, `saga_super_goku_whis` | scene/variant suffixes (`farmer`, `sab`, `whis`) don't name a form; abbreviations unresolved | **inherit `saga_super_goku` (§9, base 70_000_000) if no form change**, else owner value |
| `saga_super_vegeta_jacke`, `saga_super_vegeta_whis` | weighted-jacket / Whis-training variants of `saga_super_vegeta` | **inherit `saga_super_vegeta` (§4, SSJ 800_000_000)** if no form change, else owner value |
| `saga_super_piccolo_giant` | Super-Hero giant Piccolo vs Orange Piccolo unclear | **needs owner value**; candidates: Orange Piccolo 12_050_000_000_000_000_000_000_000_000 (§9 note) vs Piccolo (fused with Kami) 300_000_000 (§4) |
| `saga_gogeta_base`, `saga_gogeta_blue`, `saga_super_gogeta`, `saga_super_gogeta_ssb` | no base or Blue Gogeta row anywhere (§7 has only Movie-12 **SSJ** Gogeta; §8 only SSJ4) | **needs owner value**; in-table anchors: Vegetto (base) 200B (§5), Vegetto (base, Black arc) 10.8T (§9), **Vegito Blue 1_080_000_000_000_000 (§9 row note)** — justified by §11's "modern material calls Gogeta and Vegito equals"; inverting §7 Gogeta 2_500_000_000 ÷50 = 50_000_000 is a proposal, not a sanctioned derivation |

`saga_majunia`, `saga_majunia_giant`, `saga_cl_giant_piccolo`, `saga_super_gohan`,
`saga_super_goku_farmer`, `saga_super_goku_sab`, `saga_super_goku_whis`,
`saga_super_vegeta_jacke`, `saga_super_vegeta_whis`, `saga_super_piccolo_giant`,
`saga_gogeta_base`, `saga_gogeta_blue`, `saga_super_gogeta`, `saga_super_gogeta_ssb`

#### G17 — Fusion Reborn's Hell ogres (2)

**Why:** Goz/Mez (Hölle) are untabulated.
**Proposed handling (proposed, not in PL table):** **needs owner value**; nearest untabulated-Ogre anchor: the `saga_ogre_blue/red` group (G9).

`hoelle_goz`, `hoelle_mez`

#### G18 — Planet Vampa creatures / youth rampage (4)

**Why:** Vampa wildlife has no rows; `vampa_broly_rampage` is either the child's berserk
state or an adult Wrathful state.
**Proposed handling (proposed, not in PL table):** **needs owner value**; if `rampage` is
the infant/ape state, §9's Movie 20 note gives official infancy numbers (920–10_000, Great
Ape 100_000) → 100_000; the creatures are **exclude** or owner-tier (animal tier G1).

`vampa_ba`, `vampa_beast`, `vampa_broly_rampage`, `vampa_goliamite`

#### G19 — DBS-manga Moro arc (1)

**Proposed handling (proposed, not in PL table):** `saga_morosoldier` → **needs owner value**
(the Moro arc is outside every section of `power_levels.md`).

#### G20 — Gomah's soldiers (2)

**Proposed handling (proposed, not in PL table):** `saga_gomah_soldier_1`,
`saga_gomah_soldier_2` → **needs owner value**; band between Panzy 2_500_000 (§10) and
Gomah (base) 2_000_000_000 (§10).

#### G21 — Resurrection F minor cast (3)

**Proposed handling (proposed, not in PL table):** `saga_rof_shisami`, `saga_rof_sorbet`,
`saga_rof_tagoma` → **needs owner value**; anchors: Sorbet ≈ Frieza's soldiers 1_500 (§3)
(commander tier, but he is barely a fighter), Shisami/Tagoma have no plausible row
(Tagoma is story-strong — owner value required).

---

## 5. Per-layer application

### 5.1 Layer 2 — `config/dragonminez/entities.json` (16 entries)

Provenance: read from the live instance (`DBA Micro\config\dragonminez\entities.json`,
`configVersion 2.2.1`, `defaultEntityStats`). This config wins over registry defaults, so
these 16 rows are the only nature-mob values that need changing today.

| id | old health/melee/ki | new health/melee/ki | basis |
|---|---|---|---|
| `dragonminez:bandit` | 75 / 10 / 0 | **unchanged pending owner** (proposal 10 / 1 / 1) | G3 proposal (Yamcha teen 20, §1) — *proposed, not in PL table* |
| `dragonminez:saga_ogre_blue` | 200 / 20 / 0 | **unchanged pending owner** | G9 — needs owner value |
| `dragonminez:saga_ogre_red` | 200 / 20 / 0 | **unchanged pending owner** | G9 — needs owner value |
| `dragonminez:dino1` | 100 / 8 / 0 | proposal 50 / 5 / 5 | G1 animal tier (Giran 100, §1) — *proposed* |
| `dragonminez:dino2` | 150 / 12 / 0 | proposal 50 / 5 / 5 | G1 — *proposed* |
| `dragonminez:dino3` | 75 / 10 / 0 | proposal 50 / 5 / 5 | G1 — *proposed* |
| `dragonminez:dinokid` | 30 / 4 / 0 | proposal 50 / 5 / 5 (or half: 25 / 2 / 2) | G1 — *proposed* |
| `dragonminez:sabertooth` | 30 / 5 / 0 | proposal 50 / 5 / 5 | G1 — *proposed* |
| `dragonminez:giant_fish` | 80 / 8 / 0 | proposal 50 / 5 / 5 | G1 — *proposed* |
| `dragonminez:giant_turtle` | 40 / 0 / 0 | **unchanged (excluded)** | §2.4 Uncertain — lean non-combat |
| `dragonminez:red_ribbon_soldier` | 40 / 5 / 0 | proposal 40 / 4 / 4 | G2 tier (Android 8 80, §1) — *proposed* |
| `dragonminez:robot1` | 120 / 15 / 0 | proposal 40 / 4 / 4 | G2 — *proposed* (current 120 HP implies BP ≈195 vs. tier 80) |
| `dragonminez:robot2` | 120 / 15 / 0 | proposal 40 / 4 / 4 | G2 — *proposed* |
| `dragonminez:robot3` | 120 / 15 / 0 | proposal 40 / 4 / 4 | G2 — *proposed* |
| `dragonminez:mini_buu` | 60 / 8 / 6 | **unchanged pending owner** | G3 — needs owner value |
| `dragonminez:mini_janemba_stampede` | 20 / 2 / 0 | **unchanged (excluded)** | §2.4 Uncertain — lean stamp/summon |

Note on the two ogres: the digest's claim that `entities.json` holds "16 nature-mob entries"
holds, but only 11 of the 16 are nature mobs; the other 5 are ogres, `mini_buu`, the
stampede and the turtle (the four non-derived rows above).

### 5.2 Layer 3 — quest KILL objectives

**Rewrite rule (fixed values, W2 scaling out of scope):** *every* quest KILL objective's
`hp` / `melee` / `ki` is replaced by the **derived fixed triple of the target id's row**
(§3 table above), i.e. `0.5·PL / 0.05·PL / 0.05·PL`, rounded as in §1 — regardless of which
saga the quest sits in. Quest rows whose target has no row (§4) are **left untouched** (or
dropped to the registry default) pending owner sign-off on the proposals. Rows with empty
hp/melee/ki (e.g. `dmzsparking/sidequests/combat/bandits_in_the_hills.json`,
`sidequests/combat/yamcha_desert_bandit.json`) already fall through to layer 1 and stay
untouched.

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
| `saga_broly_lssj` | 647,500 / 27,300 / 24,650 | **700,000,000 / 70,000,000 / 70,000,000** | 1.4B (§7, official V-Jump — **Confidence #5**) |
| `saga_super_janemba` | 612,500 / 25,800 / 23,460 | 37,500,000,000 / 3,750,000,000 / 3,750,000,000 | 75B (§7) |

**Boss-order consequence to review:** with Confidence #5 taken at face value,
`saga_broly_lssj` (Movie 8, official 1.4B) ends up with **less** health than the Cell and
Buu bosses (1.75B → 25B) — i.e. the Broly boss barely moves (647,500 → 700,000) while every
other boss jumps 10³–10⁸×. That is what the approved mapping + the approved table produce
together; if the owner wants Movie-10 LSSJ (5B) instead, the fix is one row choice, not a
formula change.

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
     `#dragonminez:frieza_soldiers`).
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
*Why it's right (and why it's flagged):* the number is official and the mapping is exact,
but Confidence #5 says this value cannot be reconciled with community Cell/Buu scaling — so
in layer 4 the Broly boss (700M hp) ends up *weaker* than the Perfect Cell boss (1.75B) and
the Kid Buu boss (25B). The artifact reports that faithfully rather than silently swapping
in Movie 10's 5B (which §7 tabulates for a *different* movie and a *different* quest reuse).

**Example 5 — `saga_gt_dragon5fp` (note-derived state value).**
Identity first: `dmzsparking/saga_gt/21_rage_shenron_charged` targets
`saga_gt_dragon5fp` → this is **Rage Shenron**, and the charged state is the row note's
"Electric Slime giant form 50_000_000_000_000" → PL 50,000,000,000,000 (§8, community —
PPL wiki). health = 25T; melee = ki = 2.5T. BP = 25T + 12.5T + 12.5T = **50T = PL ✓**.
*Why it's right:* the number is physically in `power_levels.md` (row note of Rage Shenron),
the identity is pinned by a quest file name in `inv\`, and the sibling rows agree
(`saga_wu_xing_long` base 5M ↔ dmzsparking `saga_gt_dragon5` base 5M).

---

## 7. Top issues for owner review (in priority order)

1. **Ōzaru ×40 in the brief vs ×10 in the table.** The W1 brief lists the official
   Ōzaru rule as ×40; `power_levels.md` §11 says **×10 (official, manga ch.233)** and the
   table's own Great Ape rows (Goku 10→100, Vegeta 18k→180k, Gohan 981→9_810) confirm ×10.
   I used the table (only permitted source). **No number in this artifact changes either
   way** — no Ōzaru value was derived (all ape ids map to tabulated rows) — but the brief
   should be corrected.
2. **GT shadow-dragon identities (9 rows).** The `*_xing_long` ids' Chinese star suffixes
   do **not** match GT star canon (e.g. `liang` = 二星 would be Oceanus, but the id set has
   no 三星/Rage id and duplicates `saga_eis_shenron`). I mapped them by **quest-sequence
   parity** with dmzsparking's English-named quests (`saga_gt/32–36` ↔ `19_haze, 20_rage,
   22_oceanus, 24_naturon, 27_nuova`) plus the alternate-form structure (exactly the four
   dragons with forms have `_transformed` ids). Affects: `saga_liang_xing_long`,
   `saga_wu_xing_long(_transformed)`, `saga_liu_xing_long(_transformed)`,
   `saga_qi_xing_long(_transformed)`, `saga_neo_shenron(_transformed)`.
3. **Movie 8 vs Movie 10 Broly reuse (4 rows) + the Confidence #5 boss inversion.**
   `saga_broly_ssj` / `saga_broly_lssj` are used by *both* Movie-8 and Movie-10 quests; I
   mapped the family to Movie 8 (quest 23/25 evidence, and base→SSJ stays ×50). Quests
   30/32 should therefore override with §7's Movie-10 values (3.125B / 5B), and
   `saga_broly_ssj_restricted` has no number at all (§4 G11). The layer-4 consequence is in
   §5.3.
4. **182 of 507 combat ids (36%) have no PL row.** They are grouped G1–G21 in §4 with
   per-group proposals; the ones that *block layer 2* are just 6 (`bandit`, `dino1-3`,
   `dinokid`, `sabertooth`, `giant_fish`, `red_ribbon_soldier`, `robot1-3` — 10 config
   entries), because `entities.json` is the only layer they appear in. The rest can ship as
   "unchanged pending owner".
5. **Inventory reconciliation + identity stragglers.** (a) 618 vs 583 cannot be closed
   without the registry dump (§5.4) — and `dmzsparking:saga_u2_rozie` (quest-only id) shows
   the two inventories already disagree; (b) identity calls that need one-line confirmations:
   `saga_majunia` = Ma Junior?, `saga_goku_daima*` = mini or adult forms? (Missing #4),
   `saga_super_goku` = base?, `saga_vegeta_mid_ssg2` = Grade 2 or SSJ2?, `bio_cell_jr` =
   Cell Jr.?; (c) base-form gaps (`gohan_end_base`, `gohan_mid_base`, `vegeta_mid_base`)
   need owner values — I deliberately did not divide SSJ rows down.

*Method, counts and every number above are reproducible from `power_levels.md` + the
`inv\` CSVs; proposals are labeled where they appear.*





