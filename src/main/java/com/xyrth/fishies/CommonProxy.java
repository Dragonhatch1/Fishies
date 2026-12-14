package com.xyrth.fishies;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.xyrth.fishies.compat.BaublesCompat;
import com.xyrth.fishies.compat.HungerOverhaulValues;
import com.xyrth.fishies.entity.EntityFireproofItem;
import com.xyrth.fishies.entity.EntityWaterSpit;
import com.xyrth.fishies.fishing.Bait;
import com.xyrth.fishies.fishing.FishingHandler;
import com.xyrth.fishies.fishing.WormDrops;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.item.FishiesOreDict;
import com.xyrth.fishies.item.HarvestCraftDishes;
import com.xyrth.fishies.item.ItemFishiesDish;
import com.xyrth.fishies.item.ItemFishiesFood;
import com.xyrth.fishies.item.ItemFishiesSpawnEgg;
import com.xyrth.fishies.item.ItemInsects;
import com.xyrth.fishies.item.ItemNetheriteRod;
import com.xyrth.fishies.item.ItemPolarizedSunglasses;
import com.xyrth.fishies.item.ItemTackleTray;
import com.xyrth.fishies.item.ItemTacklebox;
import com.xyrth.fishies.item.ItemWorms;
import com.xyrth.fishies.item.NetheriteRodRecipes;
import com.xyrth.fishies.log.FishingLogEvents;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageCatch;
import com.xyrth.fishies.network.MessageFight;
import com.xyrth.fishies.network.MessageServerBest;
import com.xyrth.fishies.spawn.LakeCaveStocker;
import com.xyrth.fishies.spawn.NetherStocker;
import com.xyrth.fishies.spawn.RiverTopUpSpawner;
import com.xyrth.fishies.tackle.TackleRecipes;
import com.xyrth.fishies.tourney.TourneyManager;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

/** Server-side proxy, and the setup shared by both sides. */
public class CommonProxy {

