# Jobs

A **job** is a piece of work a [worker](Workers) does, such as lighting one furnace. Workers find
jobs nearby on their own: all you do is set up the blocks.

| Job | Work skill |
|---|---|
| [Light furnaces](#light-furnaces) | Kindling |
| [Light brewing stands](#light-brewing-stands) | Kindling |
| [Water crops](#water-crops) | Watering |
| [Plant crops](#plant-crops) | Planting |
| [Harvest crops](#harvest-crops) | Gathering |
| [Cut tall plants](#cut-tall-plants) | Gathering, or Nether Work for nether vines |
| [Farm nether wart](#farm-nether-wart) | Nether Work |
| [Chop trees](#chop-trees) | Lumbering |
| [Carry items](#carry-items) | Transporting |
| [Mine crystals](#mine-crystals) | Mining |
| [Raise boulders](#raise-boulders) | Unearthing |
| [Mine boulders](#mine-boulders) | Mining |

See [Work Skills](Work-Skills) for which Pokémon have which skill.

## Light furnaces

**Who:** Kindling (Fire types)
**Blocks:** furnace, blast furnace, smoker

Put smeltable items in the input slot. **You don't need fuel.** A Kindling worker walks over, uses
Ember on the furnace and lights it. At [level](Work-Skills#work-levels) 1 one Ember smelts one
item, so the worker stays and relights the furnace until the input is empty. Higher levels burn
longer, so the worker goes on to light other furnaces and comes back when this one goes out.

Workers leave a furnace alone if what's in it can't be smelted there (raw food in a blast furnace),
or if its output slot is full.

## Light brewing stands

**Who:** Kindling (Fire types)
**Blocks:** brewing stand

Put bottles and an ingredient in a brewing stand. **You don't need blaze powder.** A Kindling
worker uses Ember on the stand, and it brews. Anything the stand can brew works, Cobblemon's
medicine included.

One Ember gives as many brews as the worker's level smelts items in a furnace. At level 1 that's
one brew, so the worker stays until it's done. Workers don't fill the stand or take the potions
out: that's up to you.

## Water crops

**Who:** Watering (Water types)

A Watering worker waters growing crops, which keeps their farmland wet. Sometimes it fertilizes the
crop as bone meal would, more often the higher its [level](Work-Skills#work-levels). By default each crop
can be watered once a minute. Watering comes after a worker's other jobs.

Pokémon never trample farmland, so a flier landing on your farm leaves it as it was.

## Plant crops

**Who:** Planting (Grass types)

A Planting worker plants seeds on **farmland** with an empty space above it. It can't take seeds
out of a chest itself: when it runs out, a Transporting worker brings it a stack from a nearby
**chest**. You can also throw seeds (with Q) next to it, and it picks them up.

Any item that plants a crop counts as seeds, so modded and Cobblemon seeds work too. A worker that
both plants and transports, such as a Grass/Flying type, fetches its own seeds.

## Harvest crops

**Who:** Gathering (Grass types and some berry-picking species)

Workers harvest these when they're ripe, getting what you'd get by hand:

- Wheat, carrots, potatoes and beetroot, and modded crops
- Pumpkins and melons (the fruit, not the stem)
- Torchflowers and pitcher plants (not replanted)
- Cocoa beans, sweet berries and glow berries
- Cobblemon berry trees, apricorns, Galarica nut bushes, hearty grains, mints, vivichokes and
  revival herbs

The worker replants the crop in place from what it dropped (bushes and trees regrow on their own),
and a Transporting worker picks up the rest. While there's a ripe crop to harvest, workers don't plant.

## Cut tall plants

**Who:** Gathering; Nether Work for nether vines

Gathering workers cut **sugar cane**, **cactus**, **bamboo** and **kelp**, and Nether Work workers
cut **weeping** and **twisting vines**, once they've grown a second block. They leave the bottom
block (the top one for weeping vines), so the plant grows back. The worker cuts from the ground
beside it, so it can reach kelp from the shore, but not weeping vines hanging from a high ceiling.

## Farm nether wart

**Who:** Nether Work (Ghost types, and a few Fire species at home in the Nether; see
[who can](Nether-Workers))

Plants and harvests **nether wart** on **soul sand**, as Planting and Gathering workers do crops,
with nether wart a Transporting worker brings from a chest. Planting and Gathering workers leave
nether wart alone.

A worker with both Nether Work and Lumbering also chops **crimson and warped trees**.

## Chop trees

**Who:** Lumbering (Fighting types, and species that cut, such as Scizor and Kingambit; see
[who can](Lumbering-Workers))

A Lumbering worker chops down a **whole tree** at once, then replants its sapling (four for a 2×2
trunk, a propagule for a mangrove). How big a tree it can chop depends on its
[level](Work-Skills#work-levels): any lumberjack chops an oak, but a giant spruce needs level 4.

To protect your builds, a group of logs only counts as a tree if:

- it has at least **4 natural leaf blocks** near it (leaves you placed don't count),
- it stands on the ground, and
- its logs touch nothing but logs, leaves, ground, plants, vines and moss. A log touching planks,
  glass or any other building block rules out the whole tree.

Cobblemon apricorn trees are never chopped. Modded trees work if their logs are in the
`#minecraft:logs` tag, as most are.

## Carry items

**Who:** Transporting (Flying types, and some strong species)

Transporting workers keep things moving:

- **Pick up drops.** They pick up what workers harvest, chop and mine (the saplings and apples
  falling from a chopped tree's leaves too), what players throw, and what drops from blocks players
  mine. Nothing else on the ground is touched, so mob farms and dispenser farms are left alone, and
  a player's death drops stay where they fell.
- **Deliver.** They take what they carry to the nearest chest with room. Food goes to a
  [trough](Hunger) with room first. With no chest to go to, a worker keeps its items, shows a chest
  over its head, and carries on with other jobs.
- **Bring seeds** from a chest to Planting and Nether Work workers that have run out.
- **Restock troughs.** When a trough has less than 16 feed left, they bring it a stack of food from
  a chest.

A transporter has one inventory slot for each [level](Work-Skills#work-levels). Workers use chests
and trapped chests; barrels and modded storage aren't supported yet.

## Mine crystals

**Who:** Mining (Ground and Fighting types)

Mining workers mine fully grown crystals, getting what you'd get with their level's
[pickaxe](Work-Skills#work-levels). They leave what the crystals grow from, so the crystals grow
back, and they leave crystals you've placed as decoration alone.

- **Amethyst clusters** on budding amethyst.
- **Tumblestone clusters** of every colour. The worker puts a new tumblestone back in its place,
  which grows again with lava or a magma block next to it.
- **Type gem clusters** at their last stage. Gem blocks and crystal cores are never mined.

## Raise boulders

**Who:** Unearthing (Rock types, and Groudon)

An Unearthing worker stamps the ground and a [boulder](Boulders) rises out of it, for Mining
workers to break up. Each worker keeps one boulder standing, and raises the next once that one is
mined away, when it has nothing else to do. It's hungry work.

A boulder only rises on **open, flat ground** in the worker's range. **Nothing is ever broken to
make room.**

- Its footprint must be bare: not even grass or a flower.
- The two blocks all round it must have nothing solid on them.
- All of it must be full blocks at one height: no steps, holes, slabs or water.

A pasture covered in grass has nowhere to put one, so clear a patch of ground, or lay a floor of
stone or dirt.

## Mine boulders

**Who:** Mining (Ground and Fighting types)

Miners break boulders down a block at a time from the top, climbing their sides; a big Pokémon like
Rhyperior reaches the top from the ground. Each block drops what it would with the miner's
[pickaxe](Work-Skills#work-levels). Miners never dig into the world itself: only boulders and
crystals.

A level 1 miner's wooden pickaxe gets nothing from iron, gold, diamond and most other ores, so it
leaves them for a miner of level 2 or more.

## Which job first

A worker weighs how close each job is against how important it is. Roughly, from most to least
important: delivering items and bringing seeds; picking up drops and restocking troughs; harvesting
and cutting; lighting furnaces and mining; planting; chopping trees; and last, watering. Raising a
boulder waits until there's nothing else.

Eating when hungry and going to bed at bedtime come before any work.
