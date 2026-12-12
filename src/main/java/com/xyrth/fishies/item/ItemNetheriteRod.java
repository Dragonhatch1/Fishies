package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.entity.EntityFireproofItem;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Netherite Rod: a fishing rod with a fireproof bobber, the only rod that can fish in lava (a normal rod's bobber burns
 * up, see EntityFishiesHook). Made from a Fishing Rod and Ancient Debris (see NetheriteRodRecipes), keeping the old
 * rod's enchantments and name. 200 durability. Doesn't burn when dropped in lava.
 */
public class ItemNetheriteRod extends ItemFishingRod {

    public static final int DURABILITY = 200;

    @SideOnly(Side.CLIENT)
    private IIcon castIcon;

    public ItemNetheriteRod() {
        this.setMaxDamage(DURABILITY);
        this.setUnlocalizedName("fishies.netherite_rod");
        this.setTextureName(Fishies.MODID + ":netherite_rod");
    }

    /** Upgraded from a used rod: it starts fresh, at full durability. */
    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        stack.setItemDamage(0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon(this.getIconString() + "_uncast");
        this.castIcon = register.registerIcon(this.getIconString() + "_cast");
    }

    /** The cast picture while its bobber is out (vanilla only does this for its own rod). */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        return player != null && player.fishEntity != null ? this.castIcon : this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon func_94597_g() {
        return this.castIcon;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(EnumChatFormatting.GOLD + StatCollector.translateToLocal("item.fishies.netherite_rod.tip"));
    }

    /** Dropped, it floats in lava instead of burning, like netherite. */
    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return true;
    }

    @Override
    public Entity createEntity(World world, Entity location, ItemStack stack) {
        EntityFireproofItem item = new EntityFireproofItem(world, location.posX, location.posY, location.posZ, stack);
        item.motionX = location.motionX;
        item.motionY = location.motionY;
        item.motionZ = location.motionZ;
        if (location instanceof EntityItem) {
            item.delayBeforeCanPickup = ((EntityItem) location).delayBeforeCanPickup;
        }
        return item;
    }
}
