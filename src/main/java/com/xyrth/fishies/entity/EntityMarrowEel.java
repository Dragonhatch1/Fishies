package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Marrow eel: a pale, bony eel of the blood pools with a ridge of vertebrae down its back (made up). Rare; takes
 * clotfish (blood live bait) or rotten flesh.
 */
public class EntityMarrowEel extends EntitySwimmingFish {

    public EntityMarrowEel(World world) {
        super(world);
        this.setSize(0.8F, 0.25F);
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

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.BLOOD;
    }
}
