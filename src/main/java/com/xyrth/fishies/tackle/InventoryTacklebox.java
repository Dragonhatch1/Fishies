package com.xyrth.fishies.tackle;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.xyrth.fishies.item.ItemTacklebox;

/**
 * The open tacklebox's slots. Reads the box in the player's inventory slot `boxSlot` and writes every change straight
 * back onto that item, so nothing lives only in the open window.
 */
public class InventoryTacklebox implements IInventory {

    private final EntityPlayer player;
    public final int boxSlot;
    private final ItemStack[] items;

    public InventoryTacklebox(EntityPlayer player, int boxSlot) {
        this.player = player;
        this.boxSlot = boxSlot;
        ItemStack box = box();
        this.items = box != null ? ItemTacklebox.load(box) : new ItemStack[0];
    }

    /** The box itself, or null if it's no longer there. */
    public ItemStack box() {
        ItemStack stack = this.player.inventory.getStackInSlot(this.boxSlot);
        return stack != null && stack.getItem() instanceof ItemTacklebox ? stack : null;
    }

    @Override
    public int getSizeInventory() {
        return this.items.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.items[slot];
        if (stack == null) {
            return null;
        }
        ItemStack taken;
        if (stack.stackSize <= count) {
            taken = stack;
            this.items[slot] = null;
        } else {
            taken = stack.splitStack(count);
        }
        markDirty();
        return taken;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.items[slot] = stack;
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "container.fishies.tacklebox";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    /** Saves onto the box item. */
    @Override
    public void markDirty() {
        ItemStack box = box();
        if (box != null) {
            ItemTacklebox.save(box, this.items);
        }
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return box() != null;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {
        markDirty();
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return TackleboxRules.accepts(stack);
    }
}
