# Fishies

A Minecraft 1.7.10 Forge mod by Xyrth that adds more life to rivers and swamps. Built on the [GTNH ExampleMod 1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10) template. It doesn't need any other mods.

## Creatures

| Creature | Where it spawns | Behavior | Drops |
|---|---|---|---|
| Salmon | Every river, including frozen rivers | Swims around lazily, darts away from players | Raw salmon (cooked if it was on fire) |
| Trout | Every river, including frozen rivers | Swims around lazily, darts away from players | Raw fish (cooked if it was on fire) |
| Catfish | Rivers that aren't snowy, and swamps | Big and slow. Lets players get closer before it swims off | Raw fish (cooked if it was on fire) |
| Crawfish | Rivers that aren't snowy, and swamps | Walks along the riverbed and backs away from players. Neutral: if you hit it, it chases you and pinches for 1 heart | Nothing |

- Fish flee when a player comes within 6 blocks (4 for catfish), and from anything that hurts them. Sneaking lets you get twice as close.
- Out of water, fish flop around and slowly drown, like squid. Crawfish can walk on land.
- Each creature gives 1 to 3 experience. With Looting, fish drop up to one extra fish per Looting level.
- Like squid, they despawn when no player is nearby, unless they've been given a name tag.

## Spawning

Fishies has its own spawn category with its own cap, so it doesn't compete with squid for vanilla's 5 water-mob slots. Spawn locations come from Forge's biome dictionary, so biomes from other mods (Biomes O' Plenty and others) that are tagged as river or swamp get Fishies creatures too.

Creatures spawn in water at least 2 blocks deep, between y 40 and 64.

## Spawn eggs

Fishies has one spawn egg item with a version for each creature, in the Miscellaneous creative tab. Use it on a block like a vanilla egg, or aim at water to spawn the creature in the water. You can also use `/summon fishies.Salmon` (or `fishies.Trout`, `fishies.Catfish`, `fishies.Crawfish`).

## Config (`config/fishies.cfg`)

- `spawnCap` (default 10): how many Fishies creatures can exist around each player. Vanilla allows 5 squid and 10 land animals.
- `salmonWeight`, `troutWeight`, `catfishWeight`, `crawfishWeight` (defaults 10, 10, 6, 8): how common each creature is. 0 turns off natural spawning for that one.

## Building

The first run needs internet access. Gradle downloads a JDK, Minecraft and Forge.

```
./gradlew build        # Windows: gradlew.bat build
./gradlew runClient    # dev client with the mod loaded
```

The mod jar ends up in `build/libs/`. Use the one without `-dev` or `-sources` in its name.

If the build stops at a Spotless formatting check, run `./gradlew spotlessApply` once, then build again.

## Code layout (`com.xyrth.fishies`)

- `FishiesSpecies`: the list of creatures (entity class, name, egg colors). The order sets entity IDs and egg damage values, so add new creatures at the end.
- `entity/EntitySwimmingFish`: shared swimming code for fish. Minecraft's path-finding doesn't work in water, so fish steer themselves toward a "swim target" that their AI picks in nearby water.
- `entity/EntitySalmon`, `EntityTrout`, `EntityCatfish`: per-species size, health, speed and flee range.
- `entity/EntityCrawfish`: a riverbed walker that uses normal ground movement.
- `entity/ai/`: wander and flee tasks for fish; wander, back-away and pinch tasks for crawfish.
- `spawn/FreshwaterSpawning`: the spawn category and the biome-dictionary spawn rules.
- `item/ItemFishiesSpawnEgg`: the spawn egg.
- `client/`: models and renderers. Fish turn to face where they swim, tilt up or down as they climb, lie on their side out of water, and roll belly-up when they die.

Textures are in `src/main/resources/assets/fishies/textures/entity/`. Each one is laid out to fit its model's boxes, so you can repaint them in any image editor.
