package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Arctic grayling: a silver-purple fish of cold rivers with a huge, spotted sail of a dorsal fin. Rises to
 * insects; leaps now and then.
 */
public class EntityArcticGrayling extends EntitySwimmingFish {

    public EntityArcticGrayling(World world) {
        super(world);
        this.setSize(0.45F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 5.0D;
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

    /** Leaps out of the water now and then (about once a minute). */
    @Override
    protected int getJumpChance() {
        return 1200;
    }
}