    public static ItemFishiesSpawnEgg spawnEgg;
    public static ItemFishiesFood rawFish;
    public static ItemFishiesFood cookedFish;
    /** The HarvestCraft dishes; null when HarvestCraft isn't installed. */
    public static ItemFishiesDish dish;
    /** Worms: the everyday fishing bait. */
    public static ItemWorms worms;
    /** Insects: fishing bait (archerfish). */
    public static ItemInsects insects;
    /** Tacklebox (tiers 0-4 as damage) and the Tackle Tray that upgrades it. */
    public static ItemTacklebox tacklebox;
    public static ItemTackleTray tackleTray;
    /** Polarized Sunglasses: lava fish glow through the lava while they're worn. */
    public static ItemPolarizedSunglasses sunglasses;
    /** Netherite Rod: the fireproof-bobber rod, the only one that can fish in lava. */
    public static ItemNetheriteRod netheriteRod;

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());

        // Each creature is registered under the name "fishies.<Name>", e.g. /summon fishies.Catfish
        int id = 0;
        for (FishiesSpecies species : FishiesSpecies.values()) {
            EntityRegistry
                .registerModEntity(species.entityClass, species.entityName, id++, Fishies.instance, 64, 3, true);
        }
        // The archerfish's water jet (its own ID, well clear of the creatures').
        EntityRegistry.registerModEntity(EntityWaterSpit.class, "WaterSpit", 100, Fishies.instance, 64, 10, true);
        // Dropped lava and blood fish: an item that doesn't burn.
        EntityRegistry
            .registerModEntity(EntityFireproofItem.class, "FireproofItem", 101, Fishies.instance, 64, 20, true);

        spawnEgg = new ItemFishiesSpawnEgg();
        GameRegistry.registerItem(spawnEgg, "spawn_egg");

        rawFish = new ItemFishiesFood(false);
        cookedFish = new ItemFishiesFood(true);
        GameRegistry.registerItem(rawFish, "raw_fish");
        GameRegistry.registerItem(cookedFish, "cooked_fish");
        HarvestCraftDishes.registerItem();
        worms = new ItemWorms();
        GameRegistry.registerItem(worms, "worms");
        insects = new ItemInsects();
        GameRegistry.registerItem(insects, "insects");
        tacklebox = new ItemTacklebox();
        GameRegistry.registerItem(tacklebox, "tacklebox");
        tackleTray = new ItemTackleTray();
        GameRegistry.registerItem(tackleTray, "tackle_tray");
        netheriteRod = new ItemNetheriteRod();
        GameRegistry.registerItem(netheriteRod, "netherite_rod");
        sunglasses = new ItemPolarizedSunglasses();
        GameRegistry.registerItem(sunglasses, "polarized_sunglasses");
        // With Baubles: make sure there's a head bauble slot for them.
        BaublesCompat.assignHeadSlot();
        MinecraftForge.EVENT_BUS.register(new WormDrops());

        // Stocking: rivers, lakes, caves (and the Nether, below) are each kept topped up near players.
        FMLCommonHandler.instance()
            .bus()
            .register(new RiverTopUpSpawner());
        FMLCommonHandler.instance()
            .bus()
            .register(LakeCaveStocker.LAKE);
        FMLCommonHandler.instance()
            .bus()
            .register(LakeCaveStocker.CAVE);
        // Fishing Tourneys: ending on time, login sync, and players' requests (FML bus)
        FMLCommonHandler.instance()
            .bus()
            .register(new TourneyManager());
        FMLCommonHandler.instance()
            .bus()
            .register(NetherStocker.LAVA);
        FMLCommonHandler.instance()
            .bus()
            .register(NetherStocker.BLOOD);
        MinecraftForge.EVENT_BUS.register(new FishingHandler());

        // Fishing Log: kept with each player, sent to them on login and on every catch.
        FishiesNetwork.init();
        FishingLogEvents logEvents = new FishingLogEvents();
        MinecraftForge.EVENT_BUS.register(logEvents);
        FMLCommonHandler.instance()
            .bus()
            .register(logEvents);

        Fishies.LOG.info("Fishies " + Tags.VERSION + " loaded");
    }

    public void init(FMLInitializationEvent event) {
        // Vanilla smelting: each raw Fishies food cooks into its cooked version.
        // (Reminder: GT5U recipes are to be added later.)
        for (FishiesFood food : FishiesFood.values()) {
            GameRegistry.addSmelting(rawFish.stackOf(food, 1), cookedFish.stackOf(food, 1), 0.35F);
        }
        // Ore Dictionary names shared with Pam's HarvestCraft, so its recipes take Fishies fish.
        FishiesOreDict.register();

        // Fishies dishes made with HarvestCraft tools and ingredients (only with HarvestCraft).
        HarvestCraftDishes.registerRecipes();

        // Fishing bait (after the Ore Dictionary names and HarvestCraft dishes are in).
        Bait.init();

        // Tacklebox: its window, and its recipes (see TackleRecipes: GT5 versions with GregTech, trays craftable in
        // single player only).
        NetworkRegistry.INSTANCE.registerGuiHandler(Fishies.instance, new FishiesGuiHandler());
        TackleRecipes.register();
        registerSunglassesRecipe();
        NetheriteRodRecipes.register();
    }

    /**
     * Polarized Sunglasses. Vanilla: iron, magma cream, iron over two glass panes. With GregTech: iron screw, ancient
     * debris (Et Futurum Requiem), iron screw over iron rod, glass pane, iron rod (the vanilla one is used if no
     * ancient
     * debris is found).
     */
    private void registerSunglassesRecipe() {
        ItemStack out = new ItemStack(sunglasses);
        if (Loader.isModLoaded("gregtech")) {
            Block debris = GameRegistry.findBlock("etfuturum", "ancient_debris");
            if (debris != null && debris != Blocks.air) {
                GameRegistry.addRecipe(
                    new ShapedOreRecipe(
                        out,
                        "SDS",
                        "RPR",
                        'S',
                        "screwIron",
                        'D',
                        debris,
                        'R',
                        "stickIron",
                        'P',
                        "paneGlass"));
                return;
            }
            Fishies.LOG
                .warn("Polarized Sunglasses: no ancient debris found (Et Futurum Requiem); using the vanilla recipe");
        }
        GameRegistry.addRecipe(
            new ShapedOreRecipe(out, "IMI", "P P", 'I', "ingotIron", 'M', Items.magma_cream, 'P', "paneGlass"));
    }

    /** Client only (see ClientProxy): the GUI for an item window. */
    public Object clientGui(int id, EntityPlayer player, int x) {
        return null;
    }

    public void postInit(FMLPostInitializationEvent event) {
        // With Hunger Overhaul: hand-set values for cooked fish and dishes, like it has for HarvestCraft.
        HungerOverhaulValues.register();
    }

    /** Client only (see ClientProxy): the player's whole Fishing Log arrived. */
    public void receiveFishingLog(NBTTagCompound log) {}

    /** Client only (see ClientProxy): the player landed a fish. */
    public void receiveCatch(MessageCatch message) {}

    /** Client only (see ClientProxy): the server's records arrived. */
    public void receiveServerRecords(NBTTagCompound records) {}

    /** Client only (see ClientProxy): the state of this player's tension fight. */
    public void receiveFight(MessageFight message) {}

    /** Client only (see ClientProxy): someone set a new Server Biggest or Server Smallest. */
    public void receiveServerBest(MessageServerBest message) {}

    /** Client only (see ClientProxy): this player's view of the Fishing Tourneys. */
    public void receiveTourneys(NBTTagCompound data) {}

    /** Client only (see ClientProxy): open the Start a Fishing Tourney window. */
    public void openTourneyStart() {}

    /** Client only (see ClientProxy): open the Stop a Tourney window. */
    public void openTourneyStop() {}
}
