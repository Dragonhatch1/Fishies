package com.xyrth.fishies.spawn;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.xyrth.fishies.compat.GTPollution;

/**
 * Works out what kind of fresh water a spot is in: a cave pool (dark, covered water, see {@link #isCaveWater}), a river
 * (river and swamp biomes), a lake (open-sky water in any other land biome), or neither. Everything here uses Forge's biome dictionary, so it works with vanilla biomes and
 * with biomes from other mods alike.
 *
 * <p>
 * Each Fishies creature remembers which habitat it spawned in, and only counts against that habitat's spawn cap, so
 * river and lake creatures don't crowd each other out even when they're the same species.
 */
public final class FreshwaterHabitat {

    public static final byte NONE = 0;
    public static final byte RIVER = 1;
    public static final byte LAKE = 2;
    public static final byte CAVE = 3;
    /** Nether lava (the Lava Lakes fish). */
    public static final byte LAVA = 4;
    /** Biomes O' Plenty blood (the Blood Pools fish). */
    public static final byte BLOOD = 5;

    /** Nether lava and blood fish only spawn between these heights (inclusive). */
    public static final int NETHER_MIN_Y = 10;
    public static final int NETHER_MAX_Y = 70;

    /** Cave water: no more sky light than this at the pool's surface. 0 means at least ~15 blocks from any opening. */
    private static final int CAVE_MAX_SKY_LIGHT = 0;
    /** Cave water: these points out from the spot (each way) must be dark too, if they're water. */
    private static final int CAVE_SPREAD = 4;
    /** Cave water: at least this many connected water blocks, so a lone spring or puddle doesn't count. */
    private static final int CAVE_MIN_POOL = 20;

    public enum Climate {
        COLD,
        TEMPERATE,
        WARM
    }

    /** Water survey area: a square this many blocks out from the spot in each direction (17x17). */
    private static final int SURVEY_RADIUS = 8;
    private static final int SURVEY_AREA = (SURVEY_RADIUS * 2 + 1) * (SURVEY_RADIUS * 2 + 1);
    /** Fewer surface water blocks than this in the survey area: a small pond. */
    private static final int POND_MAX_SURFACE = 40;
    /** At least this much of the survey area is water: might be the sea, so check for nearby ocean. */
    private static final int SEA_CHECK_SURFACE = SURVEY_AREA - 25;
    /** How far to look for ocean or beach biomes when a spot looks like open sea. */
    private static final int SEA_CHECK_DISTANCE = 24;

    private FreshwaterHabitat() {}

    /** The result of surveying a lake spot. */
    public static final class Lake {

        public final Climate climate;
        /** Jungle lake (the arapaima only lives in these). */
        public final boolean jungle;
        /** Small pond rather than a full lake. */
        public final boolean pond;
        /** Water depth at the spot's column, in blocks. */
        public final int depth;

        Lake(Climate climate, boolean jungle, boolean pond, int depth) {
            this.climate = climate;
            this.jungle = jungle;
            this.pond = pond;
            this.depth = depth;
        }
    }

    // ---------------------------------------------------------------- classifying a spot

    /**
     * CAVE, RIVER, LAKE or NONE for the water at this block; LAVA for lava in the Nether, BLOOD for Biomes O' Plenty
     * blood.
     */
    public static byte classify(World world, int x, int y, int z) {
        if (y >= 0 && y < 256 && world.blockExists(x, y, z)) {
            Block block = world.getBlock(x, y, z);
            if (FishLiquid.isLava(block)) {
                return world.provider.isHellWorld ? LAVA : NONE;
            }
            if (FishLiquid.isBlood(block)) {
                return BLOOD;
            }
        }
        if (!isWater(world, x, y, z)) {
            return NONE;
        }
        if (isCaveWater(world, x, y, z)) {
            return CAVE;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome == null) {
            return NONE;
        }
        if (isRiverBiome(biome)) {
            return RIVER;
        }
        return surveyLake(world, x, y, z) != null ? LAKE : NONE;
    }

