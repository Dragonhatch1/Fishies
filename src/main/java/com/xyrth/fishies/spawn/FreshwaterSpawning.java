package com.xyrth.fishies.spawn;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.world.WorldEvent;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.entity.EntityArapaima;
import com.xyrth.fishies.entity.EntityBluegill;
import com.xyrth.fishies.entity.EntityCarp;
import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntityLargemouthBass;
import com.xyrth.fishies.entity.EntityNorthernPike;
import com.xyrth.fishies.entity.EntityPeacockBass;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntityTrout;
import com.xyrth.fishies.entity.EntityWalleye;
import com.xyrth.fishies.entity.EntityYellowPerch;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Natural spawning for Fishies creatures.
 *
 * <p>
 * Fishies has two spawn categories, each with its own cap, so neither competes with squid for vanilla's 5 water-mob
 * slots or with each other:
 * <ul>
 * <li><b>Rivers</b> ({@link #FRESHWATER}): river and swamp biomes.</li>
 * <li><b>Lakes</b> ({@link #LAKE}): open-sky water in other land biomes (see {@link FreshwaterHabitat}).</li>
 * </ul>
 * Vanilla biomes only keep spawn lists for the four vanilla categories, so these lists are built on the spot from
 * Forge's biome dictionary. That covers biomes from other mods as well.
 *
 * <p>
 * Rivers: salmon and trout in any river; catfish and crawfish in non-snowy rivers and swamps.
 * <p>
 * Lakes, by climate (small ponds only get the fish marked "pond"):
 * <ul>
 * <li>Cold: yellow perch (pond), walleye, northern pike, trout</li>
 * <li>Temperate: bluegill (pond), yellow perch (pond), crawfish (pond), largemouth bass, carp, catfish</li>
 * <li>Warm: bluegill (pond), crawfish (pond), peacock bass, catfish; plus the rare arapaima in jungle lakes at least 3
 * blocks deep (about 1 in 20 spawns there)</li>
 * </ul>
 */
public class FreshwaterSpawning {

    public static EnumCreatureType FRESHWATER;
    public static EnumCreatureType LAKE;

    /** About 1 in this many spawns in a deep jungle lake is an arapaima. Fixed on purpose: not in the config. */
    private static final int ARAPAIMA_ONE_IN = 20;
    /** The arapaima needs water at least this deep. */
    private static final int ARAPAIMA_MIN_DEPTH = 3;

    public static void createSpawnCategories() {
        // Same settings as vanilla's water creatures (peaceful, spawns all the time, in water), each with its own cap.
        // The class argument isn't used for counting: each creature decides which cap it counts against from the
        // habitat it spawned in (see FreshwaterHabitat.countsAs).
        FRESHWATER = EnumHelper
            .addCreatureType("FISHIES_FRESHWATER", IFreshwaterLife.class, Config.spawnCap, Material.water, true, false);
        LAKE = EnumHelper
            .addCreatureType("FISHIES_LAKE", IFreshwaterLife.class, Config.lakeSpawnCap, Material.water, true, false);
    }

    @SubscribeEvent
    public void onPotentialSpawns(WorldEvent.PotentialSpawns event) {
        if (event.type == null) {
            return;
        }
        if (event.type == FRESHWATER) {
            addRiverSpawns(event);
        } else if (event.type == LAKE) {
            addLakeSpawns(event);
        }
    }

    // ---------------------------------------------------------------- rivers

    private static void addRiverSpawns(WorldEvent.PotentialSpawns event) {
        BiomeGenBase biome = event.world.getBiomeGenForCoords(event.x, event.z);
        if (biome == null) {
            return;
        }

        boolean river = BiomeDictionary.isBiomeOfType(biome, Type.RIVER);
        boolean swamp = BiomeDictionary.isBiomeOfType(biome, Type.SWAMP);
        boolean snowy = BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
        boolean warmFreshwater = (river && !snowy) || swamp;

        if (river) {
            add(event.list, EntitySalmon.class, Config.salmonWeight, 2, 4);
            add(event.list, EntityTrout.class, Config.troutWeight, 2, 4);
        }
        if (warmFreshwater) {
            add(event.list, EntityCatfish.class, Config.catfishWeight, 1, 2);
            add(event.list, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
        }
    }

    // ---------------------------------------------------------------- lakes

    private static void addLakeSpawns(WorldEvent.PotentialSpawns event) {
        FreshwaterHabitat.Lake lake = FreshwaterHabitat.surveyLake(event.world, event.x, event.y, event.z);
        if (lake == null) {
            return;
        }

        List<BiomeGenBase.SpawnListEntry> list = event.list;
        switch (lake.climate) {
            case COLD:
                add(list, EntityYellowPerch.class, Config.yellowPerchWeight, 2, 4);
                if (!lake.pond) {
                    add(list, EntityWalleye.class, Config.walleyeWeight, 1, 3);
                    add(list, EntityNorthernPike.class, Config.northernPikeWeight, 1, 1);
                    add(list, EntityTrout.class, Config.troutWeight, 2, 4);
                }
                break;

            case TEMPERATE:
                add(list, EntityBluegill.class, Config.bluegillWeight, 3, 5);
                add(list, EntityYellowPerch.class, Config.yellowPerchWeight, 2, 4);
                add(list, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
                if (!lake.pond) {
                    add(list, EntityLargemouthBass.class, Config.largemouthBassWeight, 1, 3);
                    add(list, EntityCarp.class, Config.carpWeight, 1, 2);
                    add(list, EntityCatfish.class, Config.catfishWeight, 1, 2);
                }
                break;

            case WARM:
                add(list, EntityBluegill.class, Config.bluegillWeight, 3, 5);
                add(list, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
                if (!lake.pond) {
                    add(list, EntityPeacockBass.class, Config.peacockBassWeight, 1, 3);
                    add(list, EntityCatfish.class, Config.catfishWeight, 1, 2);

                    if (lake.jungle && lake.depth >= ARAPAIMA_MIN_DEPTH) {
                        // Weighted so it's about 1 in ARAPAIMA_ONE_IN of the spawns here, whatever the other weights.
                        int total = 0;
                        for (BiomeGenBase.SpawnListEntry entry : list) {
                            total += entry.itemWeight;
                        }
                        int weight = Math.max(1, Math.round(total / (float) (ARAPAIMA_ONE_IN - 1)));
                        add(list, EntityArapaima.class, weight, 1, 1);
                    }
                }
                break;
        }
    }

    private static void add(List<BiomeGenBase.SpawnListEntry> list, Class<? extends EntityLiving> entityClass,
        int weight, int min, int max) {
        if (weight > 0) {
            list.add(new BiomeGenBase.SpawnListEntry(entityClass, weight, min, max));
        }
    }
}
