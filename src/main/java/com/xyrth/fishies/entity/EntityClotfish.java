package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Clotfish: a lumpy dark-red bottom-feeder of Biomes O' Plenty blood pools (made up). Common. Raw, it gives
 * Nausea.
 */
public class EntityClotfish extends EntitySwimmingFish {

    public EntityClotfish(World world) {
        super(world);
        this.setSize(0.45F, 0.35F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.BLOOD;
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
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
