package com.xyrth.fishies.log;

import static com.xyrth.fishies.item.FishiesFood.AFRICAN_LUNGFISH;
import static com.xyrth.fishies.item.FishiesFood.ALLIGATOR_GAR;
import static com.xyrth.fishies.item.FishiesFood.AMERICAN_SHAD;
import static com.xyrth.fishies.item.FishiesFood.ARAPAIMA;
import static com.xyrth.fishies.item.FishiesFood.ARCHERFISH;
import static com.xyrth.fishies.item.FishiesFood.ARCTIC_CHAR;
import static com.xyrth.fishies.item.FishiesFood.ARCTIC_GRAYLING;
import static com.xyrth.fishies.item.FishiesFood.BALA_SHARK;
import static com.xyrth.fishies.item.FishiesFood.BARBEL;
import static com.xyrth.fishies.item.FishiesFood.BLACK_CRAPPIE;
import static com.xyrth.fishies.item.FishiesFood.BLACK_PIRANHA;
import static com.xyrth.fishies.item.FishiesFood.BLAZE_EEL;
import static com.xyrth.fishies.item.FishiesFood.BLIND_CAVEFISH;
import static com.xyrth.fishies.item.FishiesFood.BLIND_CAVE_EEL;
import static com.xyrth.fishies.item.FishiesFood.BLUEGILL;
import static com.xyrth.fishies.item.FishiesFood.BOWFIN;
import static com.xyrth.fishies.item.FishiesFood.BULL_SHARK;
import static com.xyrth.fishies.item.FishiesFood.BULL_TROUT;
import static com.xyrth.fishies.item.FishiesFood.BURBOT;
import static com.xyrth.fishies.item.FishiesFood.CARP;
import static com.xyrth.fishies.item.FishiesFood.CATFISH;
import static com.xyrth.fishies.item.FishiesFood.CAVE_OCTOPUS;
import static com.xyrth.fishies.item.FishiesFood.CHAIN_PICKEREL;
import static com.xyrth.fishies.item.FishiesFood.CHUB;
import static com.xyrth.fishies.item.FishiesFood.CINDER_CARP;
import static com.xyrth.fishies.item.FishiesFood.CLOTFISH;
import static com.xyrth.fishies.item.FishiesFood.ELECTRIC_EEL;
import static com.xyrth.fishies.item.FishiesFood.FRESHWATER_DRUM;
import static com.xyrth.fishies.item.FishiesFood.GHAST_GAR;
import static com.xyrth.fishies.item.FishiesFood.GIANT_FRESHWATER_STINGRAY;
import static com.xyrth.fishies.item.FishiesFood.GLOWFIN;
import static com.xyrth.fishies.item.FishiesFood.GOLIATH_TIGERFISH;
import static com.xyrth.fishies.item.FishiesFood.GOLOMYANKA;
import static com.xyrth.fishies.item.FishiesFood.HEARTFISH;
import static com.xyrth.fishies.item.FishiesFood.LAKE_STURGEON;
import static com.xyrth.fishies.item.FishiesFood.LAKE_TROUT;
import static com.xyrth.fishies.item.FishiesFood.LAKE_WHITEFISH;
import static com.xyrth.fishies.item.FishiesFood.LARGEMOUTH_BASS;
import static com.xyrth.fishies.item.FishiesFood.LARGETOOTH_SAWFISH;
import static com.xyrth.fishies.item.FishiesFood.LEECH_LAMPREY;
import static com.xyrth.fishies.item.FishiesFood.LENOK;
import static com.xyrth.fishies.item.FishiesFood.MAGMA_MINNOW;
import static com.xyrth.fishies.item.FishiesFood.MARROW_EEL;
import static com.xyrth.fishies.item.FishiesFood.MBU_PUFFERFISH;
import static com.xyrth.fishies.item.FishiesFood.MOLTEN_LEVIATHAN;
import static com.xyrth.fishies.item.FishiesFood.MOTORO_STINGRAY;
import static com.xyrth.fishies.item.FishiesFood.MUSKELLUNGE;
import static com.xyrth.fishies.item.FishiesFood.NORTHERN_PIKE;
import static com.xyrth.fishies.item.FishiesFood.OBSIDIAN_RAY;
import static com.xyrth.fishies.item.FishiesFood.OLM;
import static com.xyrth.fishies.item.FishiesFood.OZARK_CAVEFISH;
import static com.xyrth.fishies.item.FishiesFood.PADDLEFISH;
import static com.xyrth.fishies.item.FishiesFood.PEACOCK_BASS;
import static com.xyrth.fishies.item.FishiesFood.PUMICE_PUFFER;
import static com.xyrth.fishies.item.FishiesFood.PUMPKINSEED;
import static com.xyrth.fishies.item.FishiesFood.RAINBOW_SMELT;
import static com.xyrth.fishies.item.FishiesFood.RED_BELLIED_PACU;
import static com.xyrth.fishies.item.FishiesFood.SALMON;
import static com.xyrth.fishies.item.FishiesFood.SHEEFISH;
import static com.xyrth.fishies.item.FishiesFood.SHORTHEAD_REDHORSE;
import static com.xyrth.fishies.item.FishiesFood.SIBERIAN_STURGEON;
import static com.xyrth.fishies.item.FishiesFood.SLIMY_SCULPIN;
import static com.xyrth.fishies.item.FishiesFood.SMALLMOUTH_BASS;
import static com.xyrth.fishies.item.FishiesFood.TAIMEN;
import static com.xyrth.fishies.item.FishiesFood.TENCH;
import static com.xyrth.fishies.item.FishiesFood.TROUT;
import static com.xyrth.fishies.item.FishiesFood.VEIN_WORM;
import static com.xyrth.fishies.item.FishiesFood.VISCERAL_ANGLER;
import static com.xyrth.fishies.item.FishiesFood.WALLEYE;
import static com.xyrth.fishies.item.FishiesFood.WELS_CATFISH;
import static com.xyrth.fishies.item.FishiesFood.YELLOW_PERCH;
import static com.xyrth.fishies.item.FishiesFood.ZANDER;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.xyrth.fishies.item.FishiesFood;

