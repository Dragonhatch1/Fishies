package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Lake trout: a big grey char with cream spots that cruises deep in cold lakes.
 */
public class EntityLakeTrout extends EntitySwimmingFish {

    public EntityLakeTrout(World world) {
        super(world);
        this.setSize(0.9F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 12.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.025D;
    }

    @Override
    protected double getFleeRange() {
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Stays deep, cruising just above the bottom. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    protected int getDropCount() {
        return 2;
    }
}
