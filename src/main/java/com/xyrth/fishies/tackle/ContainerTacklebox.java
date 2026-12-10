package com.xyrth.fishies.tackle;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * The tacklebox window: the box's slots in rows of 6 (4 to 12), then the player's inventory. The box being used stays
 * locked in its hotbar slot while the window is open, so it can't be moved, dropped or swapped (the classic bag dupe).
 */
public class ContainerTacklebox extends Container {

    /** Layout, in GUI pixels (shared with GuiTacklebox). */
    public static final int WIDTH = 176, HEIGHT = 166;
    public static final int BOX_X = 35, BOX_Y = 20, PER_ROW = 6;
    public static final int INV_X = 8, INV_Y = 84;

    public final InventoryTacklebox box;

    public ContainerTacklebox(InventoryPlayer playerInv, InventoryTacklebox box) {
        this.box = box;
        for (int i = 0; i < box.getSizeInventory(); ++i) {
            addSlotToContainer(new Slot(box, i, BOX_X + i % PER_ROW * 18, BOX_Y + i / PER_ROW * 18) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return TackleboxRules.accepts(stack);
                }
            });
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            if (col == box.boxSlot) {
                addSlotToContainer(new Slot(playerInv, col, INV_X + col * 18, INV_Y + 58) {

                    @Override
                    public boolean canTakeStack(EntityPlayer player) {
                        return false;
                    }

                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return false;
                    }
                });
            } else {
                addSlotToContainer(new Slot(playerInv, col, INV_X + col * 18, INV_Y + 58));
            }
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.box.isUseableByPlayer(player);
    }

    /** Number keys can't swap anything into or out of the box's own hotbar slot. */
    @Override
    public ItemStack slotClick(int slotId, int button, int mode, EntityPlayer player) {
        if (mode == 2 && button == this.box.boxSlot) {
            return null;
        }
        return super.slotClick(slotId, button, mode, player);
    }

    /** Shift-click: box to inventory, or inventory to box (if the box takes it). */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack() || !slot.canTakeStack(player)) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        int boxSize = this.box.getSizeInventory();
        if (index < boxSize) {
            if (!mergeItemStack(stack, boxSize, this.inventorySlots.size(), true)) {
                return null;
            }
        } else {
            if (!TackleboxRules.accepts(stack) || !mergeItemStack(stack, 0, boxSize, false)) {
                return null;
            }
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return copy;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        this.box.closeInventory();
    }
}
