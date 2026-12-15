package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * Pumice puffer: a stubby, porous stone fish with glowing pores that floats at the surface of Nether lava (made up).
 * When a player comes close it puffs up into a stone ball for a few seconds, and anything that bumps into it while
 * it's puffed is set on fire. Rare; takes magma minnows (lava live bait).
 */
public class EntityPumicePuffer extends EntitySwimmingFish {

    /** DataWatcher slot: 1 while puffed up. */
    private static final int DATA_PUFFED = 19;
    /** A player this close (blocks) makes it puff up. */
    private static final double PUFF_RANGE = 3.0D;
    /** How long it stays puffed after the last scare (ticks): 5 seconds. */
    private static final int PUFF_TICKS = 100;
    /** Seconds on fire for touching it while puffed. */
    private static final int BURN_SECONDS = 3;

    /** Server: ticks left puffed up. */
    private int puffTimer;
    /** Client: 0 (normal) to 1 (fully puffed), eased toward the puffed state each tick. */
    private float puff;
    private float prevPuff;

    public EntityPumicePuffer(World world) {
        super(world);
        this.setSize(0.4F, 0.35F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.LAVA;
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

        // Players can't swim in lava, so anyone this close counts, in it or not.
        if (this.isEntityAlive() && this.isInWater()
            && this.worldObj.getClosestPlayerToEntity(this, PUFF_RANGE) != null) {
            this.puffTimer = PUFF_TICKS;
        }
        if (this.puffTimer > 0) {
            --this.puffTimer;
        }

        boolean puffed = this.puffTimer > 0 && this.isEntityAlive();
        if (puffed != isPuffed()) {
            this.dataWatcher.updateObject(DATA_PUFFED, Byte.valueOf((byte) (puffed ? 1 : 0)));
            this.playSound(puffed ? "random.pop" : "random.fizz", 0.5F, puffed ? 0.5F : 1.4F);
        }
        if (puffed) {
            burnTouching();
        }
    }

    /** Sets fire to whatever touches the puffed-up fish (not other lake creatures, or creative players). */
    private void burnTouching() {
        List<?> touching = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.3D, 0.3D, 0.3D));
        for (Object object : touching) {
            if (!(object instanceof EntityLivingBase) || object instanceof IFreshwaterLife) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) object;
            if (living instanceof EntityPlayer && ((EntityPlayer) living).capabilities.disableDamage) {
                continue;
            }
            living.setFire(BURN_SECONDS);
        }
    }

    /** Puffing up is its defence: it doesn't bother darting away. */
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
        return 0.003D;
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
        return 0;
    }

    /** Floats at the surface of the lava. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearSurface(spot);
    }

    @Override
    public boolean canBePushed() {
        return !isPuffed() && super.canBePushed();
    }
}
