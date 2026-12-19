package com.xyrth.fishies.compat;

import java.lang.reflect.Field;

import net.minecraft.entity.Entity;

import com.xyrth.fishies.Fishies;

/**
 * Thermal Foundation's fishing rods (CoFHCore's ItemFishingRodAdv) throw CoFH's own bobber, which gives each rod a
 * luck and speed bonus on top of its enchantments. Read by reflection, so CoFHCore isn't needed.
 */
public final class CoFHRods {

    private static final String HOOK_CLASS = "cofh.core.entity.EntityCoFHFishHook";

    private CoFHRods() {}

    public static boolean isCoFHHook(Entity entity) {
        return HOOK_CLASS.equals(
            entity.getClass()
                .getName());
    }

    /** The rod's bonus to Luck of the Sea (0 for any other bobber). */
    public static int luckBonus(Entity hook) {
        return read(hook, "luckModifier");
    }

    /** The rod's bonus to Lure (0 for any other bobber). */
    public static int lureBonus(Entity hook) {
        return read(hook, "speedModifier");
    }

    private static int read(Entity hook, String name) {
        if (!isCoFHHook(hook)) {
            return 0;
        }
        try {
            Field field = hook.getClass()
                .getDeclaredField(name);
            field.setAccessible(true);
            return field.getInt(hook);
        } catch (ReflectiveOperationException e) {
            Fishies.LOG.warn("Couldn't read {} from CoFH's fishing bobber", name, e);
            return 0;
        }
    }
}
