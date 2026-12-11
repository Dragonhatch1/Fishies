package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Visceral angler: a pale anglerfish of deep blood pools that dangles an eyeball on a long lure in front of its
 * face (made up). Legendary.
 */
public class EntityVisceralAngler extends EntitySwimmingFish {

    public EntityVisceralAngler(World world) {
        super(world);
        this.setSize(0.9F, 0.7F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.BLOOD;
    }

    @Override
    protected double getMaxHealthValue() {
        return 30.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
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
