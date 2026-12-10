# Commands

All Day's Work commands start with `/dayswork` and need **operator permissions** (level 2, the same
as `/gamemode`). You don't need them to play.

The `suitability` and `config` commands also work from the server console; the `worker` ones need
a player. "Nearest" means the first of your Pokémon found within 10 blocks of you.

## Workers

| Command | What it does |
|---|---|
| `/dayswork worker enable` | Switches the nearest Pokémon's work on, as the interact wheel's toggle does. |
| `/dayswork worker disable` | Switches its work off. |

A Pokémon with no work skills doesn't work even with its work on. See [Workers](Workers).

## Work skills

Change a species' [work skills](Suitabilities) without touching the datapacks (the command is
named for what the datapack files call them, suitabilities). Changes apply straight away (players'
PC and summary screens show them a moment later), go over every datapack's levels, and are kept
after `/reload` and restarts. They're saved with the world, in
`<world>/dayswork/suitability_overrides.json`. If you edit that file by hand and part of it can't
be read, the server logs a warning, uses the rest, and keeps a copy of your file beside it as
`suitability_overrides.json.invalid`, because the next change made in game writes the file again.

| Command | What it does |
|---|---|
| `/dayswork suitability get <species>` | Its levels (its standard form's), and which were changed in game. |
| `/dayswork suitability set <species> <skill> <level>` | Sets its level for that work skill outright, whatever its stats give. `0` takes the skill away. E.g. `/dayswork suitability set bulbasaur watering 3`. |
| `/dayswork suitability reset <species> [<skill>]` | Back to the datapacks' levels, for one work skill or all. |
| `/dayswork suitability reset all` | Undoes every change. |
| `/dayswork suitability list` | Every species changed, and how. |

The work skills are `kindling`, `watering`, `planting`, `generating_electricity`, `handiwork`,
`gathering`, `lumbering`, `mining`, `unearthing`, `medicine_production`, `healing`, `cooling`, `transporting`, `nether` and
`farming`.

## Settings

Change the [server settings](Configuration) in game, straight away. Each setting is named by its
place in `config/dayswork.json`, and the change is written to the file.

| Command | What it does |
|---|---|
| `/dayswork config get [<setting>]` | One setting, or all of them, with their defaults. |
| `/dayswork config set <setting> <value>` | E.g. `/dayswork config set hunger.enabled false`. Values must be in the same ranges as in the file. |
| `/dayswork config reset <setting>` | Back to its default. |
| `/dayswork config reset all` | Every setting back to its default. |

## Development only

These are only there in a development run of the mod (`./gradlew :fabric:runClient` and the like),
for debugging:

| Command | What it does |
|---|---|
| `/dayswork debug` | Turns on worker activity messages in chat and an in-world overlay of jobs, paths and job blocks. |
| `/dayswork inspect worker` | The state of the first worker within 10 blocks: its skills, job and so on. |
| `/dayswork jobs` | The jobs found, which are reserved, the workers, and why jobs went to whom. |
| `/dayswork worker inventory` | Prints the nearest worker's inventory and job. |
| `/dayswork worker openinv` | Opens its inventory screen. |
| `/dayswork worker clearinv` | Deletes everything in its inventory. **The items are destroyed.** |
| `/dayswork worker clear` | Clears every worker's job reservation, which helps when workers get stuck. |
| `/dayswork sleep` | Makes the nearest Pokémon drowsy now. |
| `/dayswork testarea` | Builds the test area. |
