package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Lake sturgeon: a huge (about 2 blocks), armored, rare river fish of temperate and cold rivers. Drops 3 raw fish.
 *
 * <p>
 * Bottom-dweller: it cruises slowly along the riverbed, wherever it wanders.
 */
public class EntityLakeSturgeon extends EntitySwimmingFish {

    public EntityLakeSturgeon(World world) {
        super(world);
        this.setSize(1.0F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 30.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.0035D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.018D;
    }

    @Override
    protected double getFleeRange() {
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 3;
    }

    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
