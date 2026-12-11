package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Bull trout: an olive char with pale yellow spots and white-edged fins, from fast, icy rivers.
 */
public class EntityBullTrout extends EntitySwimmingFish {

    public EntityBullTrout(World world) {
        super(world);
        this.setSize(0.6F, 0.4F);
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
