package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Alligator gar: a huge (about 2 blocks), toothy, rare fish of warm rivers and swamps. Drops 2 raw fish.
 *
 * <p>
 * Basking: it hangs almost still just under the surface for long stretches, moving only now and then (always to
 * another spot just under the surface). When a player comes near, it sinks away toward the bottom.
 */
public class EntityAlligatorGar extends EntitySwimmingFish {

    public EntityAlligatorGar(World world) {
        super(world);
        this.setSize(1.0F, 0.45F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 25.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.0035D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.022D;
    }

    @Override
    protected double getFleeRange() {
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 2;
    }

    /** Lingers a long time between moves (about 15 seconds on average). */
    @Override
    public int getWanderChance() {
        return 300;
    }

    /** Barely sways while basking. */
    @Override
    public double getIdleDriftStrength() {
        return 0.3D;
    }

    /** Basks just under the surface. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearSurface(spot);
    }

    /** Sinks away when disturbed. */
    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }
}
