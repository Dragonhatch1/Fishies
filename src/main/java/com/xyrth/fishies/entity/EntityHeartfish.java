package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Heartfish: a round red fish of the blood pools that pulses like a beating heart (made up). Rare. Eating it
 * gives Regeneration.
 */
public class EntityHeartfish extends EntitySwimmingFish {

    public EntityHeartfish(World world) {
        super(world);
        this.setSize(0.4F, 0.4F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.BLOOD;
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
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

    /** Client: how far into a heartbeat it is (0-1), for the pulsing model. Two quick beats, then a rest. */
    public float getHeartbeat(float partialTicks) {
        float t = ((this.ticksExisted + partialTicks) % 24.0F) / 24.0F;
        if (t < 0.12F) {
            return t / 0.12F;
        }
        if (t < 0.24F) {
            return 1.0F - (t - 0.12F) / 0.12F;
        }
        if (t < 0.34F) {
            return 0.7F * (t - 0.24F) / 0.1F;
        }
        if (t < 0.44F) {
            return 0.7F * (1.0F - (t - 0.34F) / 0.1F);
        }
        return 0.0F;
    }
}
