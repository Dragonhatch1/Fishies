package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Tackle Tray: craft it together with a Tacklebox to add 2 slots and take the box up one tier. */
public class ItemTackleTray extends Item {

    public ItemTackleTray() {
        this.setUnlocalizedName("fishies.tackle_tray");
        this.setTextureName("fishies:tackle_tray");
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("fishies.tackle_tray.info"));
    }
}
