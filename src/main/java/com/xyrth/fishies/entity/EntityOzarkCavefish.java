package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Ozark cavefish: a slim, ghost-white, eyeless fish that hangs almost still in cave pools.
 */
public class EntityOzarkCavefish extends EntitySwimmingFish {

    public EntityOzarkCavefish(World world) {
        super(world);
        this.setSize(0.3F, 0.25F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 2.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Hangs almost still in the water, drifting only now and then. */
    @Override
    public int getWanderChance() {
        return 240;
    }
}
