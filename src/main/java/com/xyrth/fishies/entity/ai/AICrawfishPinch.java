package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

import com.xyrth.fishies.entity.EntityCrustacean;

/**
 * Neutral behavior: if something hurts the crawfish, it scuttles after the attacker for a few seconds and pinches it
 * when it gets close.
 */
public class AICrawfishPinch extends EntityAIBase {

    private final EntityCrustacean crawfish;
    private final double speed;
    private EntityLivingBase target;
    private int cooldown;

    public AICrawfishPinch(EntityCrustacean crawfish, double speed) {
        this.crawfish = crawfish;
        this.speed = speed;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase attacker = this.crawfish.getAITarget();
        if (attacker == null || !attacker.isEntityAlive()
            || this.crawfish.ticksExisted - this.crawfish.func_142015_aE() > 100
            || this.crawfish.getDistanceToEntity(attacker) > 8.0D) {
            return false;
        }
        this.target = attacker;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return shouldExecute();
    }

    @Override
    public void startExecuting() {
        this.cooldown = 0;
    }

    @Override
    public void updateTask() {
        this.crawfish.getLookHelper()
            .setLookPositionWithEntity(this.target, 30.0F, 30.0F);
        this.crawfish.getMoveHelper()
            .setMoveTo(this.target.posX, this.target.posY, this.target.posZ, this.speed);

        if (this.cooldown > 0) {
            --this.cooldown;
            return;
        }

        double reach = this.crawfish.width + this.target.width * 0.5D + 0.6D;
        if (this.crawfish.getDistanceSqToEntity(this.target) <= reach * reach
            && Math.abs(this.target.posY - this.crawfish.posY) < 1.5D) {
            this.crawfish.attackEntityAsMob(this.target);
            this.cooldown = 20;
        }
    }

    @Override
    public void resetTask() {
        this.target = null;
    }
}
