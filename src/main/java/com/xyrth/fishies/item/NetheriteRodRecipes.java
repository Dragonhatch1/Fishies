package com.xyrth.fishies.item;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * The Netherite Rod's recipe, whichever way it can be made:
 * <ul>
 * <li>Et Futurum Requiem with its Smithing Table: Fishing Rod + Ancient Debris in the Smithing Table,</li>
 * <li>Et Futurum Requiem without the Smithing Table: Fishing Rod + Ancient Debris, shapeless, in a crafting table,</li>
 * <li>no Et Futurum Requiem: Fishing Rod + Blaze Rod + Obsidian, shapeless, in a crafting table.</li>
 * </ul>
 * The old rod's enchantments and name are kept every way; the new rod starts at full durability.
 *
 * <p>
 * Et Futurum Requiem is reached by reflection, so it isn't needed to build or run Fishies.
 */
public final class NetheriteRodRecipes {

    private NetheriteRodRecipes() {}

    public static void register() {
        ItemStack rod = new ItemStack(CommonProxy.netheriteRod);
        Block debris = Loader.isModLoaded("etfuturum") ? GameRegistry.findBlock("etfuturum", "ancient_debris") : null;
        if (debris == Blocks.air) {
            debris = null;
        }

        if (debris != null && addSmithingRecipe(rod, debris)) {
            return;
        }

        RecipeSorter.register(
            Fishies.MODID + ":netherite_rod",
            KeepEnchantments.class,
            RecipeSorter.Category.SHAPELESS,
            "after:forge:shapelessore");
        if (debris != null) {
            GameRegistry.addRecipe(new KeepEnchantments(rod, Items.fishing_rod, new ItemStack(debris)));
        } else {
            GameRegistry.addRecipe(new KeepEnchantments(rod, Items.fishing_rod, Items.blaze_rod, Blocks.obsidian));
        }
    }

    /**
     * Fishing Rod + Ancient Debris in Et Futurum Requiem's Smithing Table (which copies the enchantments and name).
     * Returns false if its Smithing Table is turned off or can't be reached.
     */
    private static boolean addSmithingRecipe(ItemStack rod, Block debris) {
        try {
            Class<?> config = Class.forName("ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems");
            Field enabled = config.getField("enableSmithingTable");
            if (!enabled.getBoolean(null)) {
                return false;
            }
            Class<?> recipes = Class.forName("ganymedes01.etfuturum.recipes.SmithingTableRecipes");
            Object instance = recipes.getMethod("getInstance")
                .invoke(null);
            Method add = recipes.getMethod("addRecipe", ItemStack.class, Object.class, Object.class);
            // result, material slot, tool slot
            add.invoke(
                instance,
                rod.copy(),
                new ItemStack(debris),
                new ItemStack(Items.fishing_rod, 1, OreDictionary.WILDCARD_VALUE));
            return true;
        } catch (Exception e) {
            Fishies.LOG
                .warn("Netherite Rod: couldn't add the Smithing Table recipe, using a crafting recipe instead", e);
            return false;
        }
    }

    /** Shapeless, with the fishing rod's enchantments and name carried over to the Netherite Rod (fresh durability). */
    public static class KeepEnchantments extends ShapelessOreRecipe {

        public KeepEnchantments(ItemStack result, Object... ingredients) {
            super(result, ingredients);
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting grid) {
            ItemStack out = super.getCraftingResult(grid);
            for (int i = 0; i < grid.getSizeInventory(); ++i) {
                ItemStack in = grid.getStackInSlot(i);
                if (in != null && in.getItem() == Items.fishing_rod && in.hasTagCompound()) {
                    out.setTagCompound(
                        (net.minecraft.nbt.NBTTagCompound) in.getTagCompound()
                            .copy());
                }
            }
            out.setItemDamage(0);
            return out;
        }
    }
}
