package com.xyrth.fishies.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * A jet of water spat by an archerfish. It does no damage: whatever it hits gets a small push away from the fish, is
 * put out if it's burning, and gets splashed. Drawn as a trail of splash particles (the renderer draws nothing).
 */
public class EntityWaterSpit extends EntityThrowable {

    /** How hard the hit pushes sideways, and upward. */
    private static final double PUSH = 0.35D;
    private static final double LIFT = 0.12D;

    public EntityWaterSpit(World world) {
        super(world);
        this.setSize(0.2F, 0.2F);
    }

    /** Spat by this fish from (x, y, z); aim it with setThrowableHeading. */
    public EntityWaterSpit(World world, EntityLivingBase fish, double x, double y, double z) {
        super(world, fish);
        this.setSize(0.2F, 0.2F);
        this.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
        this.yOffset = 0.0F;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.03F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 3; ++i) {
                double t = i / 3.0D;
                this.worldObj.spawnParticle(
                    "splash",
                    this.posX - this.motionX * t,
                    this.posY - this.motionY * t,
                    this.posZ - this.motionZ * t,
                    0.0D,
                    0.0D,
                    0.0D);
            }
            this.worldObj.spawnParticle("dripWater", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
        }
        if (!this.worldObj.isRemote && this.ticksExisted > 60) {
            this.setDead();
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (this.worldObj.isRemote) {
            return;
        }
        Entity entity = hit.entityHit;
        if (entity instanceof EntitySwimmingFish) {
            return; // passes through fish
        }
        if (entity != null) {
            double dx = this.motionX;
            double dz = this.motionZ;
            double flat = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (flat > 1.0E-4D) {
                entity.motionX += dx / flat * PUSH;
                entity.motionZ += dz / flat * PUSH;
            }
            entity.motionY = Math.min(entity.motionY + LIFT, 0.4D);
            entity.velocityChanged = true; // players get pushed on their own screen too
            entity.extinguish();
        }
        this.worldObj.playSoundAtEntity(this, "random.splash", 0.3F, 1.6F + this.rand.nextFloat() * 0.3F);
        ((WorldServer) this.worldObj)
            .func_147487_a("splash", this.posX, this.posY, this.posZ, 16, 0.2D, 0.2D, 0.2D, 0.1D);
        this.setDead();
    }
}
