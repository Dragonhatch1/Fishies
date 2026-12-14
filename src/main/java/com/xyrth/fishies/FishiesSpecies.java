package com.xyrth.fishies;

import net.minecraft.entity.EntityLiving;

import com.xyrth.fishies.entity.EntityAlligatorGar;
import com.xyrth.fishies.entity.EntityAmericanShad;
import com.xyrth.fishies.entity.EntityArapaima;
import com.xyrth.fishies.entity.EntityArcherfish;
import com.xyrth.fishies.entity.EntityArcticChar;
import com.xyrth.fishies.entity.EntityArcticGrayling;
import com.xyrth.fishies.entity.EntityBalaShark;
import com.xyrth.fishies.entity.EntityBarbel;
import com.xyrth.fishies.entity.EntityBlackCrappie;
import com.xyrth.fishies.entity.EntityBlackPiranha;
import com.xyrth.fishies.entity.EntityBlindCaveEel;
import com.xyrth.fishies.entity.EntityBlindCavefish;
import com.xyrth.fishies.entity.EntityBluegill;
import com.xyrth.fishies.entity.EntityBowfin;
import com.xyrth.fishies.entity.EntityBullShark;
import com.xyrth.fishies.entity.EntityBullTrout;
import com.xyrth.fishies.entity.EntityBurbot;
import com.xyrth.fishies.entity.EntityCarp;
import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCaveCrayfish;
import com.xyrth.fishies.entity.EntityCaveOctopus;
import com.xyrth.fishies.entity.EntityChub;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntityFreshwaterDrum;
import com.xyrth.fishies.entity.EntityFreshwaterJellyfish;
import com.xyrth.fishies.entity.EntityGiantFreshwaterStingray;
import com.xyrth.fishies.entity.EntityGiantRiverPrawn;
import com.xyrth.fishies.entity.EntityGlassShrimp;
import com.xyrth.fishies.entity.EntityGlowfin;
import com.xyrth.fishies.entity.EntityLakeSturgeon;
import com.xyrth.fishies.entity.EntityLakeTrout;
import com.xyrth.fishies.entity.EntityLakeWhitefish;
import com.xyrth.fishies.entity.EntityLargemouthBass;
import com.xyrth.fishies.entity.EntityLargetoothSawfish;
import com.xyrth.fishies.entity.EntityMbuPufferfish;
import com.xyrth.fishies.entity.EntityMittenCrab;
import com.xyrth.fishies.entity.EntityMotoroStingray;
import com.xyrth.fishies.entity.EntityMuskellunge;
import com.xyrth.fishies.entity.EntityNorthernPike;
import com.xyrth.fishies.entity.EntityOlm;
import com.xyrth.fishies.entity.EntityMagmaMinnow;
import com.xyrth.fishies.entity.EntityCinderCarp;
import com.xyrth.fishies.entity.EntityBlazeEel;
import com.xyrth.fishies.entity.EntityObsidianRay;
import com.xyrth.fishies.entity.EntityGhastGar;
import com.xyrth.fishies.entity.EntityMoltenLeviathan;
import com.xyrth.fishies.entity.EntityLeechLamprey;
import com.xyrth.fishies.entity.EntityClotfish;
import com.xyrth.fishies.entity.EntityVeinWorm;
import com.xyrth.fishies.entity.EntityHeartfish;
import com.xyrth.fishies.entity.EntityVisceralAngler;
import com.xyrth.fishies.entity.EntityOzarkCavefish;
import com.xyrth.fishies.entity.EntityPeacockBass;
import com.xyrth.fishies.entity.EntityPumpkinseed;
import com.xyrth.fishies.entity.EntityRainbowSmelt;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntitySheefish;
import com.xyrth.fishies.entity.EntityShortheadRedhorse;
import com.xyrth.fishies.entity.EntitySiberianSturgeon;
import com.xyrth.fishies.entity.EntityLenok;
import com.xyrth.fishies.entity.EntityGolomyanka;
import com.xyrth.fishies.entity.EntityPaddlefish;
import com.xyrth.fishies.entity.EntityZander;
import com.xyrth.fishies.entity.EntityChainPickerel;
import com.xyrth.fishies.entity.EntityElectricEel;
import com.xyrth.fishies.entity.EntityAfricanLungfish;
import com.xyrth.fishies.entity.EntityGoliathTigerfish;
import com.xyrth.fishies.entity.EntityRedBelliedPacu;
import com.xyrth.fishies.entity.EntityPumicePuffer;
import com.xyrth.fishies.entity.EntityMarrowEel;
import com.xyrth.fishies.entity.EntitySignalCrayfish;
import com.xyrth.fishies.entity.EntitySlimySculpin;
import com.xyrth.fishies.entity.EntitySmallmouthBass;
import com.xyrth.fishies.entity.EntityTadpoleShrimp;
import com.xyrth.fishies.entity.EntityTaimen;
import com.xyrth.fishies.entity.EntityTench;
import com.xyrth.fishies.entity.EntityTrout;
import com.xyrth.fishies.entity.EntityWalleye;
import com.xyrth.fishies.entity.EntityWelsCatfish;
import com.xyrth.fishies.entity.EntityYellowPerch;

