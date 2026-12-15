package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * African lungfish: a spotted, eel-like swamp fish with thread-like fins. It breathes air, so out of water it lasts
 * about ten times as long as other fish before it starts to suffocate. Rare; takes worms or crawfish.
 */
public class EntityAfricanLungfish extends EntitySwimmingFish {

    public EntityAfricanLungfish(World world) {
        super(world);
        this.setSize(0.7F, 0.3F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 10.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.025D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Out of water it uses its air ten times slower than other fish: it breathes air. */
    @Override
    public void onEntityUpdate() {
        int air = this.getAir();
        super.onEntityUpdate();
        if (this.isEntityAlive() && !this.isInWater() && this.ticksExisted % 10 != 0) {
            this.setAir(air); // undo this tick's loss on 9 ticks out of 10
        }
    }
}
