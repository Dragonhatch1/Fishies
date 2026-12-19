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
import com.xyrth.fishies.item.ItemTacklebox;

/**
 * Fishing bait. The first bait in the angler's hotbar (slots 1 to 9, left to right, looking inside any tacklebox there)
 * is the one on the hook, and a fish only bites if it likes that bait. One bait is used up for every fish hooked, and a
 * missed bite steals one.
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
            FishiesFood.AMERICAN_SHAD,
            FishiesFood.MOTORO_STINGRAY,
            FishiesFood.GIANT_FRESHWATER_STINGRAY,
            FishiesFood.ARCTIC_GRAYLING,
            FishiesFood.BULL_TROUT,
            FishiesFood.SLIMY_SCULPIN,
            FishiesFood.ARCTIC_CHAR,
            FishiesFood.LAKE_WHITEFISH,
            FishiesFood.BURBOT,
            FishiesFood.SMALLMOUTH_BASS,
            FishiesFood.BARBEL,
            FishiesFood.CHUB,
            FishiesFood.SHORTHEAD_REDHORSE,
            FishiesFood.BLACK_CRAPPIE,
            FishiesFood.PUMPKINSEED,
            FishiesFood.TENCH,
            FishiesFood.BLIND_CAVEFISH,
            FishiesFood.OZARK_CAVEFISH,
            FishiesFood.BLIND_CAVE_EEL,
            FishiesFood.OLM,
            FishiesFood.AFRICAN_LUNGFISH);

        add(
            "insects",
            item(CommonProxy.insects),
            icons(new ItemStack(CommonProxy.insects)),
            FishiesFood.ARCHERFISH,
            FishiesFood.BLUEGILL,
            FishiesFood.TROUT,
            FishiesFood.BALA_SHARK,
            FishiesFood.ARCTIC_GRAYLING,
            FishiesFood.SMALLMOUTH_BASS,
            FishiesFood.CHUB,
            FishiesFood.PUMPKINSEED,
            FishiesFood.OZARK_CAVEFISH,
            FishiesFood.GLOWFIN,
            FishiesFood.LENOK);

        add(
            "crawfish",
            raw(FishiesFood.CRAWFISH, FishiesFood.SIGNAL_CRAYFISH),
            rawIcons(FishiesFood.CRAWFISH, FishiesFood.SIGNAL_CRAYFISH),
            FishiesFood.LARGEMOUTH_BASS,
            FishiesFood.PEACOCK_BASS,
            FishiesFood.CATFISH,
            FishiesFood.WALLEYE,
            FishiesFood.FRESHWATER_DRUM,
            FishiesFood.MBU_PUFFERFISH,
            FishiesFood.GIANT_FRESHWATER_STINGRAY,
            FishiesFood.SMALLMOUTH_BASS,
            FishiesFood.BOWFIN,
            FishiesFood.CAVE_OCTOPUS,
            FishiesFood.GOLOMYANKA,
            FishiesFood.ELECTRIC_EEL,
            FishiesFood.AFRICAN_LUNGFISH);

        add(
            "live",
            raw(FishiesFood.BLUEGILL, FishiesFood.YELLOW_PERCH),
            rawIcons(FishiesFood.BLUEGILL, FishiesFood.YELLOW_PERCH),
            FishiesFood.NORTHERN_PIKE,
            FishiesFood.ALLIGATOR_GAR,
            FishiesFood.ARAPAIMA,
            FishiesFood.PEACOCK_BASS,
            FishiesFood.BLACK_PIRANHA,
            FishiesFood.BULL_SHARK,
            FishiesFood.LARGETOOTH_SAWFISH,
            FishiesFood.TAIMEN,
            FishiesFood.SHEEFISH,
            FishiesFood.LAKE_TROUT,
            FishiesFood.WELS_CATFISH,
            FishiesFood.MUSKELLUNGE,
            FishiesFood.BOWFIN,
            FishiesFood.ZANDER,
            FishiesFood.CHAIN_PICKEREL,
            FishiesFood.GOLIATH_TIGERFISH);

        // Cold live bait: the small cold-water fish, for the cold predators.
        add(
            "cold_live",
            raw(FishiesFood.SLIMY_SCULPIN, FishiesFood.RAINBOW_SMELT),
            rawIcons(FishiesFood.SLIMY_SCULPIN, FishiesFood.RAINBOW_SMELT),
            FishiesFood.TAIMEN,
            FishiesFood.SIBERIAN_STURGEON,
            FishiesFood.ARCTIC_CHAR,
            FishiesFood.BULL_TROUT,
            FishiesFood.SHEEFISH,
            FishiesFood.LAKE_TROUT,
            FishiesFood.BURBOT,
            FishiesFood.NORTHERN_PIKE,
            FishiesFood.WALLEYE,
            FishiesFood.LENOK);

        // Cave live bait: the small cave creatures, for the cave hunters.
        add(
            "cave_live",
            raw(FishiesFood.BLIND_CAVEFISH, FishiesFood.CAVE_CRAYFISH),
            rawIcons(FishiesFood.BLIND_CAVEFISH, FishiesFood.CAVE_CRAYFISH),
            FishiesFood.BLIND_CAVE_EEL,
            FishiesFood.CAVE_OCTOPUS,
            FishiesFood.OLM);

        // River live bait: chub, the small schooling fish of temperate rivers, for the wels catfish.
        add(
            "river_live",
            raw(FishiesFood.CHUB),
            rawIcons(FishiesFood.CHUB),
            FishiesFood.WELS_CATFISH,
            FishiesFood.ZANDER);

        // Warm live bait: bala sharks, the small schooling fish of warm rivers and swamps, for the giant rays.
        add(
            "warm_live",
            raw(FishiesFood.BALA_SHARK),
            rawIcons(FishiesFood.BALA_SHARK),
            FishiesFood.LARGETOOTH_SAWFISH,
            FishiesFood.GIANT_FRESHWATER_STINGRAY,
            FishiesFood.ALLIGATOR_GAR,
            FishiesFood.BULL_SHARK,
            FishiesFood.ELECTRIC_EEL,
            FishiesFood.GOLIATH_TIGERFISH);

        // Shad live bait: a whole American shad, for the big river hunters.
        add(
            "shad_live",
            raw(FishiesFood.AMERICAN_SHAD),
            rawIcons(FishiesFood.AMERICAN_SHAD),
            FishiesFood.ALLIGATOR_GAR,
            FishiesFood.BULL_SHARK);

        // Crab bait: mitten crabs, the crustacean of temperate rivers, for the bottom feeders there.
        add(
            "crab",
            raw(FishiesFood.MITTEN_CRAB),
            rawIcons(FishiesFood.MITTEN_CRAB),
            FishiesFood.LAKE_STURGEON,
            FishiesFood.BARBEL,
            FishiesFood.SHORTHEAD_REDHORSE,
            FishiesFood.PADDLEFISH);

        // Nether wart: the small lava and blood fish nibble at it.
        add(
            "nether_wart",
            item(Items.nether_wart),
            icons(new ItemStack(Items.nether_wart)),
            FishiesFood.MAGMA_MINNOW,
            FishiesFood.CINDER_CARP,
            FishiesFood.CLOTFISH,
            FishiesFood.HEARTFISH);

        // Magma cream: the heavy lava bottom fish.
        add(
            "magma_cream",
            item(Items.magma_cream),
            icons(new ItemStack(Items.magma_cream)),
            FishiesFood.CINDER_CARP,
            FishiesFood.OBSIDIAN_RAY);

        // Fire charge: for the blaze eel.
        add(
            "fire_charge",
            item(Items.fire_charge),
            icons(new ItemStack(Items.fire_charge)),
            FishiesFood.BLAZE_EEL);

        // Ghast tear: for the ghast gar.
        add("ghast_tear", item(Items.ghast_tear), icons(new ItemStack(Items.ghast_tear)), FishiesFood.GHAST_GAR);

        // Lava live bait: magma minnows, for the lava hunters.
        add(
            "lava_live",
            raw(FishiesFood.MAGMA_MINNOW),
            rawIcons(FishiesFood.MAGMA_MINNOW),
            FishiesFood.MOLTEN_LEVIATHAN,
            FishiesFood.PUMICE_PUFFER);

        // Blood live bait: clotfish, for the blood pool hunters (and the pumice puffer).
        add(
            "blood_live",
            raw(FishiesFood.CLOTFISH),
            rawIcons(FishiesFood.CLOTFISH),
            FishiesFood.LEECH_LAMPREY,
            FishiesFood.HEARTFISH,
            FishiesFood.VISCERAL_ANGLER,
            FishiesFood.MARROW_EEL,
            FishiesFood.PUMICE_PUFFER);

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
        },
            breadIcons,
            FishiesFood.CARP,
            FishiesFood.AMERICAN_SHAD,
            FishiesFood.BALA_SHARK,
            FishiesFood.BARBEL,
            FishiesFood.CHUB,
            FishiesFood.TENCH,
            FishiesFood.RED_BELLIED_PACU);

        add(
            "flesh",
            item(Items.rotten_flesh),
            icons(new ItemStack(Items.rotten_flesh)),
            FishiesFood.CATFISH,
            FishiesFood.ALLIGATOR_GAR,
            FishiesFood.BLACK_PIRANHA,
            FishiesFood.WELS_CATFISH,
            FishiesFood.BOWFIN,
            FishiesFood.CLOTFISH,
            FishiesFood.LEECH_LAMPREY,
            FishiesFood.VEIN_WORM,
            FishiesFood.VISCERAL_ANGLER,
            FishiesFood.MARROW_EEL);

        add(
            "shrimp",
            raw(FishiesFood.GLASS_SHRIMP, FishiesFood.GIANT_RIVER_PRAWN, FishiesFood.TADPOLE_SHRIMP),
            rawIcons(FishiesFood.GLASS_SHRIMP, FishiesFood.GIANT_RIVER_PRAWN, FishiesFood.TADPOLE_SHRIMP),
            FishiesFood.YELLOW_PERCH,
            FishiesFood.FRESHWATER_DRUM,
            FishiesFood.LAKE_STURGEON,
            FishiesFood.SALMON,
            FishiesFood.MBU_PUFFERFISH,
            FishiesFood.LARGETOOTH_SAWFISH,
            FishiesFood.MOTORO_STINGRAY,
            FishiesFood.GIANT_FRESHWATER_STINGRAY,
            FishiesFood.ARCTIC_CHAR,
            FishiesFood.LAKE_WHITEFISH,
            FishiesFood.RAINBOW_SMELT,
            FishiesFood.SHORTHEAD_REDHORSE,
            FishiesFood.BLACK_CRAPPIE,
            FishiesFood.GLOWFIN,
            FishiesFood.OLM,
            FishiesFood.RED_BELLIED_PACU);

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

    /** Where the bait on the hook comes from: a hotbar slot, and (if it's in a tacklebox there) the box's slot. */
    public static final class Ref {

        public final ItemStack stack;
        public final int hotbar;
        /** Slot inside the tacklebox, or -1 if the bait sits on the hotbar itself. */
        public final int boxSlot;

        Ref(ItemStack stack, int hotbar, int boxSlot) {
            this.stack = stack;
            this.hotbar = hotbar;
            this.boxSlot = boxSlot;
        }
    }

    /**
     * The bait on the hook: going along the hotbar left to right, the first bait, or the first bait inside a
     * tacklebox, whichever comes first. Null if there's none.
     */
    public static Ref find(EntityPlayer player) {
        for (int slot = 0; slot < 9; ++slot) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (stack == null) {
                continue;
            }
            if (isBait(stack)) {
                return new Ref(stack, slot, -1);
            }
            if (stack.getItem() instanceof ItemTacklebox) {
                int inBox = ItemTacklebox.firstBait(stack);
                if (inBox >= 0) {
                    return new Ref(ItemTacklebox.load(stack)[inBox], slot, inBox);
                }
            }
        }
        return null;
    }

    /** The bait on the hook; null if there's none. */
    public static ItemStack firstBait(EntityPlayer player) {
        Ref ref = find(player);
        return ref == null ? null : ref.stack;
    }

    /**
     * Takes one of that bait (not in creative): from the hotbar stack, or from inside the tacklebox. Then tells the
     * angler's client about that hotbar slot straight away.
     *
     * <p>
     * The client has to be told directly: setting the hook happens while the server handles the rod's right-click,
     * and during that vanilla only syncs the held item, so a change to another slot would never show until the
     * stack was picked up.
     */
    public static void useOne(EntityPlayer player, Ref ref) {
        if (ref == null || player.capabilities.isCreativeMode) {
            return;
        }
        if (ref.boxSlot >= 0) {
            ItemTacklebox.useOne(player.inventory.mainInventory[ref.hotbar], ref.boxSlot);
        } else {
            player.inventory.decrStackSize(ref.hotbar, 1);
        }
        if (player instanceof EntityPlayerMP) {
            ItemStack now = player.inventory.mainInventory[ref.hotbar];
            // Hotbar slot n is slot 36 + n of the player's own inventory window (window 0).
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(
                new S2FPacketSetSlot(
                    player.inventoryContainer.windowId,
                    36 + ref.hotbar,
                    now == null ? null : now.copy()));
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
