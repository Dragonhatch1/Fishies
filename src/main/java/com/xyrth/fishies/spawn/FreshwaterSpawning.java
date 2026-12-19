package com.xyrth.fishies.spawn;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EntityLiving;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.entity.EntityAfricanLungfish;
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
import com.xyrth.fishies.entity.EntityBlazeEel;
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
import com.xyrth.fishies.entity.EntityChainPickerel;
import com.xyrth.fishies.entity.EntityChub;
import com.xyrth.fishies.entity.EntityCinderCarp;
import com.xyrth.fishies.entity.EntityClotfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntityElectricEel;
import com.xyrth.fishies.entity.EntityFreshwaterDrum;
import com.xyrth.fishies.entity.EntityFreshwaterJellyfish;
import com.xyrth.fishies.entity.EntityGhastGar;
import com.xyrth.fishies.entity.EntityGiantFreshwaterStingray;
import com.xyrth.fishies.entity.EntityGiantRiverPrawn;
import com.xyrth.fishies.entity.EntityGlassShrimp;
import com.xyrth.fishies.entity.EntityGlowfin;
import com.xyrth.fishies.entity.EntityGoliathTigerfish;
import com.xyrth.fishies.entity.EntityGolomyanka;
import com.xyrth.fishies.entity.EntityHeartfish;
import com.xyrth.fishies.entity.EntityLakeSturgeon;
import com.xyrth.fishies.entity.EntityLakeTrout;
import com.xyrth.fishies.entity.EntityLakeWhitefish;
import com.xyrth.fishies.entity.EntityLargemouthBass;
import com.xyrth.fishies.entity.EntityLargetoothSawfish;
import com.xyrth.fishies.entity.EntityLeechLamprey;
import com.xyrth.fishies.entity.EntityLenok;
import com.xyrth.fishies.entity.EntityMagmaMinnow;
import com.xyrth.fishies.entity.EntityMarrowEel;
import com.xyrth.fishies.entity.EntityMbuPufferfish;
import com.xyrth.fishies.entity.EntityMittenCrab;
import com.xyrth.fishies.entity.EntityMoltenLeviathan;
import com.xyrth.fishies.entity.EntityMotoroStingray;
import com.xyrth.fishies.entity.EntityMuskellunge;
import com.xyrth.fishies.entity.EntityNorthernPike;
import com.xyrth.fishies.entity.EntityObsidianRay;
import com.xyrth.fishies.entity.EntityOlm;
import com.xyrth.fishies.entity.EntityOzarkCavefish;
import com.xyrth.fishies.entity.EntityPaddlefish;
import com.xyrth.fishies.entity.EntityPeacockBass;
import com.xyrth.fishies.entity.EntityPumicePuffer;
import com.xyrth.fishies.entity.EntityPumpkinseed;
import com.xyrth.fishies.entity.EntityRainbowSmelt;
import com.xyrth.fishies.entity.EntityRedBelliedPacu;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntitySheefish;
import com.xyrth.fishies.entity.EntityShortheadRedhorse;
import com.xyrth.fishies.entity.EntitySiberianSturgeon;
import com.xyrth.fishies.entity.EntitySignalCrayfish;
import com.xyrth.fishies.entity.EntitySlimySculpin;
import com.xyrth.fishies.entity.EntitySmallmouthBass;
import com.xyrth.fishies.entity.EntityTadpoleShrimp;
import com.xyrth.fishies.entity.EntityTaimen;
import com.xyrth.fishies.entity.EntityTench;
import com.xyrth.fishies.entity.EntityTrout;
import com.xyrth.fishies.entity.EntityVeinWorm;
import com.xyrth.fishies.entity.EntityVisceralAngler;
import com.xyrth.fishies.entity.EntityWalleye;
import com.xyrth.fishies.entity.EntityWelsCatfish;
import com.xyrth.fishies.entity.EntityYellowPerch;
import com.xyrth.fishies.entity.EntityZander;

