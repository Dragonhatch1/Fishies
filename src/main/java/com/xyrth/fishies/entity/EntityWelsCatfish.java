package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Wels catfish: a huge, legendary catfish of temperate rivers, mottled, with long whiskers. Lurks on the bottom.
 * Drops 3 raw fish.
 */
public class EntityWelsCatfish extends EntitySwimmingFish {

    public EntityWelsCatfish(World world) {
        super(world);
        this.setSize(1.4F, 0.6F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 30.0D;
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

    @Override
    protected int getDropCount() {
        return 3;
    }
}
