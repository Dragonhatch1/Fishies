package com.xyrth.fishies.compat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.item.ItemStack;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.item.FishiesDish;
import com.xyrth.fishies.item.FishiesFood;

import cpw.mods.fml.common.Loader;

/**
 * Gives Hunger Overhaul hand-set food values for Fishies' cooked fish and dishes, the same way it has them for
 * HarvestCraft's foods. Hunger Overhaul then uses them through its normal pipeline (its "modifyFoodValues" switch and
 * blacklist still apply) instead of shrinking Fishies' own values. Anything that changes food after Hunger Overhaul
 * changes these too, like every other food.
 *
 * <p>
 * The numbers are what Spice of Life's tooltip shows: hunger in drumsticks (1 drumstick = 2 hunger points) and
 * saturation as it displays it (hunger points x saturation modifier). Food not listed here (raw fish, Panfish Fry)
 * goes through Hunger Overhaul's general rules.
 *
 * <p>
 * Called through reflection, so Fishies needs neither Hunger Overhaul nor AppleCore to build or run.
 */
public final class HungerOverhaulValues {

    public static final String HUNGER_OVERHAUL = "HungerOverhaul";

    private static Method setValues;
    private static Constructor<?> foodValues;

    private HungerOverhaulValues() {}

    /** Post-init, only with Hunger Overhaul. */
    public static void register() {
        if (!Loader.isModLoaded(HUNGER_OVERHAUL)) {
            return;
        }
        try {
            Class<?> values = Class.forName("squeek.applecore.api.food.FoodValues");
            foodValues = values.getConstructor(int.class, float.class);
            setValues = Class.forName("iguanaman.hungeroverhaul.food.FoodModifier")
                .getMethod("setModifiedFoodValues", ItemStack.class, values);
        } catch (Exception e) {
            Fishies.LOG.warn("Hunger Overhaul is installed but its food values couldn't be set for Fishies", e);
            return;
        }

        // Every cooked fish and crustacean, from the furnace
        for (FishiesFood food : FishiesFood.values()) {
            set(CommonProxy.cookedFish.stackOf(food, 1), 1.0F, 0.3F);
        }

        if (CommonProxy.dish == null) {
            return; // no HarvestCraft, no dishes
        }
        dish(FishiesDish.BLACKENED_CATFISH, 1.5F, 0.8F);
        dish(FishiesDish.CRAWFISH_BOIL, 2.0F, 0.8F);
        // PANFISH_FRY: Hunger Overhaul's general rules
        dish(FishiesDish.WALLEYE_SHORE_LUNCH, 1.5F, 0.5F);
        dish(FishiesDish.TROUT_AMANDINE, 2.0F, 0.8F);
        dish(FishiesDish.PIKE_FISHCAKES, 1.5F, 1.0F);
        dish(FishiesDish.GEFILTE_FISH, 1.0F, 0.5F);
        dish(FishiesDish.SHAD_ROE_TOAST, 2.0F, 0.8F);
        dish(FishiesDish.STURGEON_CAVIAR, 0.5F, 0.2F);
        dish(FishiesDish.CAVIAR_TOAST, 1.5F, 0.8F);
        dish(FishiesDish.GAR_BALLS, 1.5F, 0.8F);
        dish(FishiesDish.ARAPAIMA_STEAK, 1.5F, 1.0F);
        dish(FishiesDish.PEACOCK_BASS_CEVICHE, 1.5F, 0.8F);
        dish(FishiesDish.DRUM_CHOWDER, 2.0F, 1.0F);
        dish(FishiesDish.PRAWN_SCAMPI, 1.5F, 0.8F);
        dish(FishiesDish.STEAMED_MITTEN_CRAB, 1.5F, 0.5F);
    }

    private static void dish(FishiesDish dish, float drumsticks, float saturationShown) {
        set(CommonProxy.dish.stackOf(dish, 1), drumsticks, saturationShown);
    }

    /**
     * From what the tooltip shows to food values: drumsticks -> hunger points (x2), and saturation shown -> saturation
     * modifier (shown / hunger points).
     */
    private static void set(ItemStack stack, float drumsticks, float saturationShown) {
        int hunger = Math.round(drumsticks * 2.0F);
        try {
            setValues.invoke(null, stack, foodValues.newInstance(hunger, saturationShown / hunger));
        } catch (Exception e) {
            Fishies.LOG.warn("Couldn't set Hunger Overhaul food values for " + stack.getUnlocalizedName(), e);
        }
    }
}