/**
 * Spawn rules for Fishies creatures.
 *
 * <p>
 * <b>Rivers</b> (river and swamp biomes) are kept stocked by {@link RiverTopUpSpawner}, which uses
 * {@link #getRiverSpawns} to pick species.
 *
 * <p>
 * <b>Lakes</b> (open-sky water in other land biomes, see {@link FreshwaterHabitat}) and <b>cave pools</b> are kept
 * stocked the same way by {@link LakeCaveStocker}, using {@link #getLakeSpawns} and {@link #getCaveSpawns}. Lake
 * species
 * come from Forge's biome dictionary, which covers biomes from other mods as well. By climate (small ponds only get the
 * fish marked "pond"):
 * <ul>
 * <li>Cold: yellow perch (pond), signal crayfish (pond), walleye, northern pike, trout, lake trout, lake whitefish,
 * burbot, rainbow smelt; the rare Arctic char (about 1 in 20 spawns, not in ponds)</li>
 * <li>Temperate: bluegill (pond), yellow perch (pond), crawfish (pond), glass shrimp (pond), largemouth bass, carp,
 * catfish, mitten crab, freshwater jellyfish, black crappie, pumpkinseed, tench; the rare bowfin (about 1 in 20) and
 * the legendary muskellunge (about 1 in 100), not in ponds; the rare tadpole shrimp in ponds only (about 1 in 20 spawns
 * there)</li>
 * <li>Warm: bluegill (pond), crawfish (pond), glass shrimp (pond), peacock bass, archerfish, Mbu pufferfish, black
 * piranha, bala shark, motoro stingray, catfish, giant river prawn; in lakes at least 3 blocks deep the rare bull
 * shark (about 1 in 20 spawns) and the legendary largetooth sawfish and giant freshwater stingray (about 1 in 100
 * each); the rare
 * tadpole shrimp in ponds only; the rare arapaima in jungle lakes at least 3 blocks deep (about 1 in 20 spawns
 * there)</li>
 * </ul>
 */
public class FreshwaterSpawning {

    /** About 1 in this many spawns in a deep jungle lake is an arapaima. Fixed on purpose: not in the config. */
    private static final int ARAPAIMA_ONE_IN = 20;
    /** The arapaima needs water at least this deep. */
    private static final int ARAPAIMA_MIN_DEPTH = 3;

    /**
     * Whether Fishies' own stockers (rivers, lakes, caves, lava and blood pools) may spawn in this world: the same
     * switches as Minecraft's spawner,
     * the doMobSpawning game rule and the server's animal spawning setting (spawn-animals), since Fishies creatures
     * count as peaceful animals.
     */
    public static boolean naturalSpawningAllowed(World world) {
        if (!world.getGameRules()
            .getGameRuleBooleanValue("doMobSpawning")) {
            return false;
        }
        MinecraftServer server = MinecraftServer.getServer();
        return server == null || server.getCanSpawnAnimals();
    }

    // ---------------------------------------------------------------- rivers

    /**
     * The river species that can live at this spot, with their weights and group sizes. River climate comes from the
     * land around the river (see {@link FreshwaterHabitat#getRiverClimate}).
     * <ul>
     * <li>Any river: salmon, trout</li>
     * <li>Non-snowy rivers and swamps: catfish, crawfish</li>
     * <li>Temperate rivers: American shad (groups of 4-6)</li>
     * <li>Temperate and warm rivers and swamps: freshwater drum</li>
     * <li>Temperate and cold rivers: the rare lake sturgeon (about 1 in 20 spawns there)</li>
     * <li>Warm rivers and swamps: the rare alligator gar (about 1 in 20 spawns there)</li>
     * <li>Temperate rivers: Chinese mitten crab (groups of 2-4)</li>
     * <li>Warm rivers and swamps: giant river prawn, archerfish (groups of 2-4), Mbu pufferfish, black piranha (schools
     * of 3-5)</li>
     * <li>Cold rivers: signal crayfish</li>
     * </ul>
     */
    public static List<BiomeGenBase.SpawnListEntry> getRiverSpawns(World world, int x, int z) {
        List<BiomeGenBase.SpawnListEntry> list = new ArrayList<BiomeGenBase.SpawnListEntry>();
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome == null) {
            return list;
        }

        boolean river = BiomeDictionary.isBiomeOfType(biome, Type.RIVER);
        boolean swamp = BiomeDictionary.isBiomeOfType(biome, Type.SWAMP);
        boolean snowy = BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
        boolean warmFreshwater = (river && !snowy) || swamp;
        FreshwaterHabitat.Climate climate = FreshwaterHabitat.getRiverClimate(world, x, z);

