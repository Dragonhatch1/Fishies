package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Glowfin: a dark cave fish with glowing blue spots that lights itself up (made up).
 */
public class EntityGlowfin extends EntitySwimmingFish {

    public EntityGlowfin(World world) {
        super(world);
        this.setSize(0.35F, 0.3F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 3.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Glows: drawn at full brightness, even in a pitch-dark cave. */
    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partialTicks) {
        return 0xF000F0;
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1.0F;
    }

    /** Client: a faint trail of glowing blue specks. */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote && this.rand.nextInt(6) == 0) {
            this.worldObj.spawnParticle(
                "reddust",
                this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                this.posY + this.rand.nextDouble() * this.height,
                this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                0.25D,
                0.9D,
                1.0D);
        }
    }
}
