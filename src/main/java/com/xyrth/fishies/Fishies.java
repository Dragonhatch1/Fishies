package com.xyrth.fishies;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.xyrth.fishies.tourney.CommandFishies;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

/** Fishies: more life in rivers and swamps. Salmon, trout, catfish and crawfish. */
@Mod(
    modid = Fishies.MODID,
    version = Tags.VERSION,
    name = "Fishies",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "after:harvestcraft",
    guiFactory = "com.xyrth.fishies.client.gui.FishiesGuiFactory")
public class Fishies {

    public static final String MODID = "fishies";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static Fishies instance;

    @SidedProxy(clientSide = "com.xyrth.fishies.ClientProxy", serverSide = "com.xyrth.fishies.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    /** /fishies tourney start|stop (operators: start, end or cancel Fishing Tourneys). */
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandFishies());
    }
}
