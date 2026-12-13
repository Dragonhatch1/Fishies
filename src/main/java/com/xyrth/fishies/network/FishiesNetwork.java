package com.xyrth.fishies.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.log.FishingLogProperties;
import com.xyrth.fishies.log.ServerRecords;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * Fishies' network channel: sends players their Fishing Log, their catches, the server's records and Server Best
 * announcements.
 */
public final class FishiesNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Fishies.MODID);

    private FishiesNetwork() {}

    public static void init() {
        CHANNEL.registerMessage(MessageLogSync.Handler.class, MessageLogSync.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(MessageCatch.Handler.class, MessageCatch.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(MessageRecords.Handler.class, MessageRecords.class, 2, Side.CLIENT);
        CHANNEL.registerMessage(MessageServerBest.Handler.class, MessageServerBest.class, 3, Side.CLIENT);
        CHANNEL.registerMessage(MessageFight.Handler.class, MessageFight.class, 4, Side.CLIENT);
        CHANNEL.registerMessage(MessageReel.Handler.class, MessageReel.class, 5, Side.SERVER);
        CHANNEL.registerMessage(MessageTourneys.Handler.class, MessageTourneys.class, 6, Side.CLIENT);
        CHANNEL.registerMessage(MessageOpenTourneyStart.Handler.class, MessageOpenTourneyStart.class, 7, Side.CLIENT);
        CHANNEL.registerMessage(MessageTourneyAction.Handler.class, MessageTourneyAction.class, 8, Side.SERVER);
        CHANNEL.registerMessage(MessageOpenTourneyStop.Handler.class, MessageOpenTourneyStop.class, 9, Side.CLIENT);
    }

    /** Sends a player their whole Fishing Log. */
    public static void sendLog(EntityPlayerMP player) {
        CHANNEL.sendTo(
            new MessageLogSync(
                FishingLogProperties.get(player)
                    .writeToNBT()),
            player);
    }

    /** Sends a player the server's records. */
    public static void sendRecords(EntityPlayerMP player) {
        ServerRecords records = ServerRecords.get();
        if (records != null) {
            CHANNEL.sendTo(new MessageRecords(records.toNBT()), player);
        }
    }

    /** Sends everyone online the server's records (after one changes). */
    public static void broadcastRecords() {
        ServerRecords records = ServerRecords.get();
        if (records != null) {
            CHANNEL.sendToAll(new MessageRecords(records.toNBT()));
        }
    }
}
