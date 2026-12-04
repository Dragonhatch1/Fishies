package com.xyrth.fishies;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Settings from config/fishies.cfg. */
public class Config {

    private static final String CATEGORY_SPAWNING = "spawning";

    /**
     * How many Fishies creatures can exist around each player (same scale as vanilla's caps: squid 5, animals 10).
     */
    public static int spawnCap = 10;

    /** Spawn weights. Higher means more common; 0 turns that creature's natural spawning off. */
    public static int salmonWeight = 10;
    public static int troutWeight = 10;
    public static int catfishWeight = 6;
    public static int crawfishWeight = 8;

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        spawnCap = configuration.getInt(
            "spawnCap",
            CATEGORY_SPAWNING,
            spawnCap,
            0,
            100,
            "How many Fishies creatures can exist around each player. Vanilla allows 5 squid and 10 land animals.");
        salmonWeight = weight(configuration, "salmonWeight", salmonWeight, "Salmon");
        troutWeight = weight(configuration, "troutWeight", troutWeight, "Trout");
        catfishWeight = weight(configuration, "catfishWeight", catfishWeight, "Catfish");
        crawfishWeight = weight(configuration, "crawfishWeight", crawfishWeight, "Crawfish");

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
