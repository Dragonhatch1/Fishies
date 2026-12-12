package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.compat.BaublesCompat;

import baubles.api.BaubleType;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.common.Optional;

/**
 * Polarized Sunglasses: while worn, lava fish within range show as a soft glowing outline through the lava (see
 * {@link com.xyrth.fishies.client.SunglassesGlow}). No protection and no durability.
 *
 * <p>
 * With Baubles they go in a head bauble slot (or a universal one); without Baubles, in the helmet slot.
 */
@Optional.Interface(iface = "baubles.api.expanded.IBaubleExpanded", modid = "Baubles")
public class ItemPolarizedSunglasses extends ItemArmor implements IBaubleExpanded {

    /** No protection, no durability, no enchanting. */
    private static final ArmorMaterial MATERIAL = EnumHelper
        .addArmorMaterial("FISHIES_SUNGLASSES", 0, new int[] { 0, 0, 0, 0 }, 0);

    public ItemPolarizedSunglasses() {
        super(MATERIAL, 0, 0);
        this.setUnlocalizedName("fishies.polarized_sunglasses");
        this.setTextureName(Fishies.MODID + ":polarized_sunglasses");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    /** True if the player is wearing a pair, in the helmet slot or a bauble slot. */
    public static boolean isWornBy(EntityPlayer player) {
        if (com.xyrth.fishies.CommonProxy.sunglasses == null || player == null) {
            return false;
        }
        ItemStack helmet = player.inventory.armorItemInSlot(3);
        if (helmet != null && helmet.getItem() == com.xyrth.fishies.CommonProxy.sunglasses) {
            return true;
        }
        return BaublesCompat.LOADED && BaublesCompat.isWearing(player, com.xyrth.fishies.CommonProxy.sunglasses);
    }

    /** The helmet slot only without Baubles; with Baubles they belong in a bauble slot. */
    @Override
    public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
        return armorType == 0 && !BaublesCompat.LOADED;
    }

    /** Right-click: into a bauble slot with Baubles, otherwise onto your head like any helmet. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (BaublesCompat.LOADED) {
            return BaublesCompat.equip(stack, world, player);
        }
        return super.onItemRightClick(stack, world, player);
    }

    /** Worn in the helmet slot: drawn as glasses on the face (the rest of the "helmet" texture is empty). */
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return Fishies.MODID + ":textures/models/armor/polarized_sunglasses_layer_1.png";
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(EnumChatFormatting.GOLD + StatCollector.translateToLocal("item.fishies.polarized_sunglasses.tip"));
        lines.add(
            EnumChatFormatting.GRAY + StatCollector.translateToLocal(
                BaublesCompat.LOADED ? "item.fishies.polarized_sunglasses.bauble"
                    : "item.fishies.polarized_sunglasses.helmet"));
    }

    // ---------------------------------------------------------------- Baubles (only with Baubles installed)

    @Override
    @Optional.Method(modid = "Baubles")
    public String[] getBaubleTypes(ItemStack stack) {
        return BaublesCompat.headTypes();
    }

    /** Old Baubles had no head slot; Baubles Expanded uses getBaubleTypes instead. */
    @Override
    @Optional.Method(modid = "Baubles")
    public BaubleType getBaubleType(ItemStack stack) {
        return null;
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public void onWornTick(ItemStack stack, EntityLivingBase wearer) {}

    @Override
    @Optional.Method(modid = "Baubles")
    public void onEquipped(ItemStack stack, EntityLivingBase wearer) {}

    @Override
    @Optional.Method(modid = "Baubles")
    public void onUnequipped(ItemStack stack, EntityLivingBase wearer) {}

    @Override
    @Optional.Method(modid = "Baubles")
    public boolean canEquip(ItemStack stack, EntityLivingBase wearer) {
        return true;
    }

    @Override
    @Optional.Method(modid = "Baubles")
    public boolean canUnequip(ItemStack stack, EntityLivingBase wearer) {
        return true;
    }
}
