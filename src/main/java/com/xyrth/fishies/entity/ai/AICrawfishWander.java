package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityCrustacean;
import com.xyrth.fishies.spawn.FreshwaterHabitat;

/** Slowly potters around the riverbed, mostly staying in water, with long pauses. */
public class AICrawfishWander extends EntityAIBase {

    private final EntityCrustacean crawfish;
    private final double speed;
    private double targetX;
    private double targetY;
    private double targetZ;
    private int timeLeft;

    public AICrawfishWander(EntityCrustacean crawfish, double speed) {
        this.crawfish = crawfish;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (this.crawfish.getRNG()
            .nextInt(80) != 0) {
            return false;
        }

        boolean inWater = this.crawfish.isInWater();
        for (int attempt = 0; attempt < 10; ++attempt) {
            int x = MathHelper.floor_double(this.crawfish.posX) + this.crawfish.getRNG()
                .nextInt(11) - 5;
            int y = MathHelper.floor_double(this.crawfish.posY) + this.crawfish.getRNG()
                .nextInt(3) - 1;
            int z = MathHelper.floor_double(this.crawfish.posZ) + this.crawfish.getRNG()
                .nextInt(11) - 5;

            // In water: only pick water spots, so it stays in the river.
            // Already on land: anything goes, and water spots are fine too.
            // Never onto mud, quicksand and other blocks it would sink into.
            if ((!inWater || this.crawfish.isWaterAt(x, y, z))
                && !FreshwaterHabitat.isSinkingBlock(this.crawfish.worldObj, x, y - 1, z)) {
                this.targetX = x + 0.5D;
                this.targetY = y;
                this.targetZ = z + 0.5D;
                return true;
            }
        }
        return false;
    }

    @Override
    public void startExecuting() {
        this.timeLeft = 160;
    }

    @Override
    public boolean continueExecuting() {
        double dx = this.targetX - this.crawfish.posX;
        double dz = this.targetZ - this.crawfish.posZ;
        return --this.timeLeft > 0 && dx * dx + dz * dz > 0.25D;
    }

    @Override
    public void updateTask() {
        this.crawfish.getMoveHelper()
            .setMoveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }
}
