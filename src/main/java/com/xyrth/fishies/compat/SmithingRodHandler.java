package com.xyrth.fishies.compat;

import java.awt.Rectangle;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.item.NetheriteRodRecipes;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/**
 * NEI page (client) for the Netherite Rod's recipe in Et Futurum Requiem's Smithing Table. Empty unless that recipe was
 * added (see NetheriteRodRecipes); otherwise the rod is a normal crafting recipe, which NEI shows by itself.
 */
public class SmithingRodHandler extends TemplateRecipeHandler {

    private static final String ID = "fishies.smithing";

    // Slot positions: the Smithing Table window's, less the (5, 11) corner NEI draws it from.
    private static final int SLOT_Y = 36;
    private static final int ROD_X = 22;
    private static final int DEBRIS_X = 71;
    private static final int RESULT_X = 129;

    private class CachedSmithing extends CachedRecipe {

        private final PositionedStack rod = new PositionedStack(
            new ItemStack(Items.fishing_rod, 1, OreDictionary.WILDCARD_VALUE),
            ROD_X,
            SLOT_Y);
        private final PositionedStack debris;
        private final PositionedStack result = new PositionedStack(
            new ItemStack(CommonProxy.netheriteRod),
            RESULT_X,
            SLOT_Y);

        CachedSmithing(Block block) {
            debris = new PositionedStack(new ItemStack(block), DEBRIS_X, SLOT_Y);
        }

        @Override
        public java.util.List<PositionedStack> getIngredients() {
            return getCycledIngredients(cycleticks / 20, java.util.Arrays.asList(rod, debris));
        }

        @Override
        public PositionedStack getResult() {
            return result;
        }
    }

    private void addRodRecipe() {
        Block block = NetheriteRodRecipes.getSmithingDebris();
        if (block != null) {
            arecipes.add(new CachedSmithing(block));
        }
    }

    /** The window art, with the hammer in its top left painted over by a plain part of the same window. */
    @Override
    public void drawBackground(int recipe) {
        super.drawBackground(recipe);
        GuiDraw.drawTexturedModalRect(8, 0, 100, 11, 40, 28);
    }

    @Override
    public void loadTransferRects() {
        // The arrow: click it to see the recipes of this page.
        transferRects.add(new RecipeTransferRect(new Rectangle(94, 34, 28, 21), ID));
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (ID.equals(outputId)) {
            addRodRecipe();
        } else {
            super.loadCraftingRecipes(outputId, results);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (result.getItem() == CommonProxy.netheriteRod) {
            addRodRecipe();
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        Block block = NetheriteRodRecipes.getSmithingDebris();
        if (block != null && (ingredient.getItem() == Items.fishing_rod
            || NEIServerUtils.areStacksSameTypeCrafting(new ItemStack(block), ingredient))) {
            addRodRecipe();
        }
    }

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("tile.etfuturum.smithing_table.name");
    }

    @Override
    public String getGuiTexture() {
        return "etfuturum:textures/gui/container/smithing.png";
    }

    @Override
    public String getOverlayIdentifier() {
        return ID;
    }
}
