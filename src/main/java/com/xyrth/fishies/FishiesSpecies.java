package com.xyrth.fishies;

import net.minecraft.entity.EntityLiving;

import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntityTrout;

/**
 * Every Fishies creature. The order sets each one's entity ID and spawn egg damage value, so only add new entries at
 * the end.
 */
public enum FishiesSpecies {

    SALMON(EntitySalmon.class, "Salmon", 0xA8B4BC, 0xE07A5F),
    TROUT(EntityTrout.class, "Trout", 0x7C8A4E, 0xD98C9A),
    CATFISH(EntityCatfish.class, "Catfish", 0x4A4038, 0xC9B79C),
    CRAWFISH(EntityCrawfish.class, "Crawfish", 0x8E2F1E, 0xD9653B);

    public final Class<? extends EntityLiving> entityClass;
    /** Registered as "fishies.<entityName>". */
    public final String entityName;
    public final int eggBaseColor;
    public final int eggSpotColor;

    FishiesSpecies(Class<? extends EntityLiving> entityClass, String entityName, int eggBaseColor, int eggSpotColor) {
        this.entityClass = entityClass;
        this.entityName = entityName;
        this.eggBaseColor = eggBaseColor;
        this.eggSpotColor = eggSpotColor;
    }

    /** The full registered name, as used by /summon and in the lang file. */
    public String fullName() {
        return Fishies.MODID + "." + entityName;
    }

    public static FishiesSpecies byIndex(int index) {
        FishiesSpecies[] all = values();
        return index >= 0 && index < all.length ? all[index] : null;
    }
}
