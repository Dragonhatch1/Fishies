package com.xyrth.fishies.spawn;

import java.util.ArrayDeque;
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
 * Keeps the Nether's lava and Biomes O' Plenty blood pools stocked with fish, the same way {@link RiverTopUpSpawner}
 * stocks rivers. One instance per liquid: {@link #LAVA} and {@link #BLOOD}.
 *
 * <p>
 * Every {@link Config#stockingInterval} seconds (2 by default), in the Nether, it looks at the chunks between {@link
 * #MIN_DISTANCE} and {@link #MAX_DISTANCE} blocks from each player. Any chunk with the liquid between y {@link
 * FreshwaterHabitat#NETHER_MIN_Y} and {@link FreshwaterHabitat#NETHER_MAX_Y} that has fewer fish than its per-chunk
 * setting gets a group spawned straight into it. So the lava and blood ahead of you fill up evenly, while fish you've
 * left behind despawn as usual.
 *
 * <p>
 * (Minecraft's own spawner can't do lava at all, and only finds small blood pools by chance.)
 *
 * <p>
 * Off with the doMobSpawning game rule or spawn-animals, like Minecraft's spawner. It never loads or generates chunks,
 * never spawns within {@link #MIN_DISTANCE} blocks of a player, does a limited amount of work per run, and stops while
 * the liquid's world limit of fish is loaded.
 */
public abstract class NetherStocker {

    /** Lava fish only spawn in pools with at least this many connected surface blocks (puddles stay empty). */
    private static final int LAVA_MIN_POOL = 24;
    /** Blood fish only spawn in pools with at least this many connected surface blocks. */
    private static final int BLOOD_MIN_POOL = 8;

    /** Nether lava: the Lava Lakes fish. */
    public static final NetherStocker LAVA = new NetherStocker(FishLiquid.LAVA, FreshwaterHabitat.LAVA) {

        @Override
        protected int perChunk() {
            return Config.lavaFishPerChunk;
        }

        @Override
        protected int worldLimit() {
            return Config.lavaFishLimit;
        }

        @Override
        protected int minPoolSize() {
            return LAVA_MIN_POOL;
        }

        @Override
        protected List<BiomeGenBase.SpawnListEntry> species() {
            return FreshwaterSpawning.getLavaSpawns();
        }
    };

    /** Biomes O' Plenty blood pools in the Nether: the Blood Pools fish. Does nothing without Biomes O' Plenty. */
    public static final NetherStocker BLOOD = new NetherStocker(FishLiquid.BLOOD, FreshwaterHabitat.BLOOD) {

        @Override
        protected int perChunk() {
            return FishLiquid.hasBlood() ? Config.bloodFishPerChunk : 0;
        }

        @Override
        protected int worldLimit() {
            return Config.bloodFishLimit;
        }

        @Override
        protected int minPoolSize() {
            return BLOOD_MIN_POOL;
        }

        @Override
        protected List<BiomeGenBase.SpawnListEntry> species() {
            return FreshwaterSpawning.getBloodSpawns();
        }
    };

    /** Never spawn closer than this to a player, so fish don't pop in right next to you. */
    private static final double MIN_DISTANCE = 24.0D;
    /** Only fill chunks within this distance of a player. */
    private static final double MAX_DISTANCE = 64.0D;
    /** At most this many chunks get a new group per run, to spread the work out. */
    private static final int MAX_CHUNKS_PER_RUN = 8;
    /** At most this many chunks are searched per run (each search scans a few columns from y 70 down to 10). */
    private static final int MAX_CHUNKS_SEARCHED = 24;
    /** Random columns tried per chunk when looking for the liquid. */
    private static final int COLUMN_TRIES = 6;
    /** Blocks of open (non-solid) space needed right above a pool's surface, so pools under an overhang don't count. */
    private static final int HEADROOM = 2;
    /** The pool-size count looks no further than this many blocks out from the spot. */
    private static final int POOL_SEARCH_RADIUS = 16;

    private final FishLiquid liquid;
    private final byte habitat;
    private final Random rand = new Random();

    private NetherStocker(FishLiquid liquid, byte habitat) {
        this.liquid = liquid;
        this.habitat = habitat;
    }

    /** Fish to keep in each chunk with this liquid (0 = off). */
    protected abstract int perChunk();

    /** Stop while this many of this liquid's fish are loaded in the world. */
    protected abstract int worldLimit();

    /** Pools need at least this many connected surface blocks. */
    protected abstract int minPoolSize();

    /** The species that live in this liquid, with their weights and group sizes. */
    protected abstract List<BiomeGenBase.SpawnListEntry> species();

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof WorldServer)) {
            return;
        }
        if (perChunk() <= 0 || !event.world.provider.isHellWorld || event.world.playerEntities.isEmpty()) {
            return;
        }
        if (event.world.getTotalWorldTime() % (Config.stockingInterval * 20L) != 0) {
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

        // Count this liquid's fish loaded in this world, total and per chunk.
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
            int room = perChunk - (count == null ? 0 : count);
            int spawned = fillChunk(world, chunk, room);
            if (spawned > 0) {
                ++chunksFilled;
                total += spawned;
            }
        }
    }

    /** Tries to spawn one group of fish in this chunk. Returns how many were spawned. */
    private int fillChunk(World world, ChunkCoordIntPair chunk, int room) {
        int[] spot = findSpot(world, chunk);
        if (spot == null) {
            return 0;
        }
        List<BiomeGenBase.SpawnListEntry> species = species();
        if (species.isEmpty()) {
            return 0;
        }
        BiomeGenBase.SpawnListEntry entry = (BiomeGenBase.SpawnListEntry) WeightedRandom
            .getRandomItem(this.rand, species);
        int groupSize = entry.minGroupCount + this.rand.nextInt(1 + entry.maxGroupCount - entry.minGroupCount);
        groupSize = Math.min(groupSize, room);

        int spawned = 0;
        for (int i = 0; i < groupSize; ++i) {
            // First one at the found spot; the rest at other spots in the same chunk.
            int[] at = i == 0 ? spot : findSpot(world, chunk);
            if (at != null && spawnOne(world, entry, at)) {
                ++spawned;
            }
        }
        return spawned;
    }

    /**
     * Picks a random spot in an open pool of the liquid in this chunk (see {@link #surfaceSpot}), between MIN_DISTANCE
     * and MAX_DISTANCE from the nearest player. Returns {x, y, z} or null.
     */
    private int[] findSpot(World world, ChunkCoordIntPair chunk) {
        for (int attempt = 0; attempt < COLUMN_TRIES; ++attempt) {
            int x = (chunk.chunkXPos << 4) + this.rand.nextInt(16);
            int z = (chunk.chunkZPos << 4) + this.rand.nextInt(16);

            int y = surfaceSpot(world, x, z);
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

    /**
     * Going down this column from just above NETHER_MAX_Y, the first usable pool of the liquid. A pool is usable if:
     * <ul>
     * <li>there's no solid block in the {@link #HEADROOM} blocks right above its surface (so a pocket of lava buried in
     * netherrack, or a pool under an overhang, doesn't count),</li>
     * <li>it's at least 2 deep, in still source blocks (so a lavafall doesn't count),</li>
     * <li>and its surface has at least {@link #minPoolSize()} connected open source blocks (so a small puddle doesn't
     * count).</li>
     * </ul>
     * If a pool rises above NETHER_MAX_Y, the spot is at NETHER_MAX_Y. Unusable pools are skipped, and the search goes
     * on below them. Returns the y one block under the surface, or -1.
     */
    private int surfaceSpot(World world, int x, int z) {
        int yy = FreshwaterHabitat.NETHER_MAX_Y + 1;
        while (yy > FreshwaterHabitat.NETHER_MIN_Y) {
            if (!this.liquid.at(world, x, yy, z)) {
                --yy;
                continue;
            }
            // yy is the top of a run of liquid (or the top of the range, inside one).
            int spot = Math.min(yy - 1, FreshwaterHabitat.NETHER_MAX_Y);
            if (openAbove(world, x, yy, z, HEADROOM) && spot >= FreshwaterHabitat.NETHER_MIN_Y
                && this.liquid.at(world, x, spot, z)
                && world.getBlockMetadata(x, spot, z) == 0
                && world.getBlockMetadata(x, spot + 1, z) == 0
                && poolIsBigEnough(world, x, yy, z)) {
                return spot;
            }
            // Not a usable pool: skip past this run of liquid and keep looking below it.
            while (yy > FreshwaterHabitat.NETHER_MIN_Y && this.liquid.at(world, x, yy, z)) {
                --yy;
            }
        }
        return -1;
    }

    /** True if none of the {@code blocks} blocks right above (x, y, z) is solid. */
    private static boolean openAbove(World world, int x, int y, int z, int blocks) {
        for (int k = 1; k <= blocks; ++k) {
            if (world.getBlock(x, y + k, z)
                .getMaterial()
                .isSolid()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Counts the pool's surface: open source blocks of the liquid on layer y connected to (x, z) side by side. Stops as
     * soon as it reaches minPoolSize(), so a big lake costs no more than a small one. Never looks at unloaded chunks.
     */
    private boolean poolIsBigEnough(World world, int x, int y, int z) {
        int needed = minPoolSize();
        Set<Long> seen = new HashSet<Long>();
        ArrayDeque<int[]> queue = new ArrayDeque<int[]>();
        queue.add(new int[] { x, z });
        seen.add(key(x, z));
        int count = 0;
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            if (++count >= needed) {
                return true;
            }
            int[][] next = { { at[0] + 1, at[1] }, { at[0] - 1, at[1] }, { at[0], at[1] + 1 }, { at[0], at[1] - 1 } };
            for (int[] n : next) {
                if (Math.abs(n[0] - x) > POOL_SEARCH_RADIUS || Math.abs(n[1] - z) > POOL_SEARCH_RADIUS
                    || !seen.add(key(n[0], n[1]))
                    || !world.blockExists(n[0], y, n[1])) {
                    continue;
                }
                if (this.liquid.at(world, n[0], y, n[1]) && world.getBlockMetadata(n[0], y, n[1]) == 0
                    && openAbove(world, n[0], y, n[1], 1)) {
                    queue.add(n);
                }
            }
        }
        return false;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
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
            entity.onSpawnWithEgg(null); // also records which liquid it lives in
        }
        return true;
    }
}