    /** River and swamp biomes are "river" habitat. */
    public static boolean isRiverBiome(BiomeGenBase biome) {
        return BiomeDictionary.isBiomeOfType(biome, Type.RIVER) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP);
    }

    /**
     * Checks whether the water at this block is a lake or pond, and if so returns its climate, size and depth.
     * Returns null for rivers, swamps, the sea, covered (cave) water and biomes without lake fish.
     */
    public static Lake surveyLake(World world, int x, int y, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome == null || isRiverBiome(biome)) {
            return null;
        }

        Climate climate = getLakeClimate(biome);
        if (climate == null) {
            return null;
        }

        // Find the water surface above the spot.
        int surface = y;
        while (surface < 255 && isWater(world, x, surface + 1, z)) {
            ++surface;
        }

        if (!isOpenToSky(world, x, surface + 1, z)) {
            return null; // covered water, like a cave pool
        }

        // How much of the surrounding area is water at the surface level?
        int surfaceWater = 0;
        for (int dx = -SURVEY_RADIUS; dx <= SURVEY_RADIUS; ++dx) {
            for (int dz = -SURVEY_RADIUS; dz <= SURVEY_RADIUS; ++dz) {
                if (isWater(world, x + dx, surface, z + dz)) {
                    ++surfaceWater;
                }
            }
        }

        if (surfaceWater >= SEA_CHECK_SURFACE && isNearSea(world, x, z)) {
            return null; // open water next to the ocean: the sea, not a lake
        }

        int depth = 0;
        for (int yy = surface; yy > 0 && isWater(world, x, yy, z); --yy) {
            ++depth;
        }

        boolean jungle = BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE);
        return new Lake(climate, jungle, surfaceWater < POND_MAX_SURFACE, depth);
    }

    /** How far from a river to look at the land around it, to decide the river's climate. */
    private static final int RIVER_CLIMATE_DISTANCE = 24;

    /**
     * Climate of the river at this spot. Vanilla rivers are all just "River", so this looks at the land around the
     * river (8 directions, {@link #RIVER_CLIMATE_DISTANCE} blocks out) and goes by the most common land climate: a river
     * through jungle or savanna is warm, through taiga or snow is cold. Snowy rivers are always cold, swamps always warm,
     * and rivers from biome mods that are already tagged hot or cold use that.
     */
    public static Climate getRiverClimate(World world, int x, int z) {
        BiomeGenBase here = world.getBiomeGenForCoords(x, z);
        if (here != null) {
            if (is(here, Type.SNOWY) || is(here, Type.COLD)) {
                return Climate.COLD;
            }
            if (is(here, Type.SWAMP) || is(here, Type.HOT) || is(here, Type.JUNGLE)) {
                return Climate.WARM;
            }
        }

        int cold = 0;
        int warm = 0;
        int temperate = 0;
        int d = RIVER_CLIMATE_DISTANCE;
        int[][] offsets = { { d, 0 }, { -d, 0 }, { 0, d }, { 0, -d }, { d, d }, { d, -d }, { -d, d }, { -d, -d } };
        for (int[] offset : offsets) {
            BiomeGenBase biome = world.getBiomeGenForCoords(x + offset[0], z + offset[1]);
            if (biome == null || isRiverBiome(biome)) {
                continue;
            }
            Climate climate = getLakeClimate(biome);
            if (climate == Climate.COLD) {
                ++cold;
            } else if (climate == Climate.WARM) {
                ++warm;
            } else if (climate == Climate.TEMPERATE) {
                ++temperate;
            }
        }

        if (cold > warm && cold > temperate) {
            return Climate.COLD;
        }
        if (warm > cold && warm > temperate) {
            return Climate.WARM;
        }
        return Climate.TEMPERATE;
    }

    /**
     * Lake climate for a biome, or null for biomes that get no lake fish (oceans, beaches, deserts, mesas, mushroom
     * islands, wastelands, the Nether and the End).
     */
    public static Climate getLakeClimate(BiomeGenBase biome) {
        if (is(biome, Type.OCEAN) || is(biome, Type.BEACH)
            || is(biome, Type.NETHER)
            || is(biome, Type.END)
            || is(biome, Type.MUSHROOM)
            || is(biome, Type.MESA)
            || (is(biome, Type.SANDY) && is(biome, Type.DRY))
            || (is(biome, Type.WASTELAND) && !is(biome, Type.SNOWY))) {
            return null;
        }
        if (is(biome, Type.COLD) || is(biome, Type.SNOWY) || is(biome, Type.CONIFEROUS) || is(biome, Type.MOUNTAIN)) {
            return Climate.COLD;
        }
        if (is(biome, Type.JUNGLE) || is(biome, Type.SAVANNA)) {
            return Climate.WARM;
        }
        return Climate.TEMPERATE;
    }

    /**
     * True if nothing solid covers this spot from above. Leaves, logs, vines and plants don't count as cover, so a lake
     * under a tree canopy is still a lake. The coming cave-pool fish can use {@code !isOpenToSky(...)}.
     */
    public static boolean isOpenToSky(World world, int x, int y, int z) {
        int top = world.getHeightValue(x, z);
        for (int yy = y; yy < top && yy < 256; ++yy) {
            Block block = world.getBlock(x, yy, z);
            Material material = block.getMaterial();
            if (material == Material.leaves || material == Material.wood
                || material == Material.vine
                || material == Material.plants
                || material == Material.water
                || material == Material.air) {
                continue;
            }
            if (block.isOpaqueCube()) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------- caves

    /**
     * True for cave water: a pool that can't see the sky. Uses the sky light level rather than "is there a block
     * overhead", because sky light spreads sideways from any open sky and drops by one per block: water under a dock or
     * a one-block roof still reads around 13-14, and only water about 15 blocks from any opening reads 0.
     * <ul>
     * <li>No sky light at the pool's surface above this spot,</li>
     * <li>none at the surface {@link #CAVE_SPREAD} blocks out in each direction either (where that's water), so a
     * gap in the roof nearby rules it out,</li>
     * <li>and at least {@link #CAVE_MIN_POOL} connected water blocks.</li>
     * </ul>
     * Not in worlds without a sky (the Nether). Unloaded neighbours count as "not cave", so this never loads chunks.
     */
    public static boolean isCaveWater(World world, int x, int y, int z) {
        if (world.provider.hasNoSky || !isWater(world, x, y, z)) {
            return false;
        }
        int surface = waterSurface(world, x, y, z);
        if (!darkAt(world, x, surface, z)) {
            return false;
        }
        int[][] around = { { CAVE_SPREAD, 0 }, { -CAVE_SPREAD, 0 }, { 0, CAVE_SPREAD }, { 0, -CAVE_SPREAD } };
        for (int[] offset : around) {
            int ax = x + offset[0];
            int az = z + offset[1];
            if (!world.blockExists(ax, surface, az)) {
                return false;
            }
            if (isWater(world, ax, surface, az) && !darkAt(world, ax, waterSurface(world, ax, surface, az), az)) {
                return false;
            }
        }
        return poolAtLeast(world, x, surface, z, CAVE_MIN_POOL);
    }

    /** The top water block above this spot. */
    private static int waterSurface(World world, int x, int y, int z) {
        int surface = y;
        while (surface < 255 && isWater(world, x, surface + 1, z)) {
            ++surface;
        }
        return surface;
    }

    /** No sky light in the top water block, nor in the block above it if light can get in there. */
    private static boolean darkAt(World world, int x, int surface, int z) {
        int light = world.getSavedLightValue(EnumSkyBlock.Sky, x, surface, z);
        if (surface < 255 && !world.getBlock(x, surface + 1, z)
            .isOpaqueCube()) {
            light = Math.max(light, world.getSavedLightValue(EnumSkyBlock.Sky, x, surface + 1, z));
        }
        return light <= CAVE_MAX_SKY_LIGHT;
    }

    /** True if at least this many water blocks are connected to the spot (stops counting once it has enough). */
    private static boolean poolAtLeast(World world, int x, int y, int z, int needed) {
        Set<Long> seen = new HashSet<Long>();
        ArrayDeque<int[]> open = new ArrayDeque<int[]>();
        open.add(new int[] { x, y, z });
        seen.add(key(x, y, z));
        int[][] steps = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        while (!open.isEmpty()) {
            int[] at = open.poll();
            if (seen.size() >= needed) {
                return true;
            }
            for (int[] step : steps) {
                int nx = at[0] + step[0];
                int ny = at[1] + step[1];
                int nz = at[2] + step[2];
                long k = key(nx, ny, nz);
                if (!seen.contains(k) && isWater(world, nx, ny, nz)) {
                    seen.add(k);
                    open.add(new int[] { nx, ny, nz });
                }
            }
        }
        return seen.size() >= needed;
    }

    private static long key(int x, int y, int z) {
        return ((long) x & 0x3FFFFFFL) << 38 | ((long) z & 0x3FFFFFFL) << 12 | (y & 0xFFF);
    }

    // ---------------------------------------------------------------- spawning

    /**
     * Shared natural-spawn check for every Fishies creature: river water between y 40 and 64, lake water (any height,
     * open sky), cave water, or Nether lava and blood between y 10 and 70, and not inside another mob. Which species can spawn where is decided in FreshwaterSpawning.
     */
    public static boolean canNaturallySpawn(EntityLiving entity) {
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.posY);
        int z = MathHelper.floor_double(entity.posZ);
        byte habitat = classify(entity.worldObj, x, y, z);
        boolean placeOk = habitat == LAKE || habitat == CAVE
            || ((habitat == LAVA || habitat == BLOOD) && y >= NETHER_MIN_Y && y <= NETHER_MAX_Y)
            || (habitat == RIVER && entity.posY > 40.0D && entity.posY < 64.0D);
        // With GregTech: nothing spawns in a badly polluted chunk.
        return placeOk && !GTPollution.tooPollutedAt(entity.worldObj, x, z)
            && !overSinkingFloor(entity.worldObj, x, y, z)
            && entity.worldObj.checkNoEntityCollision(entity.boundingBox);
    }

    // ---------------------------------------------------------------- sinking blocks (mud, quicksand, ...)

    /**
     * True for a block that looks like a full solid block but that creatures sink into: its collision box is lower
     * than its top, or missing. For example Biomes O' Plenty mud (collision top at 0.65) and quicksand (no collision),
     * or soul sand. Checked by shape, not by name, so it works with any mod's blocks.
     */
    public static boolean isSinkingBlock(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        Material material = block.getMaterial();
        if (material == Material.water || material == Material.air || !block.isNormalCube()) {
            return false;
        }
        AxisAlignedBB box = block.getCollisionBoundingBoxFromPool(world, x, y, z);
        return box == null || box.maxY < y + 0.99D;
    }

    /** True if the floor under this water (the first non-water block within 6 below) is a sinking block. */
    public static boolean overSinkingFloor(World world, int x, int y, int z) {
        for (int yy = y - 1; yy > y - 7 && yy > 0; --yy) {
            if (!isVanillaWater(world.getBlock(x, yy, z))) {
                return isSinkingBlock(world, x, yy, z);
            }
        }
        return false;
    }

    /** True if the bottom of an entity is inside a sinking block (it has sunk into it). */
    public static boolean isSunkIn(Entity entity) {
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.boundingBox.minY + 0.01D);
        int z = MathHelper.floor_double(entity.posZ);
        return isSinkingBlock(entity.worldObj, x, y, z);
    }

    /** True if the entity is inside a block that has no floor at all (quicksand): it would keep sinking. */
    public static boolean isSinkingThrough(Entity entity) {
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.boundingBox.minY + 0.01D);
        int z = MathHelper.floor_double(entity.posZ);
        Block block = entity.worldObj.getBlock(x, y, z);
        return isSinkingBlock(entity.worldObj, x, y, z)
            && block.getCollisionBoundingBoxFromPool(entity.worldObj, x, y, z) == null;
    }

    /** Habitat at an entity's position. */
    public static byte classify(EntityLiving entity) {
        return classify(
            entity.worldObj,
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.posY),
            MathHelper.floor_double(entity.posZ));
    }

    /**
     * Whether a creature with this habitat counts against the given spawn category's cap. Lake creatures count against
     * the lake cap and cave creatures against the cave cap; river creatures are managed by RiverTopUpSpawner instead.
     */
    public static boolean countsAs(EnumCreatureType type, byte habitat) {
        return type != null && (type == FreshwaterSpawning.LAKE && habitat == LAKE
            || type == FreshwaterSpawning.CAVE && habitat == CAVE);
    }

    /** Whether this is one of Fishies' own spawn categories. */
    public static boolean isFishiesCategory(EnumCreatureType type) {
        return type != null && (type == FreshwaterSpawning.LAKE || type == FreshwaterSpawning.CAVE);
    }

    // ---------------------------------------------------------------- helpers

    /** True if the block is water. Unloaded chunks count as "not water", so surveys never load or generate chunks. */
    public static boolean isWater(World world, int x, int y, int z) {
        return y >= 0 && y < 256 && world.blockExists(x, y, z) && isVanillaWater(world.getBlock(x, y, z));
    }

    /**
     * True only for vanilla water (still or flowing). Other mods' liquids often use the water material too
     * (BuildCraft oil, for one), and fish shouldn't live, spawn or decorate in those.
     */
    public static boolean isVanillaWater(Block block) {
        return block == Blocks.water || block == Blocks.flowing_water;
    }

    public static boolean isVanillaWater(IBlockAccess world, int x, int y, int z) {
        return isVanillaWater(world.getBlock(x, y, z));
    }

    /** True if any block the box touches is vanilla water (for "is this creature in the water"). */
    public static boolean touchesVanillaWater(World world, AxisAlignedBB box) {
        int x0 = MathHelper.floor_double(box.minX);
        int x1 = MathHelper.floor_double(box.maxX + 1.0D);
        int y0 = MathHelper.floor_double(box.minY);
        int y1 = MathHelper.floor_double(box.maxY + 1.0D);
        int z0 = MathHelper.floor_double(box.minZ);
        int z1 = MathHelper.floor_double(box.maxZ + 1.0D);
        for (int x = x0; x < x1; ++x) {
            for (int y = y0; y < y1; ++y) {
                for (int z = z0; z < z1; ++z) {
                    if (isVanillaWater(world.getBlock(x, y, z))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isNearSea(World world, int x, int z) {
        int d = SEA_CHECK_DISTANCE;
        int[][] offsets = { { d, 0 }, { -d, 0 }, { 0, d }, { 0, -d }, { d, d }, { d, -d }, { -d, d }, { -d, -d } };
        for (int[] offset : offsets) {
            BiomeGenBase biome = world.getBiomeGenForCoords(x + offset[0], z + offset[1]);
            if (biome != null && (is(biome, Type.OCEAN) || is(biome, Type.BEACH))) {
                return true;
            }
        }
        return false;
    }

    private static boolean is(BiomeGenBase biome, Type type) {
        return BiomeDictionary.isBiomeOfType(biome, type);
    }
}
