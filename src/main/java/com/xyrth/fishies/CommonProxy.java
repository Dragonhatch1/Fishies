package com.xyrth.fishies;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.xyrth.fishies.compat.HungerOverhaulValues;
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
import com.xyrth.fishies.item.ItemTackleTray;
import com.xyrth.fishies.item.ItemTacklebox;
import com.xyrth.fishies.item.ItemWorms;
import com.xyrth.fishies.log.FishingLogEvents;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageCatch;
import com.xyrth.fishies.network.MessageFight;
import com.xyrth.fishies.network.MessageServerBest;
import com.xyrth.fishies.spawn.FreshwaterSpawning;
import com.xyrth.fishies.spawn.RiverTopUpSpawner;
import com.xyrth.fishies.tackle.RecipeTackleboxUpgrade;

import cpw.mods.fml.common.FMLCommonHandler;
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

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());

        // Each creature is registered under the name "fishies.<Name>", e.g. /summon fishies.Catfish
        int id = 0;
        for (FishiesSpecies species : FishiesSpecies.values()) {
            EntityRegistry.registerModEntity(species.entityClass, species.entityName, id++, Fishies.instance, 64, 3, true);
        }
        // The archerfish's water jet (its own ID, well clear of the creatures').
        EntityRegistry.registerModEntity(EntityWaterSpit.class, "WaterSpit", 100, Fishies.instance, 64, 10, true);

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
        MinecraftForge.EVENT_BUS.register(new WormDrops());

        FreshwaterSpawning.createSpawnCategories();
        MinecraftForge.EVENT_BUS.register(new FreshwaterSpawning());
        FMLCommonHandler.instance()
            .bus()
            .register(new RiverTopUpSpawner());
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

        // Tacklebox: its window, the tray upgrade (box + tray = next tier, contents kept) and, unless turned off
        // (say, when trays come from tourneys), recipes for the box and the tray.
        NetworkRegistry.INSTANCE.registerGuiHandler(Fishies.instance, new FishiesGuiHandler());
        RecipeSorter.register(
            Fishies.MODID + ":tacklebox_upgrade",
            RecipeTackleboxUpgrade.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        GameRegistry.addRecipe(new RecipeTackleboxUpgrade());
        if (Config.tackleRecipes) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(tacklebox, 1, 0),
                    " I ",
                    "DCD",
                    'I',
                    "ingotIron",
                    'D',
                    "dyeGreen",
                    'C',
                    Blocks.chest));
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(tackleTray),
                    "DID",
                    "PPP",
                    'D',
                    "dyeGreen",
                    'I',
                    "ingotIron",
                    'P',
                    "plankWood"));
        }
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
}
