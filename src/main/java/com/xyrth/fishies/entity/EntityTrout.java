package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/** A small, quick, speckled river trout. Drops raw fish. */
public class EntityTrout extends EntitySwimmingFish {

    public EntityTrout(World world) {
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
        return 6.0D;
    }

    /** Small hops about every 30 seconds (3x as often at dawn and dusk). */
    @Override
    protected int getJumpChance() {
        return 600;
    }

    /** Trout feed at the surface around sunrise and sunset, so they jump about 3x as often then. */
    @Override
    protected float getJumpChanceMultiplier() {
        long time = this.worldObj.getWorldTime() % 24000L;
        boolean dawn = time >= 22500L || time <= 1500L;
        boolean dusk = time >= 11500L && time <= 14000L;
        return dawn || dusk ? 3.0F : 1.0F;
    }

    @Override
    protected double getJumpPower() {
        return 0.35D;
    }

    @Override
    protected double getJumpForward() {
        return 0.2D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
