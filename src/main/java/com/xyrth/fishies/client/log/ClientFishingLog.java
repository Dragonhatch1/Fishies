package com.xyrth.fishies.client.log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import net.minecraft.util.StatCollector;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.FishingLog;

/** Client: this player's copy of their Fishing Log, and how sizes and dates are shown. */
public final class ClientFishingLog {

    /** Sent by the server on login, updated on every catch. */
    public static final FishingLog LOG = new FishingLog();

    private ClientFishingLog() {}

    /** The species' name, e.g. "Largemouth Bass". */
    public static String speciesName(FishiesFood food) {
        return StatCollector.translateToLocal("entity." + food.species.fullName() + ".name");
    }

    /** "18.3 in" or "46.5 cm", per the imperialUnits setting. */
    public static String formatLength(float cm) {
        if (Config.imperialUnits) {
            return String.format(Locale.ROOT, "%.1f in", cm / 2.54F);
        }
        return String.format(Locale.ROOT, "%.1f cm", cm);
    }

    /** "5.07 lb" or "2.30 kg" (one decimal from 10 up), per the imperialUnits setting. */
    public static String formatWeight(float kg) {
        float value = Config.imperialUnits ? kg * 2.20462F : kg;
        String unit = Config.imperialUnits ? "lb" : "kg";
        return String.format(Locale.ROOT, value < 10.0F ? "%.2f %s" : "%.1f %s", value, unit);
    }

    /** Line out for the fight HUD's spool, short: "12m" or "39ft", per the imperialUnits setting. */
    public static String formatLineOut(float blocks) {
        if (Config.imperialUnits) {
            return Math.round(blocks * 3.28084F) + "ft";
        }
        return Math.round(blocks) + "m";
    }

    /** Real-world date, e.g. "Dec 7, 2026". */
    public static String formatDate(long millis) {
        return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(millis));
    }
}
