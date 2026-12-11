package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Chub: a big-scaled, silver-bronze river fish with orange-red lower fins. Eats almost anything.
 */
public class EntityChub extends EntitySwimmingFish {

    public EntityChub(World world) {
        super(world);
        this.setSize(0.45F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 5.0D;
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
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
