package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Giant river prawn: a big prawn with long blue claws. Warm rivers, swamps and lakes. Neutral: it backs away from
 * players, but pinches back (half a heart) if you hit it.
 */
public class EntityGiantRiverPrawn extends EntityCrustacean {

    public EntityGiantRiverPrawn(World world) {
        super(world);
        this.setSize(0.5F, 0.3F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    public boolean canPinch() {
        return true;
    }
}
