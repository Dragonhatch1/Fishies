package com.xyrth.fishies.tourney;

/** What a Fishing Tourney is won on. */
public enum TourneyType {

    /** The longest single fish. */
    BIGGEST("biggest"),
    /** The shortest single fish. */
    SMALLEST("smallest"),
    /** The most fish of one species. */
    MOST_CAUGHT("most_caught");

    /** Lang key part: gui.fishies.tourney.type.&lt;key&gt;. */
    public final String key;

    TourneyType(String key) {
        this.key = key;
    }

    public static TourneyType byOrdinal(int i) {
        TourneyType[] all = values();
        return i >= 0 && i < all.length ? all[i] : BIGGEST;
    }
}
