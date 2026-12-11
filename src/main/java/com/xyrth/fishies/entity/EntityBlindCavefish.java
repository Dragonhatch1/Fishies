package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Blind cavefish: a small, pale pink, eyeless fish that schools in cave pools. A cave live bait.
 */
public class EntityBlindCavefish extends EntitySwimmingFish {

    public EntityBlindCavefish(World world) {
        super(world);
        this.setSize(0.3F, 0.25F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 2.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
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
}
