package com.xyrth.fishies.entity.ai;

import com.xyrth.fishies.entity.EntityBlackPiranha;

/**
 * Piranha: goes for the nearest player or mob in the water within 8 blocks and bites about once a second. See
 * {@link AIPredatorHunt} for who it leaves alone.
 */
public class AIPiranhaHunt extends AIPredatorHunt {

    public AIPiranhaHunt(EntityBlackPiranha fish) {
        super(fish, 8.0D, 12.0D, 20);
    }
}
