package com.xyrth.fishies.fishing;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Config;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Digging up dirt or grass (by a player, not with Silk Touch) sometimes turns up worms. */
public class WormDrops {

    @SubscribeEvent
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.harvester == null || event.isSilkTouching || event.world.isRemote) {
            return;
        }
        if (event.block != Blocks.dirt && event.block != Blocks.grass) {
            return;
        }
        if (event.world.rand.nextFloat() < Config.wormDropChance) {
            event.drops.add(new ItemStack(CommonProxy.worms));
        }
    }
}
