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
 * Keeps lakes and cave pools stocked with fish, the same way {@link RiverTopUpSpawner} stocks rivers and
 * {@link NetherStocker} the Nether. One instance each: {@link #LAKE} and {@link #CAVE}.
 *
 * <p>
 * Every 2 seconds, in each world with a sky, it looks at the chunks between {@link #MIN_DISTANCE} and
 * {@link #MAX_DISTANCE} blocks from each player. Any chunk with that kind of water that has fewer fish than its
 * per-chunk setting gets a group spawned straight into it (species from {@link FreshwaterSpawning#getLakeSpawns} or
 * {@link FreshwaterSpawning#getCaveSpawns}). A group spawns together, around the first fish.
 *
 * <ul>
 * <li>Lakes: open-sky water in a land biome with lake fish ({@link FreshwaterHabitat#surveyLake}), at least 2 deep.
 * Small ponds get at most {@link Config#pondFishPerChunk}.</li>
 * <li>Caves: cave water ({@link FreshwaterHabitat#isCaveWater}) at least 2 deep, within {@link #CAVE_Y_RANGE} blocks
 * above or below the player, so the caves you're in fill up rather than ones far below.</li>
 * </ul>
 *
 * <p>
 * Off with the doMobSpawning game rule or spawn-animals, like Minecraft's spawner. It never loads or generates chunks,
 * never spawns within {@link #MIN_DISTANCE} blocks of a player, does a limited amount of work per run, and stops while
 * the world limit of that kind of fish is loaded.
 */
public abstract class LakeCaveStocker {

    /** Lakes and ponds. */
    public static final LakeCaveStocker LAKE = new LakeCaveStocker(FreshwaterHabitat.LAKE) {

        @Override
        protected int perChunk() {
            return Config.lakeFishPerChunk;
        }

        @Override
        protected int worldLimit() {
            return Config.lakeFishLimit;
        }

        @Override
        protected Spot findSpotInColumn(World world, int x, int z, EntityPlayer near) {
            BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
            if (biome == null || FreshwaterHabitat.isRiverBiome(biome)
                || FreshwaterHabitat.getLakeClimate(biome) == null) {
                return null;
            }
            // The height map stops just above the water surface (or above ice / lily pads on top of it).
            int surface = world.getHeightValue(x, z) - 1;
            if (!FreshwaterHabitat.isWater(world, x, surface, z)
                && FreshwaterHabitat.isWater(world, x, surface - 1, z)) {
                --surface;
            }
            int y = surface - 1;
            if (y < 1 || !FreshwaterHabitat.isWater(world, x, surface, z)
                || !FreshwaterHabitat.isWater(world, x, y, z)) {
                return null;
            }
            FreshwaterHabitat.Lake lake = FreshwaterHabitat.surveyLake(world, x, y, z);
            if (lake == null) {
                return null;
            }
            List<BiomeGenBase.SpawnListEntry> species = FreshwaterSpawning.getLakeSpawns(lake);
            return new Spot(x, y, z, species, lake.pond ? Config.pondFishPerChunk : Integer.MAX_VALUE);
        }
    };

    /** Cave pools. */
    public static final LakeCaveStocker CAVE = new LakeCaveStocker(FreshwaterHabitat.CAVE) {

        @Override
        protected int perChunk() {
            return Config.caveFishPerChunk;
        }

        @Override
        protected int worldLimit() {
            return Config.caveFishLimit;
        }

        /**
         * Going down the column from CAVE_Y_RANGE above the player to CAVE_Y_RANGE below, the first cave pool at least
         * 2
         * deep. Skips water that isn't cave water (and up to a few pools per column).
         */
        @Override
        protected Spot findSpotInColumn(World world, int x, int z, EntityPlayer near) {
            int py = MathHelper.floor_double(near.posY);
            int top = Math.min(Math.min(py + CAVE_Y_RANGE, world.getHeightValue(x, z)), 254);
            int bottom = Math.max(py - CAVE_Y_RANGE, 2);
            int pools = 0;
            for (int y = top; y >= bottom && pools < 3; --y) {
                if (!FreshwaterHabitat.isWater(world, x, y, z) || FreshwaterHabitat.isWater(world, x, y + 1, z)) {
                    continue;
                }
                // y is a water surface.
                ++pools;
                int spot = y - 1;
                if (FreshwaterHabitat.isWater(world, x, spot, z) && FreshwaterHabitat.isCaveWater(world, x, spot, z)) {
                    return new Spot(x, spot, z, FreshwaterSpawning.getCaveSpawns(), Integer.MAX_VALUE);
                }
                while (y > bottom && FreshwaterHabitat.isWater(world, x, y - 1, z)) {
                    --y; // skip down past this body of water
                }
            }
            return null;
        }
    };

    /** Run every this many ticks (2 seconds). */
    private static final int INTERVAL_TICKS = 40;
    /** Never spawn closer than this to a player, so fish don't pop in right next to you. */
    private static final double MIN_DISTANCE = 24.0D;
    /** Only fill chunks within this distance of a player. */
    private static final double MAX_DISTANCE = 64.0D;
    /** At most this many chunks get a new group per run, to spread the work out. */
    private static final int MAX_CHUNKS_PER_RUN = 8;
    /** At most this many chunks are searched per run. */
    private static final int MAX_CHUNKS_SEARCHED = 24;
    /** Random columns tried per chunk when looking for water. */
    private static final int COLUMN_TRIES = 6;
    /** Caves: only pools within this many blocks above or below the player. */
    static final int CAVE_Y_RANGE = 32;
    /** The rest of a group spawns within this many blocks of the first fish. */
    private static final int GROUP_SPREAD = 3;

    /** A place to spawn, what can live there, and the most fish its chunk may hold (ponds: fewer). */
    protected static final class Spot {

        final int x, y, z;
        final List<BiomeGenBase.SpawnListEntry> species;
        final int chunkMax;

        Spot(int x, int y, int z, List<BiomeGenBase.SpawnListEntry> species, int chunkMax) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.species = species;
            this.chunkMax = chunkMax;
        }
    }

    private final byte habitat;
    protected final Random rand = new Random();

    private LakeCaveStocker(byte habitat) {
        this.habitat = habitat;
    }

    /** Fish to keep in each chunk with this water (0 = off). */
    protected abstract int perChunk();

    /** Stop while this many of these fish are loaded in the world. */
    protected abstract int worldLimit();

    /** A usable spot in this column (for the player nearest the chunk), or null. */
    protected abstract Spot findSpotInColumn(World world, int x, int z, EntityPlayer near);

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof WorldServer)) {
            return;
        }
        if (perChunk() <= 0 || event.world.provider.hasNoSky || event.world.playerEntities.isEmpty()) {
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
        int perChunk = perChunk();
        int limit = worldLimit();

        // Count these fish loaded in this world, total and per chunk.
        Map<ChunkCoordIntPair, Integer> counts = new HashMap<ChunkCoordIntPair, Integer>();
        int total = 0;
        for (Object o : world.loadedEntityList) {
            if (o instanceof IFreshwaterLife && ((IFreshwaterLife) o).getHabitat() == this.habitat) {
                Entity entity = (Entity) o;
                if (entity.isDead) {
                    continue;
                }
                ChunkCoordIntPair key = new ChunkCoordIntPair(
                    MathHelper.floor_double(entity.posX) >> 4,
                    MathHelper.floor_double(entity.posZ) >> 4);
                Integer count = counts.get(key);
                counts.put(key, count == null ? 1 : count + 1);
                ++total;
            }
        }
        if (total >= limit) {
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
                    Integer count = counts.get(key);
                    if (count == null || count < perChunk) {
                        candidates.add(key);
                    }
                }
            }
        }
        Collections.shuffle(candidates, this.rand);

        int chunksFilled = 0;
        int searched = 0;
        for (ChunkCoordIntPair chunk : candidates) {
            if (chunksFilled >= MAX_CHUNKS_PER_RUN || searched >= MAX_CHUNKS_SEARCHED || total >= limit) {
                break;
            }
            ++searched;
            Integer count = counts.get(chunk);
            int have = count == null ? 0 : count;
            int spawned = fillChunk(world, chunk, perChunk, have);
            if (spawned > 0) {
                ++chunksFilled;
                total += spawned;
            }
        }
    }

    /** Tries to spawn one group of fish in this chunk. Returns how many were spawned. */
    private int fillChunk(World world, ChunkCoordIntPair chunk, int perChunk, int have) {
        Spot spot = findSpot(world, chunk);
        if (spot == null || spot.species.isEmpty()) {
            return 0;
        }
        int room = Math.min(perChunk, spot.chunkMax) - have;
        if (room <= 0) {
            return 0;
        }
        BiomeGenBase.SpawnListEntry entry = (BiomeGenBase.SpawnListEntry) WeightedRandom
            .getRandomItem(this.rand, spot.species);
        int groupSize = entry.minGroupCount + this.rand.nextInt(1 + entry.maxGroupCount - entry.minGroupCount);
        groupSize = Math.min(groupSize, room);

        int spawned = 0;
        for (int i = 0; i < groupSize; ++i) {
            // The first one at the spot; the rest around it, in the same water.
            int[] at = i == 0 ? new int[] { spot.x, spot.y, spot.z } : nearby(world, spot);
            if (at != null && spawnOne(world, entry, at)) {
                ++spawned;
            }
        }
        return spawned;
    }

    /**
     * A random column of this chunk with usable water, between MIN_DISTANCE and MAX_DISTANCE from the nearest player.
     */
    private Spot findSpot(World world, ChunkCoordIntPair chunk) {
        EntityPlayer near = nearestPlayer(world, (chunk.chunkXPos << 4) + 8, (chunk.chunkZPos << 4) + 8);
        if (near == null) {
            return null;
        }
        for (int attempt = 0; attempt < COLUMN_TRIES; ++attempt) {
            int x = (chunk.chunkXPos << 4) + this.rand.nextInt(16);
            int z = (chunk.chunkZPos << 4) + this.rand.nextInt(16);
            Spot spot = findSpotInColumn(world, x, z, near);
            if (spot == null) {
                continue;
            }
            EntityPlayer nearest = world.getClosestPlayer(spot.x + 0.5D, spot.y, spot.z + 0.5D, -1.0D);
            if (nearest == null) {
                continue;
            }
            double distance = nearest.getDistance(spot.x + 0.5D, spot.y, spot.z + 0.5D);
            if (distance < MIN_DISTANCE || distance > MAX_DISTANCE) {
                continue;
            }
            return spot;
        }
        return null;
    }

    /** The player nearest this column, going by x and z only. */
    private static EntityPlayer nearestPlayer(World world, double x, double z) {
        EntityPlayer best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            double dx = player.posX - x, dz = player.posZ - z;
            double d = dx * dx + dz * dz;
            if (d < bestDistance) {
                bestDistance = d;
                best = player;
            }
        }
        return best;
    }

    /** A water block near the group's first fish (the spawn check then makes sure it's the same kind of water). */
    private int[] nearby(World world, Spot spot) {
        for (int attempt = 0; attempt < 4; ++attempt) {
            int x = spot.x + this.rand.nextInt(GROUP_SPREAD * 2 + 1) - GROUP_SPREAD;
            int y = spot.y + this.rand.nextInt(3) - 1;
            int z = spot.z + this.rand.nextInt(GROUP_SPREAD * 2 + 1) - GROUP_SPREAD;
            if (world.blockExists(x, y, z) && FreshwaterHabitat.isWater(world, x, y, z)
                && FreshwaterHabitat.isWater(world, x, y + 1, z)) {
                return new int[] { x, y, z };
            }
        }
        return null;
    }

    private boolean spawnOne(World world, BiomeGenBase.SpawnListEntry entry, int[] at) {
        // Only into this kind of water (a group member could land in a neighbouring pool of another kind).
        if (FreshwaterHabitat.classify(world, at[0], at[1], at[2]) != this.habitat) {
            return false;
        }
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
            entity.onSpawnWithEgg(null); // also records that it's a lake or cave creature
        }
        return true;
    }
}
