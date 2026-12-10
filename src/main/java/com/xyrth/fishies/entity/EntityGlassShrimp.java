package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.item.ItemFishiesFood;

/**
 * Glass shrimp: tiny and see-through. Unlike the other crustaceans it swims, using the fish swimming code, and drifts
 * through temperate and warm lakes and ponds in groups of 4-8. It darts away from players. It can't be caught with a
 * rod;
 * killed, it drops raw glass shrimp.
 */
public class EntityGlassShrimp extends EntitySwimmingFish {

    /** See-through: no shiny variant. */
    @Override
    public boolean canBeShiny() {
        return false;
    }

    public EntityGlassShrimp(World world) {
        super(world);
        this.setSize(0.2F, 0.15F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 1.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Drops one raw glass shrimp (cooked if it died burning), plus up to one more per Looting level. */
    @Override
    protected void dropFewItems(boolean hitByPlayer, int lootingLevel) {
        int count = 1 + (lootingLevel > 0 ? this.rand.nextInt(lootingLevel + 1) : 0);
        ItemFishiesFood item = this.isBurning() ? CommonProxy.cookedFish : CommonProxy.rawFish;
        this.entityDropItem(item.stackOf(FishiesFood.GLASS_SHRIMP, count), 0.0F);
    }
}
