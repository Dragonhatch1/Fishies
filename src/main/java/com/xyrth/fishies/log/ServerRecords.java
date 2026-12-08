package com.xyrth.fishies.log;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import com.xyrth.fishies.item.FishiesFood;

/**
 * The server's best catch of each species, across every player: the heaviest one. If two weigh the same, the longer
 * one wins; if they're the same length too, whoever caught theirs first keeps the record.
 *
 * <p>
 * Saved with the world (data/fishies_records.dat in the overworld). Holders are kept by UUID, so a record follows a
 * player through name changes; the name shown is the one they last logged in with.
 *
 * <p>
 * Records are also kept in single-player, but the Fishing Log only shows them on a server (or a world opened to LAN).
 */
public class ServerRecords extends WorldSavedData {

    public static final String NAME = "fishies_records";

    /** One species' record. Lengths in cm, weights in kg, date as real-world time (ms). */
    public static class Record {

        public UUID holder;
        public String name;
        public float length;
        public float weight;
        public long date;

        /** True if a catch of this length and weight takes the record from this one. */
        public boolean beatenBy(float length, float weight) {
            if (weight != this.weight) {
                return weight > this.weight;
            }
            return length > this.length;
        }
    }

    private final Map<FishiesFood, Record> records = new EnumMap<FishiesFood, Record>(FishiesFood.class);

    public ServerRecords(String name) {
        super(name);
    }

    /** The server's records (stored with the overworld), or null if no server is running. */
    public static ServerRecords get() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return null;
        }
        World world = server.worldServerForDimension(0);
        if (world == null) {
            return null;
        }
        ServerRecords data = (ServerRecords) world.mapStorage.loadData(ServerRecords.class, NAME);
        if (data == null) {
            data = new ServerRecords(NAME);
            world.mapStorage.setData(NAME, data);
        }
        return data;
    }

    /** The record for a species, or null if nobody has caught one. */
    public Record get(FishiesFood food) {
        return this.records.get(food);
    }

    /** Checks a catch against the record. Returns true if it set a new record (including the first catch). */
    public boolean submit(EntityPlayer player, FishiesFood food, float length, float weight, long date) {
        Record record = this.records.get(food);
        if (record != null && !record.beatenBy(length, weight)) {
            return false;
        }
        record = new Record();
        record.holder = player.getUniqueID();
        record.name = player.getCommandSenderName();
        record.length = length;
        record.weight = weight;
        record.date = date;
        this.records.put(food, record);
        markDirty();
        return true;
    }

    /** Keeps holders' names current: called when a player logs in. Returns true if any name changed. */
    public boolean updateName(EntityPlayer player) {
        UUID id = player.getUniqueID();
        String name = player.getCommandSenderName();
        boolean changed = false;
        for (Record record : this.records.values()) {
            if (id.equals(record.holder) && !name.equals(record.name)) {
                record.name = name;
                changed = true;
            }
        }
        if (changed) {
            markDirty();
        }
        return changed;
    }

    /** Saved by species name, so adding species later never mixes records up. */
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        for (Map.Entry<FishiesFood, Record> e : this.records.entrySet()) {
            Record r = e.getValue();
            NBTTagCompound species = new NBTTagCompound();
            species.setLong("HolderMost", r.holder.getMostSignificantBits());
            species.setLong("HolderLeast", r.holder.getLeastSignificantBits());
            species.setString("Name", r.name);
            species.setFloat("Length", r.length);
            species.setFloat("Weight", r.weight);
            species.setLong("Date", r.date);
            tag.setTag(e.getKey().name, species);
        }
        return tag;
    }

    /** Reads records written by {@link #toNBT()} into a map (used here and by the client's copy). */
    public static void fromNBT(NBTTagCompound tag, Map<FishiesFood, Record> into) {
        into.clear();
        for (FishiesFood food : FishiesFood.values()) {
            if (tag.hasKey(food.name)) {
                NBTTagCompound species = tag.getCompoundTag(food.name);
                Record r = new Record();
                r.holder = new UUID(species.getLong("HolderMost"), species.getLong("HolderLeast"));
                r.name = species.getString("Name");
                r.length = species.getFloat("Length");
                r.weight = species.getFloat("Weight");
                r.date = species.getLong("Date");
                into.put(food, r);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        fromNBT(tag.getCompoundTag("Records"), this.records);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setTag("Records", toNBT());
    }
}
