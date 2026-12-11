package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Giant freshwater stingray: a legendary, enormous stingray (a disc nearly 2 blocks across) of warm rivers and deep
 * warm lakes. It hugs the bottom, stings hard if touched (Poison II for 6 seconds), and when hooked it clamps itself
 * to the riverbed. Takes worms, shrimp and crawfish; drops 4 raw fish.
 */
public class EntityGiantFreshwaterStingray extends EntityStingray {

    public EntityGiantFreshwaterStingray(World world) {
        super(world);
        this.setSize(1.6F, 0.4F);
    }

    @Override
    protected int getStingAmplifier() {
        return 1;
    }

    @Override
    protected int getStingTicks() {
        return 120;
    }

    @Override
    public boolean buriesItself() {
        return false;
    }

    @Override
    protected double getMaxHealthValue() {
        return 50.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.018D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getAwakeWanderChance() {
        return 200;
    }

    @Override
    protected int getDropCount() {
        return 4;
    }
}
