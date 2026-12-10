package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.FishiesGuiHandler;
import com.xyrth.fishies.fishing.Bait;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Tacklebox: a carried box for fishing rods and bait. Its tier is the item damage (0 plain .. 4 Diamond) and its
 * contents are saved on the item, so it keeps them in bags, chests and trades. 4 slots, +2 for each Tackle Tray crafted
 * into it, up to 12. On the hotbar, the hook takes bait from it (see Bait).
 */
public class ItemTacklebox extends Item {

    public static final int MAX_TIER = 4;
    private static final String[] TIERS = { "plain", "wood", "iron", "gold", "diamond" };
    private IIcon[] icons;

    public ItemTacklebox() {
        this.setUnlocalizedName("fishies.tacklebox");
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    public static int tier(ItemStack box) {
        return Math.max(0, Math.min(MAX_TIER, box.getItemDamage()));
    }

    /** 4 slots, +2 per tier: 4, 6, 8, 10, 12. */
    public static int slots(ItemStack box) {
        return 4 + 2 * tier(box);
    }

    // ---------------------------------------------------------------- contents (chest-style "Items" list)

    public static ItemStack[] load(ItemStack box) {
        ItemStack[] items = new ItemStack[slots(box)];
        NBTTagCompound tag = box.getTagCompound();
        if (tag != null) {
            NBTTagList list = tag.getTagList("Items", 10);
            for (int i = 0; i < list.tagCount(); ++i) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                int slot = entry.getByte("Slot") & 255;
                if (slot < items.length) {
                    items[slot] = ItemStack.loadItemStackFromNBT(entry);
                }
            }
        }
        return items;
    }

    public static void save(ItemStack box, ItemStack[] items) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < items.length; ++i) {
            if (items[i] != null) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setByte("Slot", (byte) i);
                items[i].writeToNBT(entry);
                list.appendTag(entry);
            }
        }
        if (!box.hasTagCompound()) {
            box.setTagCompound(new NBTTagCompound());
        }
        box.getTagCompound()
            .setTag("Items", list);
    }

    /** The box slot of its first bait, or -1. */
    public static int firstBait(ItemStack box) {
        ItemStack[] items = load(box);
        for (int i = 0; i < items.length; ++i) {
            if (Bait.isBait(items[i])) {
                return i;
            }
        }
        return -1;
    }

    /** Takes one item from a box slot. */
    public static void useOne(ItemStack box, int slot) {
        ItemStack[] items = load(box);
        if (slot >= 0 && slot < items.length && items[slot] != null) {
            if (--items[slot].stackSize <= 0) {
                items[slot] = null;
            }
            save(box, items);
        }
    }

    // ---------------------------------------------------------------- item

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.openGui(
                Fishies.instance,
                FishiesGuiHandler.TACKLEBOX,
                world,
                player.inventory.currentItem,
                0,
                0);
        }
        return stack;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.fishies.tacklebox." + TIERS[tier(stack)];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        int used = 0;
        for (ItemStack item : load(stack)) {
            if (item != null) {
                ++used;
            }
        }
        lines.add(
            EnumChatFormatting.GRAY
                + StatCollector.translateToLocalFormatted("fishies.tacklebox.slots", used, slots(stack)));
        if (tier(stack) < MAX_TIER) {
            lines.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocal("fishies.tacklebox.upgrade"));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i <= MAX_TIER; ++i) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[TIERS.length];
        for (int i = 0; i < TIERS.length; ++i) {
            this.icons[i] = register.registerIcon("fishies:tacklebox_" + TIERS[i]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[Math.max(0, Math.min(MAX_TIER, damage))];
    }
}
