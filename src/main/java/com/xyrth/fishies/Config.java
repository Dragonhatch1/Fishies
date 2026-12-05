package com.xyrth.fishies;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Settings from config/fishies.cfg. */
public class Config {

    private static final String CATEGORY_SPAWNING = "spawning";

    /**
     * How many Fishies creatures can exist around each player (same scale as vanilla's caps: squid 5, animals 10).
     */
    public static int spawnCap = 20;

    /** Same as spawnCap, but for lakes and ponds, which have their own separate cap. */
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

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        spawnCap = configuration.getInt(
            "spawnCap",
            CATEGORY_SPAWNING,
            spawnCap,
            0,
            100,
            "How many Fishies river creatures can exist around each player. Vanilla allows 5 squid and 10 land animals.");
        lakeSpawnCap = configuration.getInt(
            "lakeSpawnCap",
            CATEGORY_SPAWNING,
            lakeSpawnCap,
            0,
            100,
            "How many Fishies lake and pond creatures can exist around each player. Separate from spawnCap.");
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
