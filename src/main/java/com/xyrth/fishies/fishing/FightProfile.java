package com.xyrth.fishies.fishing;

import com.xyrth.fishies.item.FishiesFood;

/**
 * How hard each fish fights on the line (tension fishing, see {@link LineFight}).
 *
 * <ul>
 * <li>power: how hard it pulls and how far its surges take line (1 = an average bass)</li>
 * <li>endurance: seconds of being held in the sweet spot before it's worn out</li>
 * <li>surgeChance: chance per tick of a sudden run (head shake, jump, dive)</li>
 * <li>surgeMin/surgeMax: how long a run lasts (ticks)</li>
 * <li>zoneWidth: width of the sweet spot (0-1 of the bar); harder fish give less room</li>
 * </ul>
 *
 * Bigger fish of a species fight harder: power grows with the square root of its size, endurance with its size.
 */
public final class FightProfile {

    public final float power;
    public final float endurance;
    public final float surgeChance;
    public final int surgeMin;
    public final int surgeMax;
    public final float zoneWidth;

    private FightProfile(float power, float endurance, float surgeChance, int surgeMin, int surgeMax,
        float zoneWidth) {
        this.power = power;
        this.endurance = endurance;
        this.surgeChance = surgeChance;
        this.surgeMin = surgeMin;
        this.surgeMax = surgeMax;
        this.zoneWidth = zoneWidth;
    }

    /** Bluegill, perch: short twitchy tugs, tire fast. */
    private static final FightProfile PANFISH = new FightProfile(0.6F, 3.0F, 0.02F, 6, 14, 0.32F);
    /** Bass: head shakes and jumps. */
    private static final FightProfile BASS = new FightProfile(1.0F, 6.0F, 0.03F, 8, 18, 0.26F);
    /** Trout, walleye, shad: steady fighters. */
    private static final FightProfile STEADY = new FightProfile(0.9F, 6.0F, 0.025F, 10, 20, 0.26F);
    /** Salmon: strong runs. */
    private static final FightProfile SALMON = new FightProfile(1.1F, 8.0F, 0.025F, 15, 30, 0.24F);
    /** Carp, catfish, drum: long heavy runs for the bottom. */
    private static final FightProfile HEAVY = new FightProfile(1.2F, 10.0F, 0.012F, 25, 50, 0.24F);
    /** Pike: sudden bursts. */
    private static final FightProfile PIKE = new FightProfile(1.2F, 7.0F, 0.035F, 6, 14, 0.22F);
    /** Alligator gar: big, mean and long. */
    private static final FightProfile GAR = new FightProfile(1.4F, 14.0F, 0.03F, 12, 30, 0.2F);
    /** Arapaima: a marathon with a few huge runs. */
    private static final FightProfile ARAPAIMA = new FightProfile(1.6F, 20.0F, 0.02F, 25, 50, 0.18F);
    /** Sturgeon: slow, heavy and tireless. */
    private static final FightProfile STURGEON = new FightProfile(1.5F, 20.0F, 0.015F, 30, 60, 0.2F);
    /** Siberian sturgeon: legendary. Like the lake sturgeon, but heavier and longer: slow, grinding runs. */
    private static final FightProfile SIBERIAN_STURGEON = new FightProfile(2.0F, 28.0F, 0.012F, 40, 80, 0.16F);
    /** Mbu pufferfish: a slow, stubborn plod, no real runs. */
    private static final FightProfile PUFFER = new FightProfile(0.8F, 5.0F, 0.01F, 6, 12, 0.3F);
    /** Black piranha: small, but thrashes in quick bursts. */
    private static final FightProfile PIRANHA = new FightProfile(1.0F, 5.0F, 0.04F, 5, 12, 0.24F);
    /** Bull shark: brutal, with long powerful runs. */
    private static final FightProfile BULL_SHARK = new FightProfile(1.8F, 22.0F, 0.03F, 20, 45, 0.17F);
    /** Largetooth sawfish: legendary, the hardest fight there is. Heavy, tireless, and it runs for the bottom. */
    private static final FightProfile SAWFISH = new FightProfile(2.0F, 30.0F, 0.025F, 30, 70, 0.15F);
    /** Motoro: flattens itself to the bottom and holds on. */
    private static final FightProfile STINGRAY = new FightProfile(1.0F, 7.0F, 0.015F, 10, 25, 0.24F);
    /** Giant freshwater stingray: legendary. Clamps to the riverbed and barely moves, then makes rare, huge runs. */
    private static final FightProfile GIANT_STINGRAY = new FightProfile(2.2F, 30.0F, 0.008F, 40, 80, 0.16F);
    /** Taimen: legendary. A huge, angry trout with long, furious runs. */
    private static final FightProfile TAIMEN = new FightProfile(1.9F, 26.0F, 0.03F, 25, 55, 0.16F);
    /** Sheefish: big and silver, with frequent short, leaping runs. */
    private static final FightProfile SHEEFISH = new FightProfile(1.3F, 12.0F, 0.035F, 12, 28, 0.2F);
    /** Wels catfish: legendary. Enormous and slow, with long, unstoppable runs for the bottom. */
    private static final FightProfile WELS = new FightProfile(2.0F, 28.0F, 0.015F, 35, 70, 0.16F);
    /** Muskellunge: legendary. Violent head-shakes and sudden bursts. */
    private static final FightProfile MUSKIE = new FightProfile(1.8F, 22.0F, 0.04F, 10, 30, 0.17F);
    /** Cave octopus: clings to the rocks and has to be peeled off. */
    private static final FightProfile OCTOPUS = new FightProfile(1.0F, 8.0F, 0.02F, 10, 25, 0.24F);
    /** Anything else (shrimp and the like): barely a fight. */
    private static final FightProfile TINY = new FightProfile(0.4F, 2.0F, 0.01F, 4, 8, 0.36F);

