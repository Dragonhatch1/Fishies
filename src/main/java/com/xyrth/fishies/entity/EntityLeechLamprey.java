package com.xyrth.fishies.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.entity.ai.AIPredatorHunt;
import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Leech lamprey: a sucker-mouthed eel of Biomes O' Plenty blood pools (made up). It goes for players and mobs in the
 * blood within 6 blocks and latches on, draining half a heart (see the config) every 2 seconds. It lets go when it's
 * hit, when its victim leaves the blood or gets into a boat, or on Peaceful (see {@link AIPredatorHunt#canAttack}).
 */
public class EntityLeechLamprey extends EntitySwimmingFish implements IWaterBiter {

    /** Ticks between drains while latched: 2 seconds. */
    private static final int DRAIN_INTERVAL = 40;
    /** Lets go if its victim gets further than this (blocks) away somehow, e.g. teleporting. */
    private static final double LATCH_BREAK_DISTANCE = 3.0D;

    /** Server: what it's latched onto, or null. */
    private EntityLivingBase latched;
    private int drainTimer;
    /** Which side of the victim it hangs on (radians around it). */
    private float latchAngle;

    public EntityLeechLamprey(World world) {
        super(world);
        this.setSize(0.35F, 0.25F);
        // Ahead of fleeing: it doesn't run from something it's after.
        this.tasks.addTask(0, new AIPredatorHunt(this, 6.0D, 10.0D, 20));
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.BLOOD;
    }

    /** Reaching its prey: latches on (server side). */
    @Override
    public void bite(EntityLivingBase target) {
        if (this.latched != null) {
            return;
        }
        this.latched = target;
        this.drainTimer = DRAIN_INTERVAL;
        this.latchAngle = this.rand.nextFloat() * (float) Math.PI * 2.0F;
        this.playSound("mob.slime.attack", 0.6F, 0.6F);
    }

    /** True while it's latched onto something (server side). */
    public boolean isLatched() {
        return this.latched != null;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote || this.latched == null) {
            return;
        }
        EntityLivingBase victim = this.latched;
        if (!this.isEntityAlive() || !AIPredatorHunt.canAttack(this, victim)
            || this.getDistanceSqToEntity(victim) > LATCH_BREAK_DISTANCE * LATCH_BREAK_DISTANCE) {
            this.latched = null;
            return;
        }
        // Hang on to its side, facing in.
        double reach = victim.width * 0.5D + this.width * 0.4D;
        double x = victim.posX + MathHelper.cos(this.latchAngle) * reach;
        double z = victim.posZ + MathHelper.sin(this.latchAngle) * reach;
        this.setPosition(x, victim.posY + victim.height * 0.35D, z);
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
        this.swimYaw = (float) (-Math.atan2(victim.posX - x, victim.posZ - z) * 180.0D / Math.PI);

        if (--this.drainTimer <= 0) {
            this.drainTimer = DRAIN_INTERVAL;
            if (victim.attackEntityFrom(DamageSource.causeMobDamage(this), Config.lampreyDrainDamage)) {
                this.playSound("random.drink", 0.4F, 0.6F + this.rand.nextFloat() * 0.2F);
            }
        }
    }

    /** Hit: lets go and bolts away from whoever hit it. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.worldObj.isRemote && this.latched != null) {
            this.latched = null;
            if (source.getEntity() != null) {
                this.spook(source.getEntity().posX, source.getEntity().posZ);
            }
        }
        return hurt;
    }

    /** A hunter: doesn't run from swimmers. */
    @Override
    protected double getFleeRange() {
        return 0.0D;
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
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
    protected int getDropFishType() {
        return 0;
    }
}
