package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Lake whitefish: a silvery, small-mouthed schooling fish of cold lakes. The classic ice-fishing catch.
 */
public class EntityLakeWhitefish extends EntitySwimmingFish {

    public EntityLakeWhitefish(World world) {
        super(world);
        this.setSize(0.5F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 5.0D;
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
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