        if (river) {
            add(list, EntitySalmon.class, Config.salmonWeight, 2, 4);
            add(list, EntityTrout.class, Config.troutWeight, 2, 4);
        }
        if (warmFreshwater) {
            add(list, EntityCatfish.class, Config.catfishWeight, 1, 2);
            add(list, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
        }
        if (river && !swamp && climate == FreshwaterHabitat.Climate.TEMPERATE) {
            add(list, EntityAmericanShad.class, Config.americanShadWeight, 4, 6);
        }
        if ((river || swamp) && climate != FreshwaterHabitat.Climate.COLD) {
            add(list, EntityFreshwaterDrum.class, Config.freshwaterDrumWeight, 1, 3);
        }

        if (river && !swamp && climate == FreshwaterHabitat.Climate.TEMPERATE) {
            add(list, EntityMittenCrab.class, Config.mittenCrabWeight, 2, 4);
            // Temperate-river fish: found nowhere else.
            add(list, EntitySmallmouthBass.class, Config.smallmouthBassWeight, 1, 3);
            add(list, EntityBarbel.class, Config.barbelWeight, 1, 2);
            add(list, EntityChub.class, Config.chubWeight, 2, 4);
            add(list, EntityShortheadRedhorse.class, Config.shortheadRedhorseWeight, 2, 3);
            // Rare, and found only here; weights from the same list so they don't thin each other out.
            int rare = rareWeight(list);
            int wels = rareWeight(list, LEGENDARY_ONE_IN);
            add(list, EntityPaddlefish.class, rare, 1, 1);
            add(list, EntityZander.class, rare, 1, 1);
            add(list, EntityWelsCatfish.class, wels, 1, 1);
        }
        if ((river || swamp) && climate == FreshwaterHabitat.Climate.WARM) {
            add(list, EntityGiantRiverPrawn.class, Config.giantRiverPrawnWeight, 1, 2);
            add(list, EntityArcherfish.class, Config.archerfishWeight, 2, 4);
            add(list, EntityMbuPufferfish.class, Config.mbuPufferfishWeight, 1, 1);
            add(list, EntityBlackPiranha.class, Config.blackPiranhaWeight, 3, 5);
            add(list, EntityBalaShark.class, Config.balaSharkWeight, 3, 6);
            add(list, EntityMotoroStingray.class, Config.motoroStingrayWeight, 1, 2);
        }
        if (river && climate == FreshwaterHabitat.Climate.COLD) {
            add(list, EntitySignalCrayfish.class, Config.signalCrayfishWeight, 1, 3);
            // Cold-river fish: found nowhere else.
            add(list, EntityArcticGrayling.class, Config.arcticGraylingWeight, 2, 4);
            add(list, EntityBullTrout.class, Config.bullTroutWeight, 1, 2);
            add(list, EntitySlimySculpin.class, Config.slimySculpinWeight, 2, 4);
            int sheefish = rareWeight(list, RARE_RIVER_FISH_ONE_IN);
            int taimen = rareWeight(list, TAIMEN_ONE_IN);
            add(list, EntitySheefish.class, sheefish, 1, 1);
            add(list, EntityLenok.class, sheefish, 1, 1);
            add(list, EntityTaimen.class, taimen, 1, 1);
        }

        // The two big rare fish: weighted to be about 1 in RARE_RIVER_FISH_ONE_IN of the spawns where they live.
        if (river && !swamp && climate != FreshwaterHabitat.Climate.WARM) {
            add(list, EntityLakeSturgeon.class, rareWeight(list), 1, 1);
        }
        if ((river || swamp) && climate == FreshwaterHabitat.Climate.WARM) {
            // Weights worked out from the same list, so the gar, bull shark and sawfish don't thin each other out.
            int gar = rareWeight(list);
            int bull = rareWeight(list, BULL_SHARK_ONE_IN);
            int sawfish = rareWeight(list, SAWFISH_ONE_IN);
            add(list, EntityAlligatorGar.class, gar, 1, 1);
            add(list, EntityElectricEel.class, gar, 1, 1);
            add(list, EntityAfricanLungfish.class, gar, 1, 1);
            add(list, EntityBullShark.class, bull, 1, 1);
            add(list, EntityLargetoothSawfish.class, sawfish, 1, 1);
            add(list, EntityGiantFreshwaterStingray.class, sawfish, 1, 1);
        }
        return list;
    }

