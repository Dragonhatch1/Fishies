package com.xyrth.fishies;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Settings from config/fishies.cfg. */
public class Config {

    /** Stocking: how often, how many fish per chunk and per world in each kind of water, and the shiny chance. */
    private static final String CATEGORY_LIMITS = "spawninglimits";
    /** How common each creature is. */
    private static final String CATEGORY_WEIGHTS = "spawnweights";
    private static final String CATEGORY_FISHING = "fishing";
    private static final String CATEGORY_LOG = "fishinglog";
    public static final String CATEGORY_DECORATIONS = "decorations";
    /** Client screen overlays: the Tourney Tracker (on/off, size, where). */
    public static final String CATEGORY_HUD = "hud";

    /** The loaded config file, kept so the in-game Mod Options screen can edit it. */
    public static Configuration configuration;

    /** One river decoration's settings: on/off and population (how many of every 64 suitable spots get one). */
    public static final class Decor {

        public final String key;
        public final String comment;
        public boolean enabled = true;
        public int population;

        Decor(String key, int population, String comment) {
            this.key = key;
            this.population = population;
            this.comment = comment;
        }
    }

    // Shoreline plants: 1-deep fresh water within 2 blocks of a bank, by climate
    public static final Decor REEDS = new Decor("reeds", 40, "Cattails. Temperate shores.");
    public static final Decor BULRUSHES = new Decor("bulrushes", 24, "Bulrushes. Temperate shores.");
    public static final Decor SEDGE = new Decor("sedge", 32, "Sedge grass. Cold and temperate shores.");
    public static final Decor PICKERELWEED = new Decor(
        "pickerelweed",
        16,
        "Pickerelweed (purple flower spikes). Temperate and tropical shores.");
    public static final Decor HORSETAILS = new Decor("horsetails", 32, "Horsetails. Cold shores.");
    public static final Decor PAPYRUS = new Decor("papyrus", 32, "Papyrus. Tropical shores.");
    // Underwater plants
    public static final Decor EELGRASS = new Decor("eelgrass", 24, "Eelgrass. 2-4 deep fresh water.");
    public static final Decor PONDWEED = new Decor(
        "pondweed",
        20,
        "Pondweed. 2-4 deep fresh water in lakes and ponds (not rivers).");
    public static final Decor ALGAE = new Decor("algae", 32, "Algae tufts. 2+ deep water anywhere, oceans included.");
    // On the bottom
    public static final Decor PEBBLES = new Decor(
        "pebbles",
        16,
        "River pebbles on underwater dirt, sand, gravel and clay.");
    public static final Decor STONE_ALGAE = new Decor("stoneAlgae", 40, "Green algae patches on underwater stone.");
    public static final Decor DRIFTWOOD = new Decor("driftwood", 2, "Sunken driftwood on the bottom of water 2+ deep.");
    public static final Decor MEDIUM_ROCKS = new Decor(
        "mediumRocks",
        6,
        "Medium rocks (about 1/3 block) on underwater dirt, sand, gravel and clay.");

    public static final Decor[] DECORATIONS = { REEDS, BULRUSHES, SEDGE, PICKERELWEED, HORSETAILS, PAPYRUS, EELGRASS,
        PONDWEED, ALGAE, PEBBLES, STONE_ALGAE, DRIFTWOOD, MEDIUM_ROCKS };

    /** The master switch: false turns every river decoration off, whatever their own settings say. */
    public static boolean decorationsEnabled = true;

    /** Config key of the master switch; the Mod Options screen keeps it at the top and greys the rest when it's off. */
    public static final String DECORATIONS_MASTER_KEY = "allDecorations";

    /** With an Angelica shader pack on, let the pack wave the decorations like grass. */
    public static boolean decorationShaderSway = true;

    /** Fishing Log and catch messages: inches and pounds (true) or centimetres and kilograms (false). Client side. */
    public static boolean imperialUnits = true;

