package com.xyrth.fishies.tourney;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.xyrth.fishies.item.FishiesFood;

/**
 * One Fishing Tourney: its settings, everyone who joined and their best so far, and (once it's over) who won.
 *
 * <p>
 * The prizes are only pictures of what to give: the operator keeps the items they set them from. Winners get copies
 * when they claim from their Fishing Log.
 *
 * <p>
 * The clock only runs while the server does: time with the server off doesn't count, so a 2-hour tourney always gets
 * 2 hours of play.
 */
public class Tourney {

    /** Places with a prize: 1st, 2nd, 3rd. */
    public static final int PLACES = 3;
    /** Prize slots per place. */
    public static final int SLOTS_PER_PLACE = 2;

    /** An angler who joined, and their result so far. */
    public static class Angler {

        public UUID id;
        public String name;
        /** Best length (cm) for Biggest / Smallest; 0 if none yet. */
        public float best;
        /** How many caught, for Most Caught. */
        public int count;
        /** When their current score was reached (real time, ms): the earlier one wins a tie. */
        public long scoredAt;

        NBTTagCompound toNBT() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setLong("Most", this.id.getMostSignificantBits());
            tag.setLong("Least", this.id.getLeastSignificantBits());
            tag.setString("Name", this.name);
            tag.setFloat("Best", this.best);
            tag.setInteger("Count", this.count);
            tag.setLong("At", this.scoredAt);
            return tag;
        }

