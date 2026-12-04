package com.xyrth.fishies.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AICrawfishFlee;
import com.xyrth.fishies.entity.ai.AICrawfishPinch;
import com.xyrth.fishies.entity.ai.AICrawfishWander;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * A small crawfish that walks along riverbeds. Unlike the fish it doesn't swim: it sinks and walks on the bottom, and
 * it can wander out onto land without drowning or suffocating.
 *
 * <p>
 * Neutral: it backs away from players who come close, but if you hit it, it chases you and pinches back.
 */
public class EntityCrawfish extends EntityCreature implements IFreshwaterLife {

    /** Pinch damage: 1 heart. */
    public static final float PINCH_DAMAGE = 1.0F;

    /**
     * Speed multiplier on land. The AI speeds are tuned for walking underwater, where water drag slows everything down a
     * lot; on land the same speeds would be faster than a zombie. This brings land wandering to a slow crawl and fleeing
     * or chasing to about a player's walking speed.
     */
    private static final float LAND_SPEED_FACTOR = 0.16F;

    public EntityCrawfish(World world) {
        super(world);
        this.setSize(0.4F, 0.25F);
        this.tasks.addTask(0, new AICrawfishPinch(this, 3.0D));
        this.tasks.addTask(1, new AICrawfishFlee(this, 3.0D, 4.0D));
        this.tasks.addTask(2, new AICrawfishWander(this, 1.0D));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(4.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.25D);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean allowLeashing() {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 1 + this.worldObj.rand.nextInt(3);
    }

    /** Spawns only in water between y 40 and 64, and not inside another mob. It then sinks to the bottom. */
    @Override
    public boolean getCanSpawnHere() {
        return this.posY > 40.0D && this.posY < 64.0D
            && isWaterAt(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
            && this.worldObj.checkNoEntityCollision(this.boundingBox);
    }

    /**
     * Vanilla's water check trims 0.4 blocks off the top and bottom of the hitbox, which only works for mobs at least
     * 0.8 blocks tall. The crawfish is 0.25 tall, so vanilla would think it's on land. This checks the whole hitbox.
     */
    @Override
    public boolean handleWaterMovement() {
        if (this.worldObj
            .handleMaterialAcceleration(this.boundingBox.contract(0.001D, 0.001D, 0.001D), Material.water, this)) {
            this.fallDistance = 0.0F;
            this.inWater = true;
            this.extinguish();
        } else {
            this.inWater = false;
        }
        return this.inWater;
    }

    /** Walks much slower on land than underwater (see {@link #LAND_SPEED_FACTOR}). */
    @Override
    public void setAIMoveSpeed(float speed) {
        super.setAIMoveSpeed(this.isInWater() ? speed : speed * LAND_SPEED_FACTOR);
    }

    public boolean isWaterAt(int x, int y, int z) {
        return this.worldObj.getBlock(x, y, z)
            .getMaterial() == Material.water;
    }

    /** The pinch. */
    @Override
    public boolean attackEntityAsMob(Entity target) {
        this.swingItem();
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), PINCH_DAMAGE);
    }
}
