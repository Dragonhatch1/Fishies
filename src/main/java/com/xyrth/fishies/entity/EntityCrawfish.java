package com.xyrth.fishies.entity;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * A small crawfish that walks along riverbeds (shared walking code is in {@link EntityCrustacean}).
 *
 * <p>
 * Neutral: it backs away from players who come close, but if you hit it, it chases you and pinches back.
 *
 * <p>
 * Rarely (1 in {@link #BLUE_CHANCE}) a crawfish spawns blue. A blue crawfish is more skittish, glows faintly, gives off
 * sparkles, and plays a looping sound for nearby players (handled on the client by {@code BlueCrawfishSounds}). Like
 * any mob, it only stays when you leave if it has a name tag.
 */
public class EntityCrawfish extends EntityCrustacean {

    /** Pinch damage: half a heart. */
    public static final float PINCH_DAMAGE = 1.0F;

    /** Each crawfish that spawns has a 1 in this many chance to be blue. Fixed on purpose: not in the config. */
    private static final int BLUE_CHANCE = 500;

    /** Data watcher slot for the blue flag, so clients know which texture, glow, sparkles and sound to use. */
    private static final int DATA_BLUE = 16;

    public EntityCrawfish(World world) {
        super(world);
        this.setSize(0.4F, 0.25F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_BLUE, Byte.valueOf((byte) 0));
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
    }

    @Override
    public boolean canPinch() {
        return true;
    }

    @Override
    public float getPinchDamage() {
        return PINCH_DAMAGE;
    }

    // ---------------------------------------------------------------- blue variant

    public boolean isBlue() {
        return this.dataWatcher.getWatchableObjectByte(DATA_BLUE) != 0;
    }

    public void setBlue(boolean blue) {
        this.dataWatcher.updateObject(DATA_BLUE, Byte.valueOf((byte) (blue ? 1 : 0)));
    }

    /** How close a player can get before it backs away (halved for sneaking players). Blue ones notice you sooner. */
    @Override
    public double getFleeRange() {
        return this.isBlue() ? 8.0D : 4.0D;
    }

    /** Blue ones back away 1.5x faster. */
    @Override
    public double getFleeSpeedMultiplier() {
        return this.isBlue() ? 1.5D : 1.0D;
    }

    /** Called for natural spawns and spawn eggs: also rolls the rare blue color. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (!this.worldObj.isRemote && this.rand.nextInt(BLUE_CHANCE) == 0) {
            this.setBlue(true);
        }
        return data;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Blue", this.isBlue());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setBlue(tag.getBoolean("Blue"));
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

    /** Tucks itself under ledges and overhangs on the bottom by day. */
    @Override
    public boolean hidesUnderCover() {
        return true;
    }
}
