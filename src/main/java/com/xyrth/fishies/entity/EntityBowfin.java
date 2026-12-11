package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Bowfin: a rare, ancient fish of temperate lakes with a long back fin and an eyespot on the tail. Like the
 * arapaima, it rises to the surface every so often to gulp air.
 */
public class EntityBowfin extends EntityArapaima {

    public EntityBowfin(World world) {
        super(world);
        this.setSize(0.8F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 12.0D;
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
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Gulps air like the arapaima, but never leaps. */
    @Override
    protected int getJumpChance() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 1;
    }
}