    /** Show the big on-screen announcement when anyone sets a new Server Biggest or Smallest. Client side. */
    public static boolean serverBestNotice = true;

    /**
     * Fishies fishing: fishing rods catch the real fish swimming near the bobber instead of vanilla's random catches.
     * When on, it replaces vanilla fishing everywhere.
     */
    public static boolean fishiesFishing = true;

    /**
     * Tension fishing: right-clicking a bite sets the hook and starts a fight (hold right-click to reel, keep the line
     * in the sweet spot). false: the simple catch, where right-clicking the bite lands the fish straight away.
     */
    public static boolean tensionFishing = true;

    /** How often (seconds) the stockers top up rivers, lakes, caves, lava and blood pools near players. */
    public static int stockingInterval = 5;
    /** Rivers: how many Fishies creatures the top-up spawner keeps in each river chunk near players. */
    public static int riverFishPerChunk = 10;

    /** Rivers: the top-up spawner stops adding fish while this many river creatures are loaded in a world. */
    public static int riverFishLimit = 200;

    /** Lakes: fish kept in each lake chunk near players (see LakeCaveStocker). */
    public static int lakeFishPerChunk = 6;
    /** Small ponds (under 40 surface blocks): at most this many fish per chunk. */
    public static int pondFishPerChunk = 2;
    /** Lakes: the stocker stops adding fish while this many lake creatures are loaded in a world. */
    public static int lakeFishLimit = 200;
    /** Cave pools: fish kept in each chunk with cave water near players. */
    public static int caveFishPerChunk = 4;
    /** Caves: the stocker stops adding fish while this many cave creatures are loaded in a world. */
    public static int caveFishLimit = 120;
    /** Lava: how many lava creatures to keep in each lava chunk near players (like riverFishPerChunk). */
    public static int lavaFishPerChunk = 4;
    /** Lava: the lava spawner stops adding fish while this many lava creatures are loaded in a world. */
    public static int lavaFishLimit = 200;
    /** Blood pools: how many blood creatures to keep in each blood chunk near players (like riverFishPerChunk). */
    public static int bloodFishPerChunk = 4;
    /** Blood pools: the stocker stops adding fish while this many blood creatures are loaded in a world. */
    public static int bloodFishLimit = 100;
    /** Client: the faint amber tint and corner icon while the sunglasses are worn. */
    public static boolean sunglassesOverlay = true;
    /** Client: the standings box at the top right while you're in a Fishing Tourney. */
    public static boolean tourneyHud = true;
    /** Tourney Tracker size, percent (50-200). Set by scrolling over it on the drag screen (Mod Options > hud). */
    public static int tourneyHudScale = 115;
    /**
     * Tourney Tracker position, as a fraction of the room left on screen (0 = left/top edge, 1 = right/bottom edge), so
     * it stays in the same place when the window or GUI scale changes. Set by dragging it (Mod Options > hud).
     */
    public static double tourneyHudX = 1.0D, tourneyHudY = 0.0D;

