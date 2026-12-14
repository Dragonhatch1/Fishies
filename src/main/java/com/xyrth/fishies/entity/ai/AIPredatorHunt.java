package com.xyrth.fishies.entity.ai;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;

import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.entity.IWaterBiter;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * A predator in the water: goes for the nearest player or mob in the water with it (within its range), chases it, and
 * bites whenever it's close enough. Gives up when the target leaves the water, gets into a boat or gets away. Never
 * bites other water creatures, anyone riding a vehicle (any boat, modded ones too), creative players, or players on
 * Peaceful. Used by the black piranha and the bull shark.
 */
public class AIPredatorHunt extends EntityAIBase {

    /** Ticks between looks for prey while there's none. */
    private static final int SEARCH_INTERVAL = 10;

    private final EntitySwimmingFish fish;
    private final IWaterBiter biter;
    /** How far it notices prey (blocks). */
    private final double range;
    /** Prey further than this gets away. */
    private final double giveUpRange;
    /** Ticks between bites. */
    private final int biteCooldown;

    private EntityLivingBase target;
    private int searchTimer;
    private int biteTimer;

    public <T extends EntitySwimmingFish & IWaterBiter> AIPredatorHunt(T fish, double range, double giveUpRange,
        int biteCooldown) {
        this.fish = fish;
        this.biter = fish;
        this.range = range;
        this.giveUpRange = giveUpRange;
        this.biteCooldown = biteCooldown;
        this.setMutexBits(1);
    }

    /**
     * Whether a water predator may attack this creature: alive and in the water (the fish's own liquid: lava or blood
     * for the Nether fish), not a water creature itself, not in
     * a boat (or any vehicle), and not a creative player or a player on Peaceful.
     */
    public static boolean canAttack(EntitySwimmingFish fish, EntityLivingBase living) {
        if (living == fish || !living.isEntityAlive()
            || !fish.isInMyLiquid(living)
            || living instanceof IFreshwaterLife) {
            return false;
        }
        // Safe in any boat, vanilla or modded, even one sitting low in the water: anything riding a vehicle rather
        // than an animal is out of reach. (Riding a swimming horse doesn't count.)
        if (living.ridingEntity != null && !(living.ridingEntity instanceof EntityLivingBase)) {
            return false;
        }
        if (living instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) living;
            return !player.capabilities.disableDamage && fish.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
        }
        return true;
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
        return this.target != null && canAttack(this.fish, this.target)
            && this.fish.isInWater()
            && this.fish.getBaitHook() == null
            && this.fish.getDistanceSqToEntity(this.target) < this.giveUpRange * this.giveUpRange;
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
        double reach = 0.6D;
        if (this.fish.boundingBox.expand(reach, 0.4D, reach)
            .intersectsWith(prey.boundingBox)) {
            this.biter.bite(prey);
            this.biteTimer = this.biteCooldown + this.fish.getRNG()
                .nextInt(Math.max(1, this.biteCooldown / 3));
        }
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
        this.target = null;
    }

    private EntityLivingBase findPrey() {
        AxisAlignedBB area = this.fish.boundingBox.expand(this.range, this.range * 0.5D, this.range);
        List<?> nearby = this.fish.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
        EntityLivingBase best = null;
        double bestDistance = this.range * this.range;
        for (Object object : nearby) {
            EntityLivingBase living = (EntityLivingBase) object;
            if (!canAttack(this.fish, living)) {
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
}