    /**
     * About 1 in this many spawns, where they live, is a lake sturgeon, alligator gar or tadpole shrimp. Fixed on
     * purpose.
     */
    private static final int RARE_RIVER_FISH_ONE_IN = 20;

    /** About 1 in this many spawns in warm rivers, or warm lakes at least 3 deep, is a bull shark. Fixed on purpose. */
    private static final int BULL_SHARK_ONE_IN = 20;
    /**
     * About 1 in this many spawns in the same waters is a largetooth sawfish, and the same again a giant freshwater
     * stingray: legendary. Fixed on purpose.
     */
    private static final int SAWFISH_ONE_IN = 100;
    /** About 1 in this many spawns where they live is a wels catfish or a muskellunge: legendary. Fixed on purpose. */
    private static final int LEGENDARY_ONE_IN = 100;
    /** About 1 in this many spawns in cold rivers is a taimen: legendary. Fixed on purpose. */
    private static final int TAIMEN_ONE_IN = 100;
    /** Bull sharks and sawfish need lakes at least this deep. */
    private static final int SHARK_LAKE_MIN_DEPTH = 3;

    /** A spawn weight that makes something about 1 in RARE_RIVER_FISH_ONE_IN of the spawns in this list. */
    private static int rareWeight(List<BiomeGenBase.SpawnListEntry> list) {
        return rareWeight(list, RARE_RIVER_FISH_ONE_IN);
    }

    /** A spawn weight that makes something about 1 in oneIn of the spawns in this list. */
    private static int rareWeight(List<BiomeGenBase.SpawnListEntry> list, int oneIn) {
        int total = 0;
        for (BiomeGenBase.SpawnListEntry entry : list) {
            total += entry.itemWeight;
        }
        return Math.max(1, Math.round(total / (float) (oneIn - 1)));
    }

    // ---------------------------------------------------------------- caves

    /** About 1 in this many cave spawns is a blind cave eel, and the same again a cave octopus. Fixed on purpose. */
    private static final int CAVE_RARE_ONE_IN = 20;
    /** About 1 in this many cave spawns is an olm: legendary. Fixed on purpose. */
    private static final int OLM_ONE_IN = 100;

    /**
     * Cave pools: dark water out of sight of the sky, anywhere in the world with a sky (see
     * {@link FreshwaterHabitat#isCaveWater}). Blind cavefish (schools of 3-6), cave crayfish, Ozark cavefish and
     * glowfin; the rare blind cave eel and cave octopus (about 1 in 20 each) and the legendary olm (about 1 in 100).
     */
    public static List<BiomeGenBase.SpawnListEntry> getCaveSpawns() {
        List<BiomeGenBase.SpawnListEntry> list = new ArrayList<BiomeGenBase.SpawnListEntry>();
        add(list, EntityBlindCavefish.class, Config.blindCavefishWeight, 3, 6);
        add(list, EntityCaveCrayfish.class, Config.caveCrayfishWeight, 1, 3);
        add(list, EntityOzarkCavefish.class, Config.ozarkCavefishWeight, 1, 2);
        add(list, EntityGlowfin.class, Config.glowfinWeight, 2, 3);
        int rare = rareWeight(list, CAVE_RARE_ONE_IN);
        int olm = rareWeight(list, OLM_ONE_IN);
        add(list, EntityBlindCaveEel.class, rare, 1, 1);
        add(list, EntityCaveOctopus.class, rare, 1, 1);
        add(list, EntityOlm.class, olm, 1, 1);
        return list;
    }

    // ---------------------------------------------------------------- lava and blood

    /** About 1 in this many lava or blood spawns is a rare fish (ghast gar, blaze eel, heartfish). Fixed on purpose. */
    private static final int NETHER_RARE_ONE_IN = 20;
    /** About 1 in this many is a legendary (molten leviathan, visceral angler). Fixed on purpose. */
    private static final int NETHER_LEGENDARY_ONE_IN = 100;
    /**
     * The lava and blood weights are multiplied by this. Their lists add up to so little that the rare and legendary
     * weights would otherwise round to 1, making the legendary as common as the rare fish.
     */
    private static final int NETHER_WEIGHT_SCALE = 100;

