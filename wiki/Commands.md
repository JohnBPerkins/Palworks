# Commands

All Day's Work commands start with `/dayswork` and need **operator permissions** (level 2, the same
as `/gamemode`). You don't need them to play.

They also work from the server console. A Pokémon's work is switched on and off by its owner, from
its [interact wheel](Workers#switching-work-on-and-off).

## Work skills

Change a species' [work skills](Work-Skills) without touching the datapacks. (The command says
"suitability", the name the datapack files use.) Changes apply straight away, override every
datapack, and are saved with the world (`<world>/dayswork/suitability_overrides.json`), so they
last through `/reload` and restarts.

| Command | What it does |
|---|---|
| `/dayswork suitability get <species>` | Its levels (its standard form's), and which were changed in game. |
| `/dayswork suitability set <species> <skill> <level>` | Sets its level for that work skill outright, whatever its stats give. `0` takes the skill away. E.g. `/dayswork suitability set bulbasaur watering 3`. |
| `/dayswork suitability reset <species> [<skill>]` | Back to the datapacks' levels, for one work skill or all. |
| `/dayswork suitability reset all` | Undoes every change. |
| `/dayswork suitability list` | Every species changed, and how. |

The work skills are `kindling`, `watering`, `planting`, `gathering`, `nether` (Nether Work),
`lumbering`, `transporting`, `mining` and `unearthing`.

## Settings

Change the [server settings](Configuration) in game, straight away. Each setting is named by its
place in `config/dayswork.json`, and the change is written to the file.

| Command | What it does |
|---|---|
| `/dayswork config get [<setting>]` | One setting, or all of them, with their defaults. |
| `/dayswork config set <setting> <value>` | E.g. `/dayswork config set hunger.enabled false`. Values must be in the same ranges as in the file. |
| `/dayswork config reset <setting>` | Back to its default. |
| `/dayswork config reset all` | Every setting back to its default. |
