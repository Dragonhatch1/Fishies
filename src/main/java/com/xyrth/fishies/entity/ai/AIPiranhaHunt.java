package com.xyrth.fishies.entity.ai;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;

import com.xyrth.fishies.entity.EntityBlackPiranha;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * Piranha: goes for the nearest player or mob in the water with it (within {@link #RANGE} blocks), chases it, and
 * bites whenever it's close enough. Gives up when the target leaves the water, climbs into a boat or gets away. Never
 * other water creatures, anyone in a boat (any vehicle, so modded boats count), creative players, or anyone on Peaceful.
 */
public class AIPiranhaHunt extends EntityAIBase {

    /** How far it notices prey (blocks). */
    private static final double RANGE = 8.0D;
    /** Prey further than this gets away. */
    private static final double GIVE_UP_RANGE = 12.0D;
    /** Ticks between bites. */
    private static final int BITE_COOLDOWN = 20;
    /** Ticks between looks for prey while there's none. */
    private static final int SEARCH_INTERVAL = 10;

    private final EntityBlackPiranha fish;
    private EntityLivingBase target;
    private int searchTimer;
    private int biteTimer;

    public AIPiranhaHunt(EntityBlackPiranha fish) {
        this.fish = fish;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.fish.isInWater() || this.fish.getBaitHook() != null) {
            return false;
        }
        if (--this.searchTimer > 0) {
            return false;
        }
        this.searchTimer = SEARCH_INTERVAL;
        this.target = findPrey();
        return this.target != null;
    }

    @Override
    public boolean continueExecuting() {
        return this.target != null && isPrey(this.target)
            && this.fish.isInWater()
            && this.fish.getBaitHook() == null
            && this.fish.getDistanceSqToEntity(this.target) < GIVE_UP_RANGE * GIVE_UP_RANGE;
    }

    @Override
    public void updateTask() {
        EntityLivingBase prey = this.target;
        // Aim at its middle, or its feet if its middle is out of the water, or stay level if neither is in water.
        double y = prey.posY + prey.height * 0.4D;
        if (!this.fish.isWaterAt(prey.posX, y, prey.posZ)) {
            y = this.fish.isWaterAt(prey.posX, prey.posY + 0.1D, prey.posZ) ? prey.posY + 0.1D : this.fish.posY;
        }
        this.fish.setSwimTarget(this, prey.posX, y, prey.posZ, this.fish.getFleeAccelerationValue());

        if (this.biteTimer > 0) {
            --this.biteTimer;
            return;
        }
        double reach = (this.fish.width + prey.width) * 0.5D + 0.6D;
        if (this.fish.boundingBox.expand(reach - this.fish.width * 0.5D, 0.4D, reach - this.fish.width * 0.5D)
            .intersectsWith(prey.boundingBox)) {
            this.fish.bite(prey);
            this.biteTimer = BITE_COOLDOWN + this.fish.getRNG()
                .nextInt(8);
        }
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
        this.target = null;
    }

    private EntityLivingBase findPrey() {
        AxisAlignedBB area = this.fish.boundingBox.expand(RANGE, RANGE * 0.5D, RANGE);
        List<?> nearby = this.fish.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
        EntityLivingBase best = null;
        double bestDistance = RANGE * RANGE;
        for (Object object : nearby) {
            EntityLivingBase living = (EntityLivingBase) object;
            if (living == this.fish || !isPrey(living)) {
                continue;
            }
            double distance = this.fish.getDistanceSqToEntity(living);
            if (distance < bestDistance) {
                best = living;
                bestDistance = distance;
            }
        }
        return best;
    }

    private boolean isPrey(EntityLivingBase living) {
        if (!living.isEntityAlive() || !living.isInWater() || living instanceof IFreshwaterLife) {
            return false;
        }
        // Safe in any boat, vanilla or modded, even one sitting low in the water: anything riding a vehicle rather than
        // an animal is out of reach. (Riding a swimming horse doesn't count.)
        if (living.ridingEntity != null && !(living.ridingEntity instanceof EntityLivingBase)) {
            return false;
        }
        if (living instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) living;
            return !player.capabilities.disableDamage && this.fish.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
        }
        return true;
    }
}
