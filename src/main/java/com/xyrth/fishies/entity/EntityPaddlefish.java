package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Paddlefish: a big grey-blue river fish with a long flat paddle of a snout. Rare; cruises open water of temperate
 * rivers. Takes crab bait (mitten crab). Drops 2 raw fish.
 */
public class EntityPaddlefish extends EntitySwimmingFish {

    public EntityPaddlefish(World world) {
        super(world);
        this.setSize(1.0F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 20.0D;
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

    @Override
    protected int getDropCount() {
        return 2;
    }
}
