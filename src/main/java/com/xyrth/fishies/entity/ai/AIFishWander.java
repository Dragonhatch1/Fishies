package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Lazy swimming: now and then the fish picks a nearby spot in the water and drifts over to it slowly, then hangs
 * there for a while before moving again.
 */
public class AIFishWander extends EntityAIBase {

    private final EntitySwimmingFish fish;
    private final double acceleration;
    private int timeLeft;

    public AIFishWander(EntitySwimmingFish fish, double acceleration) {
        this.fish = fish;
        this.acceleration = acceleration;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        // Minecraft only asks idle tasks whether to start every 3 ticks, so the per-tick chance is divided by 3.
        // By default that's about once every 3 seconds on average; some species (like the pike) wait much longer.
        int chancePerCheck = Math.max(1, this.fish.getWanderChance() / 3);
        return this.fish.isInWater() && !this.fish.hasSwimTarget()
            && !this.fish.isDormant()
            && this.fish.getRNG()
                .nextInt(chancePerCheck) == 0;
    }

    @Override
    public void startExecuting() {
        double[] spot = this.fish.findWaterSpot(this.fish.posX, this.fish.posY, this.fish.posZ, 6, 2);
        if (spot != null) {
            spot = this.fish.adjustWanderSpot(spot);
            this.fish.setSwimTarget(this, spot[0], spot[1], spot[2], this.acceleration);
        }
        this.timeLeft = 200;
    }

    @Override
    public boolean continueExecuting() {
        return --this.timeLeft > 0 && this.fish.isInWater() && this.fish.isSwimTargetOwner(this);
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
    }
}
