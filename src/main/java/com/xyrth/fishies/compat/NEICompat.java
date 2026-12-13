package com.xyrth.fishies.compat;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiAdapter;

import com.xyrth.fishies.client.gui.GuiTourneyStart;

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
    }
}
