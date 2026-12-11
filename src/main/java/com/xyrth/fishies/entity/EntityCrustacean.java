package com.xyrth.fishies.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.compat.GTPollution;
import com.xyrth.fishies.entity.ai.AICrawfishFlee;
import com.xyrth.fishies.entity.ai.AICrawfishPinch;
import com.xyrth.fishies.entity.ai.AICrawfishWander;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.item.ItemFishiesFood;
import com.xyrth.fishies.spawn.FreshwaterHabitat;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * Base class for crustaceans that walk along the bottom (crawfish, signal crayfish, mitten crab, giant river prawn,
 * tadpole shrimp). They don't swim: they sink and walk on the riverbed or lake bed, and can wander out onto land
 * without drowning.
 *
 * <p>
 * All of them back away from players who come close. Species that {@link #canPinch() pinch} chase whoever hurts them
 * and pinch back; the others flee faster instead. When killed they drop their own raw item (cooked if burning).
 */
public abstract class EntityCrustacean extends EntityCreature implements IFreshwaterLife {

    /**
     * Speed multiplier on land. The AI speeds are tuned for walking underwater, where water drag slows everything down
     * a
     * lot; on land the same speeds would be faster than a zombie. This brings land wandering to a slow crawl and
     * fleeing
     * or chasing to about a player's walking speed.
     */
    private static final float LAND_SPEED_FACTOR = 0.16F;

    /**
     * Where it spawned (river or lake); decides which spawn cap it counts against. Crawfish from saves made before
     * lakes
     * existed count as river crawfish.
     */
    private byte habitat = FreshwaterHabitat.RIVER;

    public EntityCrustacean(World world) {
        super(world);
        if (canPinch()) {
            this.tasks.addTask(0, new AICrawfishPinch(this, 3.0D));
        }
        this.tasks.addTask(1, new AICrawfishFlee(this, 3.0D));
        this.tasks.addTask(2, new AICrawfishWander(this, 1.0D));
    }

    // ---------------------------------------------------------------- per-species settings

    protected abstract double getMaxHealthValue();

    /**
     * True if it tucks itself under ledges, overhangs and other cover on the bottom by day (crawfish and crayfish).
     * Default false.
     */
    public boolean hidesUnderCover() {
        return false;
    }

    /** True if it chases and pinches whatever hurts it (neutral); false if it just flees. */
    public abstract boolean canPinch();

    /** Pinch damage, for species that pinch. Half a heart by default. */
    public float getPinchDamage() {
        return 1.0F;
    }

    /** How close a player can get before it backs away (halved for sneaking players). */
    public double getFleeRange() {
        return 4.0D;
    }

    /** Speed multiplier while backing away. */
    public double getFleeSpeedMultiplier() {
        return 1.0D;
    }

    // ---------------------------------------------------------------- basics

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(getMaxHealthValue());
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

    /**
     * Drops its own raw item (cooked if it died burning; blue crawfish drop blue crawfish), plus up to one more per
     * Looting level.
     */
    @Override
    protected void dropFewItems(boolean hitByPlayer, int lootingLevel) {
        FishiesFood food = FishiesFood.forEntity(this);
        if (food == null) {
            return;
        }
        int count = 1 + (lootingLevel > 0 ? this.rand.nextInt(lootingLevel + 1) : 0);
        ItemFishiesFood item = this.isBurning() ? CommonProxy.cookedFish : CommonProxy.rawFish;
        this.entityDropItem(item.stackOf(food, count), 0.0F);
    }

    /**
     * Natural spawns: river water between y 40 and 64, or lake water (any height, open sky), and not inside another
     * mob. It then sinks to the bottom.
     */
    @Override
    public boolean getCanSpawnHere() {
        return FreshwaterHabitat.canNaturallySpawn(this);
    }

    // ---------------------------------------------------------------- habitat and spawn caps

    /** Called for natural spawns and spawn eggs: remembers whether it's a river or lake creature. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (!this.worldObj.isRemote) {
            this.habitat = FreshwaterHabitat.classify(this);
        }
        return data;
    }

    @Override
    public byte getHabitat() {
        return this.habitat;
    }

    /** Only counts against the lake cap, and only if it spawned in a lake. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        if (FreshwaterHabitat.isFishiesCategory(type)) {
            return FreshwaterHabitat.countsAs(type, this.habitat);
        }
        return super.isCreatureType(type, forSpawnCount);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("FishiesHabitat", this.habitat);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("FishiesHabitat")) {
            this.habitat = tag.getByte("FishiesHabitat");
        }
    }

    // ---------------------------------------------------------------- movement

    /**
     * Vanilla's water check trims 0.4 blocks off the top and bottom of the hitbox, which only works for mobs at least
     * 0.8 blocks tall. Crustaceans are much flatter, so vanilla would think they're on land. This checks the whole
     * hitbox.
     */
    @Override
    public boolean handleWaterMovement() {
        if (this.worldObj
            .handleMaterialAcceleration(this.boundingBox.contract(0.001D, 0.001D, 0.001D), Material.water, this)
            && FreshwaterHabitat
                .touchesVanillaWater(this.worldObj, this.boundingBox.contract(0.001D, 0.001D, 0.001D))) {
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

    /**
     * Crustaceans never suffocate inside blocks: on soft floors like Biomes O' Plenty mud they sink in up to their
     * eyes. They just crawl slowly through it instead.
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.inWall) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    /** Sinking through a block with no floor (quicksand): climb back up out of it. */
    @Override
    public void onLivingUpdate() {
        if (!this.worldObj.isRemote && FreshwaterHabitat.isSinkingThrough(this)) {
            this.motionY = Math.max(this.motionY, 0.12D);
        }
        super.onLivingUpdate();
    }

    /** Water it can walk into (with GregTech, not into a badly polluted chunk from a cleaner one). */
    public boolean isWaterAt(int x, int y, int z) {
        return FreshwaterHabitat.isVanillaWater(this.worldObj, x, y, z) && !GTPollution.avoids(this, x, z);
    }

    /** The pinch (only used by species that pinch). */
    @Override
    public boolean attackEntityAsMob(Entity target) {
        this.swingItem();
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), getPinchDamage());
    }
}
