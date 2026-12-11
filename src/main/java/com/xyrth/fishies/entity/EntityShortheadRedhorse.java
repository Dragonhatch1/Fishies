package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Shorthead redhorse: a bronze sucker of temperate rivers with a bright red tail. Feeds on the bottom.
 */
public class EntityShortheadRedhorse extends EntitySwimmingFish {

    public EntityShortheadRedhorse(World world) {
        super(world);
        this.setSize(0.55F, 0.35F);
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
