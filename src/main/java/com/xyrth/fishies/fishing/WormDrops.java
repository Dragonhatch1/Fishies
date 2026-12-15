package com.xyrth.fishies.fishing;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;

import com.xyrth.fishies.CommonProxy;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Bait found while digging: dirt or grass sometimes turns up worms, and leaves sometimes turn up insects (broken by a
 * player, not with Silk Touch or shears).
 */
public class WormDrops {

    /** Chance that digging up dirt or grass also drops Worms. */
    private static final float WORM_CHANCE = 0.08F;
    /** Chance that breaking leaves also drops Insects. */
    private static final float INSECT_CHANCE = 0.05F;

    @SubscribeEvent
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.harvester == null || event.isSilkTouching || event.world.isRemote) {
            return;
        }
        if (event.block == Blocks.dirt || event.block == Blocks.grass) {
            if (event.world.rand.nextFloat() < WORM_CHANCE) {
                event.drops.add(new ItemStack(CommonProxy.worms));
            }
        } else if (event.block.isLeaves(event.world, event.x, event.y, event.z)) {
            // Shears drop the leaf block itself: no insects then.
            boolean shears = event.harvester.getCurrentEquippedItem() != null
                && event.harvester.getCurrentEquippedItem()
                    .getItem() instanceof ItemShears;
            if (!shears && event.world.rand.nextFloat() < INSECT_CHANCE) {
                event.drops.add(new ItemStack(CommonProxy.insects));
            }
        }
    }
}
