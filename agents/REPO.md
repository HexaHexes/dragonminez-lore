# Repo rules - dragonminez-lore

Repo-specific rules and notes. The org-wide `AGENTS.md` beside this file is
maintained in [`neoforge-mod-template`](https://github.com/HexaHexes/neoforge-mod-template)
and pulled in verbatim - **never hand-edit it.** Everything in this file is this
repo's own and is edited freely; keep it aligned with the org rules rather than
restating them.

**Repo:** `HexaHexes/dragonminez-lore` - **Mod ID:** `dragonminez_lore` - **Branch:** `forge-1.20.1` (the loader line; this is the default branch - no `main`)
**Platform:** Minecraft 1.20.1 / Forge 47.4.18 / JDK 17 toolchain (Gradle runs on 21) - **Jar:** `build/libs/dragonminez_lore-forge-1.20.1-<version>.jar`

Lore-accuracy companion for DragonMine Z and DMZ Sparking: an idempotent,
backed-up config patcher re-applies the pack's corrected values (tournament
fighter stats, form multipliers, race and battle-power settings, and the rest
of the DMZ/Sparking config surface) on every server start, and the mod ships
its own datapack content (drop-scaling parameters, adjusted Lightman's coin
drop tables, tournament roster data). Every correction group and value is a
knob in `dragonminez_lore_server.toml`; existing values on the pack's server
are the starting point that development reevaluates and retunes.

**Dependencies**
- Required: Minecraft 1.20.1, Forge 47.x, DragonMine Z 2.2+ (`maven.modrinth:dragonminez`), DMZ Sparking 1.5+ (`curse.maven:dmzsparking-1663613`), Lightman's Currency 1.20.1-2.3+ (`curse.maven:lightmans-currency-472521`). All three are mandatory in the forge `mods.toml` - the mod has nothing to do without them - but the jar never embeds them (`modCompileOnly` only).
- No optional dependencies: without the required set the patcher has no targets.

**Pin discipline:** DMZ pins to the Modrinth version id `GTkzwpju` (1.20.1-2.2.1, the DBA pack build). Lightman's Currency pins to Curse file `9048567` (1.20.1-2.3.0.6). DMZ Sparking pins to Curse file `9657085` (1.5.1). Same pins as `dragonminez-lightmans` - change them together.

**Test:** `./gradlew runGameTestServer` - `SmokeGameTests` (1 smoke test: this mod + the required graph loaded). `expectedTests = 1`
in `build.gradle` must match the `@GameTest` count. The run stages the pack graph through `modRuntimeOnly` (MDG puts them on the run classpath, where FML discovers them; not transitive, so DMZ's three mandatory deps are listed explicitly) and scopes the vanilla gate with `forge.enabledGameTestNamespaces` so a stray dependency test cannot fail the run.

**Gotchas**
- **This repo is the template's stonecutter multi-loader tree on the 1.20.1-forge node** (`.sc_active_version`, `versions/1.20.1-forge/`, `build.forge.gradle` with ModDevGradle LegacyForge). Loader-specific build wiring lives in `build.<loader>.gradle`; shared identity lives in `gradle.properties`. The forge node needs the mixin annotation processor + refmap wiring when the first mixin lands - see `docs/mixin-rules.md` (its no-refmap rule is NeoForge-scoped; forge 1.20.1 production jars are SRG-reobfuscated).
- **CI's `./gradlew build` compiles all four nodes** (root `build.gradle` is inert - each node uses only its own buildscript). Loader-specific sources must therefore carry stonecutter predicates: the patcher (`config` + `patch` packages, and the tests that drive it) is forge-line code behind `//? if forge { ... //?}`; loader-neutral code (pure Java + Gson) stays unconditional. A predicate region may contain javadoc - stonecutter escapes the comment delimiters when it chisels.
- **The config patcher must stay idempotent and backup-first**: it rewrites files another mod owns and regenerates; never overwrite without a `.bak`, never touch a key it does not correct, and re-apply on every start so DMZ/Sparking updates cannot silently revert the lore values.
- **Harvested values are a starting point**: the pack server's existing `config/dragonminez/forms/*.json` work seeds the corrections, but every value gets reevaluated and retuned during development - do not treat a harvested number as final.
- Client-array mixins load nowhere in CI (gametests run a dedicated server): never
  `@Shadow` inherited Minecraft members, and launch `runClient` once before a release
  - full rules in `docs/mixin-rules.md`.
