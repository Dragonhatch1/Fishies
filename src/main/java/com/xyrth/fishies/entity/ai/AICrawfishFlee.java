package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityCrawfish;

/**
 * Backs away from players who come close (sneaking players can get twice as close). The range and speed come from the
 * crawfish, so blue crawfish notice you sooner and back away faster.
 */
public class AICrawfishFlee extends EntityAIBase {

    private final EntityCrawfish crawfish;
    private final double speed;
    private EntityPlayer threat;

    public AICrawfishFlee(EntityCrawfish crawfish, double speed) {
        this.crawfish = crawfish;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        double range = this.crawfish.getFleeRange();
        EntityPlayer player = this.crawfish.worldObj.getClosestPlayerToEntity(this.crawfish, range);
        if (player == null) {
            return false;
        }
        if (player.isSneaking() && this.crawfish.getDistanceToEntity(player) > range * 0.5D) {
            return false;
        }
        this.threat = player;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return this.threat != null && this.threat.isEntityAlive()
            && this.crawfish.getDistanceToEntity(this.threat) < this.crawfish.getFleeRange() * 1.5D;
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
                this.speed * this.crawfish.getFleeSpeedMultiplier());
    }

    @Override
    public void resetTask() {
        this.threat = null;
    }
}
