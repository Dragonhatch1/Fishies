package com.xyrth.fishies.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIPredatorHunt;
import com.xyrth.fishies.spawn.FishLiquid;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Vein worm: a long, thin red worm of Biomes O' Plenty blood pools that lurks on the bottom (made up). It snaps at
 * players and mobs in the blood right beside it (see the config for the damage), and it's a bait thief: a missed
 * bite costs two bait.
 */
public class EntityVeinWorm extends EntitySwimmingFish implements IWaterBiter {

    /** Status byte sent to clients when it snaps, for the strike animation. */
    private static final byte SNAP_EVENT = 44;
    /** Client: ticks the strike lasts. */
    private static final int SNAP_ANIM_TICKS = 8;
    /** Damage (half-hearts) of each snap. */
    private static final float SNAP_DAMAGE = 1.0F;

    private int snapAnim;
    private int prevSnapAnim;

    public EntityVeinWorm(World world) {
        super(world);
        this.setSize(0.25F, 0.2F);
        this.tasks.addTask(0, new AIPredatorHunt(this, 3.0D, 5.0D, 30));
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.BLOOD;
    }

    /** Snaps at the target (server side). */
    @Override
    public void bite(EntityLivingBase target) {
        if (target.attackEntityFrom(DamageSource.causeMobDamage(this), SNAP_DAMAGE)) {
            this.playSound("mob.silverfish.hit", 0.5F, 1.4F + this.rand.nextFloat() * 0.2F);
        }
        this.worldObj.setEntityState(this, SNAP_EVENT);
    }

    /** Client: how far into its strike it is, between ticks (0-1). */
    public float getSnap(float partialTicks) {
        float ticks = this.prevSnapAnim + (this.snapAnim - this.prevSnapAnim) * partialTicks;
        return Math.max(0.0F, ticks / SNAP_ANIM_TICKS);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            this.prevSnapAnim = this.snapAnim;
            if (this.snapAnim > 0) {
                --this.snapAnim;
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == SNAP_EVENT) {
            this.snapAnim = SNAP_ANIM_TICKS;
            this.prevSnapAnim = SNAP_ANIM_TICKS;
            return;
        }
        super.handleHealthUpdate(id);
    }

    /** A bait thief: gets away with two bait off a missed bite. */
    @Override
    public int getBaitStolenOnMiss() {
        return 2;
    }

    /** Doesn't run from swimmers: it snaps at them. */
    @Override
    protected double getFleeRange() {
        return 0.0D;
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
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
    protected int getDropFishType() {
        return 0;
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
}
