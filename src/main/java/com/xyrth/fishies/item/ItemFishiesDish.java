package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The HarvestCraft dishes: one item with a damage value per {@link FishiesDish}. */
public class ItemFishiesDish extends ItemFood {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemFishiesDish() {
        super(0, 0.0F, false);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName("fishies.dish");
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    public ItemStack stackOf(FishiesDish dish, int count) {
        return new ItemStack(this, count, dish.ordinal());
    }

    /** Hunger restored. */
    @Override
    public int func_150905_g(ItemStack stack) {
        return FishiesDish.byDamage(stack.getItemDamage())
            .hunger();
    }

    /** Saturation restored. */
    @Override
    public float func_150906_h(ItemStack stack) {
        return FishiesDish.byDamage(stack.getItemDamage())
            .saturation();
    }

    /** item.fishies.dish.trout_amandine, ... */
    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return this.getUnlocalizedName() + "." + FishiesDish.byDamage(stack.getItemDamage()).name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (FishiesDish dish : FishiesDish.values()) {
            list.add(new ItemStack(item, 1, dish.ordinal()));
        }
    }

    /** Icons: textures/items/dish_&lt;name&gt;.png. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        FishiesDish[] all = FishiesDish.values();
        this.icons = new IIcon[all.length];
        for (FishiesDish dish : all) {
            this.icons[dish.ordinal()] = register.registerIcon("fishies:dish_" + dish.name);
        }
        this.itemIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[FishiesDish.byDamage(damage)
            .ordinal()];
    }
}
