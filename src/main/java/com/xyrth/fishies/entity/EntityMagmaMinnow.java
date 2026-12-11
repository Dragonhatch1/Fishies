package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Magma minnow: a small glowing orange fish that schools in Nether lava and now and then leaps clear of it
 * (made up). The lava live bait.
 */
public class EntityMagmaMinnow extends EntitySwimmingFish {

    public EntityMagmaMinnow(World world) {
        super(world);
        this.setSize(0.3F, 0.25F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.LAVA;
    }

    @Override
    protected double getMaxHealthValue() {
        return 3.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Leaps out of the lava about every 20 seconds while someone's watching. */
    @Override
    protected int getJumpChance() {
        return 400;
    }

    @Override
    protected double getJumpPower() {
        return 0.45D;
    }

    @Override
    protected double getJumpForward() {
        return 0.2D;
    }
}
