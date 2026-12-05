package com.xyrth.fishies;

import net.minecraftforge.common.MinecraftForge;

import com.xyrth.fishies.item.ItemFishiesSpawnEgg;
import com.xyrth.fishies.spawn.FreshwaterSpawning;
import com.xyrth.fishies.spawn.RiverTopUpSpawner;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

/** Server-side proxy, and the setup shared by both sides. */
public class CommonProxy {

    public static ItemFishiesSpawnEgg spawnEgg;

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());

        // Each creature is registered under the name "fishies.<Name>", e.g. /summon fishies.Catfish
        int id = 0;
        for (FishiesSpecies species : FishiesSpecies.values()) {
            EntityRegistry
                .registerModEntity(species.entityClass, species.entityName, id++, Fishies.instance, 64, 3, true);
        }

        spawnEgg = new ItemFishiesSpawnEgg();
        GameRegistry.registerItem(spawnEgg, "spawn_egg");

        FreshwaterSpawning.createSpawnCategories();
        MinecraftForge.EVENT_BUS.register(new FreshwaterSpawning());
        FMLCommonHandler.instance()
            .bus()
            .register(new RiverTopUpSpawner());

        Fishies.LOG.info("Fishies " + Tags.VERSION + " loaded");
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}
}