import cpw.mods.fml.common.Loader;

/**
 * The habitat pages of the Fishing Log, one bookmark each, in bookmark order (top to bottom).
 *
 * <p>
 * A fish can be on more than one page. When adding a fish, add it to every page where it spawns. A new habitat is a
 * new entry here plus its name in the lang file (gui.fishies.log.habitat.&lt;key&gt;). A habitat with no fish yet shows
 * an empty page.
 *
 * <p>
 * Rivers are split by climate the way spawning splits them: cold rivers are cold-climate rivers; temperate rivers are
 * the rest outside the tropics; swamps are swamp biomes of any climate (warm swamps share the tropical river fish);
 * tropical covers warm rivers and warm lakes.
 */
public enum LogHabitat {

    COLD_LAKES("cold_lakes", 0x3D6A80, GOLOMYANKA, LAKE_TROUT, ARCTIC_CHAR, SIBERIAN_STURGEON, LAKE_WHITEFISH, BURBOT,
        RAINBOW_SMELT, TROUT, YELLOW_PERCH, WALLEYE, NORTHERN_PIKE),
    COLD_RIVERS("cold_rivers", 0x4C7FA8, LENOK, ARCTIC_GRAYLING, TAIMEN, BULL_TROUT, SHEEFISH, SLIMY_SCULPIN, SALMON,
        TROUT, LAKE_STURGEON),
    TEMPERATE_LAKES("temperate_lakes", 0x3F7A31, CHAIN_PICKEREL, MUSKELLUNGE, BLACK_CRAPPIE, PUMPKINSEED, TENCH, BOWFIN,
        BLUEGILL, YELLOW_PERCH, LARGEMOUTH_BASS, CARP, CATFISH),
    TEMPERATE_RIVERS("temperate_rivers", 0x2F6F99, ZANDER, PADDLEFISH, SMALLMOUTH_BASS, BARBEL, CHUB,
        SHORTHEAD_REDHORSE, WELS_CATFISH, SALMON, TROUT, CATFISH, AMERICAN_SHAD, FRESHWATER_DRUM, LAKE_STURGEON),
    SWAMPS("swamps", 0x5A6B2E, AFRICAN_LUNGFISH, ELECTRIC_EEL, CATFISH, FRESHWATER_DRUM, ARCHERFISH, MBU_PUFFERFISH,
        BLACK_PIRANHA, BALA_SHARK, MOTORO_STINGRAY, ALLIGATOR_GAR, BULL_SHARK, LARGETOOTH_SAWFISH,
        GIANT_FRESHWATER_STINGRAY),
    /** Cave pools: dark water out of sight of the sky (see FreshwaterHabitat.isCaveWater). */
    CAVES("caves", 0x5A5560, BLIND_CAVEFISH, OZARK_CAVEFISH, GLOWFIN, BLIND_CAVE_EEL, CAVE_OCTOPUS, OLM),
    TROPICAL("tropical", 0xA35A16, GOLIATH_TIGERFISH, RED_BELLIED_PACU, BLUEGILL, CATFISH, PEACOCK_BASS, ARCHERFISH,
        MBU_PUFFERFISH, BLACK_PIRANHA, BALA_SHARK, MOTORO_STINGRAY, ARAPAIMA, ALLIGATOR_GAR, BULL_SHARK,
        LARGETOOTH_SAWFISH, GIANT_FRESHWATER_STINGRAY),
    /** Lava in the Nether. */
    LAVA_LAKES("lava_lakes", 0x8E2A20, PUMICE_PUFFER, MAGMA_MINNOW, CINDER_CARP, BLAZE_EEL, OBSIDIAN_RAY, GHAST_GAR,
        MOLTEN_LEVIATHAN),
    /** Biomes O' Plenty's blood pools in the Nether. Only shown with Biomes O' Plenty installed. */
    BLOOD_POOLS("blood_pools", 0x6E1020, MARROW_EEL, CLOTFISH, LEECH_LAMPREY, VEIN_WORM, HEARTFISH, VISCERAL_ANGLER),
    /** Nothing here yet. Only shown with Galacticraft installed. */
    SPACE("space", 0x2E2A5E);

