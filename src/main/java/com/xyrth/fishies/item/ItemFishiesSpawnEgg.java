package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.FishiesSpecies;
import com.xyrth.fishies.entity.EntityCrawfish;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * One spawn egg item for all Fishies creatures; the damage value picks the creature (see {@link FishiesSpecies}). It
 * looks and works like a vanilla spawn egg: use it on a block, or on water to spawn a fish in the water.
 */
public class ItemFishiesSpawnEgg extends Item {

    /**
     * Damage value of the "Spawn Blue Crawfish" egg, which always makes a blue crawfish. Kept well clear of the species
     * damage values (0, 1, 2, ...) so new species can still be added at the end of {@link FishiesSpecies}.
     */
    public static final int BLUE_CRAWFISH_EGG = 100;
    private static final int BLUE_CRAWFISH_EGG_BASE_COLOR = 0x2E6FD0;
    private static final int BLUE_CRAWFISH_EGG_SPOT_COLOR = 0x8FD3FF;

    @SideOnly(Side.CLIENT)
    private IIcon overlayIcon;

    public ItemFishiesSpawnEgg() {
        this.setHasSubtypes(true);
        this.setUnlocalizedName("fishies.spawn_egg");
        this.setTextureName("spawn_egg");
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String prefix = StatCollector.translateToLocal("item.monsterPlacer.name")
            .trim();
        if (stack.getItemDamage() == BLUE_CRAWFISH_EGG) {
            return prefix + " " + StatCollector.translateToLocal("entity." + Fishies.MODID + ".BlueCrawfish.name");
        }
        FishiesSpecies species = FishiesSpecies.byIndex(stack.getItemDamage());
        if (species == null) {
            return prefix;
        }
        return prefix + " " + StatCollector.translateToLocal("entity." + species.fullName() + ".name");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }

        Block block = world.getBlock(x, y, z);
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];
        double yOffset = side == 1 && block.getRenderType() == 11 ? 0.5D : 0.0D;

        spawnAndUse(stack, player, world, x + 0.5D, y + yOffset, z + 0.5D);
        return true;
    }

    /** Right-clicking while looking at water spawns the creature in the water. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            return stack;
        }

        MovingObjectPosition hit = this.getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }

        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        if (!world.canMineBlock(player, x, y, z) || !player.canPlayerEdit(x, y, z, hit.sideHit, stack)) {
            return stack;
        }

        // Any liquid: water, lava, or a mod's fluid (Biomes O' Plenty blood is a Forge fluid, not a BlockLiquid).
        if (world.getBlock(x, y, z)
            .getMaterial()
            .isLiquid()) {
            spawnAndUse(stack, player, world, x + 0.5D, y + 0.1D, z + 0.5D);
        }
        return stack;
    }

    private void spawnAndUse(ItemStack stack, EntityPlayer player, World world, double x, double y, double z) {
        Entity entity = spawnCreature(world, stack.getItemDamage(), x, y, z);
        if (entity == null) {
            return;
        }
        if (entity instanceof EntityLiving && stack.hasDisplayName()) {
            ((EntityLiving) entity).setCustomNameTag(stack.getDisplayName());
        }
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
    }

    public static Entity spawnCreature(World world, int damage, double x, double y, double z) {
        boolean blueCrawfish = damage == BLUE_CRAWFISH_EGG;
        FishiesSpecies species = blueCrawfish ? FishiesSpecies.CRAWFISH : FishiesSpecies.byIndex(damage);
        if (species == null) {
            return null;
        }

        Entity entity = EntityList.createEntityByName(species.fullName(), world);
        if (!(entity instanceof EntityLiving)) {
            return null;
        }

        EntityLiving living = (EntityLiving) entity;
        living.setLocationAndAngles(x, y, z, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F), 0.0F);
        living.rotationYawHead = living.rotationYaw;
        living.renderYawOffset = living.rotationYaw;
        living.onSpawnWithEgg(null);
        if (blueCrawfish && living instanceof EntityCrawfish) {
            ((EntityCrawfish) living).setBlue(true);
        }
        world.spawnEntityInWorld(living);
        living.playLivingSound();
        return living;
    }

    // ---------------------------------------------------------------- looks (two-color egg, like vanilla)

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        if (stack.getItemDamage() == BLUE_CRAWFISH_EGG) {
            return renderPass == 0 ? BLUE_CRAWFISH_EGG_BASE_COLOR : BLUE_CRAWFISH_EGG_SPOT_COLOR;
        }
        FishiesSpecies species = FishiesSpecies.byIndex(stack.getItemDamage());
        if (species == null) {
            return 0xFFFFFF;
        }
        return renderPass == 0 ? species.eggBaseColor : species.eggSpotColor;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int renderPass) {
        return renderPass > 0 ? this.overlayIcon : super.getIconFromDamageForRenderPass(damage, renderPass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.overlayIcon = register.registerIcon(this.getIconString() + "_overlay");
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (FishiesSpecies species : FishiesSpecies.values()) {
            list.add(new ItemStack(item, 1, species.ordinal()));
            if (species == FishiesSpecies.CRAWFISH) {
                list.add(new ItemStack(item, 1, BLUE_CRAWFISH_EGG));
            }
        }
    }
}
