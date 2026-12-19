package com.xyrth.fishies.compat;

import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.client.gui.GuiTourneyStart;

import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiAdapter;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * NEI support (client): drag an item from NEI's item panel onto the Start a Fishing Tourney window's Fish slot or prize
 * slots. Only touched when NEI is installed (see ClientProxy), so NEI's classes are never needed without it.
 */
public final class NEICompat {

    private NEICompat() {}

    public static void register() {
        API.registerNEIGuiHandler(new INEIGuiAdapter() {

            @Override
            public boolean handleDragNDrop(GuiContainer gui, int mouseX, int mouseY, ItemStack dragged, int button) {
                return gui instanceof GuiTourneyStart
                    && ((GuiTourneyStart) gui).neiDrop(mouseX, mouseY, dragged, button);
            }
        });
        registerSmithingPage();
    }

    /** NEI has no page for Et Futurum Requiem's Smithing Table, so Fishies adds one for the Netherite Rod. */
    private static void registerSmithingPage() {
        if (!Loader.isModLoaded("etfuturum")) {
            return;
        }
        SmithingRodHandler handler = new SmithingRodHandler();
        API.registerRecipeHandler(handler);
        API.registerUsageHandler(handler);
        Block table = GameRegistry.findBlock("etfuturum", "smithing_table");
        if (table != null && table != Blocks.air) {
            API.addRecipeCatalyst(new ItemStack(table), handler);
        }
        sendTabIcon(handler);
    }

    /** Gives the page's tab Et Futurum Requiem's Smithing Table as its icon. */
    private static void sendTabIcon(SmithingRodHandler handler) {
        NBTTagCompound info = new NBTTagCompound();
        info.setString("handler", handler.getHandlerId());
        info.setString("modName", "Fishies");
        info.setString("modId", Fishies.MODID);
        info.setString("itemName", "etfuturum:smithing_table");
        info.setInteger("handlerWidth", 166);
        info.setInteger("handlerHeight", 65);
        info.setBoolean("multipleWidgetsAllowed", true);
        FMLInterModComms.sendMessage("NotEnoughItems", "registerHandlerInfo", info);
    }
}
