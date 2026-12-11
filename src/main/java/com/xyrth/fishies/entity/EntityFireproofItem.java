package com.xyrth.fishies.entity;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * A dropped item that doesn't burn: lava and blood fish, and the fish caught from them, so they survive falling back
 * into the lava they came from. Bobs about in lava like any item, but never burns up.
 */
public class EntityFireproofItem extends EntityItem {

    public EntityFireproofItem(World world) {
        super(world);
        this.isImmuneToFire = true;
    }

    public EntityFireproofItem(World world, double x, double y, double z, ItemStack stack) {
        super(world, x, y, z, stack);
        this.isImmuneToFire = true;
    }
}
