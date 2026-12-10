package com.xyrth.fishies;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.xyrth.fishies.tackle.ContainerTacklebox;
import com.xyrth.fishies.tackle.InventoryTacklebox;

import cpw.mods.fml.common.network.IGuiHandler;

/** Fishies' item windows. For the tacklebox, x is the inventory slot the box is in. */
public class FishiesGuiHandler implements IGuiHandler {

    public static final int TACKLEBOX = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == TACKLEBOX) {
            InventoryTacklebox box = new InventoryTacklebox(player, x);
            return box.box() != null ? new ContainerTacklebox(player.inventory, box) : null;
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return Fishies.proxy.clientGui(id, player, x);
    }
}
