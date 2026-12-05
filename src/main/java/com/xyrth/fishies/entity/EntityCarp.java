package com.xyrth.fishies.entity;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Carp: a big, slow, bronze-gold fish. Temperate lakes. Drops 2 raw fish.
 *
 * <p>
 * Bottom-feeder: wherever it wanders to, it stays just above the lake bottom.
 */
public class EntityCarp extends EntitySwimmingFish {

    public EntityCarp(World world) {
        super(world);
        this.setSize(0.7F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.0035D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.02D;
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
        return 2;
    }

    /** Moves the wander spot down to just above the bottom of the water. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        int x = MathHelper.floor_double(spot[0]);
        int y = MathHelper.floor_double(spot[1]);
        int z = MathHelper.floor_double(spot[2]);
        while (y > 1 && isWaterAt(x + 0.5D, y - 1, z + 0.5D)) {
            --y;
        }
        spot[1] = y + 0.1D;
        return spot;
    }
}
