package com.xyrth.fishies.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Freshwater jellyfish: a tiny, see-through jelly that drifts and pulses through calm temperate lakes in small groups.
 * Harmless, and it can't be caught: there's no item for it, and it drops nothing.
 */
public class EntityFreshwaterJellyfish extends EntitySwimmingFish {

    /** Ticks between pulses (matches the model's pulse). */
    private static final int PULSE_TICKS = 50;
    /** Upward push from each pulse while idle. */
    private static final double PULSE_LIFT = 0.02D;

    public EntityFreshwaterJellyfish(World world) {
        super(world);
        this.setSize(0.3F, 0.3F);
    }

    /** See-through: no shiny variant. */
    @Override
    public boolean canBeShiny() {
        return false;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        // Each pulse gives a little lift while it's just drifting, so it bobs instead of hanging still.
        if (!this.worldObj.isRemote && this.isInWater()
            && !this.hasSwimTarget()
            && (this.ticksExisted + this.getEntityId() * 7) % PULSE_TICKS == 0) {
            this.motionY += PULSE_LIFT;
        }
    }

    @Override
    protected double getMaxHealthValue() {
        return 2.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.0015D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.003D;
    }

    /** Doesn't notice players at all. */
    @Override
    protected double getFleeRange() {
        return 0.0D;
    }

    @Override
    public int getWanderChance() {
        return 120;
    }

    @Override
    public double getIdleDriftStrength() {
        return 0.5D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Drops nothing. */
    @Override
    protected void dropFewItems(boolean hitByPlayer, int lootingLevel) {}

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 0;
    }
}
