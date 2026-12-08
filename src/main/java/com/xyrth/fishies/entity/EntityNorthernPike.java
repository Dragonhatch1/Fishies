package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Northern pike: a long, duck-billed ambush fish. Cold lakes.
 *
 * <p>
 * Ambush behavior: it holds still in one spot for long stretches (about 20 seconds on average between moves) and
 * lets you get fairly close, then darts off very fast. Drops 2 raw fish.
 */
public class EntityNorthernPike extends EntitySwimmingFish {

    public EntityNorthernPike(World world) {
        super(world);
        this.setSize(0.6F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.05D;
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

    /** Barely sways while lurking. */
    @Override
    public double getIdleDriftStrength() {
        return 0.25D;
    }

    /** Holds still much longer than other fish between moves. */
    @Override
    public int getWanderChance() {
        return 400;
    }

    /** Hides under docks, lily pads and overhangs by day. */
    @Override
    public int getCoverStyle() {
        return COVER_UNDER;
    }
}