    public static FightProfile of(FishiesFood food) {
        if (food == null) {
            return TINY;
        }
        switch (food) {
            case BLUEGILL:
            case YELLOW_PERCH:
            case ARCHERFISH:
                return PANFISH;
            case LARGEMOUTH_BASS:
            case PEACOCK_BASS:
                return BASS;
            case TROUT:
            case WALLEYE:
            case AMERICAN_SHAD:
                return STEADY;
            case SALMON:
                return SALMON;
            case CARP:
            case CATFISH:
            case FRESHWATER_DRUM:
                return HEAVY;
            case NORTHERN_PIKE:
                return PIKE;
            case ALLIGATOR_GAR:
                return GAR;
            case ARAPAIMA:
                return ARAPAIMA;
            case LAKE_STURGEON:
                return STURGEON;
            case MBU_PUFFERFISH:
                return PUFFER;
            case BLACK_PIRANHA:
                return PIRANHA;
            case BULL_SHARK:
                return BULL_SHARK;
            case LARGETOOTH_SAWFISH:
                return SAWFISH;
            case BALA_SHARK:
                return PANFISH;
            case MOTORO_STINGRAY:
                return STINGRAY;
            case GIANT_FRESHWATER_STINGRAY:
                return GIANT_STINGRAY;
            case ARCTIC_GRAYLING:
            case LAKE_WHITEFISH:
                return STEADY;
            case BULL_TROUT:
            case ARCTIC_CHAR:
                return SALMON;
            case SIBERIAN_STURGEON:
                return SIBERIAN_STURGEON;
            case LENOK:
                return SALMON;
            case GOLOMYANKA:
                return PANFISH;
            case PADDLEFISH:
                return STURGEON;
            case ZANDER:
                return PIKE;
            case CHAIN_PICKEREL:
                return PIKE;
            case ELECTRIC_EEL:
                return GAR;
            case AFRICAN_LUNGFISH:
                return HEAVY;
            case GOLIATH_TIGERFISH:
                return GAR;
            case RED_BELLIED_PACU:
                return HEAVY;
            case PUMICE_PUFFER:
                return PUFFER;
            case MARROW_EEL:
                return PIKE;
            case LAKE_TROUT:
            case BURBOT:
                return HEAVY;
            case TAIMEN:
                return TAIMEN;
            case SHEEFISH:
                return SHEEFISH;
            case SMALLMOUTH_BASS:
                return BASS;
            case CHUB:
            case SHORTHEAD_REDHORSE:
                return STEADY;
            case BARBEL:
            case TENCH:
                return HEAVY;
            case BLACK_CRAPPIE:
            case PUMPKINSEED:
                return PANFISH;
            case BOWFIN:
                return GAR;
            case WELS_CATFISH:
                return WELS;
            case MUSKELLUNGE:
                return MUSKIE;
            case CAVE_OCTOPUS:
                return OCTOPUS;
            case BLIND_CAVE_EEL:
                return PIKE;
            case OLM:
                return STEADY;
            case GLOWFIN:
                return PANFISH;
            case MAGMA_MINNOW:
                return PANFISH;
            case CINDER_CARP:
                return HEAVY;
            case BLAZE_EEL:
                return PIKE;
            case OBSIDIAN_RAY:
                return STINGRAY;
            case GHAST_GAR:
                return GAR;
            case MOLTEN_LEVIATHAN:
                return GIANT_STINGRAY;
            case LEECH_LAMPREY:
                return PIRANHA;
            case CLOTFISH:
                return HEAVY;
            case VEIN_WORM:
                return PANFISH;
            case HEARTFISH:
                return STEADY;
            case VISCERAL_ANGLER:
                return WELS;
            default:
                return TINY;
        }
    }
}
