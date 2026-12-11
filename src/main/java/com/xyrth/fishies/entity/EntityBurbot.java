package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Burbot: the freshwater cod, long and mottled with a chin whisker, lurking on the bottom of cold lakes. Bites
 * mostly at night.
 */
public class EntityBurbot extends EntitySwimmingFish {

    public EntityBurbot(World world) {
        super(world);
        this.setSize(0.8F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.025D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Bites mostly after dark: far keener at night, rarely by day. */
    @Override
    public float getBiteChanceMultiplier() {
        return this.worldObj.isDaytime() ? 0.25F : 1.5F;
    }

    /** Keeps to the bottom. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
