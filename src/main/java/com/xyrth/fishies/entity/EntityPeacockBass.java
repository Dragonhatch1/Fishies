package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Peacock bass: a bright yellow-green fish with dark bars and an eye-spot on its tail. Warm lakes. Drops raw fish.
 */
public class EntityPeacockBass extends EntitySwimmingFish {

    public EntityPeacockBass(World world) {
        super(world);
        this.setSize(0.5F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.032D;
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
