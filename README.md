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

## Status

In development - the config patcher, the datapack migration and the
tuning passes are tracked in this repository's issues. The roadmap
includes stat-formula tuning, a first-class dynamic growth system with a
TP-to-AP reward switch, and cross-race equivalent-form viability.

## Configuration

Everything lives in one file, `config/dragonminez_lore-server.toml` (a
SERVER config, so it travels with the world save). It opens with the
master switch, `patchConfigs`, which turns all patching off at once -
off means this mod never writes to another mod's configs, and the pack
runs stock. Below it sit one switch per correction category and the
value knobs that category applies; every knob starts at its shipped
stance, and no lore value is applied without a setting behind it.

The patcher runs on every server start, after both source mods have
written their configs for the boot. Before the first change to any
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

The datapack ships behind its own switch, separate from the patcher:

| Knob | Default | Meaning |
| --- | --- | --- |
| `extractLoreDatapack` | `true` | Extract the embedded lore datapack to `<world>/datapacks/dragonminez_lore.zip` before the world loads. Off removes the extracted file, leaving stock datapack behaviour. |

## Credits

- Built on [Minecraft Forge](https://files.minecraftforge.net/).

## License

GNU Lesser General Public License v2.1 - see [`LICENSE`](LICENSE).