    /**
     * Nether lava (stocked by {@link NetherStocker}): magma minnows (schools of 3-6), cinder carp and obsidian rays;
     * the rare ghast gar, pumice puffer and blaze eel (about 1 in 20 each) and the legendary molten leviathan (about 1
     * in 100).
     */
    public static List<BiomeGenBase.SpawnListEntry> getLavaSpawns() {
        List<BiomeGenBase.SpawnListEntry> list = new ArrayList<BiomeGenBase.SpawnListEntry>();
        add(list, EntityMagmaMinnow.class, Config.magmaMinnowWeight * NETHER_WEIGHT_SCALE, 3, 6);
        add(list, EntityCinderCarp.class, Config.cinderCarpWeight * NETHER_WEIGHT_SCALE, 1, 2);
        add(list, EntityObsidianRay.class, Config.obsidianRayWeight * NETHER_WEIGHT_SCALE, 1, 1);
        int rare = rareWeight(list, NETHER_RARE_ONE_IN);
        add(list, EntityGhastGar.class, rare, 1, 1);
        add(list, EntityPumicePuffer.class, rare, 1, 1);
        add(list, EntityBlazeEel.class, rare, 1, 1);
        // Worked out last, so the rare fish count towards its 1 in 100.
        int legendary = rareWeight(list, NETHER_LEGENDARY_ONE_IN);
        add(list, EntityMoltenLeviathan.class, legendary, 1, 1);
        return list;
    }

    /**
     * Biomes O' Plenty blood pools in the Nether (stocked by {@link NetherStocker}): clotfish (groups of 2-4), leech
     * lampreys and vein worms; the rare heartfish (about 1 in 20) and the legendary visceral angler (about 1 in 100).
     */
    public static List<BiomeGenBase.SpawnListEntry> getBloodSpawns() {
        List<BiomeGenBase.SpawnListEntry> list = new ArrayList<BiomeGenBase.SpawnListEntry>();
        add(list, EntityClotfish.class, Config.clotfishWeight * NETHER_WEIGHT_SCALE, 2, 4);
        add(list, EntityLeechLamprey.class, Config.leechLampreyWeight * NETHER_WEIGHT_SCALE, 1, 2);
        add(list, EntityVeinWorm.class, Config.veinWormWeight * NETHER_WEIGHT_SCALE, 1, 3);
        int rare = rareWeight(list, NETHER_RARE_ONE_IN);
        add(list, EntityHeartfish.class, rare, 1, 1);
        add(list, EntityMarrowEel.class, rare, 1, 1);
        int legendary = rareWeight(list, NETHER_LEGENDARY_ONE_IN);
        add(list, EntityVisceralAngler.class, legendary, 1, 1);
        return list;
    }

    // ---------------------------------------------------------------- lakes

