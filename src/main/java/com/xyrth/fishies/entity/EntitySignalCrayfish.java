package com.xyrth.fishies.entity;

import net.minecraft.world.World;

/**
 * Signal crayfish: a blue-grey crayfish with a white patch on each claw and red claw undersides. Cold rivers, lakes and
 * ponds. Neutral, like the crawfish: it backs away from players, but pinches back (half a heart) if you hit it.
 */
public class EntitySignalCrayfish extends EntityCrustacean {

    public EntitySignalCrayfish(World world) {
        super(world);
        this.setSize(0.4F, 0.25F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 4.0D;
    }

    @Override
    public boolean canPinch() {
        return true;
    }

    /** Tucks itself under ledges and overhangs on the bottom by day. */
    @Override
    public boolean hidesUnderCover() {
        return true;
    }
}
