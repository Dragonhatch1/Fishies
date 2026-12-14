package com.xyrth.fishies.fishing;

import java.util.Random;

import com.xyrth.fishies.item.FishiesFood;

/**
 * How each fish behaves around a bobber.
 *
 * <ul>
 * <li>boldness: chance (0-1) that a fish that notices the bobber decides to go for it</li>
 * <li>inspect: how long it hovers and circles before the first nibble (ticks)</li>
 * <li>nibbles: how many small nibbles (bobber dips) before the real bite; 0 = strikes straight away</li>
 * <li>rare: Luck of the Sea makes these more willing to bite</li>
 * </ul>
 */
public final class BiteProfile {

    public final float boldness;
    public final int inspectMin;
    public final int inspectMax;
    public final int nibblesMin;
    public final int nibblesMax;
    public final boolean rare;

    private BiteProfile(float boldness, int inspectMin, int inspectMax, int nibblesMin, int nibblesMax,
        boolean rare) {
        this.boldness = boldness;
        this.inspectMin = inspectMin;
        this.inspectMax = inspectMax;
        this.nibblesMin = nibblesMin;
        this.nibblesMax = nibblesMax;
        this.rare = rare;
    }

    /** Greedy panfish: quick to bite, a nibble or two. */
    private static final BiteProfile PANFISH = new BiteProfile(0.6F, 10, 30, 1, 2, false);
    /** Bass: aggressive, rarely bother nibbling. */
    private static final BiteProfile BASS = new BiteProfile(0.45F, 10, 30, 0, 1, false);
    /** Trout, salmon, walleye, shad: cautious, a few nibbles. */
    private static final BiteProfile CAUTIOUS = new BiteProfile(0.35F, 20, 50, 1, 3, false);
    /** Carp, catfish, drum: bottom feeders that mouth the bait for a long time. */
    private static final BiteProfile MOUTHER = new BiteProfile(0.25F, 40, 100, 3, 6, false);
    /** Pike: ambush predator, strikes without nibbling. */
    private static final BiteProfile AMBUSH = new BiteProfile(0.35F, 5, 15, 0, 0, false);
    /** Alligator gar: ambush, rare. */
    private static final BiteProfile GAR = new BiteProfile(0.2F, 5, 20, 0, 0, true);
    /** Arapaima: big and wary, rare. */
    private static final BiteProfile ARAPAIMA = new BiteProfile(0.15F, 30, 60, 0, 1, true);
    /** Sturgeon: slow bottom feeder, rare. */
    private static final BiteProfile STURGEON = new BiteProfile(0.15F, 40, 100, 3, 6, true);

    /** Mbu pufferfish: pecks at the bait with its beak a few times first. */
    private static final BiteProfile PUFFER = new BiteProfile(0.35F, 20, 50, 2, 4, false);
    /** Black piranha: greedy, snaps straight away. */
    private static final BiteProfile FRENZY = new BiteProfile(0.7F, 5, 15, 0, 1, false);

    public static BiteProfile of(FishiesFood food) {
        switch (food) {
            case BLUEGILL:
            case YELLOW_PERCH:
            case ARCHERFISH:
                return PANFISH;
            case LARGEMOUTH_BASS:
            case PEACOCK_BASS:
                return BASS;
            case CARP:
            case CATFISH:
            case FRESHWATER_DRUM:
                return MOUTHER;
            case NORTHERN_PIKE:
                return AMBUSH;
            case ALLIGATOR_GAR:
                return GAR;
            case ARAPAIMA:
                return ARAPAIMA;
            case LAKE_STURGEON:
                return STURGEON;
            case MBU_PUFFERFISH:
                return PUFFER;
            case BLACK_PIRANHA:
                return FRENZY;
            case BULL_SHARK:
                return ARAPAIMA;
            case LARGETOOTH_SAWFISH:
                return STURGEON;
            case BALA_SHARK:
                return PANFISH;
            case MOTORO_STINGRAY:
                return MOUTHER;
            case GIANT_FRESHWATER_STINGRAY:
                return STURGEON;
            case ARCTIC_GRAYLING:
            case SLIMY_SCULPIN:
            case RAINBOW_SMELT:
                return PANFISH;
            case TAIMEN:
                return ARAPAIMA;
            case BULL_TROUT:
                return AMBUSH;
            case SHEEFISH:
            case LAKE_TROUT:
            case ARCTIC_CHAR:
            case LAKE_WHITEFISH:
                return CAUTIOUS;
            case SIBERIAN_STURGEON:
                return STURGEON;
            case LENOK:
                return CAUTIOUS;
            case GOLOMYANKA:
                return CAUTIOUS;
            case PADDLEFISH:
                return STURGEON;
            case ZANDER:
                return AMBUSH;
            case CHAIN_PICKEREL:
                return AMBUSH;
            case ELECTRIC_EEL:
                return AMBUSH;
            case AFRICAN_LUNGFISH:
                return MOUTHER;
            case GOLIATH_TIGERFISH:
                return AMBUSH;
            case RED_BELLIED_PACU:
                return MOUTHER;
            case PUMICE_PUFFER:
                return PUFFER;
            case MARROW_EEL:
                return AMBUSH;
            case BURBOT:
                return MOUTHER;
            case SMALLMOUTH_BASS:
                return BASS;
            case CHUB:
            case BLACK_CRAPPIE:
            case PUMPKINSEED:
                return PANFISH;
            case BARBEL:
            case SHORTHEAD_REDHORSE:
            case TENCH:
                return MOUTHER;
            case WELS_CATFISH:
                return STURGEON;
            case MUSKELLUNGE:
                return GAR;
            case BOWFIN:
                return AMBUSH;
            case CAVE_OCTOPUS:
                return STURGEON;
            case BLIND_CAVEFISH:
            case GLOWFIN:
                return PANFISH;
            case OZARK_CAVEFISH:
                return CAUTIOUS;
            case BLIND_CAVE_EEL:
                return AMBUSH;
            case OLM:
                return ARAPAIMA;
            case MAGMA_MINNOW:
                return PANFISH;
            case CINDER_CARP:
                return MOUTHER;
            case BLAZE_EEL:
                return AMBUSH;
            case OBSIDIAN_RAY:
                return MOUTHER;
            case GHAST_GAR:
                return GAR;
            case MOLTEN_LEVIATHAN:
                return STURGEON;
            case LEECH_LAMPREY:
                return FRENZY;
            case CLOTFISH:
                return MOUTHER;
            case VEIN_WORM:
                return FRENZY;
            case HEARTFISH:
                return CAUTIOUS;
            case VISCERAL_ANGLER:
                return ARAPAIMA;
            default:
                return CAUTIOUS;
        }
    }

    public int rollInspectTicks(Random rand) {
        return this.inspectMin + rand.nextInt(this.inspectMax - this.inspectMin + 1);
    }

    public int rollNibbles(Random rand) {
        return this.nibblesMin + rand.nextInt(this.nibblesMax - this.nibblesMin + 1);
    }
}
