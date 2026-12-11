package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Pumpkinseed: a round, colourful sunfish of temperate lakes with an orange belly and a red-spotted ear flap.
 */
public class EntityPumpkinseed extends EntitySwimmingFish {

    public EntityPumpkinseed(World world) {
        super(world);
        this.setSize(0.35F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 3.0D;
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
