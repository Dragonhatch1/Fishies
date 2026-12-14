package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Zander: a glassy-eyed, barred perch of temperate rivers with fangs, a dusk hunter. Rare; takes chub (river live
 * bait) or bluegill and perch.
 */
public class EntityZander extends EntitySwimmingFish {

    public EntityZander(World world) {
        super(world);
        this.setSize(0.55F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Hunts near the bottom by day. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return this.worldObj.isDaytime() ? spotNearBottom(spot) : spot;
    }
}
