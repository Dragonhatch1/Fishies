package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Darts away from players who come close (sneaking players can get twice as close, and so can anyone while the fish
 * is under cover), and from anything that just hurt the fish.
 */
public class AIFishFlee extends EntityAIBase {

    private final EntitySwimmingFish fish;
    private final double acceleration;
    private final double range;
    private EntityLivingBase threat;
    private int timeLeft;

    public AIFishFlee(EntitySwimmingFish fish, double acceleration, double range) {
        this.fish = fish;
        this.acceleration = acceleration;
        this.range = range;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.fish.isInWater() || this.fish.isDormant()) {
            return false;
        }
        this.threat = findThreat();
        return this.threat != null;
    }

    private EntityLivingBase findThreat() {
        EntityLivingBase attacker = this.fish.getAITarget();
        if (attacker != null && attacker.isEntityAlive() && this.fish.ticksExisted - this.fish.func_142015_aE() < 100) {
            return attacker;
        }

        EntityPlayer player = this.fish.worldObj.getClosestPlayerToEntity(this.fish, this.range);
        if (player == null) {
            return null;
        }
        // Under cover it feels safer: you can get twice as close (and sneaking halves that again).
        double range = Cover.isUnder(this.fish) ? this.range * Cover.COVERED_FLEE_RANGE : this.range;
        if (player.isSneaking()) {
            range *= 0.5D;
        }
        return this.fish.getDistanceToEntity(player) <= range ? player : null;
    }

    @Override
    public void startExecuting() {
        this.timeLeft = 60;
        pickEscapeSpot();
    }

    @Override
    public boolean continueExecuting() {
        return --this.timeLeft > 0 && this.fish.isInWater()
            && this.threat != null
            && this.threat.isEntityAlive()
            && this.fish.getDistanceToEntity(this.threat) < this.range * 1.5D;
    }

    @Override
    public void updateTask() {
        if (!this.fish.isSwimTargetOwner(this)) {
            pickEscapeSpot();
        }
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
        this.threat = null;
    }

    /**
     * By day, cover-loving fish dart into the nearest cover away from the threat. Otherwise: water about 6 blocks
     * directly away from the threat; failing that, any water further away.
     */
    private void pickEscapeSpot() {
        double[] cover = this.fish.findCoverAwayFrom(this.threat.posX, this.threat.posZ);
        if (cover != null) {
            this.fish.setSwimTarget(this, cover[0], cover[1], cover[2], this.acceleration);
            return;
        }

        double dx = this.fish.posX - this.threat.posX;
        double dz = this.fish.posZ - this.threat.posZ;
        double length = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (length < 0.01D) {
            dx = this.fish.getRNG()
                .nextDouble() - 0.5D;
            dz = this.fish.getRNG()
                .nextDouble() - 0.5D;
            length = MathHelper.sqrt_double(dx * dx + dz * dz);
        }

        double awayX = this.fish.posX + dx / length * 6.0D;
        double awayZ = this.fish.posZ + dz / length * 6.0D;
        double[] spot = this.fish.findWaterSpot(awayX, this.fish.posY, awayZ, 2, 1);

        if (spot == null) {
            double[] candidate = this.fish.findWaterSpot(this.fish.posX, this.fish.posY, this.fish.posZ, 6, 1);
            if (candidate != null && distanceSq(candidate) > this.fish.getDistanceSqToEntity(this.threat)) {
                spot = candidate;
            }
        }

        if (spot != null) {
            spot = this.fish.adjustFleeSpot(spot);
            this.fish.setSwimTarget(this, spot[0], spot[1], spot[2], this.acceleration);
        }
    }

    private double distanceSq(double[] spot) {
        double dx = spot[0] - this.threat.posX;
        double dy = spot[1] - this.threat.posY;
        double dz = spot[2] - this.threat.posZ;
        return dx * dx + dy * dy + dz * dz;
    }
}
