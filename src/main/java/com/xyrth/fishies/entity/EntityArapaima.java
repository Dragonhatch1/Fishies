package com.xyrth.fishies.entity;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Arapaima: a huge (about 2 blocks long), rare fish of deep jungle lakes. Drops 3 raw fish.
 *
 * <p>
 * Air-breather: every 30 to 60 seconds it swims up to the surface, gulps air with a splash and bubbles, then goes back
 * to wandering. If something scares it off on the way up, it tries again a little later.
 */
public class EntityArapaima extends EntitySwimmingFish {

    /** Status byte sent to clients when it gulps air, so they can show the bubbles. */
    private static final byte GULP_EVENT = 42;

    /** Marks the swim target as "going up to breathe" (as opposed to a wander or flee target). */
    private final Object breathOwner = new Object();
    private int ticksUntilBreath;
    private boolean goingToBreathe;
    private double breathSurfaceY;

    public EntityArapaima(World world) {
        super(world);
        this.setSize(1.0F, 0.6F);
        this.ticksUntilBreath = randomBreathDelay();
    }

    @Override
    protected double getMaxHealthValue() {
        return 30.0D;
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
    protected double getFleeRange() {
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 3;
    }

    /** Leaps about every 3 minutes (never while it's heading up to breathe). */
    @Override
    protected int getJumpChance() {
        return 3600;
    }

    @Override
    protected double getJumpPower() {
        return 0.5D;
    }

    @Override
    protected double getJumpForward() {
        return 0.25D;
    }

    @Override
    protected boolean canStartJump() {
        return !this.goingToBreathe;
    }

    private int randomBreathDelay() {
        return 600 + this.rand.nextInt(600); // 30 to 60 seconds
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (this.worldObj.isRemote || !this.isInWater()) {
            return;
        }

        if (this.goingToBreathe) {
            if (this.isSwimTargetOwner(this.breathOwner)) {
                return; // still on the way up
            }

            this.goingToBreathe = false;
            if (this.posY + this.height >= this.breathSurfaceY - 0.5D) {
                gulpAir();
                this.ticksUntilBreath = randomBreathDelay();
            } else {
                // Something else took over (it got scared): try again in 5 to 10 seconds.
                this.ticksUntilBreath = 100 + this.rand.nextInt(100);
            }
            return;
        }

        if (--this.ticksUntilBreath <= 0) {
            startBreathing();
        }
    }

    /** Heads straight up to just under the surface above it. */
    private void startBreathing() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY);
        int z = MathHelper.floor_double(this.posZ);
        while (y < 255 && isWaterAt(x + 0.5D, y + 1, z + 0.5D)) {
            ++y;
        }

        // y is now the top water block; put the top of the body at the water surface.
        this.breathSurfaceY = y + 1.0D;
        this.setSwimTarget(
            this.breathOwner,
            this.posX,
            this.breathSurfaceY - this.height,
            this.posZ,
            this.getWanderAcceleration() * 2.0D);
        this.goingToBreathe = true;
    }

    private void gulpAir() {
        this.worldObj.playSoundAtEntity(this, "random.splash", 0.5F, 0.6F + this.rand.nextFloat() * 0.2F);
        this.worldObj.setEntityState(this, GULP_EVENT);
    }

    /** Client side: bubbles and a little splash when it gulps air. */
    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id != GULP_EVENT) {
            super.handleHealthUpdate(id);
            return;
        }

        double headX = this.posX - MathHelper.sin(this.swimYaw * (float) Math.PI / 180.0F) * 0.8D;
        double headZ = this.posZ + MathHelper.cos(this.swimYaw * (float) Math.PI / 180.0F) * 0.8D;
        double top = this.posY + this.height;
        for (int i = 0; i < 12; ++i) {
            this.worldObj.spawnParticle(
                "bubble",
                headX + (this.rand.nextDouble() - 0.5D) * 0.6D,
                top - this.rand.nextDouble() * 0.4D,
                headZ + (this.rand.nextDouble() - 0.5D) * 0.6D,
                0.0D,
                0.1D,
                0.0D);
        }
        for (int i = 0; i < 6; ++i) {
            this.worldObj.spawnParticle(
                "splash",
                headX + (this.rand.nextDouble() - 0.5D) * 0.6D,
                top + 0.1D,
                headZ + (this.rand.nextDouble() - 0.5D) * 0.6D,
                0.0D,
                0.15D,
                0.0D);
        }
    }
}
