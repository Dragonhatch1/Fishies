package com.xyrth.fishies.log;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;

import com.xyrth.fishies.item.FishiesFood;

/**
 * A player's Fishing Log: for each species they've caught on a rod, how many and their best (heaviest) catch.
 *
 * <p>
 * The server keeps the real one with the player (see FishingLogProperties); the client keeps a copy for the log
 * screen, sent on login and updated on every catch.
 */
public class FishingLog {

    /** One species' record. Lengths in cm, weights in kg, date as real-world time (ms). */
    public static class Entry {

        public int count;
        public float bestLength;
        public float bestWeight;
        public long bestDate;
        /** Shinies of this species caught. */
        public int shinies;
    }

    private final Map<FishiesFood, Entry> entries = new EnumMap<FishiesFood, Entry>(FishiesFood.class);

    /** The record for a species, or null if never caught. */
    public Entry get(FishiesFood food) {
        return this.entries.get(food);
    }

    /** How many different species have been caught. */
    public int speciesCaught() {
        return this.entries.size();
    }

    /** Adds a catch. Returns true if it's a new best (heaviest) for that species, including the first one. */
    public boolean record(FishiesFood food, float length, float weight, long date, boolean shiny) {
        Entry entry = this.entries.get(food);
        if (entry == null) {
            entry = new Entry();
            this.entries.put(food, entry);
        }
        ++entry.count;
        if (shiny) {
            ++entry.shinies;
        }
        if (entry.count == 1 || weight > entry.bestWeight) {
            entry.bestLength = length;
            entry.bestWeight = weight;
            entry.bestDate = date;
            return true;
        }
        return false;
    }

    /** Sets a species' record outright (client, from the server). */
    public void put(FishiesFood food, Entry entry) {
        this.entries.put(food, entry);
    }

    public void clear() {
        this.entries.clear();
    }

    /** Saved by species name, so adding species later never mixes records up. */
    public NBTTagCompound writeToNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        for (Map.Entry<FishiesFood, Entry> e : this.entries.entrySet()) {
            NBTTagCompound species = new NBTTagCompound();
            species.setInteger("Count", e.getValue().count);
            species.setFloat("Length", e.getValue().bestLength);
            species.setFloat("Weight", e.getValue().bestWeight);
            species.setLong("Date", e.getValue().bestDate);
            species.setInteger("Shinies", e.getValue().shinies);
            tag.setTag(e.getKey().name, species);
        }
        return tag;
    }

    public void readFromNBT(NBTTagCompound tag) {
        this.entries.clear();
        for (FishiesFood food : FishiesFood.values()) {
            if (tag.hasKey(food.name)) {
                NBTTagCompound species = tag.getCompoundTag(food.name);
                Entry entry = new Entry();
                entry.count = species.getInteger("Count");
                entry.bestLength = species.getFloat("Length");
                entry.bestWeight = species.getFloat("Weight");
                entry.bestDate = species.getLong("Date");
                entry.shinies = species.getInteger("Shinies");
                this.entries.put(food, entry);
            }
        }
    }
}
