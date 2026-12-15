package com.xyrth.fishies.compat;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.Loader;

/**
 * GregTech 5 pollution. With GT5 installed, fish and crustaceans don't spawn in chunks over POLLUTION_LIMIT
 * (200,000 by default), and won't swim or walk into them from a cleaner chunk. One already in a polluted chunk can
 * still
 * move about (so it can get out).
 *
 * <p>
 * Reads gregtech.common.pollution.Pollution.getPollution(World, chunkX, chunkZ) by reflection, so Fishies has no
 * build dependency on GregTech. Server side only. Each chunk's value is cached for a few seconds, since movement checks
 * ask often.
 */
public final class GTPollution {

    /** Fish don't spawn in, or swim into, chunks with more pollution than this. */
    private static final int POLLUTION_LIMIT = 200000;

    private static final long CACHE_TICKS = 100L;
    private static boolean checked;
    private static Method getPollution;
    private static final Map<Long, long[]> CACHE = new HashMap<Long, long[]>();

    private GTPollution() {}

    private static Method method() {
        if (!checked) {
            checked = true;
            if (Loader.isModLoaded("gregtech")) {
                try {
                    getPollution = Class.forName("gregtech.common.pollution.Pollution")
                        .getMethod("getPollution", World.class, int.class, int.class);
                } catch (Exception e) {
                    Fishies.LOG.warn("GregTech found, but couldn't read its pollution; fish will ignore pollution", e);
                }
            }
        }
        return getPollution;
    }

    /** True if this chunk is over the limit. Unloaded chunks count as clean (nothing is loaded to check them). */
    public static boolean tooPolluted(World world, int chunkX, int chunkZ) {
        if (world.isRemote || method() == null || !world.blockExists(chunkX << 4, 64, chunkZ << 4)) {
            return false;
        }
        long key = ((long) world.provider.dimensionId << 42) ^ ((long) chunkX << 21) ^ (chunkZ & 0x1FFFFFL);
        long now = world.getTotalWorldTime();
        long[] cached = CACHE.get(key);
        if (cached == null || now - cached[1] > CACHE_TICKS || now < cached[1]) {
            int amount = 0;
            try {
                amount = (Integer) getPollution.invoke(null, world, chunkX, chunkZ);
            } catch (Exception e) {
                getPollution = null; // stop asking
            }
            cached = new long[] { amount, now };
            if (CACHE.size() > 4096) {
                CACHE.clear();
            }
            CACHE.put(key, cached);
        }
        return cached[0] > POLLUTION_LIMIT;
    }

    /** True if the block at x, z is in a chunk over the limit. */
    public static boolean tooPollutedAt(World world, int x, int z) {
        return tooPolluted(world, x >> 4, z >> 4);
    }

    /**
     * True if a creature should treat (x, z) as off limits: it's in a different chunk from the creature, that chunk is
     * over the limit, and the creature's own chunk isn't (so a creature caught in pollution can always move to leave).
     */
    public static boolean avoids(Entity entity, int x, int z) {
        int ownX = MathHelper.floor_double(entity.posX) >> 4;
        int ownZ = MathHelper.floor_double(entity.posZ) >> 4;
        if (x >> 4 == ownX && z >> 4 == ownZ) {
            return false;
        }
        return tooPolluted(entity.worldObj, x >> 4, z >> 4) && !tooPolluted(entity.worldObj, ownX, ownZ);
    }
}
