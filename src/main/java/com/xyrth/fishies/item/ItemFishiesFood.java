package com.xyrth.fishies.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.EntityFireproofItem;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The raw or cooked Fishies foods: one item with a damage value per {@link FishiesFood}, like vanilla's raw fish.
 * Hunger and saturation come from the food, so bigger fish fill you up more.
 */
public class ItemFishiesFood extends ItemFood {

    private final boolean cooked;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemFishiesFood(boolean cooked) {
        super(0, 0.0F, false);
        this.cooked = cooked;
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName(cooked ? "fishies.cooked" : "fishies.raw");
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    public boolean isCooked() {
        return this.cooked;
    }

    public ItemStack stackOf(FishiesFood food, int count) {
        return new ItemStack(this, count, food.ordinal());
    }

    /** Hunger restored. */
    @Override
    public int func_150905_g(ItemStack stack) {
        FishiesFood food = FishiesFood.byDamage(stack.getItemDamage());
        return this.cooked ? food.cookedHunger : food.rawHunger;
    }

    /** Saturation restored. */
    @Override
    public float func_150906_h(ItemStack stack) {
        FishiesFood food = FishiesFood.byDamage(stack.getItemDamage());
        return this.cooked ? food.cookedSaturation : food.rawSaturation;
    }

    /** Raw Mbu pufferfish is poisonous, the same as vanilla pufferfish: poison, hunger and nausea. */
    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        if (!world.isRemote && !this.cooked
            && FishiesFood.byDamage(stack.getItemDamage()) == FishiesFood.MBU_PUFFERFISH) {
            player.addPotionEffect(new PotionEffect(Potion.poison.id, 1200, 3));
            player.addPotionEffect(new PotionEffect(Potion.hunger.id, 300, 2));
            player.addPotionEffect(new PotionEffect(Potion.confusion.id, 300, 1));
        }
        if (world.isRemote) {
            return;
        }
        FishiesFood food = FishiesFood.byDamage(stack.getItemDamage());
        if (food == FishiesFood.CLOTFISH && !this.cooked) {
            // Raw clotfish: Nausea for 10 seconds.
            player.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
        } else if (food == FishiesFood.HEARTFISH) {
            // Heartfish: Regeneration for 5 seconds, II cooked, I raw.
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, this.cooked ? 1 : 0));
        } else if ((food == FishiesFood.LEECH_LAMPREY || food == FishiesFood.VEIN_WORM) && !this.cooked
            && world.rand.nextFloat() < 0.3F) {
                // Raw lamprey or vein worm: a 30% chance of Hunger for 30 seconds, like rotten flesh.
                player.addPotionEffect(new PotionEffect(Potion.hunger.id, 600, 0));
            }
    }

    /** Lava and blood fish don't burn when dropped: they're dropped as a fireproof item. */
    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return FishiesFood.byDamage(stack.getItemDamage())
            .isFireproof();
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

    /** item.fishies.raw.largemouth_bass, item.fishies.cooked.largemouth_bass, ... */
    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return this.getUnlocalizedName() + "." + FishiesFood.byDamage(stack.getItemDamage()).name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return FishiesFood.byDamage(stack.getItemDamage())
            .hasGlint() || super.hasEffect(stack, pass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (FishiesFood food : FishiesFood.values()) {
            list.add(new ItemStack(item, 1, food.ordinal()));
        }
    }

    /** Icons: textures/items/raw_&lt;name&gt;.png and cooked_&lt;name&gt;.png. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        FishiesFood[] all = FishiesFood.values();
        this.icons = new IIcon[all.length];
        String prefix = this.cooked ? "fishies:cooked_" : "fishies:raw_";
        for (FishiesFood food : all) {
            this.icons[food.ordinal()] = register.registerIcon(prefix + food.name);
        }
        this.itemIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[FishiesFood.byDamage(damage)
            .ordinal()];
    }
}
