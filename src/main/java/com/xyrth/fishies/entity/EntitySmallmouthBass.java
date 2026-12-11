package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Smallmouth bass: a bronze, dark-barred bass of rocky temperate rivers. Fights hard and leaps now and then.
 */
public class EntitySmallmouthBass extends EntitySwimmingFish {

    public EntitySmallmouthBass(World world) {
        super(world);
        this.setSize(0.55F, 0.4F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 7.0D;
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

    /** Leaps out of the water now and then (about once a minute). */
    @Override
    protected int getJumpChance() {
        return 1200;
    }

    /** Lurks under cover by day, like pike and bass. */
    @Override
    public int getCoverStyle() {
        return COVER_UNDER;
    }
}
