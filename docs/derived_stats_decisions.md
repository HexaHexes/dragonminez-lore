# W1 finalize — decision log (`derived_stats.md`)

Pass: **w1-finalize** (branch off `forge-1.20.1`, working tree clean at start).
Edited: **only** `C:\Games\Minecraft\Mods\dragonminez-lore\docs\derived_stats.md` (UTF-8, no BOM, LF preserved).
Not pushed, no PR. Reference (read-only): `docs/power_levels.md`.
Every value below is labeled in the doc as ***proposed, not in PL table*** unless the row is a
direct `power_levels.md` row (then the label is the row's own `community`/`official`).

Verification summary (details at the end): all arithmetic re-computed clean; `needs owner value`
count = **0**; bucket integrity = 182/182 flagged ids still in §4, none moved; §2 untouched.

---

## A. Owner rulings applied (verbatim outcomes)

1. **Best-effort granted for G1–G21** → every §4 id now has a decided value or a decided
   *exclude*; group prose rewritten from "Proposed handling … needs owner value" to
   "Decided handling …" with per-id reasonings. Where a group said "exclude" → exclude.
2. **G12 base forms (fixed):** `saga_vegeta_mid_base` 16_000_000 (800M/50),
   `saga_gohan_mid_base` 80_000_000 (4B/50), `saga_gohan_end_base` 80_000_000 (Cell-era base
   carried into Buu; no dividable Buu-era SSJ row). Triples 8M/800k/800k and 40M/4M/4M.
3. **Broly:** shared rows `saga_broly_ssj` 875M / `saga_broly_lssj` 1.4B **stay Movie 8**
   (§3.7 notes updated: Movie-10 quests `30`/`32` override explicitly at layer 3).
   §5.3 layer-4 `apothicdmz` boss → **Movie-10 LSSJ PL 5_000_000_000 → 2_500_000_000 /
   250_000_000 / 250_000_000**; old 647_500 / 27_300 / 24_650 stays in the old column.
   §5.3's "boss-order consequence" paragraph and §6 Example 4 updated to match.
   `saga_broly_ssj_restricted` = **1_750** (see G11).
4. **Identity resolutions** — folded into §3/§4 notes (details in §B below): shadow dragons,
   Ma Junior 322, adult Daima→GT-continuity (§3.10 corrected off the mini rows),
   `saga_super_goku` base 70M + 3 variants, `saga_vegeta_mid_ssg2` Grade-2 1.2B,
   `bio_cell_jr` 2.5B, `saga_broly_ssj_restricted` 1_750, era confirmations
   (`gohan_end`=Buu, `gohan_mid`=Cell, `vegeta_mid`=Cell), `saga_u2_rozie`→`saga_u2_roasie`
   (§5.4 inventory note records the W1 quest-correction pass; `roasie` takes its G15 band value).
5. **Shadow-dragon oddity:** layer-3 observation note added in §5.2 (Haze quest HP 1_571_000
   > Rage/Oceanus/Naturon/Nuova 839k–975k despite canonically weakest; rewrite fixes the
   Oceanus/Nuova inversion but Haze still reads above Rage/Naturon because §8's own
   PPL-sourced values do — Confidence #10, a PL-table issue, no value changed).

---

## B. §3 edits (identity / era / decision notes — values only where stated)

| rows | what changed |
|---|---|
| 8 shadow-dragon primaries (`saga_liang/wu/liu/qi_xing_long`, `saga_neo/eis/syn/omega_shenron`) | "identity confirmed" notes added, values **unchanged**: Haze/Two-Star, Rage/Five-Star, Oceanus/Six-Star, Naturon/Seven-Star, Nuova/Four-Star ("Neo" = mangling), Eis/Three-Star, Syn/One-Star, Omega. Evidence cited: DMZ quest titles 32–39 ("The Two-Star Dragon" … "Omega Shenron"), Sparking parity, Kanzenshuu star chart. §7 item 2 marked CONFIRMED. |
| `saga_qi_xing_long_transformed` | "owner confirm" resolved: single transformed id on this side → devourer (Pan-absorbed) 70T, matching `saga_gt_dragon7pan` (quest 25); the non-Pan 35B state exists only as `saga_gt_dragon7t` (quest 26). Value unchanged. |
| `saga_gt_dragon7t` | "owner confirm which state" resolved by quest-title parity (25 devourer = Pan/70T, 26 laid bare = 35B). Value unchanged. |
| `saga_gohan_mid_ssj`, `saga_gohan_end_ssj(_ssj2)`, `saga_vegeta_mid_ssj` | era confirmations added (Cell / Buu / Cell — tournament configs + tags + displays `Teen Gohan (Mid)`, `Gohan (End)`, `Vegeta (Mid)`). Values unchanged. |
| `saga_vegeta_mid_ssg2` | identity confirmed: **SSJ Grade 2 (Ascended)** (display `Super Vegeta (Mid)`); decided value = tabulated Grade-2 row 1_200_000_000, not Majin-Vegeta SSJ2 12B. |
| `saga_cell_jr` | note added: identity anchor for §4 `bio_cell_jr`. |
| `saga_super_goku` | identity confirmed: **base form** (BoG scene figure, display "Goku") → decided 70_000_000; `_farmer/_sab/_whis` inherit (§4 G16). |
| `saga_broly_ssj`, `saga_broly_lssj` | ruling-3 wording: shared rows STAY Movie 8; layer-3 quest override + layer-4 boss pointer added. |
| **§3.10 header + 9 `*_daima*` rows** | **corrected off the mini rows (wrong body).** Identity: `saga_goku_daima*`/`saga_vegeta_daima*` = ADULT forms (pre-shrink + restored finale; Sparking scene aliases `goku_dm_big`/`vegeta_dm_big` in `DaimaArc.class`; sidequest `daima_goku_full_power` = "With Gomah gone…" post-finale). Decided GT-continuity mapping, all labeled *proposed, derived — adult Daima → GT-continuity, Missing #4*: |
| — goku_daima 2_000_000_000 / _ssj 100_000_000_000 / _ssj2 200_000_000_000 (×100 derived) / _ssj3 800_000_000_000 / _ssj4 40_000_000_000_000 | = §8 GT rows + official multipliers (4B/50-style derivations from the GT base) |
| — vegeta_daima 1_600_000_000 / _ssj 80_000_000_000 (×50) / _ssj2 160_000_000_000 (×100) / _ssj3 640_000_000_000 (×400) | = §8 GT base + official multipliers; _ssj2 agrees with §3.8's `saga_vegeta_gt_ssj2` |
| `saga_super_gohan_beast`, `saga_super_piccolo_orange`, `saga_mv/super_broly_lssj`, `saga_mv/super_cell_max`, `saga_super_vados` | **digit-count corrections vs `power_levels.md` found by re-verification** (§7 item 6): 2.1528e28→2.1528e25; 1.205e27→1.205e25 (=12.05e24, the rows' own notes); 1.12e28→1.12e25 (= "11.2 septillion"); 1.2e28→1.2e25; 1.54e18→1.54e19. Each row's triple recomputed from the corrected PL. |

---

## C. §4 decisions — per group, per id (one-line reasoning each)

Format: `id → PL (health/melee/ki; BP check) — reasoning`. `EXCLUDE` = quest actors keep
quest-set values, no derived stats, no layer rewrite.

### G1 — DMZ-original beasts (6)
- `dino1`,`dino2`,`dino3`,`giant_fish`,`sabertooth` → **100** (50/5/5; = PL) — G1's own anchor: Giran 100 §1, the only dinosaur-class row; uniform family tier.
- `dinokid` → **50** (25/3/3; = PL +5) — owner spec "half the G1 family tier"; 2.5 → 3 half-up.

### G2 — Red Ribbon / machines (6)
- `red_ribbon_soldier`,`robot1`,`robot2`,`robot3`,`robotxv`,`cc576` → **80** (40/4/4; = PL) — G2's primary suggestion (Android 8 80 §1) taken uniformly; the optional rank spread (grunts 20) not taken because it needs a second anchor the group doesn't have and uniform 80 matches §5.1's existing layer-2 proposals.

### G3 — identity-critical one-offs (4)
- `bandit` → **20** (10/1/1; = PL) — owner-ruled: Yamcha-teen 20 §1 ("mundane armed human"); config 75/10 (BP ≈125) rejected by the ruling.
- `bio_cell_jr` → **2_500_000_000** (1.25B/125M/125M; = PL) — owner-ruled Cell Jr.; display "Cell Jr" confirms.
- `mini_buu` → **130** (65/7/7; = PL +5) — no canon anchor and Fat-Buu 16B is rejected by G3's own note ("absurd here"); the shipped config's implied BP (60 + 5·8 + 5·6 = 130) kept — it is a common Sacred-Kai biome spawn (`sacredkai_monsters.json`) and daily-quest target, between Nam 100 and Tambourine 150.
- `namek_frog_ginyu` → **100** (50/5/5; = PL) — body option: the mod tags it `entities_animal` and spawns it via the `namek_fauna` biome modifier; canon gives the frog body no power (Body Change takes the *new* body's power), so the identity option (Ginyu 120_000 §3) is rejected.

### G4 — tournament / Baba fillers (14)
- `saga_akkuman`,`saga_dracula`,`saga_invisible_man`,`saga_mummy`,`saga_cl_vampire`,`saga_cl_mummy`,`saga_cl_devil`,`saga_cl_man_wolf` → **100** (50/5/5; = PL) — Baba's monster roster tier = G4's band floor (Giran/Nam/Chiaotzu §1).
- `saga_masked_warrior` → **139** (70/7/7; = PL +1) — Baba's **final champion** (quest `28_baba_masked_warrior` "Baba's Fighters: The Masked Warrior") = top of her roster → Jackie Chun tier §1.
- `saga_cl_king_chappa`,`saga_cl_pamput` → **139** (70/7/7; = PL +1) — 22nd Budokai round-winners who lose to young Tien (180) → below the band's 180 top, at Jackie tier.
- `saga_cl_bacterian` → **139** (70/7/7; = PL +1) — 21st Budokai semi-finalist (lost to Jackie Chun) → Jackie tier.
- `saga_cl_grandpa_gohan`,`saga_cl_fortuneteller_baba` → **EXCLUDE** — G4's own "pure innocents" call; story actors, quest values stay.

### G5 — Red Ribbon characters (17)
- `saga_cl_red_ribbon_soldier_bazooka`,`saga_cl_red_ribbon_soldier_gunner` → **20** (10/1/1; = PL) — G5 grunt tier (Yamcha-teen §1).
- `saga_colonel_silver`,`saga_general_blue`,`saga_general_red`,`saga_general_black_robot`,`saga_ninja_murasaki`,`saga_sergeant_metallic`,`saga_cl_colonel_violet`,`saga_cl_commander_red`,`saga_cl_general_blue`,`saga_cl_general_white`,`saga_cl_officer_black`,`saga_cl_officer_black2`,`saga_cl_major_metallitron`,`saga_cl_buyon`,`saga_cl_ninja_murasaki` → **80** (40/4/4; = PL) — G5's band: every officer, robot, metall and battle-jacket at the Android-8 80 §1 anchor (the band has no mid step); Buyon takes the band top (no higher anchor exists).

### G6 — generic Saiyan warriors (5)
- `saga_saiyan_soldier`,`saga_cl_saiyan1`,`saga_cl_saiyan2` → **1_200** (600/60/60; = PL) — G6's grunt anchor (Saibamen §2).
- `saga_saiyan_elite` → **1_500** (750/75/75; = PL) — G6's elite anchor (Raditz §2).
- `saga_saiyan_oozaru` → **12_000** (6_000/600/600; = PL) — grunt base ×10 (Ōzaru rule §11) from G6's "12_000/15_000": 12_000 chosen because the id is generic (soldier-tier ape, mirroring §3's generic-`saga_ozaru` default).

### G7 — King Piccolo's sons (2)
- `saga_cl_piano` → **201** (101/10/10; = PL) — G7's anchor taken literally: KP (old) 201 §1 (KP-family level, a point from Drum 200); 100.5 → 101 half-up, melee 10.05 → 10 keeps BP exact.
- `saga_cl_cymbal` → **150** (75/8/8; = PL +5) — G7's anchor: Tambourine 150 §1 (mid band); 7.5 → 8 half-up.

### G8 — civilians / story actors (23) — ALL EXCLUDE
`saga_bulma`, `saga_chichi`, `saga_videl`, `saga_world_tournament_announcer`, `saga_gine`,
`saga_paragus`, `saga_mv_paragus`, `saga_cl_launch`, `saga_cl_mai`, `saga_cl_pilaf`,
`saga_cl_puar`, `saga_cl_shu`, `saga_cl_tournament_announcer`, `saga_bulma_android`,
`saga_bulma_buu`, `saga_bulma_classic`, `saga_bulma_gt`, `saga_bulma_namek`,
`saga_super_bulma_ski`, `saga_super_future_mai`, `saga_super_mai`, `saga_super_pilaf`,
`saga_super_shu` → **EXCLUDE** — owner ruling: where the group says exclude, decide exclude.
Quest actors keep quest-set values (e.g. `saga_videl` in `saga_buu/08~a_tournament_videl`);
the Mr. Satan 12 fallback was only "if any must be killable" — none do. Note: `saga_paragus`
/ `saga_mv_paragus` are combat-capable Saiyan elites in canon but never fight on screen →
excluded as story actors on the same rule.

### G8b — Pilaf mecha variants (8)
`saga_shu_robot`,`saga_pilaf_robot`,`saga_mai_robot`,`saga_pilaf_robot_fused`,
`saga_cl_pilaf_mecha`,`saga_cl_pilaf_mecha_combined`,`saga_cl_shu_mecha`,`saga_cl_mai_mecha`
→ **210** (105/11/11; = PL +5) — G8b's own anchor (Cyborg Tao 210 §1, "scale for a piloted
mecha") for all eight; the exclude-like-G8 alternative not taken because four of these are
live quest KILL targets (`saga_classic/42` ×3, `43_fused_pilaf_robot` ×1). Fused/combined
machine shares the row (one anchor, no sanctioned fusion premium). 10.5 → 11 half-up.

### G9 — untabulated specials (16)
- `saga_babidi` → **12** (6/1/1; = PL +4) — G9's **feeble-caster floor** anchor (Mr. Satan 12 §1): Babidi has no physical battle power, his magic is not measurable as PL; 0.6 → 1 half-up.
- `saga_kibito` → **2_000_000** (1M/100k/100k; = PL) — Buu-arc attendant tier = Pui Pui 2M §5 (parallel role in the same arc); G9 itself flags Shin's 2.5B as "likely far above him", so the attendant-to-attendant anchor wins over the master row.
- `saga_ogre_blue`,`saga_ogre_red` → **300** (150/15/15; = PL) — no canon number exists; the shipped config's implied BP (200 + 5·20 + 5·0 = 300, ≈ KP-young 260 tier) kept as the decided PL, now formula-consistent.
- `saga_spopovitch` → **2_000_000** (1M/100k/100k; = PL) — the group's own proposal decided: Pui Pui 2M §5 (only other numbered Babidi-attendant row).
- `saga_bubbles`,`saga_gregory` → **EXCLUDE** — G9's call (King Kai's pets, comic relief).
- `saga_cl_kami` → **420** (210/21/21; = PL) — Guardian-of-Earth lineage = Dende 420 §3, the only other Guardian row; G9 rejects fused Piccolo 3_500 ("a fusion, not him"), KP-young 260 was the alternative anchor.
- `saga_king_vegeta` → **18_000** (9k/900/900; = PL) — G9's stated lineage anchor taken as-is (Vegeta base 18_000 §2; no sub-value exists anywhere).
- `saga_super_gowasu` → **2_500_000_000** (1.25B/125M/125M; = PL) — the group's own proposal decided: Supreme Kai (Shin) 2.5B §5 (nearest Kai row; Gowasu is a Kai of the same order).
- `saga_super_zuno` → **EXCLUDE** — non-combat librarian (G9's own "likely exclude").
- `saga_super_monaka` → **42_000** (21k/2.1k/2.1k; = PL) — ToP-adjacent novice civilian → G15's tabulated-minor band floor (Tupper/Zoire/Cocotte 42k §9).
- `saga_super_jaco` → **120_000** (60k/6k/6k; = PL) — trained Galactic Patrolman → G15 band top (Kahseral 120k §9).
- `saga_super_zeno`,`saga_super_future_zeno` → **EXCLUDE** — Missing #2 (no finite value anywhere, dbpl "∞").
- `saga_super_zeno_guard` → **EXCLUDE** — scene attendants of an unnumbered master; no finite value exists, excluded with their master.

### G10 — Namek/Frieza untabulated (2)
- `saga_mecha_frieza` → **140_000_000** (70M/7M/7M; = PL) — **better anchor than the group's**: 140M is *in the table* — §6 Future Trunks (SSJ, debut) row note "he kills Mecha Frieza at 140_000_000 ✓" → note-derived, no off-table invention; the group's 60M/120M Frieza-form anchors were fallbacks.
- `saga_king_cold` → **120_000_000** (60M/6M/6M; = PL) — the group's stated anchor set (Frieza's forms §3) taken at its top: Frieza (final, 100%) 120M — father at his daughter's peak tier; no King Cold row exists.

### G11 — movies & variants (16)
- `saga_a13`,`saga_a14`,`saga_a15`,`saga_super_a13` → **400_000_000** (200M/20M/20M; = PL) — G11's anchor (Android 16 400M §4) for the whole movie-Android family; no in-table spread exists, so fused Super 13 shares the row (fusion premium unnumbered).
- `saga_garlick_jr` → **1_000_000** (500k/50k/50k; = PL) — Dead Zone has no numbers → nearest-era anchor Piccolo (fused with Nail) 1M §3, the strongest fighter Garlic Jr. overpowers on screen (G11 said "nothing in §3 bounds him" — that rules out *identity* matches, not era anchors).
- `saga_garlick_jr_transformed` → **3_000_000** (1.5M/150k/150k; = PL) — powered-up state jumps one Namek-arc tier to Frieza (final, initial) 3M §3; no Dead Zone number exists (both values proposals).
- `saga_paikuhan` → **3_500_000_000** (1.75B/175M/175M; = PL) — G11's Pui Pui 2M floor is "weaker than him in story" → Perfect Cell 3.5B §4: the anime's Otherworld/Hell filler puts Pikkon above Cell (he dominates Cell in Hell).
- `saga_slug_soldier` → **1_000** (500/50/50; = PL) — G11's conditional anchor decided: Slug's minions are his Namekian crew (display "Slug's Soldier") → Namekian warriors (suppressed) 1_000 §3.
- `saga_gete_robot` → **80** (40/4/4; = PL) — G11's anchor: Android 8 tier 80 §1 (machine-grunt tier).
- `saga_metal_cooler`,`worldboss_metal_cooler`,`worldboss_metal_cooler_copy` → **1_000_000_000** (500M/50M/50M; = PL) — Missing #6 → G11's own stopgap accepted (dbzeta single-list 1B), labeled proposal.
- `saga_metal_cooler_core`,`worldboss_metal_cooler_core` → **13_000_000** (6.5M/650k/650k; = PL) — Missing #6 → G11's stopgap (dbzeta Core 13M), labeled proposal.
- `worldboss_mini_janemba` → **15_000_000_000** (7.5B/750M/750M; = PL) — G11's nearer anchor (Janemba fat 15B §7); the other offered anchor (Super 75B) is a strictly stronger state.
- `saga_broly_ssj_restricted` → **1_750** (875/88/88; = PL +5) — owner-ruled: §7 row note's controlled-state figure ("controlled state 1_750"), the only tabulated restricted-state number; 87.5 → 88 half-up.

### G12 — base-form gaps (3) — owner-fixed (see §A.2)
- `saga_gohan_end_base` → **80_000_000** (40M/4M/4M) — Cell-era base carried into Buu (owner; no dividable Buu-era SSJ row); era confirmed: Buu.
- `saga_gohan_mid_base` → **80_000_000** (40M/4M/4M) — 4B ÷50 (owner); era confirmed: Cell.
- `saga_vegeta_mid_base` → **16_000_000** (8M/800k/800k) — 800M ÷50 (owner); era confirmed: Cell.

### G13 — GT children (9)
- `saga_gohan_gt` → **2_000_000_000** (1B/100M/100M; = PL) — bracket top: adult ace at Goku (base, GT) 2B §8.
- `saga_goten_gt`,`saga_trunks_gt` → **1_750_000_000** (875M/87.5M/87.5M; = PL) — bracket **midpoint** (Pan 1.5B … Goku 2B) — the artifact's midpoint convention; GT teenagers who stopped training.
- `saga_gohan_gt_ssj` → **100_000_000_000** (50B/5B/5B; = PL) — DERIVED ×50 (§11) of the decided base (= §8's tabulated GT-SSJ row ✓).
- `saga_goten_gt_ssj`,`saga_trunks_gt_ssj` → **87_500_000_000** (43.75B/4.375B/4.375B; = PL) — DERIVED ×50 (§11) of the decided base.
- `saga_gohan_gt_baby`,`saga_goten_gt_baby`,`saga_trunks_gt_baby` → **250_000_000_000** (125B/12.5B/12.5B; = PL) — G13's "_baby ≈ Baby's host tier" recipe: Baby Vegeta (base) 250B §8 (displays "… (Possessed by Baby)").

### G14 — no-row forms (3)
- `saga_superbuu_piccolo` → **95_000_000_000** (47.5B/4.75B/4.75B; = PL) — G14's story-position bracket 60B–130B §5 → the artifact's **midpoint** 95B (above the group's 60B floor proposal so the Piccolo absorption reads as a power-up; deviation from the floor stated).
- `saga_super_a17_ranger` → **320_000_000** (160M/16M/16M; = PL) — G14's stated nearest analog (Android 17 320M §4; display "Android 17"); the group's GT-scale caveat kept as a note (a GT-scale amplification has no number).
- `saga_super_broly_giant` → **112_000_000_000_000_000_000** (56e18/5.6e18/5.6e18; = PL) — identity from the asset: display **"Broly (Wrath)"** pins the state → the group's own Wrathful candidate (§9); infant-Great-Ape 100_000 candidate rejected (wrong body); id is the DBS boss-kit entry (`data/dmzsparking/boss_kits/broly.json`).

### G15 — ToP fighters (22) — band on the tabulated ToP-minor ladder
- Fodder **42_000** (21k/2.1k/2.1k; = PL): `saga_u2_harmira`, `saga_u2_prum`, `saga_u2_rabanra`,
  **`saga_u2_roasie`**, `saga_u2_zarbuto`, `saga_u2_zirloin`, `saga_u4_dercori`,
  `saga_u6_geppuman`, `saga_top_student` — rank-and-file (Tupper/Zoire/Cocotte floor §9);
  `roasie` is also the id the quest-correction pass fixes `saga_u2_rozie` to (§5.4);
  `top_student` = generic `top_*` id at the band floor (display "Tien's Student", quest `09_bewitched_pupils`).
- Mid **86_400_000** (43.2M/4.32M/4.32M; = PL): `saga_u4_ganos`, `saga_u4_ganos_true`,
  `saga_u4_majora`, `saga_u4_monna`, `saga_u4_shosa`, `saga_u9_basil`, `saga_u9_lavender`,
  `saga_top_assassin` — individually-fought non-leaders (Kettle §9); `_true` shares the
  character's value (state without a separate number, §1 state-variant rule);
  `top_assassin` = named U9 specialist (display "Assassin of Universe 9").
- Leaders **1_200_000_000** (600M/60M/60M; = PL): `saga_u2_ribrianne`, `saga_u3_agnilasa`,
  `saga_u9_bergamo`, `saga_u9_bergamo_giant`, `saga_u10_dium` — the group's "above the band"
  slot = the next rung of the same tabulated ladder (Vewon §9); Bergamo's giant state shares
  the leader's value (no separate number).

### G16 — unresolved identity / form (14)
- `saga_majunia`,`saga_majunia_giant`,`saga_cl_giant_piccolo` → **322** (161/16/16; **= PL −1**) —
  identity confirmed Ma Junior (quest "Tournament: Piccolo": "King Piccolo's reincarnation has
  entered the tournament"; display "Giant Piccolo Jr."); owner-ruled PL 322 (official
  Raditz-era scouter reading, ch.199). BP lands 1 under PL because melee 16.1 → 16 rounds
  down — documented in §1 (first `= PL −1` case).
- `saga_super_gohan` → **80_000_000** (40M/4M/4M; = PL) — form decided **base**: explicit
  `_ssj`/`_beast`/`_top` siblings exist (geos `dmzsparking_gohan_ssj/_beast/_top`), so the
  plain id is the base body; value = §4 Gohan SSJ 4B ÷50, the same inversion G12 uses
  (G16's other option, Future-Gohan 2.3M, rejected as the wrong timeline's adult).
- `saga_super_goku_farmer`,`_sab`,`_whis` → **70_000_000** (35M/3.5M/3.5M; = PL) —
  owner-ruled inherit: `saga_super_goku` confirmed base (BoG scene figure), so the scene
  variants take its 70M.
- `saga_super_vegeta_jacke`,`saga_super_vegeta_whis` → **800_000_000** (400M/40M/40M; = PL) —
  G16's own "inherit if no form change" decided: displays are plain "Vegeta" (weighted-jacket /
  Whis-training are scenes, not forms) → inherit `saga_super_vegeta` (§4 SSJ row).
- `saga_super_piccolo_giant` → **12_050_000_000_000_000_000_000_000** (6.025e24/6.025e23/6.025e23; = PL) —
  identity from the asset: display **"Orange Piccolo"** → the §9 Gohan (Beast) row-note value
  (= corrected §3 `saga_super_piccolo_orange` row; giant form has no separate number → same
  row). The alternative (fused-Piccolo 300M) rejected by the display.
- `saga_gogeta_base`,`saga_super_gogeta` → **10_800_000_000_000** (5.4T/540B/540B; = PL) —
  §11's "modern material calls Gogeta and Vegito equals" rule → Vegetto (base, Goku Black arc)
  10.8T §9; `saga_super_gogeta` is the plain-id = base convention (same as `saga_super_goku`).
  The §7 Movie-12 inversion (2.5B ÷50 = 50M) stays unused — not a sanctioned derivation.
- `saga_gogeta_blue`,`saga_super_gogeta_ssb` → **1_080_000_000_000_000** (540T/54T/54T; = PL) —
  same equals rule → Vegito Blue 1_080_000_000_000_000 (§9 row note); paired with the base
  rows so base→Blue keeps Vegito's own ×100.

### G17 — Hell ogres (2)
- `hoelle_goz`,`hoelle_mez` → **300** (150/15/15; = PL) — G17's stated anchor = the G9 ogre
  decision (shipped config's implied BP 300); no canon number exists for Goz/Mez either.

### G18 — Vampa creatures / rampage (4)
- `vampa_broly_rampage` → **112_000_000_000_000_000_000** (56e18/5.6e18/5.6e18; = PL) — the
  group's *adult Wrathful state* reading confirmed by assets: entity class `BrolyRampage`
  (registered MONSTER) lives in the **adult** Vampa spar module (`Vampa.class`, "after 30
  seconds he loses control") → §9 Wrathful; the infant reading (Movie-20 note 920–10_000 /
  Great Ape 100_000) rejected — wrong body.
- `vampa_ba`,`vampa_beast`,`vampa_goliamite` → **100** (50/5/5; = PL) — G18's animal-tier
  option (G1 tier, Giran §1): Vampa wildlife, not quest KILL targets (`VampaBeasts.class`
  runs the goliamite pits); no Vampa creature rows exist.

### G19 — Moro arc (1)
- `saga_morosoldier` → **1_500** (750/75/75; = PL) — the Moro arc has no section → nearest-
  canon-analog by **role**: rank-and-file alien soldier = Frieza's soldiers 1_500 §3
  (display "Moro's Soldier", tagged `entities_monster`, no quest KILL rows).

### G20 — Gomah's soldiers (2)
- `saga_gomah_soldier_1`,`saga_gomah_soldier_2` → **1_001_250_000** (500_625_000/50_062_500/50_062_500; = PL) —
  G20's band (Panzy 2.5M … Gomah base 2B, both §10) → the artifact's **midpoint** convention
  (exact midpoint; divisible by 20 so all three integers); identical "Gomah Soldier" grunts
  (display-confirmed) share the value.

### G21 — Resurrection F minor cast (3)
- `saga_rof_sorbet` → **1_500** (750/75/75; = PL) — G21's anchor: ≈ Frieza's soldiers 1_500 §3
  (commander tier of the rank-and-file; "barely a fighter").
- `saga_rof_shisami` → **40_000** (20k/2k/2k; = PL) — named elite with no RoF row → the
  Ginyu-Force ladder's entry rung (Recoome 40k §3): subordinate elite tier.
- `saga_rof_tagoma` → **120_000** (60k/6k/6k; = PL) — "story-strong" per the group → the
  ladder's top (Captain Ginyu 120k §3): the only tabulated strong-soldier anchor
  (Frieza's current right-hand).

**Exclude totals:** 31 ids (G8 23 + G4 2 + G9 6). **Valued:** 151 ids. 151 + 31 = 182 ✓.

---

## D. Layer / section updates

- **§1 method:** BP bullet adds `= PL −1` (the Ma Junior rows — first case where melee rounds
  down); new rounding bullet lists every decided §4 row that needs rounding (12, 50, 130, 150,
  139 ×4, 201, 210 ×8, 1_750, 322 ×3).
- **§2 bucket counts:** **not changed** — no id moved sections (verified programmatically).
- **§5.1 (layer 2):** bandit → 10/1/1 (ruled); both ogres → 150/15/15 (PL 300,
  config-implied); dinokid → 25/3/3 (fixed the old "25/2/2" arithmetic, PL 50); mini_buu →
  65/7/7 (PL 130); dino/sabertooth/giant_fish → 50/5/5; red_ribbon_soldier/robots → 40/4/4;
  turtle + stampede stay excluded/non-derived. Note rewritten (only 2 of 16 rows now
  non-derived).
- **§5.2 (layer 3):** rewrite-rule sentence updated (§4 now carries decided values; wiring
  them into layer 3 deferred to the landing pass — W1 is values-only); Haze rank-oddity
  observation note added (ruling 5).
- **§5.3 (layer 4):** Broly boss row → Movie-10 5B → 2.5B/250M/250M (old column kept);
  "boss-order consequence to review" paragraph replaced by the resolved owner ruling.
- **§5.4:** `saga_u2_rozie` bullet records the resolution — quest-side typo of
  `saga_u2_roasie` (sidequest "Ribbons and Light": world file
  `sidequests\combat\dmzsparking_top_ribbons_and_light.json` line 26 **and** the Sparking jar
  copy `dmzsparking/sidequests/combat/top_ribbons_and_light.json`; only `roasie` exists in
  registry/lang/geo). W1's quest-correction pass fixes the id; `roasie` takes its G15 band
  value 42_000.
- **§6 Example 4:** rewritten to reflect ruling 3 (shared rows stay Movie 8; layer-4 boss
  takes Movie-10 5B; restricted = 1_750).
- **§7:** items 2, 3, 4, 5(b), 5(c) marked **resolved** (identity confirmed / ruled /
  best-effort decided); new item 6 records the seven §3 digit-count corrections; genuinely
  open items kept explicit: **5(a) registry dump** (owner action, the only doc-blocking open
  item), **5(e) the 8 Uncertain-bucket ids** (owner classification), and the external
  **W1-brief ×40→×10 text correction** under item 1.

---

## E. Verification (all re-run after the final edit)

1. **Arithmetic** — script re-computed `health = (PL+1)//2`, `melee = ki = max(1,(PL+10)//20)`,
   and the BP label (`health + 5·melee + 5·ki` vs PL) for **457 structured table rows**
   (all 325 §3 lines + all 133 four-column §4 value rows): **ALL CLEAN**.
   Plus: 14 §5.1 decided triples, the §5.3 Broly triple, and the 10 prose-embedded G3/G16
   triples (incl. the 322 → PL −1 and 130/1750 → PL +5 cases): **ALL CLEAN**.
   Deltas present: `= PL` (majority), `+1` (139 tier), `+4` (12), `+5` (50, 130, 150, 1750,
   210), `−1` (322) — every one documented in §1.
2. **`needs owner value` grep:** **0 occurrences** (also 0 for "owner picks/call/confirm/
   value required/pending owner"; the only remaining "owner" phrases are §2.4's legitimate
   reclassification note and §4 intro's "until the owner signs off").
3. **Bucket integrity:** all 182 flagged ids still appear in §4 (programmatic diff of
   `w1_entity_ids.txt` − §3 − §2.2/2.3/2.4 vs §4 tokens: missing = 0, extra = 0); §4 holds
   186 backticked id tokens = 182 members + 4 §3 references (parsing note updated 184 → 186
   with the two new references named); no id in both §3 and §4 as a member.
4. **§3 vs source:** title-for-title comparison against `power_levels.md` — 272 rows match
   exactly; the remaining 52 are note-derived / split-multi-value / derived rows whose offsets
   are documented in their own notes (midpoints, row-note states, ×50/×100 derivations).
   The 7 digit-count errors found were fixed (§B last row, §7 item 6).
5. **Structure:** every markdown table is column-consistent (script); file is UTF-8 **without
   BOM**, LF line endings preserved; `git status` shows **only** `docs/derived_stats.md`
   modified (474 insertions / 273 deletions), left **uncommitted** on branch `w1-finalize` —
   **not pushed**, no PR.

## F. Open items (for the owner's review)

1. Registry dump for the 618-vs-583 delta (§5.4 / §7 5a) — genuinely open, owner action.
2. The 8 Uncertain-bucket ids (§2.4 / §7 5e) — owner classification; no stats either way.
3. W1 brief text: Ōzaru ×40 → ×10 correction (external to this doc; no artifact number depends
   on it).
4. Sign-off on the pass itself — all 182 decisions remain labeled *proposed, not in PL table*.
