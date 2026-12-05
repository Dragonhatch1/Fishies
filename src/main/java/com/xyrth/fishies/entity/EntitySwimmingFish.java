package com.xyrth.fishies.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIFishFlee;
import com.xyrth.fishies.entity.ai.AIFishWander;
import com.xyrth.fishies.spawn.FreshwaterHabitat;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * Base class for fish that swim freely in water (every Fishies fish; the crawfish walks instead).
 *
 * <p>
 * Minecraft's path-finding doesn't work in water, so fish steer themselves: the AI tasks pick a "swim target" in
 * nearby water, and every tick the fish accelerates toward it. In water there's no gravity and steady drag, so fish
 * drift to a stop when they have nowhere to go. Out of water they flop around and slowly suffocate, like squid.
 */
public abstract class EntitySwimmingFish extends EntityCreature implements IFreshwaterLife {

    /** Body direction used for rendering, worked out from the fish's motion on both sides. */
    public float swimYaw;
    public float prevSwimYaw;
    public float swimPitch;
    public float prevSwimPitch;

    private boolean hasSwimTarget;
    private double swimTargetX;
    private double swimTargetY;
    private double swimTargetZ;
    private double swimAcceleration;
    /** The AI task that set the current target, so a task only clears its own target. */
    private Object swimTargetOwner;

    /**
     * Where this fish spawned: {@link FreshwaterHabitat#RIVER}, {@link FreshwaterHabitat#LAKE} or
     * {@link FreshwaterHabitat#NONE}. Decides which spawn cap it counts against. Fish from saves made before lakes
     * existed have no saved habitat and count as river fish, which is where they all came from.
     */
    private byte habitat = FreshwaterHabitat.RIVER;

    public EntitySwimmingFish(World world) {
        super(world);
        this.tasks.addTask(1, new AIFishFlee(this, getFleeAcceleration(), getFleeRange()));
        this.tasks.addTask(2, new AIFishWander(this, getWanderAcceleration()));
    }

    // ---------------------------------------------------------------- per-species settings

    protected abstract double getMaxHealthValue();

    /** Acceleration per tick while wandering. Top speed is about 10x this (blocks per tick). */
    protected abstract double getWanderAcceleration();

    /** Acceleration per tick while fleeing. */
    protected abstract double getFleeAcceleration();

    /** How close (in blocks) a player can get before this fish darts away. Halved for sneaking players. */
    protected abstract double getFleeRange();

    /** The vanilla fish item this drops (raw fish damage value 0 = cod, 1 = salmon). */
    protected abstract int getDropFishType();

    /** How many fish this drops before Looting. Big fish override this. */
    protected int getDropCount() {
        return 1;
    }

    /**
     * How lazy this fish is: each tick it's idle, it has a 1 in this many chance to start swimming somewhere. The
     * default (60) means it sets off about every 3 seconds. Higher means it holds still longer.
     */
    public int getWanderChance() {
        return 60;
    }

    /**
     * Lets a species change where it wanders to (for example, carp keep to the bottom). The default keeps the spot as
     * picked.
     */
    public double[] adjustWanderSpot(double[] spot) {
        return spot;
    }

    // ---------------------------------------------------------------- basics

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(getMaxHealthValue());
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
    protected boolean canTriggerWalking() {
        return false;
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
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 1 + this.worldObj.rand.nextInt(3);
    }

    /** Drops raw fish (cooked if it died burning): getDropCount(), plus up to one more per Looting level. */
    @Override
    protected void dropFewItems(boolean hitByPlayer, int lootingLevel) {
        int count = getDropCount() + (lootingLevel > 0 ? this.rand.nextInt(lootingLevel + 1) : 0);
        ItemStack drop = this.isBurning() ? new ItemStack(Items.cooked_fished, count, getDropFishType())
            : new ItemStack(Items.fish, count, getDropFishType());
        this.entityDropItem(drop, 0.0F);
    }

    /**
     * Natural spawns: in river water between y 40 and 64, or in lake water (any height, open sky), and not inside
     * another mob. Which species can spawn where is decided in FreshwaterSpawning.
     */
    @Override
    public boolean getCanSpawnHere() {
        return FreshwaterHabitat.canNaturallySpawn(this);
    }

    // ---------------------------------------------------------------- habitat and spawn caps

    /** Called for natural spawns and spawn eggs: remembers whether it's a river or lake fish. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (!this.worldObj.isRemote) {
            this.habitat = FreshwaterHabitat.classify(this);
        }
        return data;
    }

    public byte getHabitat() {
        return this.habitat;
    }

    /** Counts against the river cap or the lake cap depending on where it spawned, never both. */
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

    /** Out of water, fish run out of air and take drowning damage, like squid. */
    @Override
    public void onEntityUpdate() {
        int air = this.getAir();
        super.onEntityUpdate();

        if (this.isEntityAlive() && !this.isInWater()) {
            --air;
            this.setAir(air);

            if (this.getAir() == -20) {
                this.setAir(0);
                this.attackEntityFrom(DamageSource.drown, 2.0F);
            }
        } else {
            this.setAir(300);
        }
    }

