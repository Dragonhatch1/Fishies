package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Golomyanka (Baikal oilfish): a small, see-through pink fish of deep cold lakes, shaped like a tadpole. Rare; keeps
 * to the depths. Takes signal crayfish.
 */
public class EntityGolomyanka extends EntitySwimmingFish {

    public EntityGolomyanka(World world) {
        super(world);
        this.setSize(0.3F, 0.25F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 3.0D;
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
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Keeps to the deep water. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
