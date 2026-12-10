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
 * The server's records for each species, across every player: the biggest catch and the smallest.
 * <ul>
 * <li>Biggest: the heaviest. Same weight: the longer one. Same length too: whoever caught theirs first.</li>
 * <li>Smallest: the lightest. Same weight: the shorter one. Same length too: whoever caught theirs first.</li>
 * </ul>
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

    /** The two kinds of record. */
    public enum Kind {

        BIGGEST("Records"),
        SMALLEST("Smallest");

        /** NBT key (Biggest keeps the original key, so worlds from before Server Smallest load as they were). */
        final String key;

        Kind(String key) {
            this.key = key;
        }

        /** Bit for {@link ServerRecords#submit}'s result. */
        public int bit() {
            return 1 << ordinal();
        }
    }

    /** One species' record. Lengths in cm, weights in kg, date as real-world time (ms). */
    public static class Record {

        public UUID holder;
        public String name;
        public float length;
        public float weight;
        public long date;

        /** True if a catch of this length and weight takes this record of the given kind. */
        public boolean beatenBy(Kind kind, float length, float weight) {
            if (kind == Kind.SMALLEST) {
                return weight != this.weight ? weight < this.weight : length < this.length;
            }
            return weight != this.weight ? weight > this.weight : length > this.length;
        }
    }

    private final Map<FishiesFood, Record> biggest = new EnumMap<FishiesFood, Record>(FishiesFood.class);
    private final Map<FishiesFood, Record> smallest = new EnumMap<FishiesFood, Record>(FishiesFood.class);

    private Map<FishiesFood, Record> map(Kind kind) {
        return kind == Kind.SMALLEST ? this.smallest : this.biggest;
    }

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

    /** A species' record of that kind, or null if nobody has caught one. */
    public Record get(Kind kind, FishiesFood food) {
        return map(kind).get(food);
    }

    /**
     * Checks a catch against both records. Returns the {@link Kind#bit()}s of the records it set (0 for none). The
     * first catch of a species sets both.
     */
    public int submit(EntityPlayer player, FishiesFood food, float length, float weight, long date) {
        int set = 0;
        for (Kind kind : Kind.values()) {
            Record record = map(kind).get(food);
            if (record != null && !record.beatenBy(kind, length, weight)) {
                continue;
            }
            record = new Record();
            record.holder = player.getUniqueID();
            record.name = player.getCommandSenderName();
            record.length = length;
            record.weight = weight;
            record.date = date;
            map(kind).put(food, record);
            set |= kind.bit();
        }
        if (set != 0) {
            markDirty();
        }
        return set;
    }

    /** Keeps holders' names current: called when a player logs in. Returns true if any name changed. */
    public boolean updateName(EntityPlayer player) {
        UUID id = player.getUniqueID();
        String name = player.getCommandSenderName();
        boolean changed = false;
        for (Kind kind : Kind.values()) {
            for (Record record : map(kind).values()) {
                if (id.equals(record.holder) && !name.equals(record.name)) {
                    record.name = name;
                    changed = true;
                }
            }
        }
        if (changed) {
            markDirty();
        }
        return changed;
    }

    /** Both tables, keyed by {@link Kind} (what the client is sent). */
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        for (Kind kind : Kind.values()) {
            tag.setTag(kind.key, toNBT(map(kind)));
        }
        return tag;
    }

    /** Reads both tables written by {@link #toNBT()}. */
    public static void fromNBT(NBTTagCompound tag, Map<FishiesFood, Record> biggest,
        Map<FishiesFood, Record> smallest) {
        fromNBT(tag.getCompoundTag(Kind.BIGGEST.key), biggest);
        fromNBT(tag.getCompoundTag(Kind.SMALLEST.key), smallest);
    }

    /** One table, saved by species name so adding species later never mixes records up. */
    private static NBTTagCompound toNBT(Map<FishiesFood, Record> records) {
        NBTTagCompound tag = new NBTTagCompound();
        for (Map.Entry<FishiesFood, Record> e : records.entrySet()) {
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

    private static void fromNBT(NBTTagCompound tag, Map<FishiesFood, Record> into) {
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
        fromNBT(tag, this.biggest, this.smallest);
        // A world from before Server Smallest: each species' smallest starts as its biggest (the only catch known).
        if (!tag.hasKey(Kind.SMALLEST.key)) {
            this.smallest.putAll(this.biggest);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        for (Kind kind : Kind.values()) {
            tag.setTag(kind.key, toNBT(map(kind)));
        }
    }
}
