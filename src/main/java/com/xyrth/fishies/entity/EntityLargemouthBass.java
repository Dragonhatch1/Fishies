package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Largemouth bass: a medium, green lake fish with a dark stripe along its side. Temperate lakes. Drops raw fish.
 */
public class EntityLargemouthBass extends EntitySwimmingFish {

    public EntityLargemouthBass(World world) {
        super(world);
        this.setSize(0.5F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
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

    /** Hides under docks, lily pads and overhangs by day. */
    @Override
    public int getCoverStyle() {
        return COVER_UNDER;
    }
}
