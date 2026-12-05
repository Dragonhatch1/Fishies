package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * American shad: a sleek, silver river fish with a dark shoulder spot. Spawns in bigger groups (4-6) in temperate
 * rivers. Drops raw fish.
 */
public class EntityAmericanShad extends EntitySwimmingFish {

    public EntityAmericanShad(World world) {
        super(world);
        this.setSize(0.45F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
