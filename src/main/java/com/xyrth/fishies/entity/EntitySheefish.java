package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Sheefish (inconnu): a big, silver Arctic whitefish of cold rivers that leaps like a tarpon. Rare.
 */
public class EntitySheefish extends EntitySwimmingFish {

    public EntitySheefish(World world) {
        super(world);
        this.setSize(0.9F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 14.0D;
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
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Leaps out of the water now and then (about once a minute). */
    @Override
    protected int getJumpChance() {
        return 1200;
    }

    @Override
    protected int getDropCount() {
        return 2;
    }
}
