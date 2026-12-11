package com.xyrth.fishies.item;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.xyrth.fishies.CommonProxy;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Fishies' dishes made with Pam's HarvestCraft tools and ingredients. Everything here (the dish item too) only exists
 * when HarvestCraft is installed.
 *
 * <p>
 * Recipes are shapeless and use HarvestCraft's Ore Dictionary names, so its tools (which are kept when crafting) and
 * any matching ingredient work. The fish are Fishies' own raw fish.
 */
public final class HarvestCraftDishes {

    public static final String HARVESTCRAFT = "harvestcraft";

    /** Fishies-only names, so a recipe can take either of two Fishies fish. */
    private static final String ANY_CRAWFISH = "fishiesCrawfishRaw";
    private static final String ANY_PANFISH = "fishiesPanfishRaw";

    private HarvestCraftDishes() {}

    public static boolean enabled() {
        return Loader.isModLoaded(HARVESTCRAFT);
    }

    /** Pre-init: the dish item, only with HarvestCraft. */
    public static void registerItem() {
        if (!enabled()) {
            return;
        }
        CommonProxy.dish = new ItemFishiesDish();
        GameRegistry.registerItem(CommonProxy.dish, "dish");
    }

    /** Init: the recipes, only with HarvestCraft. */
    public static void registerRecipes() {
        if (CommonProxy.dish == null) {
            return;
        }
        OreDictionary.registerOre(ANY_CRAWFISH, raw(FishiesFood.CRAWFISH));
        OreDictionary.registerOre(ANY_CRAWFISH, raw(FishiesFood.SIGNAL_CRAYFISH));
        OreDictionary.registerOre(ANY_CRAWFISH, raw(FishiesFood.CAVE_CRAYFISH));
        OreDictionary.registerOre(ANY_PANFISH, raw(FishiesFood.BLUEGILL));
        OreDictionary.registerOre(ANY_PANFISH, raw(FishiesFood.YELLOW_PERCH));

        dish(
            FishiesDish.BLACKENED_CATFISH,
            1,
            "toolSkillet",
            raw(FishiesFood.CATFISH),
            "foodBlackpepper",
            "cropSpiceleaf",
            "foodButter");
        dish(
            FishiesDish.CRAWFISH_BOIL,
            1,
            "toolPot",
            ANY_CRAWFISH,
            ANY_CRAWFISH,
            "cropCorn",
            "cropPotato",
            "listAllspice");
        dish(FishiesDish.PANFISH_FRY, 1, "toolSkillet", ANY_PANFISH, "foodCornmeal", "foodOliveoil");
        dish(FishiesDish.WALLEYE_SHORE_LUNCH, 1, "toolSkillet", raw(FishiesFood.WALLEYE), "foodBatter", "cropPotato");
        dish(
            FishiesDish.TROUT_AMANDINE,
            1,
            "toolSkillet",
            raw(FishiesFood.TROUT),
            "cropAlmond",
            "foodButter",
            "cropLemon");
        dish(
            FishiesDish.PIKE_FISHCAKES,
            1,
            "toolSkillet",
            raw(FishiesFood.NORTHERN_PIKE),
            "cropPotato",
            "listAllegg",
            "cropOnion");
        dish(FishiesDish.GEFILTE_FISH, 1, "toolPot", raw(FishiesFood.CARP), "cropOnion", "listAllegg");
        dish(FishiesDish.SHAD_ROE_TOAST, 1, "toolSkillet", raw(FishiesFood.AMERICAN_SHAD), "foodButter", "foodToast");
        dish(FishiesDish.STURGEON_CAVIAR, 3, "toolCuttingboard", raw(FishiesFood.LAKE_STURGEON));
        dish(FishiesDish.CAVIAR_TOAST, 1, CommonProxy.dish.stackOf(FishiesDish.STURGEON_CAVIAR, 1), "foodToast");
        dish(
            FishiesDish.GAR_BALLS,
            1,
            "toolPot",
            raw(FishiesFood.ALLIGATOR_GAR),
            "cropPotato",
            "cropOnion",
            "cropBellpepper");
        dish(FishiesDish.ARAPAIMA_STEAK, 1, "toolSkillet", raw(FishiesFood.ARAPAIMA), "cropGarlic", "cropLemon");
        dish(
            FishiesDish.PEACOCK_BASS_CEVICHE,
            1,
            "toolCuttingboard",
            raw(FishiesFood.PEACOCK_BASS),
            "cropLemon",
            "cropOnion",
            "cropTomato");
        dish(
            FishiesDish.DRUM_CHOWDER,
            1,
            "toolPot",
            raw(FishiesFood.FRESHWATER_DRUM),
            "cropPotato",
            "listAllheavycream",
            "cropCelery");
        dish(
            FishiesDish.PRAWN_SCAMPI,
            1,
            "toolSaucepan",
            raw(FishiesFood.GIANT_RIVER_PRAWN),
            "cropGarlic",
            "foodButter",
            "cropLemon");
        dish(FishiesDish.STEAMED_MITTEN_CRAB, 1, "toolPot", raw(FishiesFood.MITTEN_CRAB), "cropGinger", "foodSoysauce");
    }

    private static ItemStack raw(FishiesFood food) {
        return CommonProxy.rawFish.stackOf(food, 1);
    }

    private static void dish(FishiesDish dish, int count, Object... inputs) {
        GameRegistry.addRecipe(new ShapelessOreRecipe(CommonProxy.dish.stackOf(dish, count), inputs));
    }
}
