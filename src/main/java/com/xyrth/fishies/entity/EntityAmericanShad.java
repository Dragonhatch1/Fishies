package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.world.World;

/**
 * American shad: a sleek, silver river fish with a dark shoulder spot. Spawns in bigger groups (4-6) in temperate
 * rivers. Drops raw fish.
 */
public class EntityAmericanShad extends EntitySwimmingFish {

    public EntityAmericanShad(World world) {
        super(world);
        this.setSize(0.45F, 0.35F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 6.0D;
    }

    /** Jumps about every 45 seconds, and the rest of its group follows (see onJumped). */
    @Override
    protected int getJumpChance() {
        return 900;
    }

    @Override
    protected double getJumpPower() {
        return 0.38D;
    }

    @Override
    protected double getJumpForward() {
        return 0.25D;
    }

    /** When one shad jumps, the others within about 4 blocks follow within a second, so the water "boils". */
    @Override
    protected void onJumped() {
        List<EntityAmericanShad> group = this.worldObj
            .getEntitiesWithinAABB(EntityAmericanShad.class, this.boundingBox.expand(4.0D, 2.0D, 4.0D));
        for (EntityAmericanShad other : group) {
            if (other != this && other.isInWater() && !other.isJumping()) {
                other.scheduleJump(2 + this.rand.nextInt(18));
            }
        }
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