    /** Spawn weights. Higher means more common; 0 turns that creature's natural spawning off. */
    public static int salmonWeight = 10;
    public static int troutWeight = 10;
    public static int catfishWeight = 6;
    public static int crawfishWeight = 8;
    public static int largemouthBassWeight = 8;
    public static int bluegillWeight = 10;
    public static int yellowPerchWeight = 10;
    public static int carpWeight = 6;
    public static int northernPikeWeight = 5;
    public static int walleyeWeight = 8;
    public static int peacockBassWeight = 10;
    public static int americanShadWeight = 8;
    public static int freshwaterDrumWeight = 6;
    public static int mittenCrabWeight = 8;
    public static int giantRiverPrawnWeight = 6;
    public static int signalCrayfishWeight = 8;
    public static int glassShrimpWeight = 8;
    public static int archerfishWeight = 8;
    public static int mbuPufferfishWeight = 4;
    public static int blackPiranhaWeight = 6;
    public static int freshwaterJellyfishWeight = 6;
    public static int balaSharkWeight = 8;
    public static int motoroStingrayWeight = 6;
    public static int arcticGraylingWeight = 8;
    public static int bullTroutWeight = 6;
    public static int slimySculpinWeight = 8;
    public static int lakeTroutWeight = 6;
    public static int lakeWhitefishWeight = 8;
    public static int burbotWeight = 5;
    public static int rainbowSmeltWeight = 10;
    public static int smallmouthBassWeight = 8;
    public static int barbelWeight = 6;
    public static int chubWeight = 8;
    public static int shortheadRedhorseWeight = 6;
    public static int blackCrappieWeight = 8;
    public static int pumpkinseedWeight = 10;
    public static int tenchWeight = 6;
    public static int blindCavefishWeight = 10;
    public static int caveCrayfishWeight = 8;
    public static int ozarkCavefishWeight = 5;
    public static int glowfinWeight = 5;
    public static int magmaMinnowWeight = 10;
    public static int cinderCarpWeight = 6;
    public static int blazeEelWeight = 5;
    public static int obsidianRayWeight = 4;
    public static int clotfishWeight = 10;
    public static int leechLampreyWeight = 6;
    public static int veinWormWeight = 6;

    /** 1 in this many fish spawn as a shiny (0 = never). */
    public static int shinyChance = 1024;

    /** Extra items (registry names) a tacklebox accepts, besides rods and bait. */
    public static String[] tackleboxExtraItems = new String[0];

