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
reads, adjusted coin-drop tables, and tournament roster content.

## Status

In development - the config patcher, the datapack migration and the
tuning passes are tracked in this repository's issues. The roadmap
includes stat-formula tuning, a first-class dynamic growth system with a
TP-to-AP reward switch, and cross-race equivalent-form viability.

## Configuration

Everything lives in one file, `dragonminez_lore-server.toml`: per-group
patch toggles plus the value knobs each patch applies. Details grow with
the implementation and are documented here as they land.

## Credits

- Built on [NeoForge](https://neoforged.net/).

## License

GNU Lesser General Public License v2.1 - see [`LICENSE`](LICENSE).
