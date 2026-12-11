package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Muskellunge: the legendary big-lake predator, long and barred, that ambushes from cover. Drops 3 raw fish.
 */
public class EntityMuskellunge extends EntitySwimmingFish {

    public EntityMuskellunge(World world) {
        super(world);
        this.setSize(1.2F, 0.45F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 24.0D;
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
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Lurks under cover by day, like pike and bass. */
    @Override
    public int getCoverStyle() {
        return COVER_UNDER;
    }

    @Override
    protected int getDropCount() {
        return 3;
    }
}
