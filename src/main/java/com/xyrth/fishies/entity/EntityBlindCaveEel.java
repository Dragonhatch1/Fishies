package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Blind cave eel: a long, pinkish, eyeless eel of deep flooded caves. Keeps to the bottom. Rare.
 */
public class EntityBlindCaveEel extends EntitySwimmingFish {

    public EntityBlindCaveEel(World world) {
        super(world);
        this.setSize(0.7F, 0.25F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.028D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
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
