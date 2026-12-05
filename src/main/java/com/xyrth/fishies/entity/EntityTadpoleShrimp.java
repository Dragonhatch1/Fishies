package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Tadpole shrimp (Triops): a rare, prehistoric-looking pond crustacean with a flat shield and two tail filaments.
 * Temperate and warm ponds only (about 1 in 20 spawns there). It backs away from players and flees if hurt.
 */
public class EntityTadpoleShrimp extends EntityCrustacean {

    public EntityTadpoleShrimp(World world) {
        super(world);
        this.setSize(0.35F, 0.15F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 2.0D;
    }

    @Override
    public boolean canPinch() {
        return false;
    }

    /** Lets you get quite close before it shuffles away. */
    @Override
    public double getFleeRange() {
        return 3.0D;
    }
}
