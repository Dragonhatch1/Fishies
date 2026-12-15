package com.xyrth.fishies.size;

import java.util.Random;

import com.xyrth.fishies.item.FishiesFood;

/**
 * Fish sizes.
 *
 * <p>
 * Every fish rolls a length when it spawns, between its species' smallest catchable adult and a near-record, on a bell
 * curve around the typical length: most fish are close to typical, and near-records are very rare (about 1 in 200
 * reaches the top tenth of the range). Small and large sides are spread separately, since the range is lopsided (a
 * pike can be far bigger than typical, but not much smaller).
 *
 * <p>
 * How big the fish looks (and its hitbox) follows its length, but capped at 60%-150% of normal so giants don't block
 * a river.
 *
 * <p>
 * Weight is rolled when it's caught: weight grows with length cubed (like real fish), times a small random "condition"
 * wobble of +/-3%. So a longer fish is heavier unless the two lengths are within about 2% of each other.
 *
 * <p>
 * Lengths are kept in centimetres and weights in kilograms; the log and chat convert for display.
 */
public final class FishSizes {

    public static final float MIN_VISUAL_SCALE = 0.3F;
    public static final float MAX_VISUAL_SCALE = 3.0F;
    /** The range ends sit this many standard deviations from typical. */
    private static final double SIGMAS_TO_EDGE = 2.5D;
    /** Weight wobble: +/- this fraction. */
    private static final float WEIGHT_WOBBLE = 0.03F;

    private FishSizes() {}

    /** Smallest, typical and near-record length (cm), and typical weight (kg) at typical length. */
    private static final class Range {

        final float min;
        final float typical;
        final float max;
        final float typicalWeight;

        Range(float min, float typical, float max, float typicalWeight) {
            this.min = min;
            this.typical = typical;
            this.max = max;
            this.typicalWeight = typicalWeight;
        }
    }

