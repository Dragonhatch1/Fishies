package com.xyrth.fishies.spawn;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntityTrout;

/**
 * Natural spawning for Fishies creatures.
 *
 * <p>
 * Fishies gets its own spawn category with its own cap, so its creatures don't compete with squid for vanilla's 5
 * water-mob slots. Vanilla biomes only keep spawn lists for the four vanilla categories, so the spawn list for this
 * category is built on the spot from Forge's biome dictionary. That also covers biomes from other mods (Biomes O'
 * Plenty and others) that tag their biomes as rivers or swamps.
 *
 * <ul>
 * <li>Salmon, trout: any river biome, including frozen rivers</li>
 * <li>Catfish, crawfish: river biomes that aren't snowy, and swamps</li>
 * </ul>
 */
public class FreshwaterSpawning {

    public static EnumCreatureType FRESHWATER;

    public static void createSpawnCategory() {
        // Same settings as vanilla's water creatures (peaceful, spawns all the time, in water),
        // with Fishies' own cap.
        FRESHWATER = EnumHelper
            .addCreatureType("FISHIES_FRESHWATER", IFreshwaterLife.class, Config.spawnCap, Material.water, true, false);
    }

    @SubscribeEvent
    public void onPotentialSpawns(WorldEvent.PotentialSpawns event) {
        if (FRESHWATER == null || event.type != FRESHWATER) {
            return;
        }

        BiomeGenBase biome = event.world.getBiomeGenForCoords(event.x, event.z);
        if (biome == null) {
            return;
        }

        boolean river = BiomeDictionary.isBiomeOfType(biome, Type.RIVER);
        boolean swamp = BiomeDictionary.isBiomeOfType(biome, Type.SWAMP);
        boolean snowy = BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
        boolean warmFreshwater = (river && !snowy) || swamp;

        if (river) {
            add(event, EntitySalmon.class, Config.salmonWeight, 2, 4);
            add(event, EntityTrout.class, Config.troutWeight, 2, 4);
        }
        if (warmFreshwater) {
            add(event, EntityCatfish.class, Config.catfishWeight, 1, 2);
            add(event, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
        }
    }

    private static void add(WorldEvent.PotentialSpawns event, Class<? extends EntityLiving> entityClass, int weight, int min, int max) {
        if (weight > 0) {
            event.list.add(new BiomeGenBase.SpawnListEntry(entityClass, weight, min, max));
        }
    }
}
