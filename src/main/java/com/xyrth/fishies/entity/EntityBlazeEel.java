package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Blaze eel: a long twisting eel of Nether lava with a flickering flame fin along its back (made up). Trails
 * smoke and the odd flame.
 */
public class EntityBlazeEel extends EntitySwimmingFish {

    public EntityBlazeEel(World world) {
        super(world);
        this.setSize(0.4F, 0.3F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.LAVA;
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.04D;
    }

    @Override
    protected double getFleeRange() {
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Client: a wisp of smoke and the odd flame off its fin. */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote && this.rand.nextInt(5) == 0) {
            this.worldObj.spawnParticle(
                this.rand.nextInt(3) == 0 ? "flame" : "smoke",
                this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                this.posY + this.height,
                this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                0.0D,
                0.02D,
                0.0D);
        }
    }
}
