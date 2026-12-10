package com.xyrth.fishies.tackle;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.item.ItemTacklebox;

/**
 * Tacklebox + Tackle Tray (shapeless) = the same box one tier up, contents kept: plain to Wood, Wood to Iron, Iron to
 * Gold, Gold to Diamond. One step at a time; a Diamond box takes no more.
 */
public class RecipeTackleboxUpgrade implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return findBox(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack box = findBox(grid);
        if (box == null) {
            return null;
        }
        ItemStack result = box.copy();
        result.stackSize = 1;
        result.setItemDamage(ItemTacklebox.tier(box) + 1);
        return result;
    }

    /** The box, if the grid holds exactly one upgradable box and one tray and nothing else. */
    private static ItemStack findBox(InventoryCrafting grid) {
        ItemStack box = null;
        int trays = 0;
        for (int i = 0; i < grid.getSizeInventory(); ++i) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) {
                continue;
            }
            if (stack.getItem() == CommonProxy.tacklebox && box == null) {
                box = stack;
            } else if (stack.getItem() == CommonProxy.tackleTray) {
                ++trays;
            } else {
                return null;
            }
        }
        return box != null && trays == 1 && ItemTacklebox.tier(box) < ItemTacklebox.MAX_TIER ? box : null;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(CommonProxy.tacklebox, 1, 1);
    }
}