        static Angler fromNBT(NBTTagCompound tag) {
            Angler a = new Angler();
            a.id = new UUID(tag.getLong("Most"), tag.getLong("Least"));
            a.name = tag.getString("Name");
            a.best = tag.getFloat("Best");
            a.count = tag.getInteger("Count");
            a.scoredAt = tag.getLong("At");
            return a;
        }
    }

    public int id;
    public String name = "";
    public TourneyType type = TourneyType.BIGGEST;
    /** The species that counts, or null for any fish (Biggest and Smallest only). */
    public FishiesFood species;
    /** Time left (ms). Counts down only while the server is running (see TourneyManager). */
    public long remaining;
    /** When it finished (real time, ms), so old finished tourneys can be forgotten. */
    public long finishedAt;
    public String startedBy = "";
    /** Prize pictures: place * SLOTS_PER_PLACE + slot. Null for an empty slot. */
    public final ItemStack[] prizes = new ItemStack[PLACES * SLOTS_PER_PLACE];
    public final Map<UUID, Angler> anglers = new LinkedHashMap<UUID, Angler>();
    public boolean finished;
    /** Once finished: who won each place (null if nobody), and whether they've claimed. */
    public final UUID[] winners = new UUID[PLACES];
    public final String[] winnerNames = new String[PLACES];
    public final boolean[] claimed = new boolean[PLACES];

    public boolean counts(FishiesFood food) {
        return this.species == null || this.species == food;
    }

    /** True if this angler has a score at all (a fish that counts). */
    public boolean hasScore(Angler a) {
        return this.type == TourneyType.MOST_CAUGHT ? a.count > 0 : a.best > 0.0F;
    }

    /**
     * Records a catch for an angler who joined. Returns true if their score changed.
     */
    public boolean recordCatch(Angler a, FishiesFood food, float lengthCm, long now) {
        if (!counts(food)) {
            return false;
        }
        switch (this.type) {
            case MOST_CAUGHT:
                ++a.count;
                a.scoredAt = now;
                return true;
            case SMALLEST:
                if (lengthCm > 0.0F && (a.best <= 0.0F || lengthCm < a.best)) {
                    a.best = lengthCm;
                    a.scoredAt = now;
                    return true;
                }
                return false;
            default:
                if (lengthCm > a.best) {
                    a.best = lengthCm;
                    a.scoredAt = now;
                    return true;
                }
                return false;
        }
    }

    /** Everyone with a score, best first. Ties: whoever reached it first. */
    public List<Angler> standings() {
        List<Angler> list = new ArrayList<Angler>();
        for (Angler a : this.anglers.values()) {
            if (hasScore(a)) {
                list.add(a);
            }
        }
        Collections.sort(list, new Comparator<Angler>() {

            @Override
            public int compare(Angler x, Angler y) {
                int c;
                if (Tourney.this.type == TourneyType.MOST_CAUGHT) {
                    c = y.count - x.count;
                } else if (Tourney.this.type == TourneyType.SMALLEST) {
                    c = Float.compare(x.best, y.best);
                } else {
                    c = Float.compare(y.best, x.best);
                }
                return c != 0 ? c : Long.compare(x.scoredAt, y.scoredAt);
            }
        });
        return list;
    }

    /** The current leader's id, or null. */
    public UUID leader() {
        List<Angler> s = standings();
        return s.isEmpty() ? null : s.get(0).id;
    }

    /** Ends it: the top 3 with a score win their places. */
    public void finish() {
        this.finished = true;
        this.remaining = 0L;
        this.finishedAt = System.currentTimeMillis();
        List<Angler> s = standings();
        for (int place = 0; place < PLACES; ++place) {
            if (place < s.size()) {
                this.winners[place] = s.get(place).id;
                this.winnerNames[place] = s.get(place).name;
            }
        }
    }

    /** True while a winner still has prizes to claim. */
    public boolean hasUnclaimed() {
        for (int place = 0; place < PLACES; ++place) {
            if (this.winners[place] != null && !this.claimed[place] && hasPrize(place)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPrize(int place) {
        for (int s = 0; s < SLOTS_PER_PLACE; ++s) {
            if (this.prizes[place * SLOTS_PER_PLACE + s] != null) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- saving

    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Id", this.id);
        tag.setString("Name", this.name);
        tag.setInteger("Type", this.type.ordinal());
        tag.setInteger("Species", this.species == null ? -1 : this.species.ordinal());
        tag.setLong("Remaining", this.remaining);
        tag.setLong("FinishedAt", this.finishedAt);
        tag.setString("StartedBy", this.startedBy);
        tag.setTag("Prizes", prizesToNBT());
        NBTTagList list = new NBTTagList();
        for (Angler a : this.anglers.values()) {
            list.appendTag(a.toNBT());
        }
        tag.setTag("Anglers", list);
        tag.setBoolean("Finished", this.finished);
        NBTTagList won = new NBTTagList();
        for (int place = 0; place < PLACES; ++place) {
            NBTTagCompound w = new NBTTagCompound();
            if (this.winners[place] != null) {
                w.setLong("Most", this.winners[place].getMostSignificantBits());
                w.setLong("Least", this.winners[place].getLeastSignificantBits());
                w.setString("Name", this.winnerNames[place]);
            }
            w.setBoolean("Claimed", this.claimed[place]);
            won.appendTag(w);
        }
        tag.setTag("Winners", won);
        return tag;
    }

    public static Tourney fromNBT(NBTTagCompound tag) {
        Tourney t = new Tourney();
        t.id = tag.getInteger("Id");
        t.name = tag.getString("Name");
        t.type = TourneyType.byOrdinal(tag.getInteger("Type"));
        int sp = tag.getInteger("Species");
        t.species = sp < 0 ? null : FishiesFood.byDamage(sp);
        t.remaining = tag.getLong("Remaining");
        t.finishedAt = tag.getLong("FinishedAt");
        t.startedBy = tag.getString("StartedBy");
        prizesFromNBT(tag.getTagList("Prizes", 10), t.prizes);
        NBTTagList list = tag.getTagList("Anglers", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            Angler a = Angler.fromNBT(list.getCompoundTagAt(i));
            t.anglers.put(a.id, a);
        }
        t.finished = tag.getBoolean("Finished");
        NBTTagList won = tag.getTagList("Winners", 10);
        for (int place = 0; place < PLACES && place < won.tagCount(); ++place) {
            NBTTagCompound w = won.getCompoundTagAt(place);
            if (w.hasKey("Most")) {
                t.winners[place] = new UUID(w.getLong("Most"), w.getLong("Least"));
                t.winnerNames[place] = w.getString("Name");
            }
            t.claimed[place] = w.getBoolean("Claimed");
        }
        return t;
    }

    public NBTTagList prizesToNBT() {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.prizes.length; ++i) {
            if (this.prizes[i] != null) {
                NBTTagCompound item = new NBTTagCompound();
                item.setByte("Slot", (byte) i);
                this.prizes[i].writeToNBT(item);
                list.appendTag(item);
            }
        }
        return list;
    }

    public static void prizesFromNBT(NBTTagList list, ItemStack[] into) {
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound item = list.getCompoundTagAt(i);
            int slot = item.getByte("Slot");
            if (slot >= 0 && slot < into.length) {
                into[slot] = ItemStack.loadItemStackFromNBT(item);
            }
        }
    }
}
