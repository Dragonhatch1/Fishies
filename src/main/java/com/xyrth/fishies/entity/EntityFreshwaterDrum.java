package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Freshwater drum: a silvery, hump-backed river fish of temperate and warm rivers and swamps. Drops raw fish.
 *
 * <p>
 * Bottom-feeder: wherever it wanders to, it stays just above the riverbed.
 */
public class EntityFreshwaterDrum extends EntitySwimmingFish {

    public EntityFreshwaterDrum(World world) {
        super(world);
        this.setSize(0.55F, 0.45F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.0045D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.028D;
    }

    @Override
    protected double getFleeRange() {
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
