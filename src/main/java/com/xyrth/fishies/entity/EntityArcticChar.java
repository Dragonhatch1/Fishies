package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Arctic char: the most colourful cold fish, with a red-orange belly and white-edged fins. Rare; only in cold
 * lakes.
 */
public class EntityArcticChar extends EntitySwimmingFish {

    public EntityArcticChar(World world) {
        super(world);
        this.setSize(0.55F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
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
}
