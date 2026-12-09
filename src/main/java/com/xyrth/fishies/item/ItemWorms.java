package com.xyrth.fishies.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/** Worms: the everyday fishing bait. Sometimes found when digging dirt or grass (see WormDrops). */
public class ItemWorms extends Item {

    public ItemWorms() {
        this.setUnlocalizedName("fishies.worms");
        this.setTextureName("fishies:worms");
        this.setCreativeTab(CreativeTabs.tabMisc);
    }
}
