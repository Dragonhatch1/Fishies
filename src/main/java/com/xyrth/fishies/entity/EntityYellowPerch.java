package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Yellow perch: a small yellow fish with dark bands. Temperate and cold lakes and ponds. Drops raw fish.
 */
public class EntityYellowPerch extends EntitySwimmingFish {

    public EntityYellowPerch(World world) {
        super(world);
        this.setSize(0.35F, 0.3F);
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
