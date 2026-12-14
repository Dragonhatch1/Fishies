package com.xyrth.fishies.client.gui;

import com.xyrth.fishies.item.FishiesFood;

/**
 * How big each fish model is as drawn in the world (species scale included), so the Fishing Log can fit and centre it
 * in its picture box. In blocks: nose-to-tail length, height, the middle's height above its feet, and how far the
 * middle sits from the model's origin along its length (toward the tail).
 *
 * <p>
 * Measured from the model boxes. If a model or its render scale changes, update its line here.
 */
final class LogModelFit {

    final float length;
    final float height;
    final float centreHeight;
    final float centreAlong;

    private LogModelFit(float length, float height, float centreHeight, float centreAlong) {
        this.length = length;
        this.height = height;
        this.centreHeight = centreHeight;
        this.centreAlong = centreAlong;
    }

    static LogModelFit of(FishiesFood food) {
        switch (food) {
            case SALMON:
                return new LogModelFit(0.703F, 0.328F, 0.164F, 0.023F);
            case TROUT:
                return new LogModelFit(0.609F, 0.284F, 0.142F, 0.020F);
            case CATFISH:
                return new LogModelFit(1.125F, 0.344F, 0.203F, 0.062F);
            case LARGEMOUTH_BASS:
                return new LogModelFit(0.750F, 0.350F, 0.175F, 0.025F);
            case BLUEGILL:
            case ARCHERFISH:
                return new LogModelFit(0.412F, 0.300F, 0.150F, 0.019F);
            case YELLOW_PERCH:
                return new LogModelFit(0.516F, 0.241F, 0.120F, 0.017F);
            case CARP:
                return new LogModelFit(1.012F, 0.394F, 0.225F, 0.056F);
            case NORTHERN_PIKE:
                return new LogModelFit(1.172F, 0.328F, 0.117F, -0.070F);
            case WALLEYE:
                return new LogModelFit(0.703F, 0.328F, 0.164F, 0.023F);
            case PEACOCK_BASS:
                return new LogModelFit(0.750F, 0.350F, 0.175F, 0.025F);
            case ARAPAIMA:
                return new LogModelFit(1.750F, 0.500F, 0.188F, 0.250F);
            case AMERICAN_SHAD:
                return new LogModelFit(0.656F, 0.306F, 0.153F, 0.022F);
            case FRESHWATER_DRUM:
                return new LogModelFit(0.844F, 0.328F, 0.188F, 0.047F);
            case LAKE_STURGEON:
                return new LogModelFit(1.913F, 0.450F, 0.169F, 0.169F);
            case ALLIGATOR_GAR:
                return new LogModelFit(1.856F, 0.394F, 0.141F, 0.084F);
            case MBU_PUFFERFISH:
                return new LogModelFit(0.569F, 0.350F, 0.175F, 0.0F);
            case BLACK_PIRANHA:
                return new LogModelFit(0.488F, 0.366F, 0.183F, 0.0F);
            case BULL_SHARK:
                return new LogModelFit(2.000F, 0.875F, 0.438F, 0.125F);
            case LARGETOOTH_SAWFISH:
                return new LogModelFit(2.588F, 0.450F, 0.225F, -0.113F);
            case BALA_SHARK:
                return new LogModelFit(0.422F, 0.197F, 0.098F, 0.014F);
            case MOTORO_STINGRAY:
                return new LogModelFit(1.050F, 0.131F, 0.066F, 0.219F);
            case GIANT_FRESHWATER_STINGRAY:
                return new LogModelFit(2.700F, 0.338F, 0.169F, 0.563F);
            case ARCTIC_GRAYLING:
                return new LogModelFit(0.516F, 0.309F, 0.155F, 0.017F);
            case TAIMEN:
                return new LogModelFit(1.218F, 0.568F, 0.284F, 0.040F);
            case BULL_TROUT:
                return new LogModelFit(0.703F, 0.328F, 0.164F, 0.023F);
            case SHEEFISH:
                return new LogModelFit(0.937F, 0.437F, 0.219F, 0.031F);
            case SLIMY_SCULPIN:
                return new LogModelFit(0.394F, 0.120F, 0.071F, 0.022F);
            case LAKE_TROUT:
                return new LogModelFit(0.890F, 0.415F, 0.208F, 0.029F);
            case ARCTIC_CHAR:
                return new LogModelFit(0.656F, 0.306F, 0.153F, 0.021F);
            case SIBERIAN_STURGEON:
                return new LogModelFit(2.134F, 0.482F, 0.241F, 0.167F);
            case LENOK:
                return new LogModelFit(0.562F, 0.300F, 0.150F, 0.019F);
            case GOLOMYANKA:
                return new LogModelFit(0.416F, 0.131F, 0.066F, 0.077F);
            case PADDLEFISH:
                return new LogModelFit(1.630F, 0.362F, 0.181F, -0.016F);
            case ZANDER:
                return new LogModelFit(0.675F, 0.375F, 0.188F, 0.000F);
            case CHAIN_PICKEREL:
                return new LogModelFit(0.719F, 0.219F, 0.109F, -0.047F);
            case ELECTRIC_EEL:
                return new LogModelFit(1.450F, 0.250F, 0.125F, -0.025F);
            case AFRICAN_LUNGFISH:
                return new LogModelFit(0.938F, 0.169F, 0.084F, 0.019F);
            case GOLIATH_TIGERFISH:
                return new LogModelFit(1.453F, 0.469F, 0.234F, 0.000F);
            case RED_BELLIED_PACU:
                return new LogModelFit(0.600F, 0.487F, 0.244F, 0.000F);
            case PUMICE_PUFFER:
                return new LogModelFit(0.378F, 0.275F, 0.138F, 0.017F);
            case MARROW_EEL:
                return new LogModelFit(1.269F, 0.153F, 0.077F, 0.022F);
            case LAKE_WHITEFISH:
                return new LogModelFit(0.609F, 0.284F, 0.142F, 0.020F);
            case BURBOT:
                return new LogModelFit(0.956F, 0.292F, 0.173F, 0.053F);
            case RAINBOW_SMELT:
                return new LogModelFit(0.328F, 0.153F, 0.077F, 0.011F);
            case SMALLMOUTH_BASS:
                return new LogModelFit(0.656F, 0.306F, 0.153F, 0.021F);
            case BARBEL:
                return new LogModelFit(0.750F, 0.350F, 0.175F, 0.025F);
            case CHUB:
                return new LogModelFit(0.562F, 0.262F, 0.131F, 0.018F);
            case SHORTHEAD_REDHORSE:
                return new LogModelFit(0.656F, 0.306F, 0.153F, 0.021F);
            case WELS_CATFISH:
                return new LogModelFit(1.912F, 0.585F, 0.345F, 0.105F);
            case MUSKELLUNGE:
                return new LogModelFit(1.875F, 0.525F, 0.187F, -0.112F);
            case BLACK_CRAPPIE:
                return new LogModelFit(0.412F, 0.300F, 0.150F, 0.019F);
            case PUMPKINSEED:
                return new LogModelFit(0.343F, 0.250F, 0.125F, 0.016F);
            case TENCH:
                return new LogModelFit(0.787F, 0.306F, 0.175F, 0.044F);
            case BOWFIN:
                return new LogModelFit(1.012F, 0.310F, 0.183F, 0.056F);
            case CAVE_OCTOPUS:
                return new LogModelFit(0.375F, 0.506F, 0.253F, 0.038F);
            case BLIND_CAVEFISH:
                return new LogModelFit(0.241F, 0.153F, 0.077F, 0.011F);
            case OZARK_CAVEFISH:
                return new LogModelFit(0.333F, 0.119F, 0.059F, 0.0F);
            case BLIND_CAVE_EEL:
                return new LogModelFit(1.181F, 0.225F, 0.113F, -0.028F);
            case GLOWFIN:
                return new LogModelFit(0.344F, 0.313F, 0.156F, 0.016F);
            case OLM:
                return new LogModelFit(0.722F, 0.172F, 0.086F, 0.052F);
            case MAGMA_MINNOW:
                return new LogModelFit(0.250F, 0.125F, 0.062F, 0.013F);
            case CINDER_CARP:
                return new LogModelFit(0.800F, 0.550F, 0.275F, 0.000F);
            case BLAZE_EEL:
                return new LogModelFit(1.350F, 0.400F, 0.200F, 0.025F);
            case OBSIDIAN_RAY:
                return new LogModelFit(1.238F, 0.169F, 0.084F, 0.281F);
            case GHAST_GAR:
                return new LogModelFit(1.575F, 0.338F, 0.169F, 0.056F);
            case MOLTEN_LEVIATHAN:
                return new LogModelFit(3.038F, 1.519F, 0.759F, 0.394F);
            case LEECH_LAMPREY:
                return new LogModelFit(1.137F, 0.153F, 0.077F, 0.131F);
            case CLOTFISH:
                return new LogModelFit(0.569F, 0.284F, 0.142F, 0.020F);
            case VEIN_WORM:
                return new LogModelFit(0.714F, 0.069F, 0.034F, -0.082F);
            case HEARTFISH:
                return new LogModelFit(0.438F, 0.481F, 0.241F, 0.000F);
            case VISCERAL_ANGLER:
                return new LogModelFit(1.341F, 0.825F, 0.413F, -0.189F);
            default:
                return new LogModelFit(0.7F, 0.33F, 0.16F, 0.0F);
        }
    }
}
