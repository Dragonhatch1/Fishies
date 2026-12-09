package com.xyrth.fishies.entity;

import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIArcherSpit;

/**
 * Archerfish: a silvery, black-barred fish of tropical waters that cruises just under the surface and spits jets of
 * water at anyone standing near the water. The water does no harm, only a small push. Takes insects as bait.
 */
public class EntityArcherfish extends EntitySwimmingFish {

    public EntityArcherfish(World world) {
        super(world);
        this.setSize(0.35F, 0.35F);
        // Between fleeing (1) and wandering (3): a scared fish doesn't stop to spit.
        this.tasks.addTask(2, new AIArcherSpit(this));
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
        return 5.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
