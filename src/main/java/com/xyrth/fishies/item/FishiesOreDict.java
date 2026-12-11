package com.xyrth.fishies.item;

import net.minecraftforge.oredict.OreDictionary;

import com.xyrth.fishies.CommonProxy;

/**
 * Puts Fishies foods in the Ore Dictionary under the names Pam's HarvestCraft (and mods that follow it) use, so its
 * recipes take Fishies fish: anything asking for "any raw fish" (listAllfishraw), "any raw meat" (listAllmeatraw), or
 * a particular fish like foodCatfishraw.
 *
 * <p>
 * Registered whether or not HarvestCraft is installed; the names do nothing until a recipe asks for them.
 *
 * <p>
 * The blue crawfish is left out on purpose: it's a rare prize, not something to lose in a stack of sushi.
 */
public final class FishiesOreDict {

    private FishiesOreDict() {}

    public static void register() {
        for (FishiesFood food : FishiesFood.values()) {
            if (food == FishiesFood.BLUE_CRAWFISH) {
                continue;
            }
            String[] species = speciesNames(food);

            // Raw
            ore("listAllfishraw", food, false);
            ore("listAllmeatraw", food, false);
            for (String name : species) {
                ore(name + "raw", food, false);
            }
            if (food == FishiesFood.GIANT_RIVER_PRAWN || food == FishiesFood.GLASS_SHRIMP) {
                ore("foodRawshrimp", food, false); // HarvestCraft spells it both ways
            }

            // Cooked
            ore("listAllfishcooked", food, true);
            ore("listAllmeatcooked", food, true);
            for (String name : species) {
                if (hasCookedName(name)) {
                    ore(name + "cooked", food, true);
                }
            }
        }
    }

    /**
     * HarvestCraft's own name for this kind of fish, without "raw"/"cooked" (e.g. "foodCatfish"), or none. Its
     * walleye name really is "foodWalleyraw".
     */
    private static String[] speciesNames(FishiesFood food) {
        switch (food) {
            case SALMON:
                return new String[] { "foodSalmon" };
            case TROUT:
                return new String[] { "foodTrout" };
            case CATFISH:
                return new String[] { "foodCatfish" };
            case LARGEMOUTH_BASS:
            case PEACOCK_BASS:
                return new String[] { "foodBass" };
            case CARP:
                return new String[] { "foodCarp" };
            case YELLOW_PERCH:
                return new String[] { "foodPerch" };
            case WALLEYE:
                return new String[] { "foodWalley" };
            case CRAWFISH:
            case SIGNAL_CRAYFISH:
            case CAVE_CRAYFISH:
                return new String[] { "foodCrayfish" };
            case GIANT_RIVER_PRAWN:
            case GLASS_SHRIMP:
                return new String[] { "foodShrimp" };
            case MITTEN_CRAB:
                return new String[] { "foodCrab" };
            default:
                return new String[0];
        }
    }

    /** HarvestCraft only has cooked names for its shellfish; its cooked fish all share one item. */
    private static boolean hasCookedName(String name) {
        return name.equals("foodCrayfish") || name.equals("foodShrimp") || name.equals("foodCrab");
    }

    private static void ore(String name, FishiesFood food, boolean cooked) {
        OreDictionary
            .registerOre(name, cooked ? CommonProxy.cookedFish.stackOf(food, 1) : CommonProxy.rawFish.stackOf(food, 1));
    }
}
