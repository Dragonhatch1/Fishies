package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Ocellate river stingray (motoro): a brown, orange-spotted stingray of warm rivers and lakes. It lies half-buried on
 * the bottom (once buried, it stays put until a player comes within a block), and anything that steps or swims onto it
 * gets stung: Poison I for 4 seconds. Takes worms and shrimp.
 */
public class EntityMotoroStingray extends EntityStingray {

    public EntityMotoroStingray(World world) {
        super(world);
        this.setSize(0.6F, 0.2F);
    }

    @Override
    protected int getStingAmplifier() {
        return 0;
    }

    @Override
    protected int getStingTicks() {
        return 80;
    }

    @Override
    public boolean buriesItself() {
        return true;
    }

    /** Once buried it stays buried until a player comes within 1 block (or it's hurt, or a bait reaches it). */
    @Override
    public boolean staysBuried() {
        return true;
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.025D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getAwakeWanderChance() {
        return 160;
    }
}
