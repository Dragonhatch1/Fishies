package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Cave crayfish: a ghost-white, eyeless crayfish that walks the floors of cave pools. A cave bait. Neutral, like the
 * crawfish: it backs away from players, but pinches back (half a heart) if you hit it.
 */
public class EntityCaveCrayfish extends EntityCrustacean {

    public EntityCaveCrayfish(World world) {
        super(world);
        this.setSize(0.4F, 0.25F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
    }

    @Override
    public boolean canPinch() {
        return true;
    }
}
