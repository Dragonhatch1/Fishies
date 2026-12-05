package com.xyrth.fishies.spawn;

import net.minecraft.entity.passive.IAnimals;

/**
 * Marks Fishies creatures. Minecraft counts every entity of this type against the Fishies spawn cap, so they never use
 * up vanilla's water (squid) or animal slots.
 */
public interface IFreshwaterLife extends IAnimals {
}
