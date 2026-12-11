# DragonMine Z: Lore Accuracy Support

DragonMine Z: Lore Accuracy Support keeps a Dragon Ball pack true to the
series across DragonMine Z and DMZ Sparking. It re-applies the pack's
corrected values to both mods' configuration files every time the server
starts - so an update or a regenerated config can never silently lose the
lore work - and ships its own datapack data for everything the datapack
layer can reach, from Lightman's drop tables to tournament rosters.

Everything it changes is exposed as a tuning knob in its own server
config: each correction group can be switched off on its own (so a mod
update can be triaged group by group), and no lore value is applied
without a setting behind it. The current values - starting with the form
work already done on the pack's server - are the baseline, not the
ceiling: development reevaluates and retunes them as it goes.

## What it does

**Patches configs on every start.** An idempotent, backed-up rewrite of
DragonMine Z's and DMZ Sparking's configuration files applies the pack's
lore corrections - tournament fighter stats, form multipliers, race and
battle-power settings - and re-applies them whenever either mod
regenerates its files.

**Ships the lore datapack.** Datapack-reachable content rides in the
mod's own data: the drop-scaling parameters Lightman's-Currency-support
reads and the adjusted coin-drop tables for the top tiers. Because a
mod's resources cannot be disabled individually, the pack is built as a
ZIP inside the jar and extracted to `<world>/datapacks/` before the
world loads - where it carries its own datapack id, so
`/datapack disable "file/dragonminez_lore"` takes it down alone. The
extraction runs on every start (updated content refreshes the file) and
is behind its own toggle. One restart of timing to know: the world reads
its datapacks just before extraction runs, so a first boot writes the
file and the pack takes effect from the next restart on.

**Scales natural spawns with the player.** Naturally spawned mobs -
vanilla, DragonMine Z and DMZ Sparking, including Apotheosis bosses on
the DMZ roster - multiply their health, melee and ki with the nearest
player's DMZ stats through a log curve: one step per tenfold past a
baseline battle power, clamped to a configurable ceiling (100x by
default). The anchor is battle power by default (the pack's canonical
number) or DMZ level, quest and tournament fighters are never touched,
and off means stock stats. DMZ Sparking's openworld zone foes fall under
the same law (issue #36): their parity budget is replaced from the mob's
own original stats on its first tick, no result ever exceeds
`scaleStatCap` times that original, and `scaleMobLabel` decides who wears
the `Lv` label. This replaces `DMZ Apothic & Vanilla
Scaling`'s vanilla-side scaling (its hits-to-kill boss model and
per-level formula were retired in favour of the single curve - see
issue #17).

**Scales the melee line and attack speed with the player.** A swing deals
`melee x (1 + weapon% + enchant%)` - the held weapon's approved
per-item share and the scaled enchant flat (K = 2) as percent of DMZ melee,
replacing the flat vanilla addend that dominated at fresh stats and faded
to noise at high stats (issue #23, with #20's enchant rider folded into the
same line); ki weapons keep their ki-stat formula alongside. Combo speed
follows the same log curve on battle power (per-item base speeds, ceiling
x2). Every value is a knob, off = stock DMZ composition and speeds.

## Status

In development - the config patcher and the tuning passes are tracked
in this repository's issues; the datapack migration is **complete**
(the lorepack ships the drop curve, the adjusted Lightman's tier loot
tables and Sparking's arena/tournament rosters). The roadmap
includes stat-formula tuning, a first-class dynamic growth system with a
TP-to-AP reward switch, and cross-race equivalent-form viability.

## Configuration

Everything lives in one file, `config/dragonminez_lore-server.toml` (a
SERVER config, so it travels with the world save). It opens with the
master switch, `patchMode`, which selects how patching runs: `always`
(the default) re-applies the lore corrections on every server start so
a source-mod update that regenerates its configs gets corrected again;
`once` runs a single pass at the next server start and then rewrites
itself to `off` - the config file is the state, and re-setting it to
`once` doubles as an "apply now" button; `off` means this mod never
writes to another mod's configs, and the pack runs stock. (Older
versions shipped a `patchConfigs` boolean - `false` maps to
`patchMode = "off"`.) Below it sit one switch per correction category
and the value knobs that category applies; every knob starts at its
shipped stance, and no lore value is applied without a setting behind
it.

Under `always` the patcher runs on every server start (under `once`,
exactly once), after both source mods have written their configs for
the boot - and a final reload pushes the patched files into DMZ's live
config, so first boots behave patched too (no restart needed) and the
mid-phase form re-adds the source installers make never reach the
menus. Before the first change to any
file it copies the pristine bytes to a `.bak` beside it, and it never
rewrites a file whose corrected values already stand - so a second
boot is byte-stable, a later run never clobbers the original backup,
and keys the corrections do not know (hand edits included) pass
through untouched. The correction groups and their knobs grow with the
implementation and are documented here as they land; the first group,
tournament fighter stats, is live:

| Knob | Default | Meaning |
| --- | --- | --- |
| `patchTournaments` | `true` | Correct fighter stats in `config/dragonminez/tournaments/*.json`. |
| `tournamentFighterHealth` | `-1` | Health for every fighter (champion, semifinalists, finalists, contenders); `-1` keeps each file's own value. |
| `tournamentFighterMelee` | `-1` | Melee damage for every fighter; `-1` keeps each file's own value. |
| `tournamentFighterKi` | `-1` | Ki damage for every fighter; `-1` keeps each file's own value. |
| `patchHitsToKill` | `true` | Correct DragonMine Z's adaptive mitigation in `config/dragonminez/combat.json` so parity fights average `targetHitsToKill` hits. |
| `targetHitsToKill` | `8` | The target average hits-to-kill at stat parity (DEF/VIT/STR equal to the incoming damage); the four adaptive-mitigation keys are derived from it and re-asserted under `patchMode = always`. |
| `limitBreakerDonors` | `5` | Donor count written into `config/dmzsparking/training.toml` (`[limitBreaker]`) for the Limit Breaker ritual; `0` or `-1` keeps dmzsparking's own count. |

The hits-to-kill calibration reads its anchor from DMZ's own files (the
warrior stat scalings, the curve knees, the DR parameters) and writes
only the four derived keys - DMZ's `enableAdaptativeDefenseMitigation`
switch and every other key stay untouched, and with the toggle off the
combat file keeps DMZ's stock values.

