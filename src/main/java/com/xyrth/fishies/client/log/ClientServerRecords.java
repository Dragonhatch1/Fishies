package com.xyrth.fishies.client.log;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.integrated.IntegratedServer;

import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.ServerRecords;
import com.xyrth.fishies.log.ServerRecords.Record;

/** Client: the copy of the server's records, for the Fishing Log's Server Best box. */
public final class ClientServerRecords {

    private static final Map<FishiesFood, Record> RECORDS = new EnumMap<FishiesFood, Record>(FishiesFood.class);

    private ClientServerRecords() {}

    /** Replaces the copy with the table the server sent. */
    public static void read(NBTTagCompound tag) {
        ServerRecords.fromNBT(tag, RECORDS);
    }

    /** The server's record for a species, or null if nobody has caught one. */
    public static Record get(FishiesFood food) {
        return RECORDS.get(food);
    }

    /** True if this player holds the server's record for a species (they get a crown). */
    public static boolean isMine(FishiesFood food) {
        Record record = RECORDS.get(food);
        Minecraft mc = Minecraft.getMinecraft();
        return record != null && mc.thePlayer != null
            && record.holder.equals(
                mc.thePlayer.getUniqueID());
    }

    /**
     * Server records only mean something with other players around: they're shown on a server or a world opened to
     * LAN, and hidden in plain single-player.
     */
    public static boolean shown() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!mc.isSingleplayer()) {
            return true;
        }
        IntegratedServer server = mc.getIntegratedServer();
        return server != null && server.getPublic();
    }
}
