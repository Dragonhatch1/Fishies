# Fishies

A Minecraft 1.7.10 Forge mod by Xyrth that fills the world's fresh water with life: over 70 fish and other creatures
that live in their own habitats, a reworked fishing game with bait and line tension, a Fishing Log to fill in, river
plants, and server Fishing Tourneys. Built on the
[GTNH ExampleMod 1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10) template.

## Habitats

Every creature lives in one or more habitats, and each habitat has its own common fish, rare fish (about 1 in 20
spawns) and legendary fish (about 1 in 100). Climate comes from Forge's biome dictionary, so biomes from other mods
work too.

| Habitat | Where | Rare | Legendary |
|---|---|---|---|
| Cold Rivers | rivers through taiga and snowy land | Sheefish, Lenok, Lake Sturgeon | Taimen |
| Cold Lakes | open-sky lakes in cold biomes | Arctic Char, Golomyanka | Siberian Sturgeon |
| Temperate Rivers | rivers through plains, forests and the like | Paddlefish, Zander, Lake Sturgeon | Wels Catfish |
| Temperate Lakes | open-sky lakes in temperate biomes | Bowfin, Chain Pickerel | Muskellunge |
| Swamps | swamps and warm rivers | Alligator Gar, Electric Eel, African Lungfish, Bull Shark | Largetooth Sawfish, Giant Freshwater Stingray |
| Tropical | warm and jungle lakes | Goliath Tigerfish, Red-bellied Pacu, Arapaima, Bull Shark | Largetooth Sawfish |
| Caves | dark pools with no sky light | Blind Cave Eel, Cave Octopus | Olm |
| Lava Lakes | Nether lava | Ghast Gar, Pumice Puffer | Molten Leviathan |
| Blood Pools | Biomes O' Plenty's Nether blood | Heartfish, Marrow Eel | Visceral Angler |

Small ponds only get a few hardy species. Crustaceans (crawfish, crayfish, crabs, shrimp and prawns) walk the bottom
and are used as bait. Any fish can rarely spawn as a shiny with alternate colours.

## Spawning

Fish aren't spawned by Minecraft's random spawner. Instead, each kind of water near players (rivers, lakes, caves, lava
and blood pools) is kept stocked: every few seconds (`stockingInterval`), chunks 24 to 64 blocks from a player that are short of fish
get a group spawned straight into them. Stocking follows the `doMobSpawning` game rule and the server's
`spawn-animals` setting. With GregTech, heavily polluted chunks stay empty.

## Fishing

- **Bait:** most fish only bite certain baits: worms (found digging dirt and grass), insects (found breaking leaves),
  crawfish, shrimp, bread, rotten flesh, nether wart, magma cream, and small fish caught as live bait. Hover over a bait
  to see what takes it once you've caught those fish.
- **The fight:** a hooked fish fights back. Keep the line in the tension zone until it tires; big fish make long runs.
- **Netherite Rod:** the only rod that can fish in lava (a normal rod's bobber burns up). Made by upgrading a fishing
  rod with Ancient Debris in Et Futurum's Smithing Table, or with a Blaze Rod and Obsidian in a crafting table when Et
  Futurum isn't installed. Enchantments carry over.
- **Polarized Sunglasses:** show a soft outline around fish swimming in lava. Worn on the head, or in a Baubles head
  slot when Baubles is installed.
- **Tacklebox:** carries rods and bait. Five tiers (plain, wood, iron, gold, diamond: 4 to 12 slots), upgraded by
  crafting it with a Tackle Tray.

## Fishing Log

Press **F** (rebindable) to open the Fishing Log. It has a page for each habitat, listing every species with its
picture, your best catch, where it lives and hints about what it eats. Fish you haven't caught show as silhouettes.
The server keeps a record of the biggest catch of each species.

## Fishing Tourneys

Server operators start a tourney with `/fishies tourney start`: pick a name, the type (Biggest, Smallest or Most
Caught), the fish (or any fish for Biggest and Smallest), how many hours it runs, and prizes for 1st to 3rd place.
Prize items can be dragged in from NEI. Players join one tourney at a time from the Fishing Tourneys tab of their
Fishing Log, and a tracker on screen shows the standings. The clock only runs while the server is up. Winners claim
their prizes from the log. `/fishies tourney stop` lets operators end a tourney early (with prizes) or cancel it.

## River plants

Reeds, bulrushes, sedge, pickerelweed, horsetails, papyrus, eelgrass, pondweed, algae and pebbles are drawn along
rivers and lakes. They're decoration only (not blocks) and can each be turned off in the config.

## Optional mods

None are required. When installed, Fishies works with:

- **Biomes O' Plenty:** blood pool fish in the Nether.
- **Galacticraft:** a Space page in the Fishing Log (empty for now).
- **Et Futurum Requiem:** Netherite Rod upgrade in the Smithing Table.
- **Baubles (Expanded):** Polarized Sunglasses in a head slot.
- **NotEnoughItems:** drag prizes into the tourney window.
- **Pam's HarvestCraft:** fish dishes.
- **GregTech 5:** recipes use GregTech parts, and pollution keeps fish away.

## Config (`config/fishies.cfg`)

Also editable in game under Mod Options. Sections:

- `fishing`: Fishies fishing on/off, tension fishing, the sunglasses overlay. Extra tacklebox
  items (`tackleboxExtraItems`) are set in the file only.
- `fishinglog`: imperial units, server-record notices.
- `decorations`: turn each river plant on or off, and how many there are.
- `hud`: the Tourney Tracker on/off; drag it into place and scroll to resize from Mod Options.
- `spawninglimits`: how often stocking runs (`stockingInterval`), fish per chunk and world limits for each kind of
  water, shiny chance.
- `spawnweights`: how common each creature is within its habitat.

## Commands

- `/fishies tourney start`: open the window for starting a tourney (operators).
- `/fishies tourney stop`: end or cancel a running tourney (operators).
- `/summon fishies.<Name>`: for example `fishies.Salmon`, `fishies.GoliathTigerfish`.

## Building

The first run needs internet access. Gradle downloads a JDK, Minecraft and Forge.

```
./gradlew build        # Windows: gradlew.bat build
./gradlew runClient    # dev client with the mod loaded
```

The mod jar ends up in `build/libs/`. Use the one without `-dev` or `-sources` in its name. If the build stops at a
Spotless formatting check, run `./gradlew spotlessApply` once, then build again.

Fishies uses one small mixin (to draw the river plants), so UniMixins is needed at runtime.

## Code layout (`com.xyrth.fishies`)

- `FishiesSpecies`, `item/FishiesFood`: the list of creatures and their fish items. The order sets entity IDs and item
  damage values, so new species go at the end.
- `entity/`: the creatures. `EntitySwimmingFish` holds the shared swimming, fleeing, jumping and shiny code.
- `spawn/`: habitats (`FreshwaterHabitat`), which species live where (`FreshwaterSpawning`) and the stockers.
- `fishing/`: the hook, bait, bite and fight rules.
- `log/`: the Fishing Log and server records. `tourney/`: tourneys and the `/fishies` command.
- `client/`: models, renderers, GUIs, the river plants and the sunglasses glow.
- `compat/`: optional mod support.

Entity textures are in `src/main/resources/assets/fishies/textures/entity/`, laid out to fit each model's boxes.
