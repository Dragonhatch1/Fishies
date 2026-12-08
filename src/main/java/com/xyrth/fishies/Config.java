package com.xyrth.fishies;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Settings from config/fishies.cfg. */
public class Config {

    private static final String CATEGORY_SPAWNING = "spawning";
    private static final String CATEGORY_FISHING = "fishing";
    private static final String CATEGORY_LOG = "fishinglog";

    /** Fishing Log and catch messages: inches and pounds (true) or centimetres and kilograms (false). Client side. */
    public static boolean imperialUnits = true;

    /**
     * Fishies fishing: fishing rods catch the real fish swimming near the bobber instead of vanilla's random catches.
     * When on, it replaces vanilla fishing everywhere.
     */
    public static boolean fishiesFishing = true;

    /** Rivers: how many Fishies creatures the top-up spawner keeps in each river chunk near players. */
    public static int riverFishPerChunk = 10;

    /** Rivers: the top-up spawner stops adding fish while this many river creatures are loaded in a world. */
    public static int riverFishLimit = 200;

    /**
     * Lakes: how many Fishies lake creatures can exist around each player (same scale as vanilla's caps: squid 5,
     * animals 10).
     */
    public static int lakeSpawnCap = 20;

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

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        riverFishPerChunk = configuration.getInt(
            "riverFishPerChunk",
            CATEGORY_SPAWNING,
            riverFishPerChunk,
            0,
            32,
            "Rivers: how many Fishies creatures to keep in each river chunk (16x16) near players. 0 turns river spawning off.");
        riverFishLimit = configuration.getInt(
            "riverFishLimit",
            CATEGORY_SPAWNING,
            riverFishLimit,
            0,
            10000,
            "Rivers: stop adding river fish while this many are loaded in a world (a safety limit for busy servers).");
        lakeSpawnCap = configuration.getInt(
            "lakeSpawnCap",
            CATEGORY_SPAWNING,
            lakeSpawnCap,
            0,
            100,
            "How many Fishies lake and pond creatures can exist around each player.");
        imperialUnits = configuration.getBoolean(
            "imperialUnits",
            CATEGORY_LOG,
            imperialUnits,
            "Client: show fish lengths and weights in the Fishing Log and catch messages in inches and pounds (true) "
                + "or centimetres and kilograms (false).");

        fishiesFishing = configuration.getBoolean(
            "fishiesFishing",
            CATEGORY_FISHING,
            fishiesFishing,
            "true: fishing rods catch the real Fishies fish swimming near the bobber (they swim over, nibble and bite; "
                + "right-click when the bobber is pulled under). Replaces vanilla fishing everywhere, so no junk or "
                + "treasure; killed fish drop vanilla raw fish. false: vanilla fishing, and killed fish drop their own "
                + "species item.");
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
        giantRiverPrawnWeight = weight(configuration, "giantRiverPrawnWeight", giantRiverPrawnWeight, "Giant River Prawn");
        signalCrayfishWeight = weight(configuration, "signalCrayfishWeight", signalCrayfishWeight, "Signal Crayfish");
        glassShrimpWeight = weight(configuration, "glassShrimpWeight", glassShrimpWeight, "Glass Shrimp");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static int weight(Configuration configuration, String key, int defaultValue, String name) {
        return configuration.getInt(
            key,
            CATEGORY_SPAWNING,
            defaultValue,
            0,
            100,
            "How common " + name + " are compared with the other Fishies creatures. 0 turns off natural spawning.");
    }
}
