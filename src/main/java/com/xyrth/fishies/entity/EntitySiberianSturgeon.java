package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Siberian sturgeon: the giant sturgeon of cold lakes, slate-brown with a cream belly, five rows of white bony plates
 * and a pointed snout. Legendary; takes cold live bait (rainbow smelt, slimy sculpin). Drops 3 raw fish.
 * <p>
 * Bottom-dweller like the lake sturgeon: it cruises slowly along the lake bed, and breaches now and then.
 */
public class EntitySiberianSturgeon extends EntitySwimmingFish {

    public EntitySiberianSturgeon(World world) {
        super(world);
        this.setSize(1.3F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 34.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.022D;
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
    protected int getDropCount() {
        return 3;
    }

    /** A rare breach, about every 6 minutes. */
    @Override
    protected int getJumpChance() {
        return 7200;
    }

    @Override
    protected double getJumpPower() {
        return 0.5D;
    }

    @Override
    protected double getJumpForward() {
        return 0.2D;
    }

    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
