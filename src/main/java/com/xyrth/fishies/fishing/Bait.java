package com.xyrth.fishies.fishing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraftforge.oredict.OreDictionary;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.item.FishiesDish;
import com.xyrth.fishies.item.FishiesFood;

/**
 * Fishing bait. The first bait in the angler's hotbar (slots 1 to 9, left to right) is the one on the hook, and a fish
 * only bites if it likes that bait. One bait is used up for every fish hooked, and a missed bite steals one.
 *
 * <p>
 * Each bait is a set of items and the fish that take it. To add a bait, add one {@link #add} line to {@link #init}.
 */
public final class Bait {

    /** Which items count as a bait. */
    public interface Matcher {

        boolean matches(ItemStack stack);
    }

    public final String key;
    private final Matcher matcher;
    private final Set<FishiesFood> fish;
    /** Items shown for this bait in the Fishing Log. */
    private final List<ItemStack> icons;

    private static final List<Bait> ALL = new ArrayList<Bait>();

    private Bait(String key, Matcher matcher, Set<FishiesFood> fish, List<ItemStack> icons) {
        this.key = key;
        this.matcher = matcher;
        this.fish = fish;
        this.icons = icons;
    }

    /** After every item (and HarvestCraft's dishes and Ore Dictionary names) is registered. */
    public static void init() {
        ALL.clear();

        add(
            "worms",
            item(CommonProxy.worms),
            icons(new ItemStack(CommonProxy.worms)),
            FishiesFood.BLUEGILL,
            FishiesFood.YELLOW_PERCH,
            FishiesFood.TROUT,
            FishiesFood.LARGEMOUTH_BASS,
            FishiesFood.WALLEYE,
            FishiesFood.CATFISH,
            FishiesFood.CARP,
            FishiesFood.FRESHWATER_DRUM,
            FishiesFood.AMERICAN_SHAD);

        add(
            "insects",
            item(CommonProxy.insects),
            icons(new ItemStack(CommonProxy.insects)),
            FishiesFood.ARCHERFISH,
            FishiesFood.BLUEGILL,
            FishiesFood.TROUT);

        add(
            "crawfish",
            raw(FishiesFood.CRAWFISH, FishiesFood.SIGNAL_CRAYFISH),
            rawIcons(FishiesFood.CRAWFISH, FishiesFood.SIGNAL_CRAYFISH),
            FishiesFood.LARGEMOUTH_BASS,
            FishiesFood.PEACOCK_BASS,
            FishiesFood.CATFISH,
            FishiesFood.WALLEYE,
            FishiesFood.FRESHWATER_DRUM);

        add(
            "live",
            raw(FishiesFood.BLUEGILL, FishiesFood.YELLOW_PERCH),
            rawIcons(FishiesFood.BLUEGILL, FishiesFood.YELLOW_PERCH),
            FishiesFood.NORTHERN_PIKE,
            FishiesFood.ALLIGATOR_GAR,
            FishiesFood.ARAPAIMA,
            FishiesFood.PEACOCK_BASS);

        List<ItemStack> breadIcons = icons(new ItemStack(Items.bread));
        List<ItemStack> corn = OreDictionary.getOres("cropCorn");
        if (!corn.isEmpty()) {
            breadIcons.add(corn.get(0));
        }
        add("bread", new Matcher() {

            @Override
            public boolean matches(ItemStack stack) {
                return stack.getItem() == Items.bread || hasOre(stack, "cropCorn");
            }
        }, breadIcons, FishiesFood.CARP, FishiesFood.AMERICAN_SHAD);

        add(
            "flesh",
            item(Items.rotten_flesh),
            icons(new ItemStack(Items.rotten_flesh)),
            FishiesFood.CATFISH,
            FishiesFood.ALLIGATOR_GAR);

        add(
            "shrimp",
            raw(FishiesFood.GLASS_SHRIMP, FishiesFood.GIANT_RIVER_PRAWN, FishiesFood.TADPOLE_SHRIMP),
            rawIcons(FishiesFood.GLASS_SHRIMP, FishiesFood.GIANT_RIVER_PRAWN, FishiesFood.TADPOLE_SHRIMP),
            FishiesFood.YELLOW_PERCH,
            FishiesFood.FRESHWATER_DRUM,
            FishiesFood.LAKE_STURGEON,
            FishiesFood.SALMON);

        // Roe: sturgeon caviar, a HarvestCraft dish (only there with HarvestCraft).
        if (CommonProxy.dish != null) {
            final ItemStack caviar = CommonProxy.dish.stackOf(FishiesDish.STURGEON_CAVIAR, 1);
            add("roe", new Matcher() {

                @Override
                public boolean matches(ItemStack stack) {
                    return stack.getItem() == caviar.getItem() && stack.getItemDamage() == caviar.getItemDamage();
                }
            }, icons(caviar), FishiesFood.TROUT, FishiesFood.SALMON, FishiesFood.LAKE_STURGEON);
        }
    }

