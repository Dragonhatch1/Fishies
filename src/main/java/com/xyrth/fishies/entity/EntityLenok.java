package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Lenok: a spotted, gold-flanked trout of cold Siberian rivers. Rare; takes slimy sculpin (cold live bait) and
 * insects.
 */
public class EntityLenok extends EntitySwimmingFish {

    public EntityLenok(World world) {
        super(world);
        this.setSize(0.45F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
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
