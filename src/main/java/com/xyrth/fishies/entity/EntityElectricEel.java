package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import com.xyrth.fishies.spawn.IFreshwaterLife;

import net.minecraft.world.World;

/**
 * Electric eel: a long, thick, dark swamp eel with an orange throat. Anything that touches it gets a jolt (a heart
 * of damage, once a second), and it shocks the angler when hooked. Rare; takes bala shark (warm live bait) or crawfish.
 * Drops 2 raw fish.
 */
public class EntityElectricEel extends EntitySwimmingFish {

    public EntityElectricEel(World world) {
        super(world);
        this.setSize(0.9F, 0.3F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 16.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 2;
    }

    /** Damage from a jolt: half a heart is 1. */
    private static final float JOLT_DAMAGE = 2.0F;
    /** Shock on being hooked. */
    private static final float HOOK_SHOCK_DAMAGE = 3.0F;

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && this.isEntityAlive() && this.ticksExisted % 20 == 0) {
            joltTouching();
        }
    }

    /** Jolts whatever is touching it (not other water creatures, or creative players). */
    private void joltTouching() {
        List<?> touching = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.2D, 0.2D, 0.2D));
        boolean zapped = false;
        for (Object object : touching) {
            if (!(object instanceof EntityLivingBase) || object instanceof IFreshwaterLife) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) object;
            if (living instanceof EntityPlayer && ((EntityPlayer) living).capabilities.disableDamage) {
                continue;
            }
            zapped |= living.attackEntityFrom(DamageSource.causeMobDamage(this), JOLT_DAMAGE);
        }
        if (zapped) {
            this.playSound("fire.ignite", 0.6F, 1.8F);
        }
    }

    /** Hooked: it shocks the angler down the line. */
    @Override
    public void onHooked(EntityPlayer angler) {
        if (angler != null && !angler.capabilities.disableDamage) {
            angler.attackEntityFrom(DamageSource.causeMobDamage(this), HOOK_SHOCK_DAMAGE);
        }
        this.playSound("fire.ignite", 1.0F, 1.6F);
    }
}
