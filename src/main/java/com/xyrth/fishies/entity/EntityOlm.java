package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Olm: a pale, salamander-like cave creature with red feathery gills (an amphibian, not a fish). Keeps to the
 * bottom. Legendary.
 */
public class EntityOlm extends EntitySwimmingFish {

    public EntityOlm(World world) {
        super(world);
        this.setSize(0.6F, 0.2F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.02D;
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
