package com.xyrth.fishies.item;

/**
 * Fishies' HarvestCraft dishes. They only exist when Pam's HarvestCraft is installed (see {@link HarvestCraftDishes}).
 *
 * <p>
 * Hunger and saturation are HarvestCraft-like, scaling with how much goes into the dish. Packs that want them lower
 * (e.g. with Hunger Overhaul) adjust them there.
 *
 * <p>
 * The damage value of a dish item is its ordinal, so only ever add new dishes at the end.
 */
public enum FishiesDish {

    BLACKENED_CATFISH("blackened_catfish", 8, 0.8F),
    CRAWFISH_BOIL("crawfish_boil", 12, 1.0F),
    PANFISH_FRY("panfish_fry", 6, 0.7F),
    WALLEYE_SHORE_LUNCH("walleye_shore_lunch", 9, 0.8F),
    TROUT_AMANDINE("trout_amandine", 9, 0.8F),
    PIKE_FISHCAKES("pike_fishcakes", 9, 0.8F),
    GEFILTE_FISH("gefilte_fish", 7, 0.7F),
    SHAD_ROE_TOAST("shad_roe_toast", 7, 0.7F),
    STURGEON_CAVIAR("sturgeon_caviar", 2, 0.4F),
    CAVIAR_TOAST("caviar_toast", 6, 0.8F),
    GAR_BALLS("gar_balls", 10, 0.9F),
    ARAPAIMA_STEAK("arapaima_steak", 9, 0.9F),
    PEACOCK_BASS_CEVICHE("peacock_bass_ceviche", 8, 0.8F),
    DRUM_CHOWDER("drum_chowder", 11, 1.0F),
    PRAWN_SCAMPI("prawn_scampi", 9, 0.8F),
    STEAMED_MITTEN_CRAB("steamed_mitten_crab", 8, 0.8F);

    /** Used for the item name (item.fishies.dish.&lt;name&gt;) and texture (textures/items/dish_&lt;name&gt;.png). */
    public final String name;
    private final int baseHunger;
    private final float baseSaturation;

    FishiesDish(String name, int hunger, float saturation) {
        this.name = name;
        this.baseHunger = hunger;
        this.baseSaturation = saturation;
    }

    /** Hunger restored. */
    public int hunger() {
        return this.baseHunger;
    }

    /** Saturation modifier. */
    public float saturation() {
        return this.baseSaturation;
    }

    public static FishiesDish byDamage(int damage) {
        FishiesDish[] all = values();
        return damage >= 0 && damage < all.length ? all[damage] : all[0];
    }
}
