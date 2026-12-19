package com.xyrth.fishies.item;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import ganymedes01.etfuturum.recipes.SmithingTableRecipes;

/**
 * The Netherite Rod's Smithing Table recipe. Et Futurum Requiem's own recipes either copy the old item's data and wear,
 * or neither; this one keeps the Fishing Rod's enchantments and name and gives a rod at full durability.
 *
 * <p>
 * Only load this class with Et Futurum Requiem installed (see NetheriteRodRecipes).
 */
final class SmithingRodRecipe extends SmithingTableRecipes.SmithingTableRecipe {

    private SmithingRodRecipe(ItemStack rod, Block debris) {
        // tool slot, material slot, result, copy data and wear (no: see below)
        super(new ItemStack(Items.fishing_rod, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(debris), rod, false);
    }

    static void add(ItemStack rod, Block debris) {
        SmithingTableRecipes.getInstance()
            .addRecipe(new SmithingRodRecipe(rod.copy(), debris));
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack out = super.getCraftingResult(grid);
        ItemStack old = grid.getStackInSlot(0);
        if (old != null && old.hasTagCompound()) {
            out.setTagCompound(
                (NBTTagCompound) old.getTagCompound()
                    .copy());
        }
        return out;
    }
}
