# Cobblemon: Day's Work

Day's Work is a multi-loader Minecraft mod (**1.21.1**, **Fabric + NeoForge**) that turns your
owned [Cobblemon](https://cobblemon.com) Pokémon into automated workers — Palworld-style "Pals."

Send one of your Pokémon out into the world and it scans for nearby work and does it on its own:
smelting, farming, lumbering, and hauling. What a Pokémon is good at depends on its
**work skills** (derived from its type/species), so different Pals are better at different jobs.

> **Requires [Cobblemon](https://cobblemon.com).** Day's Work reads your owned Pokémon and assigns
> them jobs, so the game won't start with Day's Work installed and Cobblemon missing.

## Features

- **Autonomous workers**: a sent-out or pastured Pokémon finds work nearby and does it on its own.
  See [Workers](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Workers).
- **Jobs**: lighting furnaces, planting, watering and harvesting crops, nether wart, chopping trees,
  mining crystals, raising boulders out of the ground (Rock types) and mining them, and hauling to
  chests and troughs. See [Jobs](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Jobs).
- **Work skills**: a Pokémon's types and species decide which work it can do, and its base stats
  how well. See [Suitabilities](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Suitabilities), or look any Pokémon up in
  [Work skills by Pokémon](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Work-Skills-by-Pokemon).
- **Hunger, sleep and mood**: workers eat from [troughs](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Hunger), sleep in
  [beds](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Sleep), and an overworked one gets [unhappy](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Mood) and goes on strike.
- **Data-driven**: who can do what, and what counts as work, come from datapack files and tags.
  See [Datapacks and Tags](https://github.com/JohnBPerkins/cobblemon-days-work/wiki/Datapacks-and-Tags).
- **Multi-loader**: a shared core runs on both Fabric and NeoForge from the same codebase
  (built with [Architectury](https://architectury.dev)).

**Everything else is on the [wiki](https://github.com/JohnBPerkins/cobblemon-days-work/wiki)**: setting up your first workers, every job, settings,
commands, and customizing Day's Work with datapacks and resource packs.

## Requirements

- Minecraft **1.21.1**
- [Cobblemon](https://cobblemon.com) **1.8** (any 1.8 version, from 1.8.0; not 1.7 or 1.9)
- **Fabric Loader + Fabric API**, _or_ **NeoForge**
- [Architectury API](https://modrinth.com/mod/architectury-api) **13.0.8** or later (the shared
  library Day's Work uses to run on both loaders)
- Java **21** (required to play 1.21.1; bundled with most modern launchers)

## Installation

> Day's Work is not yet published to a mod host. For now, build it from source (below).

1. Install your loader (Fabric + Fabric API, or NeoForge), Architectury API and Cobblemon for
   Minecraft 1.21.1.
2. Drop the matching Day's Work jar (`dayswork-fabric-*.jar` or `dayswork-neoforge-*.jar`) into
   your `mods/` folder.
3. Launch the game.

## Building from source

With **JDK 21** and Git installed:

```bash
git clone https://github.com/JohnBPerkins/cobblemon-days-work.git
cd cobblemon-days-work
./gradlew assemble
```

The jars land in `fabric/build/libs/` and `neoforge/build/libs/`. (`./gradlew build` also runs the
lint checks and the tests, in-game ones included: see [CONTRIBUTING.md](.github/CONTRIBUTING.md).)

## Contributing

Contributions are welcome! See [CONTRIBUTING.md](.github/CONTRIBUTING.md) for the project layout,
testing, and how to submit changes.

## License

Day's Work is released under the [MIT License](LICENSE).

Day's Work is an unofficial, fan-made project. It is not affiliated with or endorsed by Mojang,
Cobblemon, or Pocketpair (Palworld). "Minecraft" is a trademark of Mojang Synergies AB.
