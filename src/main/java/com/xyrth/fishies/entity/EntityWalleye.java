package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Walleye: a medium, olive-gold fish with big glassy eyes. Cold lakes. Drops raw fish.
 */
public class EntityWalleye extends EntitySwimmingFish {

    public EntityWalleye(World world) {
        super(world);
        this.setSize(0.5F, 0.35F);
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
}
