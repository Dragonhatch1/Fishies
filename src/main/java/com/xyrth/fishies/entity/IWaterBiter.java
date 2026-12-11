package com.xyrth.fishies.entity;

import net.minecraft.entity.EntityLivingBase;

/** A fish that bites players and mobs in the water (see {@link com.xyrth.fishies.entity.ai.AIPredatorHunt}). */
public interface IWaterBiter {

    /** Bites the target (server side). */
    void bite(EntityLivingBase target);
}