    private static Range range(FishiesFood food) {
        switch (food) {
            case SALMON:
                return new Range(45.0F, 70.0F, 130.0F, 3.6F);
            case TROUT:
                return new Range(25.0F, 45.0F, 100.0F, 1.1F);
            case CATFISH:
                return new Range(35.0F, 75.0F, 130.0F, 4.5F);
            case LARGEMOUTH_BASS:
                return new Range(25.0F, 40.0F, 75.0F, 1.2F);
            case BLUEGILL:
                return new Range(10.0F, 18.0F, 38.0F, 0.13F);
            case YELLOW_PERCH:
                return new Range(12.0F, 22.0F, 42.0F, 0.17F);
            case CARP:
                return new Range(35.0F, 60.0F, 120.0F, 3.3F);
            case NORTHERN_PIKE:
                return new Range(45.0F, 75.0F, 140.0F, 3.2F);
            case WALLEYE:
                return new Range(30.0F, 50.0F, 90.0F, 1.4F);
            case PEACOCK_BASS:
                return new Range(30.0F, 50.0F, 95.0F, 2.2F);
            case ARAPAIMA:
                return new Range(120.0F, 200.0F, 280.0F, 90.0F);
            case AMERICAN_SHAD:
                return new Range(30.0F, 45.0F, 75.0F, 1.3F);
            case FRESHWATER_DRUM:
                return new Range(25.0F, 45.0F, 90.0F, 1.4F);
            case LAKE_STURGEON:
                return new Range(90.0F, 140.0F, 240.0F, 22.0F);
            case ALLIGATOR_GAR:
                return new Range(90.0F, 170.0F, 280.0F, 40.0F);
            case ARCHERFISH:
                return new Range(10.0F, 20.0F, 40.0F, 0.18F);
            case MBU_PUFFERFISH:
                return new Range(25.0F, 45.0F, 75.0F, 2.2F);
            case BLACK_PIRANHA:
                return new Range(15.0F, 25.0F, 42.0F, 0.45F);
            case BULL_SHARK:
                return new Range(150.0F, 230.0F, 340.0F, 120.0F);
            case LARGETOOTH_SAWFISH:
                return new Range(250.0F, 400.0F, 650.0F, 300.0F);
            case BALA_SHARK:
                return new Range(12.0F, 22.0F, 35.0F, 0.12F);
            case MOTORO_STINGRAY:
                return new Range(30.0F, 45.0F, 70.0F, 3.0F);
            case GIANT_FRESHWATER_STINGRAY:
                return new Range(120.0F, 190.0F, 300.0F, 150.0F);
            case ARCTIC_GRAYLING:
                return new Range(20.0F, 35.0F, 60.0F, 0.5F);
            case TAIMEN:
                return new Range(70.0F, 110.0F, 200.0F, 12F);
            case BULL_TROUT:
                return new Range(30.0F, 50.0F, 90.0F, 1.5F);
            case SHEEFISH:
                return new Range(50.0F, 80.0F, 150.0F, 5F);
            case SLIMY_SCULPIN:
                return new Range(5.0F, 8.0F, 12.0F, 0.01F);
            case LAKE_TROUT:
                return new Range(40.0F, 65.0F, 120.0F, 4F);
            case ARCTIC_CHAR:
                return new Range(30.0F, 50.0F, 90.0F, 1.8F);
            case SIBERIAN_STURGEON:
                return new Range(100.0F, 150.0F, 200.0F, 28.0F);
            case LENOK:
                return new Range(30.0F, 45.0F, 70.0F, 1.2F);
            case GOLOMYANKA:
                return new Range(12.0F, 16.0F, 22.0F, 0.05F);
            case PADDLEFISH:
                return new Range(90.0F, 140.0F, 220.0F, 25.0F);
            case ZANDER:
                return new Range(40.0F, 60.0F, 100.0F, 3.5F);
            case CHAIN_PICKEREL:
                return new Range(30.0F, 45.0F, 75.0F, 1.0F);
            case ELECTRIC_EEL:
                return new Range(100.0F, 160.0F, 250.0F, 12.0F);
            case AFRICAN_LUNGFISH:
                return new Range(50.0F, 80.0F, 130.0F, 4.0F);
            case GOLIATH_TIGERFISH:
                return new Range(50.0F, 90.0F, 150.0F, 15.0F);
            case RED_BELLIED_PACU:
                return new Range(30.0F, 50.0F, 90.0F, 5.0F);
            case PUMICE_PUFFER:
                return new Range(20.0F, 30.0F, 45.0F, 1.5F);
            case MARROW_EEL:
                return new Range(60.0F, 90.0F, 140.0F, 3.0F);
            case LAKE_WHITEFISH:
                return new Range(30.0F, 45.0F, 75.0F, 1.2F);
            case BURBOT:
                return new Range(30.0F, 50.0F, 100.0F, 1.2F);
            case RAINBOW_SMELT:
                return new Range(10.0F, 18.0F, 30.0F, 0.05F);
            case SMALLMOUTH_BASS:
                return new Range(20.0F, 35.0F, 60.0F, 0.8F);
            case BARBEL:
                return new Range(30.0F, 50.0F, 90.0F, 1.5F);
            case CHUB:
                return new Range(20.0F, 35.0F, 60.0F, 0.6F);
            case SHORTHEAD_REDHORSE:
                return new Range(25.0F, 38.0F, 60.0F, 0.7F);
            case WELS_CATFISH:
                return new Range(100.0F, 170.0F, 270.0F, 40F);
            case MUSKELLUNGE:
                return new Range(70.0F, 110.0F, 160.0F, 9F);
            case BLACK_CRAPPIE:
                return new Range(12.0F, 22.0F, 40.0F, 0.3F);
            case PUMPKINSEED:
                return new Range(8.0F, 14.0F, 25.0F, 0.12F);
            case TENCH:
                return new Range(20.0F, 35.0F, 65.0F, 1.0F);
            case BOWFIN:
                return new Range(40.0F, 60.0F, 100.0F, 2.5F);
            case CAVE_OCTOPUS:
                return new Range(15.0F, 30.0F, 50.0F, 0.5F);
            case BLIND_CAVEFISH:
                return new Range(6.0F, 9.0F, 12.0F, 0.01F);
            case OZARK_CAVEFISH:
                return new Range(5.0F, 7.0F, 10.0F, 0.006F);
            case BLIND_CAVE_EEL:
                return new Range(25.0F, 40.0F, 60.0F, 0.4F);
            case GLOWFIN:
                return new Range(8.0F, 14.0F, 22.0F, 0.05F);
            case OLM:
                return new Range(15.0F, 25.0F, 35.0F, 0.03F);
            case MAGMA_MINNOW:
                return new Range(6.0F, 10.0F, 16.0F, 0.02F);
            case CINDER_CARP:
                return new Range(35.0F, 55.0F, 90.0F, 3.0F);
            case BLAZE_EEL:
                return new Range(50.0F, 80.0F, 130.0F, 1.5F);
            case OBSIDIAN_RAY:
                return new Range(40.0F, 60.0F, 100.0F, 6.0F);
            case GHAST_GAR:
                return new Range(60.0F, 100.0F, 170.0F, 8.0F);
            case MOLTEN_LEVIATHAN:
                return new Range(150.0F, 240.0F, 380.0F, 180.0F);
            case LEECH_LAMPREY:
                return new Range(25.0F, 40.0F, 65.0F, 0.4F);
            case CLOTFISH:
                return new Range(20.0F, 30.0F, 50.0F, 0.6F);
            case VEIN_WORM:
                return new Range(20.0F, 35.0F, 60.0F, 0.1F);
            case HEARTFISH:
                return new Range(15.0F, 22.0F, 35.0F, 0.5F);
            case VISCERAL_ANGLER:
                return new Range(60.0F, 100.0F, 160.0F, 25.0F);
            default:
                return null;
        }
    }

