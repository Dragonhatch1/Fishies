package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIPredatorHunt;

/**
 * A freshwater stingray: a flat disc that keeps to the bottom and stings whatever touches it with poison. Players in a
 * boat, creative players and players on Peaceful are left alone (see {@link AIPredatorHunt#canAttack}).
 */
public abstract class EntityStingray extends EntitySwimmingFish {

    /** Ticks between stings. */
    private static final int STING_COOLDOWN = 20;
    /** DataWatcher slot: 1 while it's lying still on the bottom. */
    private static final int DATA_RESTING = 19;
    /** While idle, about 1 in this many ticks it settles down to rest (so after ~10 s of drifting, on average). */
    private static final int REST_CHANCE = 200;
    /** A rest lasts this long, plus up to REST_EXTRA more (ticks): 30 to 90 seconds. */
    private static final int REST_MIN = 600;
    private static final int REST_EXTRA = 1200;
    /** A resting ray that buries itself counts as buried after this many ticks (when it has sunk into the sand). */
    private static final int BURY_TICKS = 50;

    private int stingCooldown;
    /** Server: ticks left lying still. */
    private int restTimer;
    /** Server: ticks it has been resting this time. */
    private int restedFor;
    /** Server: buried and staying that way (see staysBuried). */
    private boolean buried;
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

    /**
     * Once fully buried, it stays buried (no time limit) until a player steps on it or comes within 1 block, it's
     * hurt, a bait reaches it, or its water goes. False: it gets up again after its 30-90 second rest.
     */
    public boolean staysBuried() {
        return false;
    }

    @Override
    public boolean isDormant() {
        return this.buried;
    }

    /** How often it wanders off while awake (see {@link EntitySwimmingFish#getWanderChance()}). */
    protected abstract int getAwakeWanderChance();

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_RESTING, Byte.valueOf((byte) 0));
    }

    /** True while it's lying still on the bottom (and, for the motoro, settling into the sand). */
    public boolean isResting() {
        return this.dataWatcher.getWatchableObjectByte(DATA_RESTING) != 0;
    }

    private void setResting(boolean resting) {
        if (resting != isResting()) {
            this.dataWatcher.updateObject(DATA_RESTING, Byte.valueOf((byte) (resting ? 1 : 0)));
        }
    }

    /** Resting: it doesn't wander off on its own. */
    @Override
    public int getWanderChance() {
        return isResting() ? Integer.MAX_VALUE / 4 : getAwakeWanderChance();
    }

    /** Resting: no idle drift either. */
    @Override
    public double getIdleDriftStrength() {
        return isResting() ? 0.0D : super.getIdleDriftStrength();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            this.prevRestTicks = this.restTicks;
            this.restTicks = isResting() ? Math.min(this.restTicks + 1, 60) : Math.max(this.restTicks - 4, 0);
            return;
        }
        updateRest();
        if (this.stingCooldown > 0) {
            --this.stingCooldown;
        } else if (this.isEntityAlive() && this.isInWater()) {
            stingTouching();
        }
    }

    /**
     * Every so often, while idle, it settles to the bottom and lies still for 30-90 seconds (the motoro burying itself
     * in the sand). Anything that sends it swimming wakes it: a player close enough to flee from, a bait, being hit.
     */
    private void updateRest() {
        if (!isResting()) {
            this.buried = false;
            this.restedFor = 0;
            if (this.isEntityAlive() && this.isInWater()
                && !this.hasSwimTarget()
                && this.getBaitHook() == null
                && this.rand.nextInt(REST_CHANCE) == 0) {
                this.restTimer = REST_MIN + this.rand.nextInt(REST_EXTRA);
                setResting(true);
            }
            return;
        }
        ++this.restedFor;
        if (!this.buried && staysBuried() && buriesItself() && this.restedFor >= BURY_TICKS) {
            this.buried = true;
        }
        boolean wake;
        if (this.buried) {
            // Only a player right by it (or on it), being hurt, a bait, or losing its water gets it up.
            wake = playerWithin(1.0D) || this.getBaitHook() != null || this.hurtTime > 0 || !this.isInWater();
        } else {
            wake = --this.restTimer <= 0 || this.hasSwimTarget()
                || this.getBaitHook() != null
                || this.hurtTime > 0
                || !this.isInWater();
        }
        if (wake) {
            this.restTimer = 0;
            this.buried = false;
            setResting(false);
            return;
        }
        // Lie still, and sink down onto the bottom if it isn't there yet.
        this.motionX *= 0.3D;
        this.motionZ *= 0.3D;
        int bx = MathHelper.floor_double(this.posX);
        int by = MathHelper.floor_double(this.boundingBox.minY - 0.05D);
        int bz = MathHelper.floor_double(this.posZ);
        if (isWaterAt(bx + 0.5D, by + 0.5D, bz + 0.5D)) {
            this.motionY = Math.max(this.motionY - 0.01D, -0.08D);
        } else {
            this.motionY = Math.min(this.motionY, 0.0D);
        }
    }

    /** A player within this many blocks of its body (standing on it counts). */
    private boolean playerWithin(double blocks) {
        return !this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(blocks, blocks, blocks))
            .isEmpty();
    }

    /** A buried ray is still buried after the chunk reloads. */
    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Buried", this.buried);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.getBoolean("Buried")) {
            this.buried = true;
            this.restedFor = BURY_TICKS;
            setResting(true);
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
