package com.xyrth.fishies.client.model;

import net.minecraft.entity.Entity;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Reads a fish's swim-stroke cycle for the models. The models multiply the phase by a per-species rate; keep those
 * rates to one decimal place (0.7, 1.3...) so the phase wrap-around stays seamless.
 */
public final class FishAnimation {

    private FishAnimation() {}

    /** Swim-stroke phase in radians. Falls back to the age for anything that isn't a Fishies fish. */
    public static float phase(Entity entity, float ageInTicks) {
        if (entity instanceof EntitySwimmingFish) {
            return ((EntitySwimmingFish) entity).getSwimPhase(ageInTicks - entity.ticksExisted);
        }
        return ageInTicks * 0.2F;
    }

    /** Swim-stroke width in radians. */
    public static float amplitude(Entity entity, float ageInTicks) {
        if (entity instanceof EntitySwimmingFish) {
            return ((EntitySwimmingFish) entity).getSwimAmplitude(ageInTicks - entity.ticksExisted);
        }
        return 0.3F;
    }
}
