package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Goliath tigerfish: a big, striped, red-finned predator of warm lakes with a mouth full of exposed fangs. Rare;
 * takes bala shark (warm live bait) or bluegill and perch, and fights hard. Drops 2 raw fish.
 */
public class EntityGoliathTigerfish extends EntitySwimmingFish {

    public EntityGoliathTigerfish(World world) {
        super(world);
        this.setSize(0.8F, 0.55F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 20.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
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

    @Override
    protected int getDropCount() {
        return 2;
    }
}
