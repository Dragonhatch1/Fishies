package com.xyrth.fishies.client;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.xyrth.fishies.fishing.Bait;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Adds a "Fishing Bait" line to every item that is bait. */
public class BaitTooltip {

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (Bait.isBait(event.itemStack)) {
            event.toolTip.add(EnumChatFormatting.AQUA + StatCollector.translateToLocal("fishies.bait.tooltip"));
        }
    }
}
