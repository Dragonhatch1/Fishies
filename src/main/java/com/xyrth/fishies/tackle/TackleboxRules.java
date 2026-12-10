package com.xyrth.fishies.tackle;

import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.fishing.Bait;
import com.xyrth.fishies.item.ItemTacklebox;

/** What a tacklebox will hold: fishing rods (any mod's), bait, and anything listed in the config. Never another box. */
public final class TackleboxRules {

    private TackleboxRules() {}

    public static boolean accepts(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.getItem() instanceof ItemTacklebox) {
            return false;
        }
        if (stack.getItem() instanceof ItemFishingRod || Bait.isBait(stack)) {
            return true;
        }
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        if (name != null) {
            for (String extra : Config.tackleboxExtraItems) {
                if (name.equals(extra.trim())) {
                    return true;
                }
            }
        }
        return false;
    }
}