    /** Lang key part: gui.fishies.log.habitat.&lt;key&gt;. */
    public final String key;
    /** Bookmark and progress bar colour (RGB). */
    public final int color;
    /** The fish on this page, in order. */
    public final List<FishiesFood> fish;

    LogHabitat(String key, int color, FishiesFood... fish) {
        this.key = key;
        this.color = color;
        this.fish = Collections.unmodifiableList(Arrays.asList(fish));
    }

    /**
     * Whether this page is in the log: Blood Pools only with Biomes O' Plenty, Space only with Galacticraft; every
     * other
     * page always.
     */
    public boolean isShown() {
        switch (this) {
            case BLOOD_POOLS:
                return Loader.isModLoaded("BiomesOPlenty");
            case SPACE:
                return Loader.isModLoaded("GalacticraftCore");
            default:
                return true;
        }
    }

    private static List<LogHabitat> shown;

    /** The pages in the log, in order (see {@link #isShown()}). */
    public static List<LogHabitat> shown() {
        if (shown == null) {
            List<LogHabitat> list = new ArrayList<LogHabitat>();
            for (LogHabitat h : values()) {
                if (h.isShown()) {
                    list.add(h);
                }
            }
            shown = Collections.unmodifiableList(list);
        }
        return shown;
    }
}
