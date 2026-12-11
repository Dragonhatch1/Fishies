package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Molten leviathan: a huge armoured lava fish with glowing seams between its plates (made up). Legendary. Drips
 * embers as it swims.
 */
public class EntityMoltenLeviathan extends EntitySwimmingFish {

    public EntityMoltenLeviathan(World world) {
        super(world);
        this.setSize(1.4F, 0.9F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.LAVA;
    }

    @Override
    protected double getMaxHealthValue() {
        return 40.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.025D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Client: now and then a drip of lava falls off its plates. */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote && this.rand.nextInt(8) == 0) {
            this.worldObj.spawnParticle(
                "dripLava",
                this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                this.posY + this.rand.nextDouble() * this.height,
                this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                0.0D,
                0.0D,
                0.0D);
        }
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
