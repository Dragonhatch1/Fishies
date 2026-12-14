package com.xyrth.fishies.entity;

import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Obsidian ray: a black, glassy stingray that glides over the floor of Nether lava lakes (made up). Stings what
 * touches it (Poison I for 4 seconds), and while it lies resting on the bottom it now and then cools a patch of the
 * lava beside it into obsidian (can be turned off in the config).
 */
public class EntityObsidianRay extends EntityStingray {

    /** While resting, about 1 in this many ticks it cools a lava block beside it (so about every 20 seconds). */
    private static final int COOL_CHANCE = 400;
    /** It leaves at least this many of the 8 blocks around it as lava, so it never walls itself in. */
    private static final int KEEP_LAVA_AROUND = 4;

    public EntityObsidianRay(World world) {
        super(world);
        this.setSize(0.8F, 0.2F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.LAVA;
    }

    @Override
    protected int getStingAmplifier() {
        return 0;
    }

    @Override
    protected int getStingTicks() {
        return 80;
    }

    @Override
    public boolean buriesItself() {
        return false;
    }

    @Override
    protected int getAwakeWanderChance() {
        return 160;
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.025D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && Config.obsidianRayCoolsLava
            && this.isEntityAlive()
            && isResting()
            && this.rand.nextInt(COOL_CHANCE) == 0) {
            coolLavaBeside();
        }
    }

    /**
     * Turns one lava source block beside it, lying on the lake floor, into obsidian: a patch of cooled floor. Leaves
     * plenty of lava around it so it never boxes itself in.
     */
    private void coolLavaBeside() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY + 0.1D);
        int z = MathHelper.floor_double(this.posZ);
        int lavaAround = 0;
        int[] pick = null;
        int seen = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (!FishLiquid.isLava(this.worldObj.getBlock(x + dx, y, z + dz))) {
                    continue;
                }
                ++lavaAround;
                // Only still lava (a source) that lies on solid floor.
                if (this.worldObj.getBlock(x + dx, y, z + dz) == Blocks.lava
                    && this.worldObj.getBlockMetadata(x + dx, y, z + dz) == 0
                    && this.worldObj.getBlock(x + dx, y - 1, z + dz)
                        .isNormalCube()
                    && this.rand.nextInt(++seen) == 0) {
                    pick = new int[] { x + dx, z + dz };
                }
            }
        }
        if (pick == null || lavaAround <= KEEP_LAVA_AROUND) {
            return;
        }
        this.worldObj.setBlock(pick[0], y, pick[1], Blocks.obsidian);
        this.worldObj.playSoundEffect(pick[0] + 0.5D, y + 0.5D, pick[1] + 0.5D, "random.fizz", 0.5F, 2.6F);
    }
}
