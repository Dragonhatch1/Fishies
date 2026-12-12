package com.xyrth.fishies.spawn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

import com.xyrth.fishies.Config;

import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Keeps rivers stocked with fish, instead of Minecraft's random spawning.
 *
 * <p>
 * Every 2 seconds, in each world, it looks at the chunks between {@link #MIN_DISTANCE} and {@link #MAX_DISTANCE}
 * blocks from each player. Any chunk with river water that has fewer than {@link Config#riverFishPerChunk} river
 * creatures gets a group of river fish spawned straight into its river water (species chosen by
 * {@link FreshwaterSpawning#getRiverSpawns}). So every stretch of river ahead of you fills up evenly, while fish you've
 * left behind despawn as usual and make room.
 *
 * <p>
 * It never loads or generates chunks, never spawns within {@link #MIN_DISTANCE} blocks of a player, does a limited
 * amount of work per run, and stops while {@link Config#riverFishLimit} river creatures are loaded in the world.
 */
public class RiverTopUpSpawner {

    /** Run every this many ticks (2 seconds). */
    private static final int INTERVAL_TICKS = 40;
    /** Never spawn closer than this to a player, so fish don't pop in right next to you. */
    private static final double MIN_DISTANCE = 24.0D;
    /** Only fill chunks within this distance of a player. */
    private static final double MAX_DISTANCE = 64.0D;
    /** At most this many chunks get a new group per run, to spread the work out. */
    private static final int MAX_CHUNKS_PER_RUN = 8;
    /** Random columns tried per chunk when looking for river water. */
    private static final int COLUMN_TRIES = 8;

    private final Random rand = new Random();

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof WorldServer)) {
            return;
        }
        if (Config.riverFishPerChunk <= 0 || event.world.playerEntities.isEmpty()) {
            return;
        }
        if (event.world.getTotalWorldTime() % INTERVAL_TICKS != 0) {
            return;
        }
        // Off with doMobSpawning or spawn-animals, like Minecraft's own spawner.
        if (!FreshwaterSpawning.naturalSpawningAllowed(event.world)) {
            return;
        }

        topUp((WorldServer) event.world);
    }

    private void topUp(WorldServer world) {
        // Count the river creatures loaded in this world, total and per chunk.
        Map<ChunkCoordIntPair, Integer> perChunk = new HashMap<ChunkCoordIntPair, Integer>();
        int total = 0;
        for (Object o : world.loadedEntityList) {
            if (o instanceof IFreshwaterLife && ((IFreshwaterLife) o).getHabitat() == FreshwaterHabitat.RIVER) {
                Entity entity = (Entity) o;
                if (entity.isDead) {
                    continue;
                }
                ChunkCoordIntPair key = new ChunkCoordIntPair(
                    MathHelper.floor_double(entity.posX) >> 4,
                    MathHelper.floor_double(entity.posZ) >> 4);
                Integer count = perChunk.get(key);
                perChunk.put(key, count == null ? 1 : count + 1);
                ++total;
            }
        }
        if (total >= Config.riverFishLimit) {
            return;
        }

        // Candidate chunks: within MAX_DISTANCE of a player, loaded, and not full.
        List<ChunkCoordIntPair> candidates = new ArrayList<ChunkCoordIntPair>();
        Set<ChunkCoordIntPair> seen = new HashSet<ChunkCoordIntPair>();
        int chunkRadius = MathHelper.ceiling_double_int(MAX_DISTANCE / 16.0D);
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            int pcx = MathHelper.floor_double(player.posX) >> 4;
            int pcz = MathHelper.floor_double(player.posZ) >> 4;
            for (int cx = pcx - chunkRadius; cx <= pcx + chunkRadius; ++cx) {
                for (int cz = pcz - chunkRadius; cz <= pcz + chunkRadius; ++cz) {
                    ChunkCoordIntPair key = new ChunkCoordIntPair(cx, cz);
                    if (!seen.add(key) || !world.getChunkProvider()
                        .chunkExists(cx, cz)) {
                        continue;
                    }
                    Integer count = perChunk.get(key);
                    if (count == null || count < Config.riverFishPerChunk) {
                        candidates.add(key);
                    }
                }
            }
        }
        Collections.shuffle(candidates, this.rand);

        int chunksFilled = 0;
        for (ChunkCoordIntPair chunk : candidates) {
            if (chunksFilled >= MAX_CHUNKS_PER_RUN || total >= Config.riverFishLimit) {
                break;
            }
            Integer count = perChunk.get(chunk);
            int room = Config.riverFishPerChunk - (count == null ? 0 : count);
            int spawned = fillChunk(world, chunk, room);
            if (spawned > 0) {
                ++chunksFilled;
                total += spawned;
            }
        }
    }

    /** Tries to spawn one group of river fish in this chunk. Returns how many were spawned. */
    private int fillChunk(World world, ChunkCoordIntPair chunk, int room) {
        int[] spot = findRiverWater(world, chunk);
        if (spot == null) {
            return 0;
        }

        List<BiomeGenBase.SpawnListEntry> species = FreshwaterSpawning.getRiverSpawns(world, spot[0], spot[2]);
        if (species.isEmpty()) {
            return 0;
        }

        BiomeGenBase.SpawnListEntry entry = (BiomeGenBase.SpawnListEntry) WeightedRandom
            .getRandomItem(this.rand, species);
        int groupSize = entry.minGroupCount + this.rand.nextInt(1 + entry.maxGroupCount - entry.minGroupCount);
        groupSize = Math.min(groupSize, room);

        int spawned = 0;
        for (int i = 0; i < groupSize; ++i) {
            // First one at the found spot; the rest at other river water in the same chunk.
            int[] at = i == 0 ? spot : findRiverWater(world, chunk);
            if (at != null && spawnOne(world, entry, at)) {
                ++spawned;
            }
        }
        return spawned;
    }

    /**
     * Picks a random spot one block under the surface of river water in this chunk, at least 2 blocks deep, between y
     * 40 and 64, and between MIN_DISTANCE and MAX_DISTANCE from the nearest player. Returns {x, y, z} or null.
     */
    private int[] findRiverWater(World world, ChunkCoordIntPair chunk) {
        for (int attempt = 0; attempt < COLUMN_TRIES; ++attempt) {
            int x = (chunk.chunkXPos << 4) + this.rand.nextInt(16);
            int z = (chunk.chunkZPos << 4) + this.rand.nextInt(16);

            BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
            if (biome == null || !FreshwaterHabitat.isRiverBiome(biome)) {
                continue;
            }

            // The height map stops just above the water surface (or above ice / lily pads on top of it).
            int surface = world.getHeightValue(x, z) - 1;
            if (!FreshwaterHabitat.isWater(world, x, surface, z)
                && FreshwaterHabitat.isWater(world, x, surface - 1, z)) {
                --surface;
            }
            int y = surface - 1;
            if (y <= 40 || y >= 64
                || !FreshwaterHabitat.isWater(world, x, surface, z)
                || !FreshwaterHabitat.isWater(world, x, y, z)) {
                continue;
            }

            EntityPlayer nearest = world.getClosestPlayer(x + 0.5D, y, z + 0.5D, -1.0D);
            if (nearest == null) {
                continue;
            }
            double distance = nearest.getDistance(x + 0.5D, y, z + 0.5D);
            if (distance < MIN_DISTANCE || distance > MAX_DISTANCE) {
                continue;
            }
            return new int[] { x, y, z };
        }
        return null;
    }

    private boolean spawnOne(World world, BiomeGenBase.SpawnListEntry entry, int[] at) {
        EntityLiving entity;
        try {
            entity = (EntityLiving) entry.entityClass.getConstructor(World.class)
                .newInstance(world);
        } catch (Exception e) {
            return false;
        }

        float x = at[0] + 0.5F;
        float y = at[1];
        float z = at[2] + 0.5F;
        entity.setLocationAndAngles(x, y, z, this.rand.nextFloat() * 360.0F, 0.0F);

        // Let other mods veto it like a normal spawn, then use the creature's own spawn check.
        Result canSpawn = ForgeEventFactory.canEntitySpawn(entity, world, x, y, z);
        if (canSpawn == Result.DENY || (canSpawn == Result.DEFAULT && !entity.getCanSpawnHere())) {
            return false;
        }

        world.spawnEntityInWorld(entity);
        if (!ForgeEventFactory.doSpecialSpawn(entity, world, x, y, z)) {
            entity.onSpawnWithEgg(null); // also records that it's a river creature
        }
        return true;
    }
}
