package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Glass shrimp: tiny and see-through. Unlike the other crustaceans it swims, using the fish swimming code, and drifts
 * through temperate and warm lakes and ponds in groups of 4-8. It darts away from players and drops nothing.
 */
public class EntityGlassShrimp extends EntitySwimmingFish {

    public EntityGlassShrimp(World world) {
        super(world);
        this.setSize(0.2F, 0.15F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 1.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Drops nothing. */
    @Override
    protected void dropFewItems(boolean hitByPlayer, int lootingLevel) {}
}
