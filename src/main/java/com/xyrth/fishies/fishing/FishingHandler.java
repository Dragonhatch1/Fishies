package com.xyrth.fishies.fishing;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.compat.CoFHRods;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Swaps the bobber thrown by a fishing rod for a Fishies bobber, when Fishies fishing is on in the config.
 *
 * <p>
 * Thermal Foundation's rods throw CoFH's bobber, which is replaced the same way, keeping the rod's bonuses.
 *
 * <p>
 * The vanilla rod is left alone: when it throws its bobber, the bobber is replaced before it enters the world. Reeling
 * in calls the bobber, so the Fishies bobber handles that too. With the setting off, nothing is changed.
 */
public class FishingHandler {

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!Config.fishiesFishing || event.world.isRemote) {
            return;
        }
        if (event.entity.getClass() != EntityFishHook.class && !CoFHRods.isCoFHHook(event.entity)) {
            return;
        }
        EntityPlayer angler = ((EntityFishHook) event.entity).field_146042_b;
        if (angler == null) {
            return;
        }

        // The new bobber is thrown from the player just like the vanilla one, and takes over the player's line.
        EntityFishiesHook hook = new EntityFishiesHook(event.world, angler);
        hook.setRodBonus(CoFHRods.lureBonus(event.entity), CoFHRods.luckBonus(event.entity));
        event.world.spawnEntityInWorld(hook);
        event.setCanceled(true);
    }
}
