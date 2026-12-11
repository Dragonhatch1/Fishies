package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Tench: a thick, olive-gold, red-eyed fish of weedy temperate lakes that keeps to the bottom.
 */
public class EntityTench extends EntitySwimmingFish {

    public EntityTench(World world) {
        super(world);
        this.setSize(0.55F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 7.0D;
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
