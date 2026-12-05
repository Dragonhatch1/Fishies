package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Chinese mitten crab: a river crab with furry claws. Temperate rivers and lakes, in groups of 2-4. It backs away from
 * players and scuttles off fast if hurt; it never pinches.
 */
public class EntityMittenCrab extends EntityCrustacean {

    public EntityMittenCrab(World world) {
        super(world);
        this.setSize(0.45F, 0.3F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 5.0D;
    }

    @Override
    public boolean canPinch() {
        return false;
    }

    /** Notices players a little sooner than the crawfish. */
    @Override
    public double getFleeRange() {
        return 5.0D;
    }
}
