package com.xyrth.fishies.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.BaubleItemHelper;
import cpw.mods.fml.common.Loader;

/**
 * Baubles (Baubles Expanded) support, for the Polarized Sunglasses. Only call the methods below when {@link #LOADED};
 * without Baubles they're never run, so its classes are never needed.
 */
public final class BaublesCompat {

    public static final boolean LOADED = Loader.isModLoaded("Baubles");

    private BaublesCompat() {}

    /** Pre-init: makes sure there's at least one head bauble slot, for the sunglasses. */
    public static void assignHeadSlot() {
        if (LOADED) {
            BaubleExpandedSlots.tryAssignSlotsUpToMinimum(BaubleExpandedSlots.headType, 1);
        }
    }

    /** The bauble slot types the sunglasses go in. */
    public static String[] headTypes() {
        return new String[] { BaubleExpandedSlots.headType };
    }

    /** Right-click with the sunglasses: put them in a free head (or universal) bauble slot. */
    public static ItemStack equip(ItemStack stack, World world, EntityPlayer player) {
        return BaubleItemHelper.onBaubleRightClick(stack, world, player);
    }

    /** True if the player has this item in any bauble slot. */
    public static boolean isWearing(EntityPlayer player, Item item) {
        if (!LOADED) {
            return false;
        }
        IInventory baubles = BaublesApi.getBaubles(player);
        if (baubles == null) {
            return false;
        }
        for (int i = 0; i < baubles.getSizeInventory(); ++i) {
            ItemStack stack = baubles.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }
}
