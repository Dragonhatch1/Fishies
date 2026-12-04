package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/** River salmon: silver with a pink-red flush. Drops raw salmon. */
public class EntitySalmon extends EntitySwimmingFish {

    public EntitySalmon(World world) {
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
        return 0.028D;
    }

    @Override
    protected double getFleeRange() {
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 1;
    }
}
