# Hunger and Troughs

A worker's hunger is its Cobblemon **fullness**, the bar on its summary screen: Day's Work adds no
stat of its own.

- **While its work is on**, Cobblemon's own drain of its fullness is paused, and Day's Work drains
  it instead: a point for every 20 units of work it does (a crop harvested, a seed planted, a trip
  made...), and a quarter of its bar over each Minecraft day. With its work off, or back in its
  ball, it's a normal Cobblemon Pokémon again, and Day's Work doesn't touch its fullness.
- **When it's below half full** it walks to the nearest **trough** with feed and eats, a point at
  a time, until it's half full. The other half is left for you to feed by hand (see below). Eating
  from a trough only fills it up; the food's own effects (EVs, friendship, healing) don't happen.
- **Which troughs:** any within 32 blocks of it, or, for a pastured worker, of its pasture block.
  So a pastured worker that has wandered off for work still goes back to the troughs
  by its pasture.
- **With no fullness left** it works and walks at three quarters of its speed, with a half hunger
  shank over its head, until it eats. It never stops working.
- **A slowed worker** (out of food, Tired, or both: a quarter off for each, so half speed with
  both) is slow at everything. It walks slower, its legs too, whether Day's Work or Cobblemon is
  moving it, on its way to eat or sleep as well. Its moves play at their usual speed, landing just
  as the work happens; the time it loses goes into one pause before a move, every few jobs at
  three quarters speed, before every move and longer the slower it is. In the pause the icons over
  its head pulse, and it shows what's slowing it: out of food it cries once, as if calling for
  food; Tired, Sleep's Z's rise from it the whole time.
- **A new Pokémon starts half full**, not empty as in Cobblemon, so it can go straight to work:
  the first time you get it (caught, a starter, hatched, traded, given by a command). Moving it
  between party and PC, or evolving it, doesn't top it up again.

A **trough** comes in every wood (oak, spruce, birch, jungle, acacia, dark oak, mangrove, cherry,
bamboo, crimson and warped), crafted from 5 of that wood's slabs (two on the top row's ends, three
along the bottom). It holds **feed**, as a composter holds compost: food put in it becomes feed,
worth the fullness it gives (a point a berry, see [What troughs take](#what-troughs-take)), and
workers eat it a point at a time.
Each trough holds 64 points; an empty one shows its bare wooden bottom, and a layer of feed rises
as it fills. Troughs placed side by side join into one long trough, whatever their woods, and share
their feed evenly: food put in anywhere spreads along all of them, and workers eat at any of them.
Feed can't be taken back out, and breaking a trough loses its share.

Filling them:

- **Right-click a trough holding food** to put one in; **shift-right-click** to put the whole stack
  in, as far as there's room along it. Right-click with anything else to see how much feed it has.
- **Hoppers** feed troughs as they do composters.
- **Transporters take food to troughs first.** Harvested food they carry (berries, carrots,
  potatoes...) goes to the nearest trough with room before a chest, so a farm keeps its workers
  fed.
- **Transporters restock troughs from chests.** When a trough in reach has less than 16 feed left,
  a transporter fetches a stack of food from a chest that has some. That's any chest in reach, so
  keep food you want for yourself out of their way.

## What troughs take

- **Cobblemon's berries and Aprijuices**, a point each.
- **Raw chicken**, a point, even though it can give you Hunger.
- **Ordinary food**: anything you can eat that only fills you up, such as bread, carrots, potatoes,
  apples, melon slices or cooked meat and fish. It's worth a quarter of the hunger it fills on your
  own bar, rounded up: a point for a carrot or an apple, 2 for bread or a steak.
- **Not** food that does anything else when eaten: rotten flesh, spider eyes, poisonous potatoes,
  pufferfish, golden apples.
- **Not** food that leaves a bowl or bottle (stews, honey), nor Cobblemon food that's for evolving
  or holding (its Sweets, its apples, Medicinal Leeks).

## Feeding by hand

**Right-click your worker with food troughs take** (ordinary food or raw chicken) to feed it, up to full. Like
a trough it only fills it up. It has to be working: with its work off, its hunger is Cobblemon's.

Cobblemon's own items keep Cobblemon's rules. A berry is only taken when its effect would do
something: an Oran Berry by a Pokémon that's hurt, a Pomeg Berry by one with HP EVs or room for
more friendship. Flavour berries such as Razz and Pinap can't be fed by hand at all.

## Datapacks

Troughs also take the items in the `dayswork:trough_food` item tag (by default Cobblemon's berries
and Aprijuices, and raw chicken), and never the items in `dayswork:not_trough_food` (by default Cobblemon's
evolution and held items). Datapacks can add to either tag, and set how much feed an item is worth
in `data/<namespace>/dayswork/trough_food/<name>.json` (anything not listed is worth what's above):

```json
{
  "values": [
    { "item": "cobblemon:sitrus_berry", "fullness": 2 },
    { "tag": "cobblemon:berries", "fullness": 1 }
  ]
}
```
