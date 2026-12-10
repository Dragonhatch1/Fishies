package com.xyrth.fishies.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import com.xyrth.fishies.tackle.ContainerTacklebox;
import com.xyrth.fishies.tackle.InventoryTacklebox;

/** The tacklebox window, drawn in code (dark mode): charcoal panel, sunken near-black slots. */
public class GuiTacklebox extends GuiContainer {

    private static final int PANEL = 0xFF2C2D31, LIGHT = 0xFF4A4C52, DARK = 0xFF16171A, BORDER = 0xFF000000;
    private static final int SLOT = 0xFF1F2024, SLOT_SHADOW = 0xFF0B0B0D, SLOT_LIGHT = 0xFF4A4C52;
    private static final int TEXT = 0xE0E0E0;

    public GuiTacklebox(InventoryPlayer playerInv, InventoryTacklebox box) {
        super(new ContainerTacklebox(playerInv, box));
        this.xSize = ContainerTacklebox.WIDTH;
        this.ySize = ContainerTacklebox.HEIGHT;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = this.guiLeft, y = this.guiTop, w = this.xSize, h = this.ySize;
        drawRect(x - 1, y - 1, x + w + 1, y + h + 1, BORDER);
        drawRect(x, y, x + w, y + h, DARK);
        drawRect(x, y, x + w - 2, y + h - 2, LIGHT);
        drawRect(x + 2, y + 2, x + w - 2, y + h - 2, PANEL);
        for (Object o : this.inventorySlots.inventorySlots) {
            Slot slot = (Slot) o;
            drawSlot(x + slot.xDisplayPosition, y + slot.yDisplayPosition, SLOT);
        }
    }

    private void drawSlot(int sx, int sy, int fill) {
        drawRect(sx - 1, sy - 1, sx + 17, sy + 17, SLOT_LIGHT);
        drawRect(sx - 1, sy - 1, sx + 16, sy + 16, SLOT_SHADOW);
        drawRect(sx, sy, sx + 16, sy + 16, fill);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("container.fishies.tacklebox"), 8, 7, TEXT);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("container.inventory"), 8, ContainerTacklebox.INV_Y - 11, TEXT);
    }
}
