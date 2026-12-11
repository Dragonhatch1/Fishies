package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Rainbow smelt: a tiny, see-through silver schooling fish of cold lakes. A live bait for the cold predators.
 */
public class EntityRainbowSmelt extends EntitySwimmingFish {

    public EntityRainbowSmelt(World world) {
        super(world);
        this.setSize(0.25F, 0.2F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 2.0D;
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
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
