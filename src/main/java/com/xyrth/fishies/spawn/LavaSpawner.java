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
 * Keeps Nether lava stocked with the Lava Lakes fish, the same way {@link RiverTopUpSpawner} stocks rivers.
 *
 * <p>
 * Every 2 seconds, in Nether worlds, it looks at the chunks between {@link #MIN_DISTANCE} and {@link #MAX_DISTANCE}
 * blocks from each player. Any chunk with lava that has fewer than {@link Config#lavaFishPerChunk} lava creatures gets
 * a group of lava fish spawned straight into its lava (species chosen by {@link FreshwaterSpawning#getLavaSpawns}). So
 * the lava ahead of you fills up evenly, while fish you've left behind despawn as usual and make room.
 *
 * <p>
 * (Minecraft's own spawner can't do lava: it only starts a spawn in a block made of its category's material, and a
 * category made for lava then insists on solid ground.)
 *
 * <p>
 * It never loads or generates chunks, never spawns within {@link #MIN_DISTANCE} blocks of a player, does a limited
 * amount of work per run, and stops while {@link Config#lavaFishLimit} lava creatures are loaded in the world.
 */
public class LavaSpawner {

    /** Run every this many ticks (2 seconds). */
    private static final int INTERVAL_TICKS = 40;
    /** Never spawn closer than this to a player, so fish don't pop in right next to you. */
    private static final double MIN_DISTANCE = 24.0D;
    /** Only fill chunks within this distance of a player. */
    private static final double MAX_DISTANCE = 64.0D;
    /** At most this many chunks get a new group per run, to spread the work out. */
    private static final int MAX_CHUNKS_PER_RUN = 8;
    /** At most this many chunks are searched for lava per run (each search scans a few columns top to bottom). */
    private static final int MAX_CHUNKS_SEARCHED = 24;
    /** Random columns tried per chunk when looking for lava. */
    private static final int COLUMN_TRIES = 6;

    private final Random rand = new Random();

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof WorldServer)) {
            return;
        }
        if (Config.lavaFishPerChunk <= 0 || !event.world.provider.isHellWorld || event.world.playerEntities.isEmpty()) {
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
        // Count the lava creatures loaded in this world, total and per chunk.
        Map<ChunkCoordIntPair, Integer> perChunk = new HashMap<ChunkCoordIntPair, Integer>();
        int total = 0;
        for (Object o : world.loadedEntityList) {
            if (o instanceof IFreshwaterLife && ((IFreshwaterLife) o).getHabitat() == FreshwaterHabitat.LAVA) {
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
        if (total >= Config.lavaFishLimit) {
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
                    if (count == null || count < Config.lavaFishPerChunk) {
                        candidates.add(key);
                    }
                }
            }
        }
        Collections.shuffle(candidates, this.rand);

        int chunksFilled = 0;
        int searched = 0;
        for (ChunkCoordIntPair chunk : candidates) {
            if (chunksFilled >= MAX_CHUNKS_PER_RUN || searched >= MAX_CHUNKS_SEARCHED
                || total >= Config.lavaFishLimit) {
                break;
            }
            ++searched;
            Integer count = perChunk.get(chunk);
            int room = Config.lavaFishPerChunk - (count == null ? 0 : count);
            int spawned = fillChunk(world, chunk, room);
            if (spawned > 0) {
                ++chunksFilled;
                total += spawned;
            }
        }
    }

    /** Tries to spawn one group of lava fish in this chunk. Returns how many were spawned. */
    private int fillChunk(World world, ChunkCoordIntPair chunk, int room) {
        int[] spot = findLava(world, chunk);
        if (spot == null) {
            return 0;
        }
        List<BiomeGenBase.SpawnListEntry> species = FreshwaterSpawning.getLavaSpawns();
        if (species.isEmpty()) {
            return 0;
        }
        BiomeGenBase.SpawnListEntry entry = (BiomeGenBase.SpawnListEntry) WeightedRandom
            .getRandomItem(this.rand, species);
        int groupSize = entry.minGroupCount + this.rand.nextInt(1 + entry.maxGroupCount - entry.minGroupCount);
        groupSize = Math.min(groupSize, room);

        int spawned = 0;
        for (int i = 0; i < groupSize; ++i) {
            // First one at the found spot; the rest at other lava in the same chunk.
            int[] at = i == 0 ? spot : findLava(world, chunk);
            if (at != null && spawnOne(world, entry, at)) {
                ++spawned;
            }
        }
        return spawned;
    }

    /**
     * Picks a random spot one block under the surface of lava in this chunk, at least 2 blocks deep, and between
     * MIN_DISTANCE and MAX_DISTANCE from the nearest player. Each column is scanned from the top down to the first
     * lava surface. Returns {x, y, z} or null.
     */
    private int[] findLava(World world, ChunkCoordIntPair chunk) {
        int top = world.getActualHeight() - 2;
        for (int attempt = 0; attempt < COLUMN_TRIES; ++attempt) {
            int x = (chunk.chunkXPos << 4) + this.rand.nextInt(16);
            int z = (chunk.chunkZPos << 4) + this.rand.nextInt(16);

            int y = -1;
            for (int yy = top; yy > 2; --yy) {
                if (FishLiquid.LAVA.at(world, x, yy, z) && !FishLiquid.LAVA.at(world, x, yy + 1, z)) {
                    y = FishLiquid.LAVA.at(world, x, yy - 1, z) ? yy - 1 : -1;
                    break;
                }
            }
            if (y < 0) {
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
        float y = at[1] + 0.1F;
        float z = at[2] + 0.5F;
        entity.setLocationAndAngles(x, y, z, this.rand.nextFloat() * 360.0F, 0.0F);

        // Let other mods veto it like a normal spawn, then use the creature's own spawn check.
        Result canSpawn = ForgeEventFactory.canEntitySpawn(entity, world, x, y, z);
        if (canSpawn == Result.DENY || (canSpawn == Result.DEFAULT && !entity.getCanSpawnHere())) {
            return false;
        }

        world.spawnEntityInWorld(entity);
        if (!ForgeEventFactory.doSpecialSpawn(entity, world, x, y, z)) {
            entity.onSpawnWithEgg(null); // also records that it's a lava creature
        }
        return true;
    }
}
