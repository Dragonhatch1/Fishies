package com.xyrth.fishies.entity.ai;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.spawn.FreshwaterHabitat;

/**
 * Cover: water with something over it. Going straight up from a water block, the first thing that isn't water (at
 * most 3 blocks above the surface) has to be a cover block: anything solid (an undercut bank, a ledge, a dock or
 * bridge of planks, slabs or stairs, a log), leaves (an overhanging tree) or a lily pad.
 *
 * <p>
 * Server side only, like the rest of the fish AI. The client-only river decorations don't count: the server doesn't
 * know they're there.
 */
public final class Cover {

    /** How far a fish looks for cover. */
    public static final int SEARCH_RANGE = 8;

    private Cover() {}

    /** True if this water block has cover over it. */
    public static boolean isCovered(World world, int x, int y, int z) {
        int top = y;
        for (int i = 0; i < 16 && world.getBlock(x, top + 1, z)
            .getMaterial() == Material.water; ++i) {
            ++top;
        }
        for (int dy = 1; dy <= 3; ++dy) {
            Block block = world.getBlock(x, top + dy, z);
            if (isCoverBlock(block)) {
                return true;
            }
            if (block.getMaterial() != Material.air) {
                return false; // something see-through (glass, a torch, tall grass...) is in the way
            }
        }
        return false;
    }

    private static boolean isCoverBlock(Block block) {
        Material material = block.getMaterial();
        return block == Blocks.waterlily || material == Material.leaves
            || material.blocksMovement() && block.getMaterial()
                .isOpaque();
    }

    /**
     * How much closer a player can get to a fish or crawfish sitting under cover before it flees: it only notices you
     * at this fraction of its usual range (sneaking halves that again).
     */
    public static final double COVERED_FLEE_RANGE = 0.5D;

    /** True if this entity is in water with cover over it right now. */
    public static boolean isUnder(Entity entity) {
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.posY);
        int z = MathHelper.floor_double(entity.posZ);
        return entity.worldObj.getBlock(x, y, z)
            .getMaterial() == Material.water && isCovered(entity.worldObj, x, y, z);
    }

    /** True if it's daytime in this world (cover-seeking fish hide by day). */
    public static boolean isDay(World world) {
        return world.isDaytime();
    }

    /**
     * Looks for a water spot with cover over it near the fish. With {@code near} set, returns a spot 1-2 blocks beside
     * the cover instead of under it (panfish hang around cover rather than in it). With a threat given (not NaN), only
     * spots further from it than the fish is now count. Skips spots that already have {@code maxFish} fish at them.
     * Returns {x, y, z} or null.
     */
    public static double[] find(EntitySwimmingFish fish, boolean near, int maxFish, double threatX, double threatZ) {
        World world = fish.worldObj;
        Random rand = fish.getRNG();
        int fx = MathHelper.floor_double(fish.posX);
        int fy = MathHelper.floor_double(fish.posY);
        int fz = MathHelper.floor_double(fish.posZ);
        boolean fleeing = !Double.isNaN(threatX);
        double threatDistSq = fleeing ? sq(fish.posX - threatX) + sq(fish.posZ - threatZ) : 0.0D;

        for (int attempt = 0; attempt < 24; ++attempt) {
            int x = fx + rand.nextInt(SEARCH_RANGE * 2 + 1) - SEARCH_RANGE;
            int y = fy + rand.nextInt(5) - 2;
            int z = fz + rand.nextInt(SEARCH_RANGE * 2 + 1) - SEARCH_RANGE;
            if (!usableWater(world, x, y, z) || !isCovered(world, x, y, z)) {
                continue;
            }
            if (near) {
                int[] beside = besideCover(world, rand, x, y, z);
                if (beside != null) {
                    x = beside[0];
                    z = beside[1];
                }
            }
            double sx = x + 0.5D;
            double sy = y + 0.3D;
            double sz = z + 0.5D;
            if (fleeing && sq(sx - threatX) + sq(sz - threatZ) <= threatDistSq) {
                continue;
            }
            if (crowded(fish, sx, sy, sz, maxFish)) {
                continue;
            }
            return new double[] { sx, sy, sz };
        }
        return null;
    }

    /** An open water block 1-2 blocks beside covered water, at the same depth; null if none of a few tries work. */
    private static int[] besideCover(World world, Random rand, int x, int y, int z) {
        for (int attempt = 0; attempt < 6; ++attempt) {
            int bx = x + rand.nextInt(5) - 2;
            int bz = z + rand.nextInt(5) - 2;
            if ((bx != x || bz != z) && usableWater(world, bx, y, bz) && !isCovered(world, bx, y, bz)) {
                return new int[] { bx, bz };
            }
        }
        return null;
    }

    private static boolean usableWater(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.water && !FreshwaterHabitat.isSinkingBlock(world, x, y - 1, z);
    }

    /** True if this spot already has enough other fish at it (within 1.5 blocks). */
    private static boolean crowded(EntitySwimmingFish fish, double x, double y, double z, int maxFish) {
        List<?> nearby = fish.worldObj.getEntitiesWithinAABB(
            EntitySwimmingFish.class,
            AxisAlignedBB.getBoundingBox(x - 1.5D, y - 1.5D, z - 1.5D, x + 1.5D, y + 1.5D, z + 1.5D));
        int count = 0;
        for (Object other : nearby) {
            if (other != fish && ((Entity) other).isEntityAlive()) {
                ++count;
            }
        }
        return count >= maxFish;
    }

    private static double sq(double d) {
        return d * d;
    }
}
