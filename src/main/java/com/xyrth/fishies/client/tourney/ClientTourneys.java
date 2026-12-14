package com.xyrth.fishies.client.tourney;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StatCollector;

import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.tourney.Tourney;
import com.xyrth.fishies.tourney.TourneyType;

/** The client's copy of the Fishing Tourneys, as the server last sent them (see TourneyManager.sync). */
public final class ClientTourneys {

    /** One standings row. */
    public static class Row {

        public int place;
        public String name;
        public float best;
        public int count;
        public boolean me;
    }

    /** One tourney, as this player sees it. */
    public static class View {

        public int id;
        public String name;
        public TourneyType type;
        public FishiesFood species;
        /** When it ends, on this computer's clock (ms). */
        public long endsAt;
        public String startedBy;
        public final ItemStack[] prizes = new ItemStack[Tourney.PLACES * Tourney.SLOTS_PER_PLACE];
        public int anglers;
        public boolean finished;
        public boolean claimable;
        public boolean joined;
        public final List<Row> standings = new ArrayList<Row>();
        /** How many anglers have a score. */
        public int scored;
        /** Your place (0 = 1st), or -1. */
        public int myPlace;
        public float myBest;
        public int myCount;

        public long millisLeft() {
            return Math.max(0L, this.endsAt - System.currentTimeMillis());
        }

        /** "Biggest" etc. */
        public String typeName() {
            return StatCollector.translateToLocal("gui.fishies.tourney.type." + this.type.key);
        }

        /** "Largemouth Bass", or "Any fish". */
        public String fishName() {
            return this.species == null ? StatCollector.translateToLocal("gui.fishies.tourney.anyfish")
                : ClientFishingLog.speciesName(this.species);
        }

        /** A score as shown: a length, or a count. */
        public String score(float best, int count) {
            if (this.type == TourneyType.MOST_CAUGHT) {
                return String.valueOf(count);
            }
            return best > 0.0F ? ClientFishingLog.formatLength(best) : "—";
        }
    }

    private static final List<View> TOURNEYS = new ArrayList<View>();
    private static int mine = -1;
    private static boolean canStart;

    private ClientTourneys() {}

    public static void read(NBTTagCompound root) {
        long now = System.currentTimeMillis();
        List<View> fresh = new ArrayList<View>();
        NBTTagList list = root.getTagList("Tourneys", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound v = list.getCompoundTagAt(i);
            View t = new View();
            t.id = v.getInteger("Id");
            t.name = v.getString("Name");
            t.type = TourneyType.byOrdinal(v.getInteger("Type"));
            int sp = v.getInteger("Species");
            t.species = sp < 0 ? null : FishiesFood.byDamage(sp);
            t.endsAt = now + v.getLong("Left");
            t.startedBy = v.getString("StartedBy");
            Tourney.prizesFromNBT(v.getTagList("Prizes", 10), t.prizes);
            t.anglers = v.getInteger("Anglers");
            t.finished = v.getBoolean("Finished");
            t.claimable = v.getBoolean("Claimable");
            t.joined = v.getBoolean("Joined");
            NBTTagList rows = v.getTagList("Standings", 10);
            for (int r = 0; r < rows.tagCount(); ++r) {
                NBTTagCompound rt = rows.getCompoundTagAt(r);
                Row row = new Row();
                row.place = rt.getInteger("Place");
                row.name = rt.getString("Name");
                row.best = rt.getFloat("Best");
                row.count = rt.getInteger("Count");
                row.me = rt.getBoolean("Me");
                t.standings.add(row);
            }
            t.scored = v.getInteger("Scored");
            t.myPlace = v.getInteger("MyPlace");
            t.myBest = v.getFloat("MyBest");
            t.myCount = v.getInteger("MyCount");
            fresh.add(t);
        }
        synchronized (TOURNEYS) {
            TOURNEYS.clear();
            TOURNEYS.addAll(fresh);
        }
        mine = root.getInteger("Mine");
        canStart = root.getBoolean("CanStart");
    }

    /** Running tourneys, then finished ones with prizes for you. */
    public static List<View> all() {
        synchronized (TOURNEYS) {
            return Collections.unmodifiableList(new ArrayList<View>(TOURNEYS));
        }
    }

    public static List<View> running() {
        List<View> out = new ArrayList<View>();
        for (View t : all()) {
            if (!t.finished) {
                out.add(t);
            }
        }
        return out;
    }

    public static List<View> claimable() {
        List<View> out = new ArrayList<View>();
        for (View t : all()) {
            if (t.claimable) {
                out.add(t);
            }
        }
        return out;
    }

    /** The running tourney you're in, or null. */
    public static View mine() {
        for (View t : all()) {
            if (t.id == mine && !t.finished) {
                return t;
            }
        }
        return null;
    }

    public static boolean canStart() {
        return canStart;
    }

    /** "1:42:10" (h:mm:ss), or "42:10" under an hour. */
    public static String clock(long ms) {
        long s = ms / 1000L;
        long h = s / 3600, m = (s / 60) % 60, sec = s % 60;
        return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec)
            : String.format(Locale.ROOT, "%d:%02d", m, sec);
    }

    /** "1:42 left" style, hours and minutes. */
    public static String shortLeft(long ms) {
        long min = (ms + 59999L) / 60000L;
        return String.format(Locale.ROOT, "%d:%02d", min / 60, min % 60);
    }

    /** "1st", "2nd", "3rd", "4th"... */
    public static String placeName(int place) {
        int n = place + 1;
        if (n <= 3) {
            return StatCollector.translateToLocal("gui.fishies.tourney.place." + n);
        }
        return n + StatCollector.translateToLocal("gui.fishies.tourney.place.th");
    }
}