    // ---------------------------------------------------------------- swimming

    /**
     * Vanilla's water check trims 0.4 blocks off the top and bottom of the hitbox, which only works for mobs at least
     * 0.8 blocks tall. Salmon (0.4) and trout (0.35) are shorter, so at many heights vanilla thinks they're on land.
     * This checks the whole hitbox instead.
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

    public boolean isWaterAt(double x, double y, double z) {
        return this.worldObj
            .getBlock(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z))
            .getMaterial() == Material.water;
    }

    public void setSwimTarget(Object owner, double x, double y, double z, double acceleration) {
        this.hasSwimTarget = true;
        this.swimTargetX = x;
        this.swimTargetY = y;
        this.swimTargetZ = z;
        this.swimAcceleration = acceleration;
        this.swimTargetOwner = owner;
    }

    public void clearSwimTarget(Object owner) {
        if (this.swimTargetOwner == owner) {
            this.hasSwimTarget = false;
            this.swimTargetOwner = null;
        }
    }

    public boolean hasSwimTarget() {
        return this.hasSwimTarget;
    }

    public boolean isSwimTargetOwner(Object owner) {
        return this.hasSwimTarget && this.swimTargetOwner == owner;
    }

    /**
     * Picks a random water block near (x, y, z). Returns {x, y, z} of a point inside it, or null if none of the tries
     * hit water.
     */
    public double[] findWaterSpot(double x, double y, double z, int rangeXZ, int rangeY) {
        for (int attempt = 0; attempt < 12; ++attempt) {
            int bx = MathHelper.floor_double(x) + this.rand.nextInt(rangeXZ * 2 + 1) - rangeXZ;
            int by = MathHelper.floor_double(y) + this.rand.nextInt(rangeY * 2 + 1) - rangeY;
            int bz = MathHelper.floor_double(z) + this.rand.nextInt(rangeXZ * 2 + 1) - rangeXZ;

            if (this.worldObj.getBlock(bx, by, bz)
                .getMaterial() == Material.water) {
                return new double[] { bx + 0.5D, by + 0.3D, bz + 0.5D };
            }
        }
        return null;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!this.worldObj.isRemote) {
            if (this.isInWater()) {
                steerTowardTarget();

                // Don't swim up out of the water.
                if (this.motionY > 0.0D && !isWaterAt(this.posX, this.posY + this.height + 0.1D, this.posZ)) {
                    this.motionY = -0.01D;
                }
            } else if (this.onGround && this.rand.nextInt(10) == 0) {
                // Flop around on land.
                this.motionY = 0.3D;
                this.motionX += (this.rand.nextFloat() * 2.0F - 1.0F) * 0.15F;
                this.motionZ += (this.rand.nextFloat() * 2.0F - 1.0F) * 0.15F;
            }
        }

        updateSwimRotation();
    }

    private void steerTowardTarget() {
        if (!this.hasSwimTarget) {
            return;
        }

        double dx = this.swimTargetX - this.posX;
        double dy = this.swimTargetY - this.posY;
        double dz = this.swimTargetZ - this.posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);

        if (distance < 0.6D) {
            this.hasSwimTarget = false;
            this.swimTargetOwner = null;
            return;
        }

        this.motionX += dx / distance * this.swimAcceleration;
        this.motionY += dy / distance * this.swimAcceleration;
        this.motionZ += dz / distance * this.swimAcceleration;
    }

    /** Turns the body smoothly toward the direction of travel (both sides, from motion). */
    private void updateSwimRotation() {
        this.prevSwimYaw = this.swimYaw;
        this.prevSwimPitch = this.swimPitch;

        double horizontal = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);

        if (this.isInWater()) {
            if (horizontal > 0.003D) {
                float targetYaw = (float) (-Math.atan2(this.motionX, this.motionZ) * 180.0D / Math.PI);
                this.swimYaw += MathHelper.wrapAngleTo180_float(targetYaw - this.swimYaw) * 0.2F;
            }

            float targetPitch = (float) (Math.atan2(this.motionY, Math.max(horizontal, 0.01D)) * 180.0D / Math.PI);
            targetPitch = MathHelper.clamp_float(targetPitch, -40.0F, 40.0F);
            this.swimPitch += (targetPitch - this.swimPitch) * 0.15F;
        } else {
            this.swimPitch += (0.0F - this.swimPitch) * 0.3F;
        }

        // Keep the vanilla body/head angles in line, so hit effects and leads look right.
        this.renderYawOffset = this.swimYaw;
        this.rotationYawHead = this.swimYaw;
        this.rotationYaw = this.swimYaw;
    }

    /** In water: no gravity, steady drag. On land: normal movement (falls, slides). */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.isInWater()) {
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.9D;
            this.motionY *= 0.9D;
            this.motionZ *= 0.9D;
        } else {
            super.moveEntityWithHeading(strafe, forward);
        }
    }

    /** How fast the fish is moving, for the tail animation (0 = still, about 1 = full speed). */
    public float getSwimSpeedForAnimation(float partialTicks) {
        double speed = MathHelper
            .sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
        return (float) Math.min(1.0D, speed / 0.2D);
    }
}
