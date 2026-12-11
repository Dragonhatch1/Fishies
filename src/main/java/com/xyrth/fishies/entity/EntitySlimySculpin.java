package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Slimy sculpin: a small, mottled bottom fish that hides on the beds of cold rivers. A live bait for the cold
 * predators.
 */
public class EntitySlimySculpin extends EntitySwimmingFish {

    public EntitySlimySculpin(World world) {
        super(world);
        this.setSize(0.3F, 0.2F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 2.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Keeps to the bottom. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
