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

    /** A rare, big breach about every 5 minutes: it rises from the bottom, then clears the water by over a block. */
    @Override
    protected int getJumpChance() {
        return 6000;
    }

    @Override
    protected double getJumpPower() {
        return 0.55D;
    }

    @Override
    protected double getJumpForward() {
        return 0.2D;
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
