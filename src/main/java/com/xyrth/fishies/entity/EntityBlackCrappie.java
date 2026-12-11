package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Black crappie: a silvery, black-speckled panfish of temperate lakes, in loose schools.
 */
public class EntityBlackCrappie extends EntitySwimmingFish {

    public EntityBlackCrappie(World world) {
        super(world);
        this.setSize(0.4F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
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
