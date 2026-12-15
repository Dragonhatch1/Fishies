package com.xyrth.fishies.item;

import net.minecraft.entity.Entity;

import com.xyrth.fishies.FishiesSpecies;
import com.xyrth.fishies.entity.EntityCrawfish;

/**
 * Every Fishies food: a raw and a cooked item for each species, plus the blue crawfish.
 *
 * <p>
 * The order sets each food's damage value on the raw and cooked items, so only add new entries at the end.
 *
 * <p>
 * Fish ({@code catchable}) only come from fishing: killed fish still drop vanilla raw fish. Crustaceans can't be
 * caught and drop their own item when killed.
 */
public enum FishiesFood {

    // name, species, catchable, raw hunger/saturation, cooked hunger/saturation

    SALMON("salmon", FishiesSpecies.SALMON, true, 2, 0.1F, 6, 0.8F),
    TROUT("trout", FishiesSpecies.TROUT, true, 2, 0.1F, 6, 0.8F),
    CATFISH("catfish", FishiesSpecies.CATFISH, true, 2, 0.1F, 6, 0.7F),
    CRAWFISH("crawfish", FishiesSpecies.CRAWFISH, false, 1, 0.1F, 3, 0.4F),
    LARGEMOUTH_BASS("largemouth_bass", FishiesSpecies.LARGEMOUTH_BASS, true, 2, 0.1F, 5, 0.6F),
    BLUEGILL("bluegill", FishiesSpecies.BLUEGILL, true, 1, 0.1F, 4, 0.5F),
    YELLOW_PERCH("yellow_perch", FishiesSpecies.YELLOW_PERCH, true, 1, 0.1F, 4, 0.5F),
    CARP("carp", FishiesSpecies.CARP, true, 3, 0.1F, 7, 0.8F),
    NORTHERN_PIKE("northern_pike", FishiesSpecies.NORTHERN_PIKE, true, 3, 0.1F, 7, 0.8F),
    WALLEYE("walleye", FishiesSpecies.WALLEYE, true, 2, 0.1F, 6, 0.8F),
    PEACOCK_BASS("peacock_bass", FishiesSpecies.PEACOCK_BASS, true, 2, 0.1F, 5, 0.6F),
    ARAPAIMA("arapaima", FishiesSpecies.ARAPAIMA, true, 3, 0.2F, 8, 0.9F),
    AMERICAN_SHAD("american_shad", FishiesSpecies.AMERICAN_SHAD, true, 2, 0.1F, 5, 0.6F),
    FRESHWATER_DRUM("freshwater_drum", FishiesSpecies.FRESHWATER_DRUM, true, 2, 0.1F, 5, 0.6F),
    LAKE_STURGEON("lake_sturgeon", FishiesSpecies.LAKE_STURGEON, true, 3, 0.2F, 8, 0.9F),
    ALLIGATOR_GAR("alligator_gar", FishiesSpecies.ALLIGATOR_GAR, true, 3, 0.2F, 8, 0.9F),
    MITTEN_CRAB("mitten_crab", FishiesSpecies.MITTEN_CRAB, false, 1, 0.1F, 4, 0.5F),
    GIANT_RIVER_PRAWN("giant_river_prawn", FishiesSpecies.GIANT_RIVER_PRAWN, false, 2, 0.1F, 5, 0.6F),
    TADPOLE_SHRIMP("tadpole_shrimp", FishiesSpecies.TADPOLE_SHRIMP, false, 1, 0.1F, 2, 0.3F),
    SIGNAL_CRAYFISH("signal_crayfish", FishiesSpecies.SIGNAL_CRAYFISH, false, 1, 0.1F, 3, 0.4F),
    GLASS_SHRIMP("glass_shrimp", FishiesSpecies.GLASS_SHRIMP, false, 1, 0.0F, 1, 0.2F),
    /** Dropped by the rare blue crawfish. Both items glint. */
    BLUE_CRAWFISH("blue_crawfish", null, false, 1, 0.1F, 6, 1.0F),
    // New species go after this point (the order is the item damage value).
    ARCHERFISH("archerfish", FishiesSpecies.ARCHERFISH, true, 1, 0.1F, 4, 0.5F),
    /** Raw is poisonous, like vanilla pufferfish (see ItemFishiesFood). */
    MBU_PUFFERFISH("mbu_pufferfish", FishiesSpecies.MBU_PUFFERFISH, true, 1, 0.1F, 5, 0.6F),
    BLACK_PIRANHA("black_piranha", FishiesSpecies.BLACK_PIRANHA, true, 1, 0.1F, 4, 0.5F),
    BULL_SHARK("bull_shark", FishiesSpecies.BULL_SHARK, true, 3, 0.2F, 8, 0.9F),
    LARGETOOTH_SAWFISH("largetooth_sawfish", FishiesSpecies.LARGETOOTH_SAWFISH, true, 3, 0.2F, 8, 0.9F),
    BALA_SHARK("bala_shark", FishiesSpecies.BALA_SHARK, true, 1, 0.1F, 4, 0.5F),
    MOTORO_STINGRAY("motoro_stingray", FishiesSpecies.MOTORO_STINGRAY, true, 2, 0.1F, 5, 0.6F),
    GIANT_FRESHWATER_STINGRAY("giant_freshwater_stingray", FishiesSpecies.GIANT_FRESHWATER_STINGRAY, true, 3, 0.2F, 8,
        0.9F),
    // Cold waters
    ARCTIC_GRAYLING("arctic_grayling", FishiesSpecies.ARCTIC_GRAYLING, true, 2, 0.1F, 5, 0.6F),
    TAIMEN("taimen", FishiesSpecies.TAIMEN, true, 3, 0.2F, 8, 0.9F),
    BULL_TROUT("bull_trout", FishiesSpecies.BULL_TROUT, true, 2, 0.1F, 6, 0.7F),
    SHEEFISH("sheefish", FishiesSpecies.SHEEFISH, true, 3, 0.2F, 7, 0.8F),
    SLIMY_SCULPIN("slimy_sculpin", FishiesSpecies.SLIMY_SCULPIN, true, 1, 0.1F, 3, 0.4F),
    LAKE_TROUT("lake_trout", FishiesSpecies.LAKE_TROUT, true, 3, 0.2F, 7, 0.8F),
    ARCTIC_CHAR("arctic_char", FishiesSpecies.ARCTIC_CHAR, true, 2, 0.1F, 6, 0.7F),
    LAKE_WHITEFISH("lake_whitefish", FishiesSpecies.LAKE_WHITEFISH, true, 2, 0.1F, 5, 0.6F),
    BURBOT("burbot", FishiesSpecies.BURBOT, true, 2, 0.1F, 6, 0.7F),
    RAINBOW_SMELT("rainbow_smelt", FishiesSpecies.RAINBOW_SMELT, true, 1, 0.1F, 3, 0.4F),
    // Temperate waters
    SMALLMOUTH_BASS("smallmouth_bass", FishiesSpecies.SMALLMOUTH_BASS, true, 2, 0.1F, 6, 0.7F),
    BARBEL("barbel", FishiesSpecies.BARBEL, true, 2, 0.1F, 6, 0.7F),
    CHUB("chub", FishiesSpecies.CHUB, true, 2, 0.1F, 5, 0.6F),
    SHORTHEAD_REDHORSE("shorthead_redhorse", FishiesSpecies.SHORTHEAD_REDHORSE, true, 2, 0.1F, 5, 0.6F),
    WELS_CATFISH("wels_catfish", FishiesSpecies.WELS_CATFISH, true, 3, 0.2F, 8, 0.9F),
    MUSKELLUNGE("muskellunge", FishiesSpecies.MUSKELLUNGE, true, 3, 0.2F, 8, 0.9F),
    BLACK_CRAPPIE("black_crappie", FishiesSpecies.BLACK_CRAPPIE, true, 1, 0.1F, 4, 0.5F),
    PUMPKINSEED("pumpkinseed", FishiesSpecies.PUMPKINSEED, true, 1, 0.1F, 4, 0.5F),
    TENCH("tench", FishiesSpecies.TENCH, true, 2, 0.1F, 6, 0.7F),
    BOWFIN("bowfin", FishiesSpecies.BOWFIN, true, 2, 0.1F, 6, 0.7F),
    // Caves (the cave crayfish is a crustacean: not caught on a rod)
    CAVE_OCTOPUS("cave_octopus", FishiesSpecies.CAVE_OCTOPUS, true, 2, 0.1F, 6, 0.7F),
    BLIND_CAVEFISH("blind_cavefish", FishiesSpecies.BLIND_CAVEFISH, true, 1, 0.1F, 2, 0.3F),
    OZARK_CAVEFISH("ozark_cavefish", FishiesSpecies.OZARK_CAVEFISH, true, 1, 0.1F, 2, 0.3F),
    CAVE_CRAYFISH("cave_crayfish", FishiesSpecies.CAVE_CRAYFISH, false, 1, 0.1F, 3, 0.4F),
    BLIND_CAVE_EEL("blind_cave_eel", FishiesSpecies.BLIND_CAVE_EEL, true, 2, 0.1F, 5, 0.6F),
    GLOWFIN("glowfin", FishiesSpecies.GLOWFIN, true, 1, 0.1F, 3, 0.4F),
    OLM("olm", FishiesSpecies.OLM, true, 1, 0.1F, 3, 0.4F),
    // Lava Lakes (Nether lava)
    MAGMA_MINNOW("magma_minnow", FishiesSpecies.MAGMA_MINNOW, true, 1, 0.1F, 3, 0.4F),
    CINDER_CARP("cinder_carp", FishiesSpecies.CINDER_CARP, true, 2, 0.1F, 6, 0.7F),
    BLAZE_EEL("blaze_eel", FishiesSpecies.BLAZE_EEL, true, 2, 0.1F, 6, 0.7F),
    OBSIDIAN_RAY("obsidian_ray", FishiesSpecies.OBSIDIAN_RAY, true, 2, 0.1F, 6, 0.7F),
    GHAST_GAR("ghast_gar", FishiesSpecies.GHAST_GAR, true, 3, 0.2F, 7, 0.8F),
    MOLTEN_LEVIATHAN("molten_leviathan", FishiesSpecies.MOLTEN_LEVIATHAN, true, 3, 0.2F, 8, 0.9F),
    // Blood Pools (Biomes O' Plenty blood)
    LEECH_LAMPREY("leech_lamprey", FishiesSpecies.LEECH_LAMPREY, true, 2, 0.1F, 5, 0.6F),
    /** Raw gives Nausea (see ItemFishiesFood). */
    CLOTFISH("clotfish", FishiesSpecies.CLOTFISH, true, 2, 0.1F, 5, 0.6F),
    VEIN_WORM("vein_worm", FishiesSpecies.VEIN_WORM, true, 1, 0.1F, 3, 0.4F),
    /** Gives Regeneration, raw or cooked (see ItemFishiesFood). */
    HEARTFISH("heartfish", FishiesSpecies.HEARTFISH, true, 2, 0.2F, 6, 0.8F),
    VISCERAL_ANGLER("visceral_angler", FishiesSpecies.VISCERAL_ANGLER, true, 3, 0.2F, 8, 0.9F),
    // Added later (kept at the end so existing item damage values don't move)
    SIBERIAN_STURGEON("siberian_sturgeon", FishiesSpecies.SIBERIAN_STURGEON, true, 3, 0.2F, 8, 0.9F),
    LENOK("lenok", FishiesSpecies.LENOK, true, 2, 0.1F, 6, 0.7F),
    GOLOMYANKA("golomyanka", FishiesSpecies.GOLOMYANKA, true, 1, 0.1F, 3, 0.4F),
    PADDLEFISH("paddlefish", FishiesSpecies.PADDLEFISH, true, 3, 0.2F, 8, 0.9F),
    ZANDER("zander", FishiesSpecies.ZANDER, true, 2, 0.1F, 6, 0.7F),
    CHAIN_PICKEREL("chain_pickerel", FishiesSpecies.CHAIN_PICKEREL, true, 2, 0.1F, 6, 0.7F),
    ELECTRIC_EEL("electric_eel", FishiesSpecies.ELECTRIC_EEL, true, 2, 0.1F, 7, 0.8F),
    AFRICAN_LUNGFISH("african_lungfish", FishiesSpecies.AFRICAN_LUNGFISH, true, 2, 0.1F, 6, 0.7F),
    GOLIATH_TIGERFISH("goliath_tigerfish", FishiesSpecies.GOLIATH_TIGERFISH, true, 2, 0.1F, 7, 0.8F),
    PUMICE_PUFFER("pumice_puffer", FishiesSpecies.PUMICE_PUFFER, true, 1, 0.1F, 5, 0.6F),
    MARROW_EEL("marrow_eel", FishiesSpecies.MARROW_EEL, true, 2, 0.1F, 6, 0.7F),
    RED_BELLIED_PACU("red_bellied_pacu", FishiesSpecies.RED_BELLIED_PACU, true, 2, 0.1F, 6, 0.7F);
    // The freshwater jellyfish has no food: it can't be caught.

