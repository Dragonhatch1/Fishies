package com.xyrth.fishies.tackle;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Tacklebox recipes.
 * <ul>
 * <li>Upgrade: box + Tackle Tray (shapeless), always.</li>
 * <li>Tacklebox: GT5 parts when GregTech is installed, else a simple vanilla recipe.</li>
 * <li>Tackle Tray: single player only (a world not opened to LAN). On a server, trays aren't craftable: they're for
 * handing out (tourney prizes). GT5 parts when GregTech is installed.</li>
 * </ul>
 * Config.tackleRecipes turns off the box and tray recipes entirely.
 */
public final class TackleRecipes {

    private TackleRecipes() {}

    public static void register() {
        RecipeSorter.register(
            Fishies.MODID + ":tacklebox_upgrade",
            RecipeTackleboxUpgrade.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        RecipeSorter.register(
            Fishies.MODID + ":single_player_shaped",
            SinglePlayerRecipe.class,
            RecipeSorter.Category.SHAPED,
            "after:forge:shapedore");
        GameRegistry.addRecipe(new RecipeTackleboxUpgrade());
        if (!Config.tackleRecipes) {
            return;
        }

        ItemStack box = new ItemStack(CommonProxy.tacklebox, 1, 0);
        ItemStack tray = new ItemStack(CommonProxy.tackleTray);
        if (Loader.isModLoaded("gregtech")) {
            Object tanned = tannedLeather();
            if (tanned == null) {
                Fishies.LOG.warn(
                    "Tacklebox: no tanned leather item found (config tannedLeather = {}); GT5 tacklebox recipes skipped",
                    Config.tannedLeather);
                return;
            }
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    box,
                    "SPS",
                    "RTR",
                    "LPL",
                    'S',
                    "screwIron",
                    'P',
                    "plateIron",
                    'R',
                    "stickIron",
                    'T',
                    tanned,
                    'L',
                    Items.leather));
            GameRegistry.addRecipe(
                new SinglePlayerRecipe(
                    tray,
                    "SLS",
                    "PTP",
                    "SGS",
                    'S',
                    "screwIron",
                    'L',
                    Items.leather,
                    'P',
                    "plateIron",
                    'T',
                    tanned,
                    'G',
                    "plateGold"));
        } else {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(box, " I ", "DCD", 'I', "ingotIron", 'D', "dyeGreen", 'C', Blocks.chest));
            GameRegistry.addRecipe(
                new SinglePlayerRecipe(tray, "DID", "PPP", 'D', "dyeGreen", 'I', "ingotIron", 'P', "plankWood"));
        }
    }

    /** Tanned leather, from the config: an item ("modid:name") or, failing that, an Ore Dictionary name. */
    private static Object tannedLeather() {
        String id = Config.tannedLeather.trim();
        if (id.contains(":")) {
            Item item = (Item) Item.itemRegistry.getObject(id);
            if (item != null) {
                return new ItemStack(item);
            }
        }
        return OreDictionary.getOres(id)
            .isEmpty() ? null : id;
    }

    /** True in single player: the game's own (integrated) server, not opened to LAN. */
    public static boolean singlePlayer() {
        MinecraftServer server = MinecraftServer.getServer();
        return server instanceof IntegratedServer && !((IntegratedServer) server).getPublic();
    }

    /** A shaped recipe that only works in single player (see TackleRecipes). */
    public static class SinglePlayerRecipe extends ShapedOreRecipe {

        public SinglePlayerRecipe(ItemStack result, Object... recipe) {
            super(result, recipe);
        }

        @Override
        public boolean matches(InventoryCrafting grid, World world) {
            return singlePlayer() && super.matches(grid, world);
        }
    }
}
