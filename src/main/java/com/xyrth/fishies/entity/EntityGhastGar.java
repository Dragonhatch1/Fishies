package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.spawn.FishLiquid;

/**
 * Ghast gar: a pale, ghostly gar that cruises just under the surface of Nether lava (made up). Rare. Wails like a
 * ghast when it's hooked.
 */
public class EntityGhastGar extends EntitySwimmingFish {

    public EntityGhastGar(World world) {
        super(world);
        this.setSize(0.5F, 0.35F);
    }

    @Override
    public FishLiquid getLiquid() {
        return FishLiquid.LAVA;
    }

    @Override
    protected double getMaxHealthValue() {
        return 12.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.04D;
    }

    @Override
    protected double getFleeRange() {
        return 6.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Hooked: lets out a ghast's wail. */
    @Override
    public void onHooked() {
        this.playSound("mob.ghast.scream", 2.0F, 0.9F + this.rand.nextFloat() * 0.2F);
    }

    /** Keeps near the surface. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearSurface(spot);
    }
}
