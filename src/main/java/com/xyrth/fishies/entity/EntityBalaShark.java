package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Bala shark: not a shark at all, but a small, silver, schooling minnow of warm rivers and lakes with black-edged fins.
 * Harmless and skittish. Takes insects and bread.
 */
public class EntityBalaShark extends EntitySwimmingFish {

    public EntityBalaShark(World world) {
        super(world);
        this.setSize(0.35F, 0.3F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 3.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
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
