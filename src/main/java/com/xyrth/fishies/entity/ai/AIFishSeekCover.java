package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * By day, cover-loving fish (bass, pike, peacock bass, catfish, and panfish around the edges) head for water with
 * something over it (see {@link Cover}) and hang there, drifting a little. After a while they come out to wander and
 * feed, then go back. At night they roam like everyone else.
 *
 * <p>
 * Runs ahead of plain wandering and behind fleeing and the bait, so a bobber or a threat still pulls them out.
 */
public class AIFishSeekCover extends EntityAIBase {

    /** How far a hiding fish may drift from its spot before it swims back. */
    private static final double DRIFT = 1.2D;

    private final EntitySwimmingFish fish;
    private final double acceleration;
    private double[] spot;
    private int holdTicks;
    /** World time before which the fish won't look for cover again (it's out wandering, or found none). */
    private long nextTry;

    public AIFishSeekCover(EntitySwimmingFish fish, double acceleration) {
        this.fish = fish;
        this.acceleration = acceleration;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        int style = this.fish.getCoverStyle();
        long now = this.fish.worldObj.getTotalWorldTime();
        if (style == EntitySwimmingFish.COVER_NONE || now < this.nextTry
            || !this.fish.isInWater()
            || this.fish.hasSwimTarget()
            || this.fish.isDormant()
            || !Cover.isDay(this.fish.worldObj)) {
            return false;
        }
        this.spot = Cover.find(
            this.fish,
            style == EntitySwimmingFish.COVER_NEAR,
            this.fish.getMaxFishPerCover(),
            Double.NaN,
            Double.NaN);
        if (this.spot == null) {
            this.nextTry = now + 100
                + this.fish.getRNG()
                    .nextInt(100); // nothing nearby: look again in 5-10 seconds
            return false;
        }
        return true;
    }

    @Override
    public void startExecuting() {
        // Hide for 30-90 seconds, then come out for a while.
        this.holdTicks = 600 + this.fish.getRNG()
            .nextInt(1200);
        swimToSpot();
    }

    @Override
    public boolean continueExecuting() {
        return --this.holdTicks > 0 && this.spot != null
            && this.fish.isInWater()
            && Cover.isDay(this.fish.worldObj)
            && (this.fish.isSwimTargetOwner(this) || !this.fish.hasSwimTarget());
    }

    @Override
    public void updateTask() {
        // The cover was taken away (a dock broken, a lily pad picked): give up on it.
        if (this.holdTicks % 100 == 0 && this.fish.getCoverStyle() == EntitySwimmingFish.COVER_UNDER
            && !Cover.isCovered(
                this.fish.worldObj,
                MathHelper.floor_double(this.spot[0]),
                MathHelper.floor_double(this.spot[1]),
                MathHelper.floor_double(this.spot[2]))) {
            this.holdTicks = 0;
            return;
        }
        // Arrived: idle-drift there, and swim back if it drifts too far.
        if (!this.fish.hasSwimTarget() && distanceSqToSpot() > DRIFT * DRIFT) {
            swimToSpot();
        }
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
        this.spot = null;
        // Out in the open for 20-50 seconds before hiding again.
        this.nextTry = this.fish.worldObj.getTotalWorldTime() + 400
            + this.fish.getRNG()
                .nextInt(600);
    }

    private void swimToSpot() {
        this.fish.setSwimTarget(this, this.spot[0], this.spot[1], this.spot[2], this.acceleration);
    }

    private double distanceSqToSpot() {
        double dx = this.spot[0] - this.fish.posX;
        double dy = this.spot[1] - this.fish.posY;
        double dz = this.spot[2] - this.fish.posZ;
        return dx * dx + dy * dy + dz * dz;
    }
}
