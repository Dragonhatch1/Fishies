package com.xyrth.fishies.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.log.FishingLogProperties;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** Fishies' network channel: sends players their Fishing Log and their catches. */
public final class FishiesNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Fishies.MODID);

    private FishiesNetwork() {}

    public static void init() {
        CHANNEL.registerMessage(MessageLogSync.Handler.class, MessageLogSync.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(MessageCatch.Handler.class, MessageCatch.class, 1, Side.CLIENT);
    }

    /** Sends a player their whole Fishing Log. */
    public static void sendLog(EntityPlayerMP player) {
        CHANNEL.sendTo(
            new MessageLogSync(
                FishingLogProperties.get(player)
                    .writeToNBT()),
            player);
    }
}
