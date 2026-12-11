package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * Mbu pufferfish: a big, round, green puffer of warm rivers and lakes with a maze-like dark pattern. When a player
 * swims close it puffs up into a spiny ball for a few seconds, and anything that bumps into it while it's puffed gets
 * a short dose of poison. Raw Mbu is poisonous to eat, like vanilla pufferfish; cooked is safe.
 */
public class EntityMbuPufferfish extends EntitySwimmingFish {

    /** DataWatcher slot: 1 while puffed up. */
    private static final int DATA_PUFFED = 19;
    /** A player swimming this close (blocks) makes it puff up. */
    private static final double PUFF_RANGE = 3.0D;
    /** How long it stays puffed after the last scare (ticks): 5 seconds. */
    private static final int PUFF_TICKS = 100;
    /** Poison from touching a puffed Mbu: Poison I for 3 seconds. */
    private static final int STING_TICKS = 60;

    /** Server: ticks left puffed up. */
    private int puffTimer;
    /** Client: 0 (normal) to 1 (fully puffed), eased toward the puffed state each tick. */
    private float puff;
    private float prevPuff;

    public EntityMbuPufferfish(World world) {
        super(world);
        this.setSize(0.45F, 0.4F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_PUFFED, Byte.valueOf((byte) 0));
    }

    public boolean isPuffed() {
        return this.dataWatcher.getWatchableObjectByte(DATA_PUFFED) != 0;
    }

    /** Client: how puffed up it looks, between ticks (0-1). */
    public float getPuff(float partialTicks) {
        return this.prevPuff + (this.puff - this.prevPuff) * partialTicks;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            this.prevPuff = this.puff;
            float target = isPuffed() ? 1.0F : 0.0F;
            this.puff += Math.max(-0.1F, Math.min(0.25F, target - this.puff));
            return;
        }

        if (this.isEntityAlive() && this.isInWater()) {
            EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, PUFF_RANGE);
            if (player != null && player.isInWater()) {
                this.puffTimer = PUFF_TICKS;
            }
        }
        if (this.puffTimer > 0) {
            --this.puffTimer;
        }

        boolean puffed = this.puffTimer > 0 && this.isEntityAlive();
        if (puffed != isPuffed()) {
            this.dataWatcher.updateObject(DATA_PUFFED, Byte.valueOf((byte) (puffed ? 1 : 0)));
            this.playSound(puffed ? "random.pop" : "random.fizz", 0.5F, puffed ? 0.6F : 1.6F);
        }
        if (puffed) {
            stingTouching();
        }
    }

    /** Poisons whatever is touching the puffed-up fish (not other water creatures, or creative players). */
    private void stingTouching() {
        List<?> touching = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.3D, 0.3D, 0.3D));
        for (Object object : touching) {
            if (!(object instanceof EntityLivingBase) || object instanceof IFreshwaterLife) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) object;
            if (!living.isEntityAlive() || living.isPotionActive(Potion.poison)) {
                continue;
            }
            if (living instanceof EntityPlayer && ((EntityPlayer) living).capabilities.disableDamage) {
                continue;
            }
            living.addPotionEffect(new PotionEffect(Potion.poison.id, STING_TICKS, 0));
        }
    }

    /** Puffing up is its defence: it doesn't bother darting away from players. */
    @Override
    protected double getFleeRange() {
        return 0.0D;
    }

    @Override
    protected double getMaxHealthValue() {
        return 5.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.02D;
    }

    @Override
    public int getWanderChance() {
        return 90;
    }

    @Override
    protected int getDropFishType() {
        return 3; // vanilla pufferfish
    }

    @Override
    public boolean canBePushed() {
        return !isPuffed() && super.canBePushed();
    }
}