The Limit Breaker donor count carries the form's lore into the ritual
that grants it: SSJ4 Limit Breaker is SSJ4 infused with the divine ki
of five Super Saiyan Gods, so Goku's Trial needs five donors (DMZ's own
Super Saiyan God ritual ships `requiredDonors: 5`). The patcher rewrites
only that one line of dmzsparking's `training.toml` - a splice, not a
re-render, so section order, comments, line endings and hand edits stay
byte-for-byte intact - and with the knob at `0` or `-1` the file keeps
dmzsparking's stock count.

The datapack ships behind its own switch, separate from the patcher:

| Knob | Default | Meaning |
| --- | --- | --- |
| `extractLoreDatapack` | `true` | Extract the embedded lore datapack to `<world>/datapacks/dragonminez_lore.zip` before the world loads. Off removes the extracted file, leaving stock datapack behaviour. |

Natural-spawn scaling rides the same file:

| Knob | Default | Meaning |
| --- | --- | --- |
| `scaleNaturalSpawns` | `true` | Scale world-spawned mobs (biome `NATURAL` + raid/structure `STRUCTURE` spawns) with the nearest player's stats; a spawn that joins before any player is in range keeps its marker and retries on the next join (chunk reload), so chunk-generation spawns scale as a player approaches. Off = stock stats. |
| `scaleNamespaces` | `["minecraft", "dragonminez", "dmzsparking"]` | Whose natural spawns scale - vanilla joins the DMZ/Sparking mobs (absorbed from `dmz_apothic_vanilla_scaling`). Empty = nothing scales. |
| `scaleAnchor` | `BATTLE_POWER` | Player stat the curve reads: `BATTLE_POWER` or `DMZ_LEVEL`. |
| `scaleBaseline` | `100` | The anchor value that maps to x1.0 (peak-human battle power). |
| `scaleStep` | `1.0` | Multiplier gained per tenfold past the baseline (x2 at 1,000 battle power, x3 at 10,000...). |
| `scaleCeiling` | `100.0` | The highest multiplier, however strong the player is. |
| `scaleFloor` | `1.0` | The lowest multiplier - 1.0 means weak players never make mobs weaker than stock. |
| `scaleScanRange` | `96.0` | Blocks around a spawn to look for the anchoring player; none in range means stock. |
| `scalePartyMode` | `NEAREST` | How a party's anchors combine for the spawn anchor: `NEAREST` (closest player alone - today's behavior), `AVERAGE` (online party mean), `STRONGEST` (online party best), or the 50/50 blends `NEAREST_AVERAGE` / `NEAREST_STRONGEST`. Party = `PartyManager` online members of the closest player inside `scaleScanRange`; solo degrades to `NEAREST` (owner ruling, issue #8). |
| `partyBonusStatPerExtraPlayer` | `0.10` | Full-stat multiplier bonus per extra co-op party member beyond the first, composed on top of the curve (+10% per extra member - the absorbed `partyBonusHpPerExtraPlayer` widened to all stats by owner ruling). `0` = off; solo play is always x1. |
| `maxPartyBonusMultiplier` | `2.5` | Ceiling on the combined party bonus multiplier (the absorbed `maxPartyHpBonusMultiplier`). |
| `scaleBlacklist` | `["minecraft:silverfish", "minecraft:endermite"]` | Entity ids that always spawn at stock stats (the vanilla blacklist `dmz_apothic_vanilla_scaling` shipped). |
| `scaleStatCap` | `1000` | Hard ceiling: a scaled mob's stats never exceed this multiple of its own original stats, whatever the curve says - the guarantee holds even when another mod's stat pass has already moved the value (issue #36). |
| `scaleMobLabel` | `OPENWORLD` | The `Lv` label on scaled enemies: `ALWAYS` labels every mob the scaler adopts, `NEVER` strips the openworld foes' labels, `OPENWORLD` leaves DMZ Sparking's zone labels as they are (issue #36). |

**Absorbed, dropped and recorded - the `dmz_apothic_vanilla_scaling` (dmzscaling) matrix (issue #17):**

| dmzscaling feature | fate |
| --- | --- |
| Vanilla-mob scaling by the nearest player | **Absorbed** - `scaleNamespaces` defaults to `["minecraft", "dragonminez", "dmzsparking"]`: one log curve for every namespace, exactly as dmzscaling scaled vanilla. |
| Linear per-DMZ-level formula (`1.5 + 0.15/level`, cap 100) | **Retired** - the single log curve replaces it (owner ruling: one system, no second tier). |
| Default vanilla blacklist (silverfish, endermite) | **Absorbed** - now the `scaleBlacklist` default. |
| Miniboss/boss tier entity lists (warden, elder_guardian, ravager, evoker, piglin_brute; dragon/wither + modded patterns) | **Dropped by design** - with one curve there is nothing to differentiate; per-tier knobs can return later if the owner wants them. |
| Hits-to-kill model (`targetBasePowerHits`, `maxHitPercentOfPlayerHp`) | **Discarded** - the pack's tuned hit counts are not absorbed (owner ruling). |
| Boss roster filter, boss mixins, boss JSONs | **Moved** to `dragonminez-apotheosis` (the split ruling) - that repo owns the boss admission gate and stat variants. |
| Bonus armor (`maxBonusArmor 30` vanilla / `8` miniboss) | **Not absorbed - recorded for the owner**: the exact armor formula was never captured, and this scaler touches health/melee/ki only. |
| Party scaling (`partyScalingMode AVERAGE`) | **Absorbed** (owner ruling, issue #8): `scalePartyMode = NEAREST \| AVERAGE \| STRONGEST \| NEAREST_AVERAGE \| NEAREST_STRONGEST` (default `NEAREST`) plus `partyBonusStatPerExtraPlayer = 0.10` — a full-stat buff, not HP-only — capped by `maxPartyBonusMultiplier = 2.5`, on full scope. Mixin-free through `PartyManager.getAllPartyMembers` (self-only when solo, so every mode degrades to `NEAREST`). |
| `UltraDifficultyBridge` / difficulty scaling | **Not absorbed** - DMZ's own difficulty multipliers already compose for DMZ-managed mobs through DMZ's applier; the bridge existed only to feed the retired curve. |

The melee line and attack speed ride the same file (issues #23 and #20):

| Knob | Default | Meaning |
| --- | --- | --- |
| `scaleWeaponDamage` | `true` | The melee line becomes `swing = melee x (1 + weapon% + enchant%)` - the weapon's share and the scaled enchant flat as percent of the player's DMZ melee, DMZ's flat vanilla addend removed. Off = stock DMZ composition (stat line + flat addend). |
| `weaponPercents` | see meaning | Per-item weapon share as `item_id=percent` (the approved sqrt ladder: `minecraft:iron_sword=8.45` ... `dragonminez:z_sword=77.14`, anchor = all-100 melee of 71). Unlisted items (fists, tools) share 0; edit to retune any weapon. |
| `enchantFlatDamageScale` | `2.0` | K (issue #20): the enchant's flat damage reinterpreted as percent points of the fist, times K - Sharp V (flat 3) contributes `3 x K` percent. 0 disables the enchant share. |
| `scaleAttackSpeed` | `true` | Effective attack speed = per-item base `x clamp(1 + step x log10(bp / baseline), 1, ceiling)` - the W2 log curve on battle power. Off = stock per-item speeds. |
| `attackSpeedBaseline` | `1000.0` | Battle power at which the speed curve sits at x1. |
| `attackSpeedStep` | `0.5` | Speed growth per tenfold battle power (+50% at 10x the baseline). |
| `attackSpeedCeiling` | `2.0` | Hard ceiling on the speed multiplier; 1.0 disables upward scaling. |
| `scaleArmorMitigation` | `true` | Worn armor leaves the defense-stat fold (`armor x 0.5 + toughness x 0.7`) and applies as percent mitigation instead - gear armor counts exactly once (the #27 no-double-mitigation rule). Off = stock fold, no percent. |
| `armorPercents` | see meaning | Armor pieces as `material:slot=percent` (`ArmorMaterial.getName():head/chest/legs/feet`, e.g. `netherite:chest=8.8`, `kikono:chest=12.0` - the approved ladder: full netherite ~20% composed, DMZ KIKONO sets ~27%). Composed across pieces as `1 - P(1 - p)`, then multiplied with DMZ's curve. |

The guard gate runs client-side, so its knobs live in the client file the pack ships with the mod (`dragonminez_lore-client.toml`, issue #24):

| Knob | Default | Meaning |
| --- | --- | --- |
| `blockWithHeldItems` | `true` | Block with any tool/weapon that has no right-click function, not just empty hands (both hands must qualify; the axe yields to a targeted strippable block in reach). Off = stock empty-hand-only guard. |
| `blockableItemIdRegex` | `[]` | Item-id patterns (regex find) forced eligible beyond the tool/weapon heuristics. |
| `rightClickItemIdRegex` | see meaning | Item-id patterns whose right-click wins over the guard - the defaults cover DMZ's `use`/`useOn` items (radars, capsules, nimbus, vehicles, seeds, weights...) and the vanilla no-animation users (fishing rod, flint and steel, shears, spawn eggs, music discs...). |

The form economy rides the same server file (issue #28) - hold-time
calibration, passive-regen floors, the mastery family table, kaioken's
xN series and the lore stack matrix:

| Knob | Default | Meaning |
| --- | --- | --- |
| `patchFormEconomy` | `true` | Write this mod's form-economy corrections (drains, floors, mastery, stacks). Off = stock DMZ economy everywhere, including the forms that sustain passively forever. |
| `formHoldSeconds` | `120` | The hold target (30-600): every draining form's `energyDrain` re-solves from it at that form's unlock stats (mastery 0, release 50, no zone). Drain and regen run in whole points per second, so holds land in the integer band around the target rather than on it. |
| `regenFillSeconds` | `300` | Passive floor for health, ki and stamina: they regenerate at most `pool/this` per second - the trickle that supplements (meditation, recovery enchants, capsules, apotheosis affixes) are meant to beat. The drain derivation reads the same floor, so changing it does not shorten holds. `0` = stock DMZ rates. |
| `poiseRegenFillSeconds` | `60` | Passive poise floor: poise regenerates at most `pool/this` per second (stock is 10%/s, i.e. fill 10). `0` = stock. |

The drain pass writes the posted calibration table (the ship list) into
DMZ's race form trees: the loreful free forms (`energyDrain = 0` -
androids, false form, pure majin...) keep their zero, forms whose
unlock gate resolves nowhere stay at stock, and the writes stay
idempotent and backup-first like every other correction group. The
floors cap DMZ's health, ki and stamina regen events - ki exempting the
active charge, which is spend recovery rather than the passive trickle -
and poise, which has no event, through a mixin on
`TickHandler.regeneratePoise`, all four behind the knobs above. The
mastery family table ships its differing rows as data (grade 1's
over-grow, the mastered-SSJ/kaioken/ultimate reversals, ultimate's
cap). The hold target covers every form measured unstacked at mastery 0
- stack forms included: each stack form's primary resource (ki for
UI/UE, health for kaioken and overclock, stamina for mimicry) re-solves
against its unlock window's anchor through the same calibration as the
racial forms, with DMZ's secondary laws (the pool-percent floor, the
offense ratio, the regen-drain coupling) solved exactly; UI/UE's
stamina stays at stock because the pool-percent floor can never catch
the solved ki drain. Kaioken's levels additionally carry the ruling's
xN burden - each `stackDrainMultiplier` derives as `N / anchor` so the
composed drain lands on exactly N times the no-stack total at the
anchor, and each level's HP burn is overwritten by its unstacked-hold
solve; and the stack matrix writes `incompatibleWith` rows so god-ki
enhancement stacks with mortal forms only (SSG/Blue and the Limit
Breaker excluded by name) while ultimate, UI and UE refuse their
lore-illegal bases - every removed combination is logged at boot as the
design's removal list.

Two form-content corrections ride the same file (issues #32 and #33):

| Knob | Default | Meaning |
| --- | --- | --- |
| `patchSsj5Scrub` | `true` | Remove DMZ Sparking's `ssj5` entry from the AF group file (`races/saiyan/forms/dmzsparking_af.json`). The group file itself stays - dmzsparking's installer recreates absent files from its jar but leaves a present file alone - and the group's skill and price records are untouched. Off = SSJ5 ships as dmzsparking shipped it. |

The SSJ4 [D] Limit Breaker rides `patchFormEconomy` (the form-economy
section above): the patcher materializes
`supersaiyan.supersaiyan4daimalb` directly after its [D] base with
GT4lb's unlock block (superforms skill 10 + [D]-base mastery 100), its
capstone mastery rates, the five-SSG divine-infusion multipliers
(2850 on str/skp/pwr/def, maxStats 2.0), the `transf.daima` animation
and the hold-calibrated drain - and the new form joins the stack
matrix's SSJ4 exclusions. Its display name ships as a lang key inside
the mod jar (`SSJ4 [D] Limit Breaker`): display names resolve from
lang, not config, and the prettified fallback can never render `[D]`.
Off = no such form, the file stays byte-identical.

Both Limit Breaker forms wear the god-ki look behind the same toggle:
hair at the per-channel mix of the Daima SSJ4's and Super Saiyan God's
colors, Super Saiyan God's outline shader, and - on the [D] Limit
Breaker - Super Saiyan God's red eyes. The live configs are the source
of truth (the mix is derived at patch time, not hardcoded), so the look
tracks them; the GT Limit Breaker keeps its own eyes and fur.

Two more form-content knobs ride the same toggle: `ssj4GtQuest`
(default `gt_saga:28` - the "Super Saiyan 4" quest) and
`ssj4DaimaQuest` (default `daima_saga:17` - the Daima saga's closer)
shift each SSJ4's unlock moment to its quest, replacing the
superforms-skill and mastery moment gates while keeping the
previous-form requisite; the parity band the quest sits in drives the
form's drain anchor. Empty = leave the stock gates. The GT Limit
Breaker's display name ships as a lang key too (`SSJ4 [GT] Limit
Breaker`), matching its [D] sibling.

`patchSsj4FpMerge` (default on) folds SSJ4 Full Power into SSJ4: the
`oozaru.supersaiyan4fp` entry is deleted, the Limit Breaker's form
requisite re-points at both SSJ4 forms, and the trial's two reads that
would otherwise lock (mastery and stance) follow through a mixin -
`fpLevel()`'s built-in fallback keeps the skill gate at 9 untouched. A
resurrection attempt by dmzsparking's own form installer is re-scrubbed
on the same boot under `patchMode = always`. Off = Full Power ships as
stock.

## Canon form multipliers (issue #53)

`patchFormMultipliers` (default on) writes this mod's signed 122-row
canon table into every form's `strMultiplier` / `skpMultiplier` /
`defMultiplier` / `pwrMultiplier`, locks `vitMultiplier` and
`eneMultiplier` to 1.0, and applies the mastery economy below. The
module runs last in the patch chain - the single writer of those fields
after the [D] Limit Breaker insert - so with the toggle off stock DMZ
multipliers stand (and issue #33's 2850 Limit Breaker values return).
Every row's source (official section-11 row, PL-ratio derivation,
parity line-rank, identity slot or owner ruling) is recorded in the
signed table comment on issue #53.

| Knob | Default | Meaning |
| --- | --- | --- |
| `patchFormMultipliers` | `true` | Write the signed canon multiplier table and the knobs below. Off = stock multipliers (issue #33's 2850 stands). |
| `formMaxMastery` | `1000` | `maxMastery` written to every form - the owner's 1000-point arc; `<= 0` leaves stock caps. |
| `formStartPercent` | `50` | Percent of the canon target each form starts at (mastery 0): config = target x pct/100 and `maxStatsMultiplier` = 100/pct, so the cap always lands on target. Kaioken stays flat (its per-form flag wins); a config the engine's `<= 1` mastery gate would swallow goes flat at the target. |
| `formStartOverrides` | `{}` | Per-form `'group.formId=percent'` starts that beat the global percent - the owner's "some endgame forms start weaker and grow stronger" allowance (e.g. `ultrainstinct.mastered=40`). |
| `formMaxDeviationPercent` | `15` | The band guard: every declared anchor-relation (SSJB -> LB and the Signs, golden -> the black/orange steps, LB + kaioken x20 -> E/P and MUI) must sit within this percent of its anchor or the patch logs a warning. `<= 0` skips the check. |
| `formCompression` | `1.0` | Non-linear ladder compression: 1.0 = the signed lore values exactly. Targets at or below SSJ3 (x400) never move - the quick early climb - and above it `log10(T') = log10(400) + span x (t - (1-r) t^2)`, compression ramping toward the top. Bands move as units, so every deviation relation stays exact at any ratio. Range 0.5-2.0. |
| `formUnlockMastery` | `25` | The next-form unlock gate, as a **percent of the mastery arc**: a form unlocks only when its `formRequisite` has reached `percent x maxMastery / 100` (`meetsMasteryRequisite`, so the gate follows `formMaxMastery` - 25 of the 1000 arc = 250). Forms without a requisite never check it; `0` leaves stock values. |
| `formStackMastery` | `10` | The stacking gate (`stackOnMastery`), as a **percent of the mastery arc**: mastery needed to allow stacking between that form and another (`10 of the 1000 arc = 100`); forms with a stock of 0 keep 0; `0` leaves stock values. |
| `formInheritMasteryPercent` | `25` | Mastery inheritance: training a form grants this percent of the gain to every form it lists in `shareMasteryWith` (donor-side, `group.form` ids - links cross form groups). Written on donors only. |

Three matrix rulings ride the same toggle: the states (ultimate, UI/UE
Sign and Mastered) refuse every other form in the live trees - standalone
states whose over-base target lands with form = 1; kaioken refuses the
Blue Evolution/Perfected pair (they internalize its boosted level); and
god-ki enhancement refuses the god line, both SSJ4s and both Limit
Breakers (divine forms). The owner's SSB ruling ships as an exact spec:
Super Saiyan Blue feeds both Perfected and Evolution, Perfected feeds
nobody, and the unlock chain is untouched.

The equivalencies the table encodes (LB = SSJB + step, E/P and MUI
against the LB + kaioken anchor, the ±13/15% band) apply to players and
mobs alike - the form configs are entity-shared, and the signed ladder
ships in `docs/form_equivalencies.md` so every mob-side PL
representation (tournament fighters, boss PLs, datapack mobs) derives
from the same numbers.

## Enemy stats (issue #8 / W1)

`patchMobStats` (default on) writes this mod's derived enemy stats into
the two stat surfaces: `config/dragonminez/entities.json` and the
quest/sidequest KILL objectives. The pipeline (one derivation, shared
with the form ladder): **canon PL → `0.5×PL / 0.05×PL / 0.05×PL`**
(the ruled mapping in `docs/derived_stats.md` §1, `BP = PL` identity
checked here) **→ `formCompression`** (the *same* knob as the forms:
anchor = SSJ3's BoG row 28,000,000,000, top = Beerus 5×10²¹, r = 1 is
the exact full canon push) **→ the two knobs below**. Every live id is
covered by the signed resource `data/dragonminez_lore/mob_disposition.json`
(618 rows: 476 with a signed PL, 142 keep-stance), so nothing falls
through to a registry default.

Vanilla mobs join through `data/dragonminez_lore/vanilla_defaults.json`
(35 rows, owner ruling: Option A): their harvested 1.20.1 attribute
defaults as `[health, melee, ki]` (ki = 0 everywhere), written **raw**
through the two knobs only — no PL derivation, no compression, values
unchanged. The five flagged exclusions stay out: `giant` (not naturally
spawnable), `wither` / `ender_dragon` (boss-tier, summoned/event), and
`slime` / `magma_cube` (HP and melee are size-overridden at runtime by
`setSlimeSize`, which a static entry cannot represent).

| Knob | Default | Meaning |
| --- | --- | --- |
| `patchMobStats` | `true` | Write the derived mob stats. Off = stock `entities.json` and quest values. |
| `enemyTankyMultiplier` | `1.0` | How tanky enemies are: multiplies derived **health** on all three surfaces (entities, quests, LORE boss base before rarity). `1.0` = as-derived. |
| `enemyDamageMultiplier` | `1.0` | How damaging enemies are: multiplies derived **melee and ki** on all three surfaces. `1.0` = as-derived. |

**Composition (the Q2 resolution):** the knobs apply at *write time*
only - never on the natural-spawn curve. That keeps `BP = PL` true on
every derived value (the knobs are the sanctioned overlay after the
identity check), applies each knob exactly once per surface (no
double-apply), and leaves `scaleBaseline` / `scaleStep` / `scaleCeiling`
/ `scaleStatCap` untouched. The LORE boss path (`BossStatLookup`)
applies the same compression + knobs as its base, before rarity.

**What is never rewritten:** decided/classification excludes keep their
registry-stance values and are never given derived stats; quest values
for excluded ids stay untouched (DMZ's precedence does the rest -
quest-tagged mobs skip `entities.json` entirely); `#`-prefixed
objective placeholders stay disabled; and `Transform*` values keep
their stock per-objective ratio to the base (a transform's separate
entity PL stays an owner-retune item). The known quest-key typo
(`dmzsparking:saga_u2_rozie` → `roasie`) is corrected in-pass.

## Credits

- Built on [Minecraft Forge](https://files.minecraftforge.net/).

## License

GNU Lesser General Public License v2.1 - see [`LICENSE`](LICENSE).