    /**
     * Decorations tab order: the master switch, shader sway, then each decoration's on/off and population.
     * (The Mod Options screen greys out everything but the master while it's off.)
     */
    private static void decorationOrder() {
        List<String> order = new ArrayList<String>();
        order.add(DECORATIONS_MASTER_KEY);
        order.add("shaderSway");
        for (Decor decor : DECORATIONS) {
            order.add(decor.key + "Enabled");
            order.add(decor.key + "Population");
        }
        configuration.setCategoryPropertyOrder(CATEGORY_DECORATIONS, order);
    }

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);
        load();
    }

    /** Reads every setting from the loaded config (again after it's edited in game) and saves any changes. */
    public static void load() {
        configuration.setCategoryComment(
            CATEGORY_DECORATIONS,
            "River plants and objects drawn on your screen only (nothing is added to the world). Population: out of "
                + "every 64 suitable spots, how many get one (0 = none, 64 = all).");
        decorationsEnabled = configuration.getBoolean(
            DECORATIONS_MASTER_KEY,
            CATEGORY_DECORATIONS,
            decorationsEnabled,
            "Turns every river decoration on or off at once. When off, the settings below are kept but ignored.");
        for (Decor decor : DECORATIONS) {
            decor.enabled = configuration
                .getBoolean(decor.key + "Enabled", CATEGORY_DECORATIONS, decor.enabled, decor.comment);
            decor.population = configuration.getInt(
                decor.key + "Population",
                CATEGORY_DECORATIONS,
                decor.population,
                0,
                64,
                decor.comment + " Spots out of 64.");
        }
        decorationShaderSway = configuration.getBoolean(
            "shaderSway",
            CATEGORY_DECORATIONS,
            decorationShaderSway,
            "With Angelica and a shader pack on, let the pack wave the plants like grass. (Without shaders they are "
                + "still.)");
        decorationOrder();

        configuration.setCategoryComment(
            CATEGORY_FISHING,
            "Fishing rods, the line fight, the Polarized Sunglasses and the Tacklebox.");
        fishiesFishing = configuration.getBoolean(
            "fishiesFishing",
            CATEGORY_FISHING,
            fishiesFishing,
            "true: fishing rods catch the real Fishies fish swimming near the bobber (they swim over, nibble and bite; "
                + "right-click when the bobber is pulled under). Replaces vanilla fishing everywhere, so no junk or "
                + "treasure; killed fish drop vanilla raw fish. false: vanilla fishing, and killed fish drop their own "
                + "species item.");
        sunglassesOverlay = configuration.getBoolean(
            "sunglassesOverlay",
            CATEGORY_FISHING,
            sunglassesOverlay,
            "Client: while wearing the Polarized Sunglasses, tint the screen faintly amber and show them in the top "
                + "right corner.");
        tensionFishing = configuration.getBoolean(
            "tensionFishing",
            CATEGORY_FISHING,
            tensionFishing,
            "true: right-clicking a bite sets the hook and starts a fight. Hold right-click to reel in, keep the line "
                + "tension in the green, don't let it sit in the red (the line snaps) or go slack (the fish throws "
                + "the hook). false: right-clicking the bite lands the fish straight away. (Needs fishiesFishing.)");
        Property extra = configuration.get(
            CATEGORY_FISHING,
            "tackleboxExtraItems",
            tackleboxExtraItems,
            "Extra items a Tacklebox will hold, as registry names (modid:name), besides fishing rods and bait.");
        extra.setShowInGui(false);
        tackleboxExtraItems = extra.getStringList();
        configuration.setCategoryPropertyOrder(
            CATEGORY_FISHING,
            new ArrayList<String>(
                java.util.Arrays
                    .asList("fishiesFishing", "sunglassesOverlay", "tensionFishing", "tackleboxExtraItems")));

        configuration
            .setCategoryComment(CATEGORY_LOG, "Client: how the Fishing Log and catch messages show your fish.");
        imperialUnits = configuration.getBoolean(
            "imperialUnits",
            CATEGORY_LOG,
            imperialUnits,
            "Client: show fish lengths and weights in the Fishing Log and catch messages in inches and pounds (true) "
                + "or centimetres and kilograms (false).");
        serverBestNotice = configuration.getBoolean(
            "serverBestNotice",
            CATEGORY_LOG,
            serverBestNotice,
            "Client: show the big on-screen announcement when anyone on the server sets a new Server Biggest or Server Smallest. "
                + "The chat line is always shown.");

        configuration.setCategoryComment(
            CATEGORY_HUD,
            "Client: things drawn over your game screen. Move the Tourney Tracker by dragging it: Mod Options > Fishies > "
                + "hud > Move Tourney Tracker.");
        tourneyHud = configuration.getBoolean(
            "tourneyHud",
            CATEGORY_HUD,
            tourneyHud,
            "Client: while you're in a Fishing Tourney, show the Tourney Tracker (its standings) on screen.");
        Property scale = configuration.get(
            CATEGORY_HUD,
            "tourneyHudScale",
            tourneyHudScale,
            "Client: Tourney Tracker size, in percent (50-200). Easier to set by scrolling over it on the Move Tourney "
                + "Tracker screen.",
            50,
            200);
        scale.setShowInGui(false);
        tourneyHudScale = Math.max(50, Math.min(200, scale.getInt(tourneyHudScale)));
        tourneyHudX = hudFraction("tourneyHudX", tourneyHudX, "left (0) to right (1)");
        tourneyHudY = hudFraction("tourneyHudY", tourneyHudY, "top (0) to bottom (1)");
        configuration.setCategoryPropertyOrder(
            CATEGORY_HUD,
            new ArrayList<String>(
                java.util.Arrays.asList("tourneyHud", "tourneyHudScale", "tourneyHudX", "tourneyHudY")));

        configuration.setCategoryComment(
            CATEGORY_LIMITS,
            "How often the water near players is topped up with fish, how many fish each kind of water holds (per "
                + "chunk and per world), and how rare shinies are.");
        stockingInterval = configuration.getInt(
            "stockingInterval",
            CATEGORY_LIMITS,
            stockingInterval,
            1,
            60,
            "How often, in seconds, Fishies tops up the water near players (rivers, lakes, caves, lava and blood pools). "
                + "Higher is lighter on the server, but empty water refills more slowly.");
        bloodFishLimit = configuration.getInt(
            "bloodFishLimit",
            CATEGORY_LIMITS,
            bloodFishLimit,
            0,
            10000,
            "Nether blood pools: stop adding blood fish while this many are loaded in a world (a safety limit for busy "
                + "servers).");
        bloodFishPerChunk = configuration.getInt(
            "bloodFishPerChunk",
            CATEGORY_LIMITS,
            bloodFishPerChunk,
            0,
            32,
            "Nether blood pools (Biomes O' Plenty): how many Fishies creatures to keep in each blood chunk (16x16) near "
                + "players, the same way rivers are stocked. 0 turns blood spawning off.");
        caveFishLimit = configuration.getInt(
            "caveFishLimit",
            CATEGORY_LIMITS,
            caveFishLimit,
            0,
            10000,
            "Caves: stop adding cave fish while this many are loaded in a world (a safety limit for busy servers).");
        caveFishPerChunk = configuration.getInt(
            "caveFishPerChunk",
            CATEGORY_LIMITS,
            caveFishPerChunk,
            0,
            32,
            "Caves: how many Fishies creatures to keep in each chunk with cave water near players (within 32 blocks above "
                + "or below them). Cave water is a pool of at least 20 water blocks with no sky light at its surface "
                + "(about 15 blocks from any opening). 0 turns cave spawning off.");
        lakeFishLimit = configuration.getInt(
            "lakeFishLimit",
            CATEGORY_LIMITS,
            lakeFishLimit,
            0,
            10000,
            "Lakes: stop adding lake fish while this many are loaded in a world (a safety limit for busy servers).");
        lakeFishPerChunk = configuration.getInt(
            "lakeFishPerChunk",
            CATEGORY_LIMITS,
            lakeFishPerChunk,
            0,
            32,
            "Lakes: how many Fishies creatures to keep in each lake chunk (16x16) near players. 0 turns lake spawning off.");
        lavaFishLimit = configuration.getInt(
            "lavaFishLimit",
            CATEGORY_LIMITS,
            lavaFishLimit,
            0,
            10000,
            "Nether lava: stop adding lava fish while this many are loaded in a world (a safety limit for busy servers).");
        lavaFishPerChunk = configuration.getInt(
            "lavaFishPerChunk",
            CATEGORY_LIMITS,
            lavaFishPerChunk,
            0,
            32,
            "Nether lava: how many Fishies creatures to keep in each lava chunk (16x16) near players, the same way rivers "
                + "are stocked. Lava and blood fish spawn between y 10 and 70. 0 turns lava spawning off.");
        pondFishPerChunk = configuration.getInt(
            "pondFishPerChunk",
            CATEGORY_LIMITS,
            pondFishPerChunk,
            0,
            32,
            "Ponds (lakes with under 40 surface blocks): at most this many Fishies creatures per chunk.");
        riverFishLimit = configuration.getInt(
            "riverFishLimit",
            CATEGORY_LIMITS,
            riverFishLimit,
            0,
            10000,
            "Rivers: stop adding river fish while this many are loaded in a world (a safety limit for busy servers).");
        riverFishPerChunk = configuration.getInt(
            "riverFishPerChunk",
            CATEGORY_LIMITS,
            riverFishPerChunk,
            0,
            32,
            "Rivers: how many Fishies creatures to keep in each river chunk (16x16) near players. 0 turns river spawning off.");
        shinyChance = configuration.getInt(
            "shinyChance",
            CATEGORY_LIMITS,
            shinyChance,
            0,
            1000000,
            "1 in this many fish spawn as a shiny: the same fish in alternate colours, with a few sparkles. Shinies "
                + "are noted in the Fishing Log. 0 turns them off.");
        configuration.setCategoryPropertyOrder(
            CATEGORY_LIMITS,
            new ArrayList<String>(
                java.util.Arrays.asList(
                    "stockingInterval",
                    "bloodFishLimit",
                    "bloodFishPerChunk",
                    "caveFishLimit",
                    "caveFishPerChunk",
                    "lakeFishLimit",
                    "lakeFishPerChunk",
                    "lavaFishLimit",
                    "lavaFishPerChunk",
                    "pondFishPerChunk",
                    "riverFishLimit",
                    "riverFishPerChunk",
                    "shinyChance")));

        configuration.setCategoryComment(
            CATEGORY_WEIGHTS,
            "How common each Fishies creature is compared with the others that share its habitat. 0 turns that "
                + "creature's natural spawning off.");
        salmonWeight = weight(configuration, "salmonWeight", salmonWeight, "Salmon");
        troutWeight = weight(configuration, "troutWeight", troutWeight, "Trout");
        catfishWeight = weight(configuration, "catfishWeight", catfishWeight, "Catfish");
        crawfishWeight = weight(configuration, "crawfishWeight", crawfishWeight, "Crawfish");
        largemouthBassWeight = weight(configuration, "largemouthBassWeight", largemouthBassWeight, "Largemouth Bass");
        bluegillWeight = weight(configuration, "bluegillWeight", bluegillWeight, "Bluegill");
        yellowPerchWeight = weight(configuration, "yellowPerchWeight", yellowPerchWeight, "Yellow Perch");
        carpWeight = weight(configuration, "carpWeight", carpWeight, "Carp");
        northernPikeWeight = weight(configuration, "northernPikeWeight", northernPikeWeight, "Northern Pike");
        walleyeWeight = weight(configuration, "walleyeWeight", walleyeWeight, "Walleye");
        peacockBassWeight = weight(configuration, "peacockBassWeight", peacockBassWeight, "Peacock Bass");
        americanShadWeight = weight(configuration, "americanShadWeight", americanShadWeight, "American Shad");
        freshwaterDrumWeight = weight(configuration, "freshwaterDrumWeight", freshwaterDrumWeight, "Freshwater Drum");
        mittenCrabWeight = weight(configuration, "mittenCrabWeight", mittenCrabWeight, "Chinese Mitten Crab");
        giantRiverPrawnWeight = weight(
            configuration,
            "giantRiverPrawnWeight",
            giantRiverPrawnWeight,
            "Giant River Prawn");
        signalCrayfishWeight = weight(configuration, "signalCrayfishWeight", signalCrayfishWeight, "Signal Crayfish");
        glassShrimpWeight = weight(configuration, "glassShrimpWeight", glassShrimpWeight, "Glass Shrimp");
        archerfishWeight = weight(configuration, "archerfishWeight", archerfishWeight, "Archerfish");
        mbuPufferfishWeight = weight(configuration, "mbuPufferfishWeight", mbuPufferfishWeight, "Mbu Pufferfish");
        blackPiranhaWeight = weight(configuration, "blackPiranhaWeight", blackPiranhaWeight, "Black Piranha");
        freshwaterJellyfishWeight = weight(
            configuration,
            "freshwaterJellyfishWeight",
            freshwaterJellyfishWeight,
            "Freshwater Jellyfish");
        balaSharkWeight = weight(configuration, "balaSharkWeight", balaSharkWeight, "Bala Shark");
        motoroStingrayWeight = weight(configuration, "motoroStingrayWeight", motoroStingrayWeight, "Motoro Stingray");
        arcticGraylingWeight = weight(configuration, "arcticGraylingWeight", arcticGraylingWeight, "Arctic Grayling");
        bullTroutWeight = weight(configuration, "bullTroutWeight", bullTroutWeight, "Bull Trout");
        slimySculpinWeight = weight(configuration, "slimySculpinWeight", slimySculpinWeight, "Slimy Sculpin");
        lakeTroutWeight = weight(configuration, "lakeTroutWeight", lakeTroutWeight, "Lake Trout");
        lakeWhitefishWeight = weight(configuration, "lakeWhitefishWeight", lakeWhitefishWeight, "Lake Whitefish");
        burbotWeight = weight(configuration, "burbotWeight", burbotWeight, "Burbot");
        rainbowSmeltWeight = weight(configuration, "rainbowSmeltWeight", rainbowSmeltWeight, "Rainbow Smelt");
        smallmouthBassWeight = weight(configuration, "smallmouthBassWeight", smallmouthBassWeight, "Smallmouth Bass");
        barbelWeight = weight(configuration, "barbelWeight", barbelWeight, "Barbel");
        chubWeight = weight(configuration, "chubWeight", chubWeight, "Chub");
        shortheadRedhorseWeight = weight(
            configuration,
            "shortheadRedhorseWeight",
            shortheadRedhorseWeight,
            "Shorthead Redhorse");
        blackCrappieWeight = weight(configuration, "blackCrappieWeight", blackCrappieWeight, "Black Crappie");
        pumpkinseedWeight = weight(configuration, "pumpkinseedWeight", pumpkinseedWeight, "Pumpkinseed");
        tenchWeight = weight(configuration, "tenchWeight", tenchWeight, "Tench");
        blindCavefishWeight = weight(configuration, "blindCavefishWeight", blindCavefishWeight, "Blind Cavefish");
        caveCrayfishWeight = weight(configuration, "caveCrayfishWeight", caveCrayfishWeight, "Cave Crayfish");
        ozarkCavefishWeight = weight(configuration, "ozarkCavefishWeight", ozarkCavefishWeight, "Ozark Cavefish");
        glowfinWeight = weight(configuration, "glowfinWeight", glowfinWeight, "Glowfin");
        magmaMinnowWeight = weight(configuration, "magmaMinnowWeight", magmaMinnowWeight, "Magma Minnows");
        cinderCarpWeight = weight(configuration, "cinderCarpWeight", cinderCarpWeight, "Cinder Carp");
        blazeEelWeight = weight(configuration, "blazeEelWeight", blazeEelWeight, "Blaze Eels");
        obsidianRayWeight = weight(configuration, "obsidianRayWeight", obsidianRayWeight, "Obsidian Rays");
        clotfishWeight = weight(configuration, "clotfishWeight", clotfishWeight, "Clotfish");
        leechLampreyWeight = weight(configuration, "leechLampreyWeight", leechLampreyWeight, "Leech Lampreys");
        veinWormWeight = weight(configuration, "veinWormWeight", veinWormWeight, "Vein Worms");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static double hudFraction(String key, double value, String what) {
        Property p = configuration.get(
            CATEGORY_HUD,
            key,
            value,
            "Client: Tourney Tracker position, " + what + ". Easier to set by dragging it in Mod Options.",
            0.0D,
            1.0D);
        return Math.max(0.0D, Math.min(1.0D, p.getDouble(value)));
    }

    /** Saves a new Tourney Tracker position and size (from the drag screen). */
    public static void saveTourneyHud(double x, double y, int scale) {
        configuration.get(CATEGORY_HUD, "tourneyHudX", 1.0D)
            .set(Math.max(0.0D, Math.min(1.0D, x)));
        configuration.get(CATEGORY_HUD, "tourneyHudY", 0.0D)
            .set(Math.max(0.0D, Math.min(1.0D, y)));
        configuration.get(CATEGORY_HUD, "tourneyHudScale", 115)
            .set(Math.max(50, Math.min(200, scale)));
        configuration.save();
        load();
    }

    private static int weight(Configuration configuration, String key, int defaultValue, String name) {
        return configuration.getInt(
            key,
            CATEGORY_WEIGHTS,
            defaultValue,
            0,
            100,
            "How common " + name + " are compared with the other Fishies creatures. 0 turns off natural spawning.");
    }
}
