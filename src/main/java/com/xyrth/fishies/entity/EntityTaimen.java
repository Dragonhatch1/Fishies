package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Taimen: the giant trout of cold rivers, copper with dark spots and a red tail. Legendary; takes live bait.
 * Drops 3 raw fish.
 */
public class EntityTaimen extends EntitySwimmingFish {

    public EntityTaimen(World world) {
        super(world);
        this.setSize(1.2F, 0.6F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 30.0D;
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

    @Override
    protected int getDropCount() {
        return 3;
    }
}
