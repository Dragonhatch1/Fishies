package com.xyrth.fishies.spawn;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.xyrth.fishies.Config;

import cpw.mods.fml.common.Loader;

/**
 * The liquid a fish lives in: vanilla water (almost every fish), lava (the Lava Lakes fish) or Biomes O' Plenty blood
 * (the Blood Pools fish, only with Biomes O' Plenty). A fish swims, breathes, wanders and spawns only in its own
 * liquid, and treats everything else as dry land.
 */
public enum FishLiquid {

    WATER,
    LAVA,
    BLOOD;

    private static Block bloodBlock;
    private static boolean bloodLooked;

    /** True if this block is this liquid (still or flowing). */
    public boolean is(Block block) {
        switch (this) {
            case LAVA:
                return isLava(block);
            case BLOOD:
                return isBlood(block);
            default:
                return FreshwaterHabitat.isVanillaWater(block);
        }
    }

    /** True if the block at this spot is this liquid. Unloaded chunks and spots outside the world are "not liquid". */
    public boolean at(IBlockAccess world, int x, int y, int z) {
        return y >= 0 && y < 256 && is(world.getBlock(x, y, z));
    }

    /** True if any block the box touches is this liquid. */
    public boolean touches(World world, AxisAlignedBB box) {
        int x0 = MathHelper.floor_double(box.minX);
        int x1 = MathHelper.floor_double(box.maxX + 1.0D);
        int y0 = MathHelper.floor_double(box.minY);
        int y1 = MathHelper.floor_double(box.maxY + 1.0D);
        int z0 = MathHelper.floor_double(box.minZ);
        int z1 = MathHelper.floor_double(box.maxZ + 1.0D);
        for (int x = x0; x < x1; ++x) {
            for (int y = y0; y < y1; ++y) {
                for (int z = z0; z < z1; ++z) {
                    if (is(world.getBlock(x, y, z))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** True if this entity is in this liquid (for water, vanilla's own "in water" check). */
    public boolean isIn(Entity entity) {
        if (this == WATER) {
            return entity.isInWater();
        }
        return touches(entity.worldObj, entity.boundingBox.contract(0.001D, 0.001D, 0.001D));
    }

    /** The block material of this liquid, for the flow push. */
    public Material material() {
        switch (this) {
            case LAVA:
                return Material.lava;
            case BLOOD:
                Block blood = getBloodBlock();
                return blood != null ? blood.getMaterial() : Material.water;
            default:
                return Material.water;
        }
    }

    // ---------------------------------------------------------------- the liquids

    public static boolean isLava(Block block) {
        return block == Blocks.lava || block == Blocks.flowing_lava;
    }

    /** True for Biomes O' Plenty's blood (the block named in the config). Always false without Biomes O' Plenty. */
    public static boolean isBlood(Block block) {
        Block blood = getBloodBlock();
        return blood != null && block == blood;
    }

    /**
     * Biomes O' Plenty's blood block, looked up by the name in the config the first time it's needed. Null without
     * Biomes O' Plenty, or if no block has that name.
     */
    public static Block getBloodBlock() {
        if (!bloodLooked) {
            bloodLooked = true;
            if (Loader.isModLoaded("BiomesOPlenty")) {
                Block block = Block.getBlockFromName(Config.bloodFluidBlock);
                bloodBlock = block == null || block == Blocks.air ? null : block;
            }
        }
        return bloodBlock;
    }

    /** True if Biomes O' Plenty's blood was found, so the Blood Pools fish can live. */
    public static boolean hasBlood() {
        return getBloodBlock() != null;
    }
}
