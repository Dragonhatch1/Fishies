package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Red-bellied pacu: a deep-bodied piranha cousin of warm lakes with a red belly and blunt, human-like teeth. It eats
 * fruit and nuts rather than meat. Rare; takes bread (or corn) and shrimp.
 */
public class EntityRedBelliedPacu extends EntitySwimmingFish {

    public EntityRedBelliedPacu(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
