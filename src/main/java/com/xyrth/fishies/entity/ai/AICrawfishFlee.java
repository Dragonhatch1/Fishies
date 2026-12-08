package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityCrustacean;

/**
 * Backs away from players who come close (sneaking players can get twice as close, and so can anyone while it's under
 * cover). The range and speed come from the
 * crawfish, so blue crawfish notice you sooner and back away faster. Species that don't pinch also run (faster and
 * further) from anything that hurts them.
 */
public class AICrawfishFlee extends EntityAIBase {

    private final EntityCrustacean crawfish;
    private final double speed;
    private EntityLivingBase threat;
    /** True while running from something that hurt it (non-pinching species only): runs faster and further. */
    private boolean panicked;

    public AICrawfishFlee(EntityCrustacean crawfish, double speed) {
        this.crawfish = crawfish;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        // Species that don't pinch back run from whatever just hurt them.
        if (!this.crawfish.canPinch()) {
            EntityLivingBase attacker = this.crawfish.getAITarget();
            if (attacker != null && attacker.isEntityAlive()
                && this.crawfish.ticksExisted - this.crawfish.func_142015_aE() < 100) {
                this.threat = attacker;
                this.panicked = true;
                return true;
            }
        }

        double range = this.crawfish.getFleeRange();
        EntityPlayer player = this.crawfish.worldObj.getClosestPlayerToEntity(this.crawfish, range);
        if (player == null) {
            return false;
        }
        // Under cover it feels safer: you can get twice as close (and sneaking halves that again).
        if (Cover.isUnder(this.crawfish)) {
            range *= Cover.COVERED_FLEE_RANGE;
        }
        if (player.isSneaking()) {
            range *= 0.5D;
        }
        if (this.crawfish.getDistanceToEntity(player) > range) {
            return false;
        }
        this.threat = player;
        this.panicked = false;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        double range = this.panicked ? Math.max(8.0D, this.crawfish.getFleeRange() * 2.0D)
            : this.crawfish.getFleeRange() * 1.5D;
        return this.threat != null && this.threat.isEntityAlive()
            && this.crawfish.getDistanceToEntity(this.threat) < range;
    }

    @Override
    public void updateTask() {
        double dx = this.crawfish.posX - this.threat.posX;
        double dz = this.crawfish.posZ - this.threat.posZ;
        double length = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (length < 0.01D) {
            dx = 1.0D;
            dz = 0.0D;
            length = 1.0D;
        }
        this.crawfish.getMoveHelper()
            .setMoveTo(
                this.crawfish.posX + dx / length * 3.0D,
                this.crawfish.posY,
                this.crawfish.posZ + dz / length * 3.0D,
                this.speed * this.crawfish.getFleeSpeedMultiplier() * (this.panicked ? 1.5D : 1.0D));
    }

    @Override
    public void resetTask() {
        this.threat = null;
    }
}
