package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIPredatorHunt;

/**
 * A freshwater stingray: a flat disc that keeps to the bottom and stings whatever touches it with poison. Players in a
 * boat, creative players and players on Peaceful are left alone (see {@link AIPredatorHunt#canAttack}).
 */
public abstract class EntityStingray extends EntitySwimmingFish {

    /** Ticks between stings. */
    private static final int STING_COOLDOWN = 20;

    private int stingCooldown;
    /** Client: ticks it has lain still. */
    private int restTicks;
    private int prevRestTicks;

    public EntityStingray(World world) {
        super(world);
    }

    /** Poison strength of the sting (0 = Poison I). */
    protected abstract int getStingAmplifier();

    /** How long the sting's poison lasts (ticks). */
    protected abstract int getStingTicks();

    /** Whether it settles half into the sand when it lies still. */
    public abstract boolean buriesItself();

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            this.prevRestTicks = this.restTicks;
            boolean still = Math.abs(this.motionX) + Math.abs(this.motionZ) < 0.006D && this.isInWater()
                && this.getBaitHook() == null;
            this.restTicks = still ? Math.min(this.restTicks + 1, 60) : Math.max(this.restTicks - 4, 0);
            return;
        }
        if (this.stingCooldown > 0) {
            --this.stingCooldown;
        } else if (this.isEntityAlive() && this.isInWater()) {
            stingTouching();
        }
    }

    /** Stings everything touching it, above or beside (stepping on it counts). */
    private void stingTouching() {
        List<?> touching = this.worldObj
            .getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(0.15D, 0.4D, 0.15D));
        boolean stung = false;
        for (Object object : touching) {
            EntityLivingBase living = (EntityLivingBase) object;
            if (!AIPredatorHunt.canAttack(this, living) || living.isPotionActive(Potion.poison)) {
                continue;
            }
            living.addPotionEffect(new PotionEffect(Potion.poison.id, getStingTicks(), getStingAmplifier()));
            stung = true;
        }
        if (stung) {
            this.playSound("random.bow", 0.5F, 1.8F);
        }
        this.stingCooldown = stung ? STING_COOLDOWN : 4;
    }

    /** Client: how far it has settled into the sand, between ticks (0-1). */
    public float getBury(float partialTicks) {
        if (!buriesItself()) {
            return 0.0F;
        }
        float ticks = this.prevRestTicks + (this.restTicks - this.prevRestTicks) * partialTicks;
        return Math.max(0.0F, Math.min(1.0F, (ticks - 20.0F) / 30.0F));
    }

    /** Keeps to the bottom. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
