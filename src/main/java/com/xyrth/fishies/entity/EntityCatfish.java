package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/** A big, slow, whiskered bottom fish. Less skittish than salmon and trout. Drops raw fish. */
public class EntityCatfish extends EntitySwimmingFish {

    public EntityCatfish(World world) {
        super(world);
        this.setSize(0.8F, 0.45F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.0035D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.018D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Hides under docks, lily pads and overhangs by day. */
    @Override
    public int getCoverStyle() {
        return COVER_UNDER;
    }
}
