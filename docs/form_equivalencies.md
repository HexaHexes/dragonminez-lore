# Form equivalencies (issue #53) — players and mobs alike

This file is the pack's signed record of how strong every form is
relative to a base form, and of the equivalencies between forms. It is
**entity-neutral** (owner ruling): the same numbers govern players and
mobs. Players get them through the live form configs
(`config/dragonminez/**/forms/*.json`, written by this mod's
`FormMultiplierPatch`); every mob-side power representation — tournament
fighter PLs, boss PLs (`BossStatLookup`), datapack mobs — derives from
the rows below, never from a separate estimate. The values are the
*targets at the mastery cap*; a form's mastery-0 start is
`formStartPercent` of its target (default 50%).

## The tier ladder

Independent targets, anchored at SSJ3 (nothing at or below moves):

| tier | target | source |
| --- | --- | --- |
| classic / Ōzaru | ×10 | official (manga ch.233) |
| first transformation (T1) | ×50 | official SSJ row (Daizenshuu 7, SEG) |
| second (T2) | ×100 | official SSJ2 row |
| third (T3) | ×400 | official SSJ3 row — the compression anchor |
| god | ×20,000 | SSG/SSJ4 derivation (BoG and GT PL pairs) |
| divine band | ×1,000,000 | SSB composition (SSG ×20,000 × the tabulated ×50) |

`formCompression` reshapes only what sits **above ×400** (log-space,
quadratic ramp — see the README); at the default 1.0 every value above
is exact.

## The endgame band (owner rulings)

Band members are *derived from their anchors* through fixed signed
ratios, so the relations hold at any compression ratio:

| form | target | relation |
| --- | --- | --- |
| SSJB, every race's divine top, UI/UE Sign | ×1,000,000 | the divine band |
| SSJ4 LB (both), UI/UE Sign | ×1,150,000 | band +15% (SSJB × 23/20) |
| SSJB Evolved / Perfected | ×20,000,000 | (LB + kaioken ×20) × 20/23 = −13% |
| MUI / MUE | ×26,000,000 | (LB + kaioken ×20) × 26/23 = +13% |
| LB + Kaioken ×20 | ×23,000,000 | the chain anchor |

`formMaxDeviationPercent` (default 15) validates every relation above
at patch time and warns on a violation. The black/orange step forms
(frostgod black, frieza black, orange giant, awakened gold giant) sit
at their golden anchor +15% for the same reason.

**Equivalencies (owner rulings):** SSJ4 LB = SSJB × 1.15 · E/P and
MUI sit against LB + kaioken ×20, never above the MUI/MUE ceiling ·
both Limit Breakers are equal and divine (no god-ki stacking) · SSJ4
LB = SSJB, and both Limit Breakers and SSJ4 stay equal across their
[D]/[GT] copies · SSJ4 x20 + god-ki is excluded (GT carries no god
ki) · Super Saiyan Blue feeds both Perfected and Evolution in the
mastery-share ladder (both children inherit from Blue; Perfected feeds
nobody).

## The mastery economy (all entity-shared)

| rule | value | knob |
| --- | --- | --- |
| mastery arc | 1000 | `formMaxMastery` |
| form start at mastery 0 | 50% of target (`maxStats` = 100/pct) | `formStartPercent` / `formStartOverrides` |
| next-form unlock gate | 25% of the arc (250) on the requisite | `formUnlockMastery` |
| stacking gate | 10% of the arc (100) | `formStackMastery` |
| mastery inheritance | 25% of the gain to each listed form (`shareMasteryWith`, cross-group ids allowed) | `formInheritMasteryPercent` |
| kaioken | flat at ×N (no curve) | per-form flag |

VIT and ENE are never multiplied by forms (locked to 1.0); pwr, def and
str/skp carry the target together; speed and stamina keep stock values.
