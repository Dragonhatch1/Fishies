package com.xyrth.fishies.log;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.xyrth.fishies.network.FishiesNetwork;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;

/**
 * Keeps each player's Fishing Log attached to them: created with the player, carried over on death and dimension
 * changes, and sent to the player when they log in (along with the server's records).
 *
 * <p>
 * Register on the Forge bus (constructing, cloning) and the FML bus (login).
 */
public class FishingLogEvents {

    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer) {
            FishingLogProperties.register((EntityPlayer) event.entity);
        }
    }

    /** The new player entity after death or a dimension change keeps the old one's log. */
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        FishingLogProperties.get(event.entityPlayer)
            .readFromNBT(
                FishingLogProperties.get(event.original)
                    .writeToNBT());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            FishiesNetwork.sendLog((EntityPlayerMP) event.player);
            // A record holder who changed their name shows up under the new one, for everyone.
            ServerRecords records = ServerRecords.get();
            if (records != null && records.updateName(event.player)) {
                FishiesNetwork.broadcastRecords();
            } else {
                FishiesNetwork.sendRecords((EntityPlayerMP) event.player);
            }
        }
    }
}
