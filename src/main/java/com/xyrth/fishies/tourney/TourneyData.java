package com.xyrth.fishies.tourney;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * Every Fishing Tourney on the server, running or finished with prizes still to claim. Saved with the world
 * (data/fishies_tourneys.dat in the overworld).
 */
public class TourneyData extends WorldSavedData {

    public static final String NAME = "fishies_tourneys";

    public final List<Tourney> tourneys = new ArrayList<Tourney>();
    private int nextId = 1;

    public TourneyData(String name) {
        super(name);
    }

    /** The server's tourneys, or null if no server is running. */
    public static TourneyData get() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return null;
        }
        World world = server.worldServerForDimension(0);
        if (world == null) {
            return null;
        }
        TourneyData data = (TourneyData) world.mapStorage.loadData(TourneyData.class, NAME);
        if (data == null) {
            data = new TourneyData(NAME);
            world.mapStorage.setData(NAME, data);
        }
        return data;
    }

    public int takeId() {
        markDirty();
        return this.nextId++;
    }

    public Tourney byId(int id) {
        for (Tourney t : this.tourneys) {
            if (t.id == id) {
                return t;
            }
        }
        return null;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.tourneys.clear();
        this.nextId = Math.max(1, tag.getInteger("NextId"));
        NBTTagList list = tag.getTagList("Tourneys", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            this.tourneys.add(Tourney.fromNBT(list.getCompoundTagAt(i)));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("NextId", this.nextId);
        NBTTagList list = new NBTTagList();
        for (Tourney t : this.tourneys) {
            list.appendTag(t.toNBT());
        }
        tag.setTag("Tourneys", list);
    }
}
