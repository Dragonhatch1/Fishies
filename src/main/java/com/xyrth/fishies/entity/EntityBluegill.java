package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Bluegill: a small, round, blue-and-orange panfish that spawns in loose groups. Temperate and warm lakes and ponds.
 * Drops raw fish.
 */
public class EntityBluegill extends EntitySwimmingFish {

    public EntityBluegill(World world) {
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

    /** Hangs around the edges of cover by day, and darts in when scared. */
    @Override
    public int getCoverStyle() {
        return COVER_NEAR;
    }
}