    /** Adds a bait: the items that count as it, the items the Fishing Log shows for it, and the fish that take it. */
    public static void add(String key, Matcher matcher, List<ItemStack> icons, FishiesFood... fish) {
        Set<FishiesFood> set = EnumSet.noneOf(FishiesFood.class);
        Collections.addAll(set, fish);
        ALL.add(new Bait(key, matcher, set, icons));
    }

    // ---------------------------------------------------------------- questions

    /** True if the item is any kind of bait. */
    public static boolean isBait(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        for (Bait bait : ALL) {
            if (bait.matcher.matches(stack)) {
                return true;
            }
        }
        return false;
    }

    /** True if this fish takes this item as bait. */
    public static boolean attracts(ItemStack stack, FishiesFood food) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        for (Bait bait : ALL) {
            if (bait.fish.contains(food) && bait.matcher.matches(stack)) {
                return true;
            }
        }
        return false;
    }

    /** The hotbar slot (0-8) of the first bait, left to right; -1 if there's none. */
    public static int firstBaitSlot(EntityPlayer player) {
        for (int slot = 0; slot < 9; ++slot) {
            if (isBait(player.inventory.mainInventory[slot])) {
                return slot;
            }
        }
        return -1;
    }

    /** The first bait in the hotbar (the one on the hook); null if there's none. */
    public static ItemStack firstBait(EntityPlayer player) {
        int slot = firstBaitSlot(player);
        return slot < 0 ? null : player.inventory.mainInventory[slot];
    }

    /**
     * Takes one bait from that hotbar slot (not in creative), and tells the angler's client straight away.
     *
     * <p>
     * The client has to be told directly: setting the hook happens while the server handles the rod's right-click,
     * and during that vanilla only syncs the held item, so a change to another slot would never show until the
     * stack was picked up.
     */
    public static void useOne(EntityPlayer player, int slot) {
        if (slot < 0 || player.capabilities.isCreativeMode) {
            return;
        }
        player.inventory.decrStackSize(slot, 1);
        if (player instanceof EntityPlayerMP) {
            ItemStack left = player.inventory.mainInventory[slot];
            // Hotbar slot n is slot 36 + n of the player's own inventory window (window 0).
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(
                new S2FPacketSetSlot(
                    player.inventoryContainer.windowId,
                    36 + slot,
                    left == null ? null : left.copy()));
        }
    }

    /** The baits a fish takes, in the order they were added. */
    public static List<Bait> forFish(FishiesFood food) {
        List<Bait> list = new ArrayList<Bait>();
        for (Bait bait : ALL) {
            if (bait.fish.contains(food)) {
                list.add(bait);
            }
        }
        return list;
    }

    /** Items to show for this bait (at least one). */
    public List<ItemStack> getIcons() {
        return this.icons;
    }

    // ---------------------------------------------------------------- matchers

    private static Matcher item(final Item item) {
        return new Matcher() {

            @Override
            public boolean matches(ItemStack stack) {
                return stack.getItem() == item;
            }
        };
    }

    private static Matcher raw(final FishiesFood... foods) {
        return new Matcher() {

            @Override
            public boolean matches(ItemStack stack) {
                if (stack.getItem() != CommonProxy.rawFish) {
                    return false;
                }
                for (FishiesFood food : foods) {
                    if (stack.getItemDamage() == food.ordinal()) {
                        return true;
                    }
                }
                return false;
            }
        };
    }

    private static boolean hasOre(ItemStack stack, String ore) {
        int id = OreDictionary.getOreID(ore);
        for (int found : OreDictionary.getOreIDs(stack)) {
            if (found == id) {
                return true;
            }
        }
        return false;
    }

    private static List<ItemStack> icons(ItemStack... stacks) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        Collections.addAll(list, stacks);
        return list;
    }

    private static List<ItemStack> rawIcons(FishiesFood... foods) {
        List<ItemStack> list = new ArrayList<ItemStack>();
        for (FishiesFood food : foods) {
            list.add(CommonProxy.rawFish.stackOf(food, 1));
        }
        return list;
    }
}