/**
 * Every Fishies creature. The order sets each one's entity ID and spawn egg damage value, so only add new entries at
 * the end.
 */
public enum FishiesSpecies {

    SALMON(EntitySalmon.class, "Salmon", 0xA8B4BC, 0xE07A5F),
    TROUT(EntityTrout.class, "Trout", 0x7C8A4E, 0xD98C9A),
    CATFISH(EntityCatfish.class, "Catfish", 0x4A4038, 0xC9B79C),
    CRAWFISH(EntityCrawfish.class, "Crawfish", 0x8E2F1E, 0xD9653B),
    LARGEMOUTH_BASS(EntityLargemouthBass.class, "LargemouthBass", 0x4E6B32, 0x2B3A1E),
    BLUEGILL(EntityBluegill.class, "Bluegill", 0x4A6A7A, 0xE0A040),
    YELLOW_PERCH(EntityYellowPerch.class, "YellowPerch", 0xD8C23A, 0x3A3A1A),
    CARP(EntityCarp.class, "Carp", 0xB8903A, 0x6E5A2E),
    NORTHERN_PIKE(EntityNorthernPike.class, "NorthernPike", 0x3E5A30, 0xD8D8A0),
    WALLEYE(EntityWalleye.class, "Walleye", 0xA8954A, 0xE8E0B0),
    PEACOCK_BASS(EntityPeacockBass.class, "PeacockBass", 0xC9C84A, 0xE0662A),
    ARAPAIMA(EntityArapaima.class, "Arapaima", 0x5E6A5A, 0xA8322A),
    AMERICAN_SHAD(EntityAmericanShad.class, "AmericanShad", 0xC8D0D4, 0x3E5A5E),
    FRESHWATER_DRUM(EntityFreshwaterDrum.class, "FreshwaterDrum", 0xA8A8A0, 0x5E5E58),
    LAKE_STURGEON(EntityLakeSturgeon.class, "LakeSturgeon", 0x5A5246, 0xC8BFA8),
    ALLIGATOR_GAR(EntityAlligatorGar.class, "AlligatorGar", 0x5E5A3A, 0x2E2A1E),
    MITTEN_CRAB(EntityMittenCrab.class, "MittenCrab", 0x5E5230, 0x3A2A18),
    GIANT_RIVER_PRAWN(EntityGiantRiverPrawn.class, "GiantRiverPrawn", 0x8E9EA4, 0x2E6FD0),
    TADPOLE_SHRIMP(EntityTadpoleShrimp.class, "TadpoleShrimp", 0x6E6A3A, 0xC8A070),
    SIGNAL_CRAYFISH(EntitySignalCrayfish.class, "SignalCrayfish", 0x4E5660, 0xE8F0EC),
    GLASS_SHRIMP(EntityGlassShrimp.class, "GlassShrimp", 0xD8E8E8, 0xE08C46),
    ARCHERFISH(EntityArcherfish.class, "Archerfish", 0xD8DCD0, 0x1E1E1E),
    MBU_PUFFERFISH(EntityMbuPufferfish.class, "MbuPufferfish", 0x8C9C3C, 0x3E4C1C),
    BLACK_PIRANHA(EntityBlackPiranha.class, "BlackPiranha", 0x34343C, 0xD03020),
    /** Can't be caught: no food item. */
    FRESHWATER_JELLYFISH(EntityFreshwaterJellyfish.class, "FreshwaterJellyfish", 0xDCE8F0, 0xE0B0C8),
    BULL_SHARK(EntityBullShark.class, "BullShark", 0x727A80, 0xECECE6),
    LARGETOOTH_SAWFISH(EntityLargetoothSawfish.class, "LargetoothSawfish", 0x8A7A52, 0xF2ECD8),
    BALA_SHARK(EntityBalaShark.class, "BalaShark", 0xC8CED2, 0x18181A),
    MOTORO_STINGRAY(EntityMotoroStingray.class, "MotoroStingray", 0x7A5A3A, 0xF0902A),
    GIANT_FRESHWATER_STINGRAY(EntityGiantFreshwaterStingray.class, "GiantFreshwaterStingray", 0x8A7E6A, 0xEEE8DA),
    // Cold waters
    ARCTIC_GRAYLING(EntityArcticGrayling.class, "ArcticGrayling", 0x4A4A66, 0xC05A8A),
    TAIMEN(EntityTaimen.class, "Taimen", 0xA87A40, 0xC03A22),
    BULL_TROUT(EntityBullTrout.class, "BullTrout", 0x4A5A3A, 0xD8D090),
    SHEEFISH(EntitySheefish.class, "Sheefish", 0xC4CCD0, 0x5A6A72),
    SLIMY_SCULPIN(EntitySlimySculpin.class, "SlimySculpin", 0x7A6A4A, 0x2E2618),
    LAKE_TROUT(EntityLakeTrout.class, "LakeTrout", 0x4A5560, 0xE8E2C8),
    ARCTIC_CHAR(EntityArcticChar.class, "ArcticChar", 0x3A5058, 0xE05A2A),
    LAKE_WHITEFISH(EntityLakeWhitefish.class, "LakeWhitefish", 0xCCD2D6, 0x6A7A84),
    BURBOT(EntityBurbot.class, "Burbot", 0x7A6E44, 0x2A2414),
    RAINBOW_SMELT(EntityRainbowSmelt.class, "RainbowSmelt", 0xD0E0E4, 0xB088C0),
    // Temperate waters
    SMALLMOUTH_BASS(EntitySmallmouthBass.class, "SmallmouthBass", 0x9A7A42, 0x3E301A),
    BARBEL(EntityBarbel.class, "Barbel", 0xB09050, 0xB0603A),
    CHUB(EntityChub.class, "Chub", 0xB8B49A, 0xD06A2A),
    SHORTHEAD_REDHORSE(EntityShortheadRedhorse.class, "ShortheadRedhorse", 0xA89454, 0xD03A22),
    WELS_CATFISH(EntityWelsCatfish.class, "WelsCatfish", 0x6A6A50, 0x24261C),
    MUSKELLUNGE(EntityMuskellunge.class, "Muskellunge", 0xA8AE80, 0x3E4428),
    BLACK_CRAPPIE(EntityBlackCrappie.class, "BlackCrappie", 0xB8BCAE, 0x1E2220),
    PUMPKINSEED(EntityPumpkinseed.class, "Pumpkinseed", 0xF08A2A, 0x3AA0A8),
    TENCH(EntityTench.class, "Tench", 0x6A7A34, 0xC02818),
    BOWFIN(EntityBowfin.class, "Bowfin", 0x6E7448, 0x101010),
    // Caves
    CAVE_OCTOPUS(EntityCaveOctopus.class, "CaveOctopus", 0xE2C6D6, 0xB88EA8),
    BLIND_CAVEFISH(EntityBlindCavefish.class, "BlindCavefish", 0xEBC2BC, 0xC08C88),
    OZARK_CAVEFISH(EntityOzarkCavefish.class, "OzarkCavefish", 0xDEDED8, 0xAEAEA6),
    CAVE_CRAYFISH(EntityCaveCrayfish.class, "CaveCrayfish", 0xE8E6E0, 0xC8C4BC),
    BLIND_CAVE_EEL(EntityBlindCaveEel.class, "BlindCaveEel", 0xD29E94, 0xA06A60),
    GLOWFIN(EntityGlowfin.class, "Glowfin", 0x1E2838, 0x7AF4FF),
    OLM(EntityOlm.class, "Olm", 0xEEBCB2, 0xE04A5A),
    // Lava Lakes
    MAGMA_MINNOW(EntityMagmaMinnow.class, "MagmaMinnow", 0x3A1A10, 0xFF8A20),
    CINDER_CARP(EntityCinderCarp.class, "CinderCarp", 0x1E1A1A, 0xFF6A1A),
    BLAZE_EEL(EntityBlazeEel.class, "BlazeEel", 0xB0501A, 0xFFD040),
    OBSIDIAN_RAY(EntityObsidianRay.class, "ObsidianRay", 0x1A1424, 0xFF6A1A),
    GHAST_GAR(EntityGhastGar.class, "GhastGar", 0xE8E4DC, 0xA0A0A0),
    MOLTEN_LEVIATHAN(EntityMoltenLeviathan.class, "MoltenLeviathan", 0x2A2020, 0xFF7A10),
    // Blood Pools (Biomes O' Plenty)
    LEECH_LAMPREY(EntityLeechLamprey.class, "LeechLamprey", 0x5A1A1A, 0xC04040),
    CLOTFISH(EntityClotfish.class, "Clotfish", 0x6A1010, 0x3A0808),
    VEIN_WORM(EntityVeinWorm.class, "VeinWorm", 0xA03040, 0x5A1020),
    HEARTFISH(EntityHeartfish.class, "Heartfish", 0xC02030, 0xFF8090),
    VISCERAL_ANGLER(EntityVisceralAngler.class, "VisceralAngler", 0xD8B4A8, 0x8A5A54),
    // Added later (kept at the end so existing entity ids don't move)
    /** Cold lakes: legendary. */
    SIBERIAN_STURGEON(EntitySiberianSturgeon.class, "SiberianSturgeon", 0x3A3630, 0xECE6D4),
    /** Rare fish, two found only in each habitat. */
    LENOK(EntityLenok.class, "Lenok", 0x4A5A3A, 0xB89A5A),
    GOLOMYANKA(EntityGolomyanka.class, "Golomyanka", 0xF2D8D4, 0xD89AA0),
    PADDLEFISH(EntityPaddlefish.class, "Paddlefish", 0x3A4A5A, 0xDCDFE2),
    ZANDER(EntityZander.class, "Zander", 0x4A5240, 0xE8E4C0),
    CHAIN_PICKEREL(EntityChainPickerel.class, "ChainPickerel", 0x3A5A2A, 0xA8B060),
    ELECTRIC_EEL(EntityElectricEel.class, "ElectricEel", 0x2E2A24, 0xE89040),
    AFRICAN_LUNGFISH(EntityAfricanLungfish.class, "AfricanLungfish", 0x5A5A3A, 0xCDC49E),
    GOLIATH_TIGERFISH(EntityGoliathTigerfish.class, "GoliathTigerfish", 0x5A6458, 0xC04030),
    PUMICE_PUFFER(EntityPumicePuffer.class, "PumicePuffer", 0x6A6460, 0xFF8A2A),
    MARROW_EEL(EntityMarrowEel.class, "MarrowEel", 0xF2E8D6, 0xC03030),
    RED_BELLIED_PACU(EntityRedBelliedPacu.class, "RedBelliedPacu", 0x4E5C5E, 0xD04030);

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