    /**
     * The species for this lake (from {@link FreshwaterHabitat#surveyLake}), with their weights and group sizes. See
     * the class description for what lives where.
     */
    public static List<BiomeGenBase.SpawnListEntry> getLakeSpawns(FreshwaterHabitat.Lake lake) {
        List<BiomeGenBase.SpawnListEntry> list = new ArrayList<BiomeGenBase.SpawnListEntry>();
        switch (lake.climate) {
            case COLD:
                add(list, EntityYellowPerch.class, Config.yellowPerchWeight, 2, 4);
                add(list, EntitySignalCrayfish.class, Config.signalCrayfishWeight, 1, 3);
                if (!lake.pond) {
                    add(list, EntityWalleye.class, Config.walleyeWeight, 1, 3);
                    add(list, EntityNorthernPike.class, Config.northernPikeWeight, 1, 1);
                    add(list, EntityTrout.class, Config.troutWeight, 2, 4);
                    // Cold-lake fish: found nowhere else.
                    add(list, EntityLakeTrout.class, Config.lakeTroutWeight, 1, 2);
                    add(list, EntityLakeWhitefish.class, Config.lakeWhitefishWeight, 3, 5);
                    add(list, EntityBurbot.class, Config.burbotWeight, 1, 2);
                    add(list, EntityRainbowSmelt.class, Config.rainbowSmeltWeight, 4, 8);
                    int coldRare = rareWeight(list);
                    add(list, EntityArcticChar.class, coldRare, 1, 1);
                    add(list, EntityGolomyanka.class, coldRare, 1, 1);
                    // Legendary, and only in lakes deep enough for it.
                    if (lake.depth >= 3) {
                        add(list, EntitySiberianSturgeon.class, rareWeight(list, LEGENDARY_ONE_IN), 1, 1);
                    }
                }
                break;

            case TEMPERATE:
                add(list, EntityBluegill.class, Config.bluegillWeight, 3, 5);
                add(list, EntityYellowPerch.class, Config.yellowPerchWeight, 2, 4);
                add(list, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
                add(list, EntityGlassShrimp.class, Config.glassShrimpWeight, 4, 8);
                if (!lake.pond) {
                    add(list, EntityLargemouthBass.class, Config.largemouthBassWeight, 1, 3);
                    add(list, EntityCarp.class, Config.carpWeight, 1, 2);
                    add(list, EntityCatfish.class, Config.catfishWeight, 1, 2);
                    add(list, EntityMittenCrab.class, Config.mittenCrabWeight, 2, 4);
                    add(list, EntityFreshwaterJellyfish.class, Config.freshwaterJellyfishWeight, 2, 5);
                    // Temperate-lake fish: found nowhere else.
                    add(list, EntityBlackCrappie.class, Config.blackCrappieWeight, 3, 5);
                    add(list, EntityPumpkinseed.class, Config.pumpkinseedWeight, 2, 4);
                    add(list, EntityTench.class, Config.tenchWeight, 1, 2);
                    int bowfin = rareWeight(list);
                    int muskie = rareWeight(list, LEGENDARY_ONE_IN);
                    add(list, EntityBowfin.class, bowfin, 1, 1);
                    add(list, EntityChainPickerel.class, bowfin, 1, 1);
                    add(list, EntityMuskellunge.class, muskie, 1, 1);
                } else {
                    add(list, EntityTadpoleShrimp.class, rareWeight(list), 1, 2);
                }
                break;

            case WARM:
                add(list, EntityBluegill.class, Config.bluegillWeight, 3, 5);
                add(list, EntityCrawfish.class, Config.crawfishWeight, 1, 3);
                add(list, EntityGlassShrimp.class, Config.glassShrimpWeight, 4, 8);
                if (lake.pond) {
                    add(list, EntityTadpoleShrimp.class, rareWeight(list), 1, 2);
                } else {
                    add(list, EntityPeacockBass.class, Config.peacockBassWeight, 1, 3);
                    add(list, EntityArcherfish.class, Config.archerfishWeight, 2, 4);
                    add(list, EntityMbuPufferfish.class, Config.mbuPufferfishWeight, 1, 1);
                    add(list, EntityBlackPiranha.class, Config.blackPiranhaWeight, 3, 5);
                    add(list, EntityBalaShark.class, Config.balaSharkWeight, 3, 6);
                    add(list, EntityMotoroStingray.class, Config.motoroStingrayWeight, 1, 2);
                    add(list, EntityCatfish.class, Config.catfishWeight, 1, 2);
                    add(list, EntityGiantRiverPrawn.class, Config.giantRiverPrawnWeight, 1, 2);
                    int tropicalRare = rareWeight(list);
                    add(list, EntityGoliathTigerfish.class, tropicalRare, 1, 1);
                    add(list, EntityRedBelliedPacu.class, tropicalRare, 1, 1);

                    if (lake.jungle && lake.depth >= ARAPAIMA_MIN_DEPTH) {
                        // Weighted so it's about 1 in ARAPAIMA_ONE_IN of the spawns here, whatever the other weights.
                        int total = 0;
                        for (BiomeGenBase.SpawnListEntry entry : list) {
                            total += entry.itemWeight;
                        }
                        int weight = Math.max(1, Math.round(total / (float) (ARAPAIMA_ONE_IN - 1)));
                        add(list, EntityArapaima.class, weight, 1, 1);
                    }
                    if (lake.depth >= SHARK_LAKE_MIN_DEPTH) {
                        int bull = rareWeight(list, BULL_SHARK_ONE_IN);
                        int sawfish = rareWeight(list, SAWFISH_ONE_IN);
                        add(list, EntityBullShark.class, bull, 1, 1);
                        add(list, EntityLargetoothSawfish.class, sawfish, 1, 1);
                        add(list, EntityGiantFreshwaterStingray.class, sawfish, 1, 1);
                    }
                }
                break;
        }
        return list;
    }

    private static void add(List<BiomeGenBase.SpawnListEntry> list, Class<? extends EntityLiving> entityClass,
        int weight, int min, int max) {
        if (weight > 0) {
            list.add(new BiomeGenBase.SpawnListEntry(entityClass, weight, min, max));
        }
    }
}
