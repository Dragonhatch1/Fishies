package com.xyrth.fishies.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/** Insects: fishing bait (the archerfish's favourite). Sometimes found when breaking leaves (see WormDrops). */
public class ItemInsects extends Item {

    public ItemInsects() {
        this.setUnlocalizedName("fishies.insects");
        this.setTextureName("fishies:insects");
        this.setCreativeTab(CreativeTabs.tabMisc);
    }
}
