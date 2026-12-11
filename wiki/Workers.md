# Workers

A **worker** is one of your Pokémon doing work for you, as its [work skills](Work-Skills) allow.

## Who works

A Pokémon works when all of these are true:

- **You own it.** Wild Pokémon never work.
- **It's out in the world**: sent out from your party, or in a Cobblemon **pasture**.
- **It has at least one [work skill](Work-Skills)**, from its type or species.
- **Its work is switched on.** It starts on.

## Switching work on and off

Shift-right-click your Pokémon and use the **bottom slot of the interact wheel**: a green check
means it's working, a red cross that it isn't. With its work off, it's a normal Cobblemon Pokémon
again: no work, and no Day's Work [hunger, sleep or mood](Caring-for-Workers).

A Pokémon has one switch for your party and another for a pasture, and the wheel flips the one for
where it is. So one you keep off in your party still works once you put it in a pasture.

## Where workers work

- A worker looks for jobs within **32 blocks** of itself.
- A **party** Pokémon only works within **24 blocks** of you.
- A **pastured** Pokémon only works where its pasture lets it roam.
- Two workers never take the same job, so they won't fight over a furnace.
- If a worker can't reach a job, it leaves it for a while and tries again later.

A worker weighs how close each job is against how important it is. Roughly, from most to least
important: delivering items and bringing seeds; picking up drops and restocking troughs; harvesting
and cutting; lighting furnaces and mining; planting; chopping trees; and last, watering. Raising a
boulder waits until there's nothing else, and eating and going to bed come before any work.

Workers that can fly in Cobblemon (Pidgey, Charizard, Hoppip...) fly to faraway jobs and ones they
can't walk to, such as items on top of a tree. They walk under a roof, and to jobs close by.

## Inventory

- **[Transporting](Transporting)** workers carry the items they pick up: **one slot for each
  level**.
- **[Planting](Planting)** and **[Nether Work](Nether-Work)** workers have a **1-slot seed pouch**
  for the seeds (or nether wart) they plant.
- Other workers carry nothing.

To open it, choose **Inventory** on your Pokémon's interact wheel; it's only there for workers that
carry something. What it holds shows in its hand, unless it has a Cobblemon held item.

## What the icons mean

- **PC and summary:** each Pokémon's work skills and levels show as icons in the corner of its
  portrait. Hover them for what each skill does. Its [mood](Caring-for-Workers#mood) shows as a face in the
  bottom-left corner, and as a bar on the summary's Stats page, under Other.
- **Party HUD:** each sent-out party Pokémon's card shows its job's icon while it works (faded
  while it walks there), or a red cross if its work is off.
- **Item tooltips:** hold **Shift** over an item to see which work skills work its block:
  "Worked by: Kindling" on a furnace, "Worked by: Watering, Planting, Gathering" on wheat seeds.
- **Over its head**, what's holding it back:

  | Icon | Means |
  |---|---|
  | Half hunger shank | [Out of food](Caring-for-Workers#food) |
  | "Z" | [Tired](Caring-for-Workers#sleep) |
  | Moon | Asleep (for species with no sleep animation) |
  | Sad face | [Unhappy](Caring-for-Workers#mood) |
  | Angry red face | [On strike](Caring-for-Workers#mood) |
  | Chest | Carrying items with no chest it can [deliver](Transporting) them to |

  You can turn these off (`show_status_icons`, see [Configuration](Configuration#display-settings)).