    /** Used for the item names (item.fishies.raw.&lt;name&gt;) and icons (fishies:raw_&lt;name&gt;). */
    public final String name;
    /** The creature this comes from (null for the blue crawfish, which is a crawfish). */
    public final FishiesSpecies species;
    /** True for fish caught with a rod; false for crustaceans, which drop their item when killed. */
    public final boolean catchable;
    public final int rawHunger;
    public final float rawSaturation;
    public final int cookedHunger;
    public final float cookedSaturation;

    FishiesFood(String name, FishiesSpecies species, boolean catchable, int rawHunger, float rawSaturation,
        int cookedHunger, float cookedSaturation) {
        this.name = name;
        this.species = species;
        this.catchable = catchable;
        this.rawHunger = rawHunger;
        this.rawSaturation = rawSaturation;
        this.cookedHunger = cookedHunger;
        this.cookedSaturation = cookedSaturation;
    }

    /** The blue crawfish items glint like enchanted items. */
    public boolean hasGlint() {
        return this == BLUE_CRAWFISH;
    }

    /** The Lava Lakes and Blood Pools fish: their items don't burn when dropped (see ItemFishiesFood). */
    public boolean isFireproof() {
        switch (this) {
            case MAGMA_MINNOW:
            case CINDER_CARP:
            case BLAZE_EEL:
            case OBSIDIAN_RAY:
            case GHAST_GAR:
            case MOLTEN_LEVIATHAN:
            case PUMICE_PUFFER:
            case LEECH_LAMPREY:
            case CLOTFISH:
            case VEIN_WORM:
            case HEARTFISH:
            case VISCERAL_ANGLER:
            case MARROW_EEL:
                return true;
            default:
                return false;
        }
    }

    public static FishiesFood byDamage(int damage) {
        FishiesFood[] all = values();
        return damage >= 0 && damage < all.length ? all[damage] : SALMON;
    }

    /** The food that goes with a Fishies creature (the blue one for blue crawfish), or null for anything else. */
    public static FishiesFood forEntity(Entity entity) {
        if (entity instanceof EntityCrawfish && ((EntityCrawfish) entity).isBlue()) {
            return BLUE_CRAWFISH;
        }
        for (FishiesFood food : values()) {
            if (food.species != null && food.species.entityClass == entity.getClass()) {
                return food;
            }
        }
        return null;
    }
}
