package com.xyrth.fishies.spawn;

import net.minecraft.entity.passive.IAnimals;

/** Implemented by every Fishies creature. */
public interface IFreshwaterLife extends IAnimals {

    /**
     * Where it spawned: {@link FreshwaterHabitat#RIVER}, {@link FreshwaterHabitat#LAKE} or
     * {@link FreshwaterHabitat#NONE}.
     */
    byte getHabitat();
}
