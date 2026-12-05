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

import com.xyrth.fishies.entity.ai.AICrawfishFlee;
import com.xyrth.fishies.entity.ai.AICrawfishPinch;
import com.xyrth.fishies.entity.ai.AICrawfishWander;
import com.xyrth.fishies.spawn.FreshwaterHabitat;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * A small crawfish that walks along riverbeds. Unlike the fish it doesn't swim: it sinks and walks on the bottom, and
 * it can wander out onto land without drowning or suffocating.
 *
 * <p>
 * Neutral: it backs away from players who come close, but if you hit it, it chases you and pinches back.
 *
 * <p>
 * Rarely (1 in {@link #BLUE_CHANCE}) a crawfish spawns blue. A blue crawfish is more skittish, glows
 * faintly, gives off sparkles, and plays a looping sound for nearby players (handled on the client by
 * {@code BlueCrawfishSounds}). Like any mob, it only stays when you leave if it has a name tag.
 */
public class EntityCrawfish extends EntityCreature implements IFreshwaterLife {

    /** Pinch damage: half a heart. */
    public static final float PINCH_DAMAGE = 1.0F;

    /**
     * Speed multiplier on land. The AI speeds are tuned for walking underwater, where water drag slows everything down
     * a
     * lot; on land the same speeds would be faster than a zombie. This brings land wandering to a slow crawl and
     * fleeing
     * or chasing to about a player's walking speed.
     */
    private static final float LAND_SPEED_FACTOR = 0.16F;

    /** Each crawfish that spawns has a 1 in this many chance to be blue. Fixed on purpose: not in the config. */
    private static final int BLUE_CHANCE = 500;

    /** Data watcher slot for the blue flag, so clients know which texture, glow, sparkles and sound to use. */
    private static final int DATA_BLUE = 16;

    /**
     * Where this crawfish spawned (river or lake); decides which spawn cap it counts against. Crawfish from saves made
     * before lakes existed count as river crawfish.
     */
    private byte habitat = FreshwaterHabitat.RIVER;

    public EntityCrawfish(World world) {
        super(world);
        this.setSize(0.4F, 0.25F);
        this.tasks.addTask(0, new AICrawfishPinch(this, 3.0D));
        this.tasks.addTask(1, new AICrawfishFlee(this, 3.0D));
        this.tasks.addTask(2, new AICrawfishWander(this, 1.0D));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_BLUE, Byte.valueOf((byte) 0));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(4.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.25D);
    }

    // ---------------------------------------------------------------- blue variant

    public boolean isBlue() {
        return this.dataWatcher.getWatchableObjectByte(DATA_BLUE) != 0;
    }

    public void setBlue(boolean blue) {
        this.dataWatcher.updateObject(DATA_BLUE, Byte.valueOf((byte) (blue ? 1 : 0)));
    }

    /** How close a player can get before it backs away (halved for sneaking players). Blue ones notice you sooner. */
    public double getFleeRange() {
        return this.isBlue() ? 8.0D : 4.0D;
    }

    /** Blue ones back away 1.5x faster. */
    public double getFleeSpeedMultiplier() {
        return this.isBlue() ? 1.5D : 1.0D;
    }

    /** Called for natural spawns and spawn eggs: rolls the rare blue color. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (!this.worldObj.isRemote) {
            this.habitat = FreshwaterHabitat.classify(this);
            if (this.rand.nextInt(BLUE_CHANCE) == 0) {
                this.setBlue(true);
            }
        }
        return data;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Blue", this.isBlue());
        tag.setByte("FishiesHabitat", this.habitat);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setBlue(tag.getBoolean("Blue"));
        if (tag.hasKey("FishiesHabitat")) {
            this.habitat = tag.getByte("FishiesHabitat");
        }
    }

    /** Blue crawfish give off blue sparkles now and then (client side only). */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (this.worldObj.isRemote && this.isBlue() && this.rand.nextInt(6) == 0) {
            this.worldObj.spawnParticle(
                "magicCrit",
                this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                this.posY + this.rand.nextDouble() * this.height + 0.1D,
                this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                (this.rand.nextDouble() - 0.5D) * 0.1D,
                0.05D,
                (this.rand.nextDouble() - 0.5D) * 0.1D);
        }
    }

    // ---------------------------------------------------------------- basics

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
     * Natural spawns: river water between y 40 and 64, or lake water (any height, open sky), and not inside another
     * mob. It then sinks to the bottom.
     */
    @Override
    public boolean getCanSpawnHere() {
        return FreshwaterHabitat.canNaturallySpawn(this);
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
