package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Chain pickerel: a slim little pike of temperate lakes with a dark chain pattern, an ambusher. Rare; takes bluegill
 * or perch.
 */
public class EntityChainPickerel extends EntitySwimmingFish {

    public EntityChainPickerel(World world) {
        super(world);
        this.setSize(0.6F, 0.3F);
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
        return 0.04D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