    /** True if this species gets a size (the catchable fish). */
    public static boolean isSized(FishiesFood food) {
        return food != null && food.catchable && range(food) != null;
    }

    /** Typical length (cm) of a species; 0 for anything that isn't sized. */
    public static float typicalLength(FishiesFood food) {
        Range range = food != null ? range(food) : null;
        return range != null ? range.typical : 0.0F;
    }

    /** A random length (cm) for a new fish: bell curve around typical, within the species' range. */
    public static float rollLength(FishiesFood food, Random rand) {
        Range range = range(food);
        if (range == null) {
            return 0.0F;
        }
        double g = rand.nextGaussian();
        double side = g < 0.0D ? range.typical - range.min : range.max - range.typical;
        double length = range.typical + g * side / SIGMAS_TO_EDGE;
        return (float) Math.max(range.min, Math.min(range.max, length));
    }

    /** How big a fish of this length looks, compared with a typical one: follows length, capped at 60%-150%. */
    public static float visualScale(FishiesFood food, float lengthCm) {
        float typical = typicalLength(food);
        if (typical <= 0.0F) {
            return 1.0F;
        }
        return Math.max(MIN_VISUAL_SCALE, Math.min(MAX_VISUAL_SCALE, lengthCm / typical));
    }

    /** Weight (kg) for a fish of this length: the species' length-cubed curve, +/-3%. */
    public static float rollWeight(FishiesFood food, float lengthCm, Random rand) {
        Range range = range(food);
        if (range == null) {
            return 0.0F;
        }
        float ratio = lengthCm / range.typical;
        float wobble = 1.0F + (rand.nextFloat() * 2.0F - 1.0F) * WEIGHT_WOBBLE;
        return range.typicalWeight * ratio * ratio * ratio * wobble;
    }
}
