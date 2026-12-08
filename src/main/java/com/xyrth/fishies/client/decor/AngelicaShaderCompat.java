package com.xyrth.fishies.client.decor;

import java.lang.reflect.Method;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.Loader;

/**
 * Optional Angelica support, by reflection (Fishies doesn't need Angelica).
 *
 * <p>
 * Angelica's Iris.setShaderMaterialOverride(block, meta) makes every vertex drawn until the reset carry another
 * block's shader ID. The decorations use tall grass, so any shader pack waves them like grass. Without Angelica, or
 * with shaders off, nothing changes.
 */
final class AngelicaShaderCompat {

    private static final Method SET_OVERRIDE;
    private static final Method RESET_OVERRIDE;

    static {
        Method set = null;
        Method reset = null;
        if (Loader.isModLoaded("angelica")) {
            try {
                Class<?> iris = Class.forName("net.coderbot.iris.Iris");
                set = iris.getMethod("setShaderMaterialOverride", Block.class, int.class);
                reset = iris.getMethod("resetShaderMaterialOverride");
                Fishies.LOG.info("Angelica found: river decorations will sway with shader packs");
            } catch (Exception e) {
                Fishies.LOG.warn("Angelica found, but its shader override isn't available; decorations won't sway", e);
                set = null;
                reset = null;
            }
        }
        SET_OVERRIDE = set;
        RESET_OVERRIDE = reset;
    }

    private AngelicaShaderCompat() {}

    /** Vertices from here on act as tall grass in shader packs. */
    static void beginGrass() {
        if (SET_OVERRIDE != null && Config.decorationShaderSway) {
            try {
                SET_OVERRIDE.invoke(null, Blocks.tallgrass, 1);
            } catch (Exception ignored) {
                // sway is cosmetic; never break chunk building over it
            }
        }
    }

    static void end() {
        if (RESET_OVERRIDE != null && Config.decorationShaderSway) {
            try {
                RESET_OVERRIDE.invoke(null);
            } catch (Exception ignored) {
                // see beginGrass
            }
        }
    }
}
