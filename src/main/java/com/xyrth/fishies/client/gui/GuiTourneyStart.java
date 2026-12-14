package com.xyrth.fishies.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageTourneyAction;
import com.xyrth.fishies.tourney.Tourney;
import com.xyrth.fishies.tourney.TourneyManager;
import com.xyrth.fishies.tourney.TourneyType;

/**
 * Start a Fishing Tourney (operators, from /fishies tourney start): a name, the type (Biggest, Smallest, Most Caught),
 * the
 * fish, how many hours, and prizes for 1st, 2nd and 3rd place.
 *
 * <p>
 * The Fish slot and the prize slots only hold a picture of an item: nothing leaves your inventory, and winners get
 * copies of the prizes (with their enchantments, name and other data). Fill them by dragging an item from NEI's item
 * panel (see NEICompat), or by clicking an item in your inventory to pick up a copy and then clicking the slot.
 * <ul>
 * <li>Prize slot, holding an item: sets it, with the amount you're holding. Holding the same item again: left-click
 * adds 1, right-click takes 1 away.</li>
 * <li>Prize slot, holding nothing: clears it.</li>
 * <li>Fish slot: only a raw Fishies fish that can be caught.</li>
 * </ul>
 * It's a container window (with no real slots) so that NEI shows its item panel beside it.
 */
public class GuiTourneyStart extends GuiContainer {

    private static final int W = 206;
    private static final int H = 268;

    private static final int BG = 0xFF2B2D31, BG_EDGE = 0xFF000000, BG_LIGHT = 0xFF45484E, BG_DARK = 0xFF18191C;
    private static final int TEXT = 0xE6E6E6, LABEL = 0xB8B8B8, NOTE = 0x8A8A8A;
    private static final int BTN = 0xFF5A5C62, BTN_ON = 0xFF7F9F5A, BTN_HOVER = 0xFF6E7077;
    private static final int SLOT = 0xFF3A3C41, SLOT_DARK = 0xFF1E1F22, SLOT_LIGHT = 0xFF55585E;

    private int left;
    private int top;
    private GuiTextField name;
    private GuiTextField hours;
    private TourneyType type = TourneyType.BIGGEST;
    /** Index into SPECIES, or -1 for any fish. */
    private int species = -1;
    private final ItemStack[] prizes = new ItemStack[Tourney.PLACES * Tourney.SLOTS_PER_PLACE];
    /** The copy picked up from the inventory, following the mouse. */
    private ItemStack held;
    /** Set when NEI handled this click (an item dropped from its panel), so the click isn't handled twice. */
    private boolean neiHandled;

    /** No slots: the window draws and handles its own. NEI only needs it to be a container window. */
    private static class NoSlots extends Container {

        NoSlots(EntityPlayer player) {
            this.windowId = player.inventoryContainer.windowId;
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }
    }

    public GuiTourneyStart(EntityPlayer player) {
        super(new NoSlots(player));
        this.xSize = W;
        this.ySize = H;
    }

    private static final List<FishiesFood> SPECIES = new ArrayList<FishiesFood>();
    static {
        for (FishiesFood food : FishiesFood.values()) {
            if (food.catchable && food.species != null) {
                SPECIES.add(food);
            }
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        this.left = this.guiLeft;
        this.top = this.guiTop;
        String oldName = this.name != null ? this.name.getText() : "";
        String oldHours = this.hours != null ? this.hours.getText() : "2";
        this.name = new GuiTextField(this.fontRendererObj, this.left + 50, this.top + 18, W - 58, 12);
        this.name.setMaxStringLength(TourneyManager.MAX_NAME);
        this.name.setText(oldName);
        this.name.setFocused(true);
        this.hours = new GuiTextField(this.fontRendererObj, this.left + 66, this.top + 77, 26, 12);
        this.hours.setMaxStringLength(3);
        this.hours.setText(oldHours);
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // ---------------------------------------------------------------- layout

    /**
     * Type buttons share the row after the "Type" label, each sized to its text plus an equal share of the spare room.
     */
    private int[] typeButton(int i) {
        TourneyType[] types = TourneyType.values();
        int x0 = this.left + 12 + this.fontRendererObj.getStringWidth(t("type"));
        int avail = this.left + W - 6 - x0 - 3 * (types.length - 1);
        int[] widths = new int[types.length];
        int sum = 0;
        for (int k = 0; k < types.length; ++k) {
            widths[k] = this.fontRendererObj.getStringWidth(t("type." + types[k].key));
            sum += widths[k];
        }
        int pad = Math.max(6, (avail - sum) / types.length);
        int x = x0;
        for (int k = 0; k < i; ++k) {
            x += widths[k] + pad + 3;
        }
        return new int[] { x, this.top + 36, x + widths[i] + pad, this.top + 50 };
    }

    private int[] fishPrev() {
        return new int[] { this.left + 50, this.top + 57, this.left + 62, this.top + 69 };
    }

    private int[] fishNext() {
        return new int[] { this.left + 84, this.top + 57, this.left + 96, this.top + 69 };
    }

    private int[] fishSlot() {
        return new int[] { this.left + 64, this.top + 54, this.left + 82, this.top + 72 };
    }

    private int[] hoursMinus() {
        return new int[] { this.left + 50, this.top + 77, this.left + 62, this.top + 89 };
    }

    private int[] hoursPlus() {
        return new int[] { this.left + 96, this.top + 77, this.left + 108, this.top + 89 };
    }

    /** The prize slots start just after the widest "1st place" label, so labels never run under them. */
    private int prizeSlotsX() {
        int widest = 0;
        for (int place = 0; place < Tourney.PLACES; ++place) {
            widest = Math.max(widest, this.fontRendererObj.getStringWidth(t("place.label." + (place + 1))));
        }
        return this.left + 6 + widest + 5;
    }

    private int[] prizeSlot(int i) {
        int place = i / Tourney.SLOTS_PER_PLACE;
        int s = i % Tourney.SLOTS_PER_PLACE;
        int x = prizeSlotsX() + s * 18;
        int y = this.top + 96 + place * 20;
        return new int[] { x, y, x + 18, y + 18 };
    }

    /** Inventory slot i (0-8 hotbar, 9-35 the rest), laid out like the player's inventory. */
    private int[] invSlot(int i) {
        int x0 = this.left + (W - 162) / 2;
        int col = i % 9;
        int y = i < 9 ? this.top + 230 : this.top + 172 + (i / 9 - 1) * 18;
        return new int[] { x0 + col * 18, y, x0 + col * 18 + 18, y + 18 };
    }

    /** Bottom buttons are sized to their text (at least as wide as before), right-aligned. */
    private int[] cancelButton() {
        int right = startButton()[0] - 4;
        int w = Math.max(52, this.fontRendererObj.getStringWidth(t("cancel")) + 12);
        return new int[] { right - w, this.top + H - 18, right, this.top + H - 4 };
    }

    private int[] startButton() {
        int w = Math.max(66, this.fontRendererObj.getStringWidth(t("start")) + 12);
        return new int[] { this.left + W - 6 - w, this.top + H - 18, this.left + W - 6, this.top + H - 4 };
    }

    private static boolean in(int[] r, int x, int y) {
        return x >= r[0] && x < r[2] && y >= r[1] && y < r[3];
    }

    // ---------------------------------------------------------------- drawing

    /** Everything but the item under the mouse and its tooltip (GuiContainer calls this, then NEI draws its panel). */
    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        drawRect(this.left - 1, this.top - 1, this.left + W + 1, this.top + H + 1, BG_EDGE);
        drawRect(this.left, this.top, this.left + W, this.top + H, BG);
        drawRect(this.left, this.top, this.left + W, this.top + 1, BG_LIGHT);
        drawRect(this.left, this.top, this.left + 1, this.top + H, BG_LIGHT);

        this.fontRendererObj.drawString(t("title"), this.left + 6, this.top + 6, TEXT);
        this.fontRendererObj.drawString(t("name"), this.left + 6, this.top + 20, LABEL);
        this.name.drawTextBox();

        this.fontRendererObj.drawString(t("type"), this.left + 6, this.top + 39, LABEL);
        for (TourneyType tt : TourneyType.values()) {
            drawButton(typeButton(tt.ordinal()), t("type." + tt.key), tt == this.type, mouseX, mouseY);
        }

        this.fontRendererObj.drawString(t("fish"), this.left + 6, this.top + 59, LABEL);
        drawButton(fishPrev(), "<", false, mouseX, mouseY);
        drawButton(fishNext(), ">", false, mouseX, mouseY);
        drawSlotBox(this.left + 64, this.top + 54, 18);
        FishiesFood food = this.species < 0 ? null : SPECIES.get(this.species);
        if (food != null) {
            drawItem(CommonProxy.rawFish.stackOf(food, 1), this.left + 65, this.top + 55);
        }
        this.fontRendererObj.drawString(
            food == null ? t("anyfish") : ClientFishingLog.speciesName(food),
            this.left + 100,
            this.top + 59,
            TEXT);

        this.fontRendererObj.drawString(t("duration"), this.left + 6, this.top + 79, LABEL);
        drawButton(hoursMinus(), "-", false, mouseX, mouseY);
        drawButton(hoursPlus(), "+", false, mouseX, mouseY);
        this.hours.drawTextBox();
        this.fontRendererObj.drawString(t("hours"), this.left + 112, this.top + 79, LABEL);

        for (int place = 0; place < Tourney.PLACES; ++place) {
            this.fontRendererObj
                .drawString(t("place.label." + (place + 1)), this.left + 6, this.top + 101 + place * 20, LABEL);
        }
        for (int i = 0; i < this.prizes.length; ++i) {
            int[] r = prizeSlot(i);
            drawSlotBox(r[0], r[1], 18);
            if (this.prizes[i] != null) {
                drawItem(this.prizes[i], r[0] + 1, r[1] + 1);
            }
        }
        // The note beside the slots, down to the inventory; drawn smaller if it wouldn't fit there at full size.
        int noteX = prizeSlotsX() + 2 * 18 + 6, noteY = this.top + 98, noteW = this.left + W - 6 - noteX;
        int room = this.top + 170 - noteY;
        List<String> lines = this.fontRendererObj.listFormattedStringToWidth(t("prizes.note"), noteW);
        float scale = 1.0F;
        if (lines.size() * 9 > room) {
            scale = 0.75F;
            lines = this.fontRendererObj.listFormattedStringToWidth(t("prizes.note"), (int) (noteW / scale));
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(noteX, noteY, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        for (int k = 0; k < lines.size(); ++k) {
            this.fontRendererObj.drawString(lines.get(k), 0, k * 9, NOTE);
        }
        GL11.glPopMatrix();

        // The player's inventory (only to pick prize pictures from)
        for (int i = 0; i < 36; ++i) {
            int[] r = invSlot(i);
            drawSlotBox(r[0], r[1], 18);
            ItemStack stack = this.mc.thePlayer.inventory.mainInventory[i];
            if (stack != null) {
                drawItem(stack, r[0] + 1, r[1] + 1);
            }
        }

        drawButton(cancelButton(), t("cancel"), false, mouseX, mouseY);
        drawButton(startButton(), t("start"), true, mouseX, mouseY);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        if (this.held != null) {
            GL11.glTranslatef(0.0F, 0.0F, 200.0F);
            drawItem(this.held, mouseX - 8, mouseY - 8);
            GL11.glTranslatef(0.0F, 0.0F, -200.0F);
        } else {
            ItemStack hover = hovered(mouseX, mouseY);
            if (hover != null) {
                renderToolTip(hover, mouseX, mouseY);
            }
        }
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    private ItemStack hovered(int mouseX, int mouseY) {
        if (in(fishSlot(), mouseX, mouseY) && this.species >= 0) {
            return CommonProxy.rawFish.stackOf(SPECIES.get(this.species), 1);
        }
        for (int i = 0; i < this.prizes.length; ++i) {
            if (in(prizeSlot(i), mouseX, mouseY)) {
                return this.prizes[i];
            }
        }
        for (int i = 0; i < 36; ++i) {
            if (in(invSlot(i), mouseX, mouseY)) {
                return this.mc.thePlayer.inventory.mainInventory[i];
            }
        }
        return null;
    }

    private void drawButton(int[] r, String label, boolean on, int mouseX, int mouseY) {
        int fill = on ? BTN_ON : in(r, mouseX, mouseY) ? BTN_HOVER : BTN;
        drawRect(r[0] - 1, r[1] - 1, r[2] + 1, r[3] + 1, BG_EDGE);
        drawRect(r[0], r[1], r[2], r[3], fill);
        drawRect(r[0], r[3] - 1, r[2], r[3], 0x55000000);
        int tw = this.fontRendererObj.getStringWidth(label);
        this.fontRendererObj
            .drawStringWithShadow(label, (r[0] + r[2] - tw) / 2, (r[1] + r[3] - 8) / 2, on ? 0xFFFFA0 : 0xFFFFFF);
    }

    private void drawSlotBox(int x, int y, int size) {
        drawRect(x, y, x + size, y + size, SLOT_DARK);
        drawRect(x + 1, y + 1, x + size, y + size, SLOT_LIGHT);
        drawRect(x + 1, y + 1, x + size - 1, y + size - 1, SLOT);
    }

    private void drawItem(ItemStack stack, int x, int y) {
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, x, y);
        itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    // ---------------------------------------------------------------- input

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        this.neiHandled = false;
        super.mouseClicked(mouseX, mouseY, button); // NEI hooks in here (its panel, and items dropped from it)
        if (this.neiHandled) {
            return;
        }
        this.name.mouseClicked(mouseX, mouseY, button);
        this.hours.mouseClicked(mouseX, mouseY, button);

        if (in(fishSlot(), mouseX, mouseY)) {
            if (this.held != null) {
                setFish(this.held);
            }
            return;
        }
        for (int i = 0; i < this.prizes.length; ++i) {
            if (in(prizeSlot(i), mouseX, mouseY)) {
                setPrize(i, this.held, button);
                return;
            }
        }
        for (int i = 0; i < 36; ++i) {
            if (in(invSlot(i), mouseX, mouseY)) {
                ItemStack stack = this.mc.thePlayer.inventory.mainInventory[i];
                this.held = stack == null ? null : stack.copy();
                return;
            }
        }
        if (button != 0) {
            this.held = null;
            return;
        }
        for (TourneyType tt : TourneyType.values()) {
            if (in(typeButton(tt.ordinal()), mouseX, mouseY)) {
                this.type = tt;
                if (tt == TourneyType.MOST_CAUGHT && this.species < 0) {
                    this.species = 0; // Most Caught needs a species
                }
                click();
                return;
            }
        }
        if (in(fishPrev(), mouseX, mouseY) || in(fishNext(), mouseX, mouseY)) {
            int step = in(fishNext(), mouseX, mouseY) ? 1 : -1;
            int min = this.type == TourneyType.MOST_CAUGHT ? 0 : -1;
            int count = SPECIES.size() - min;
            this.species = ((this.species - min + step) % count + count) % count + min;
            click();
            return;
        }
        if (in(hoursMinus(), mouseX, mouseY) || in(hoursPlus(), mouseX, mouseY)) {
            int h = hoursValue() + (in(hoursPlus(), mouseX, mouseY) ? 1 : -1);
            this.hours.setText(String.valueOf(Math.max(1, Math.min(TourneyManager.MAX_HOURS, h))));
            click();
            return;
        }
        if (in(cancelButton(), mouseX, mouseY)) {
            click();
            this.mc.thePlayer.closeScreen();
            return;
        }
        if (in(startButton(), mouseX, mouseY)) {
            click();
            start();
            return;
        }
        this.held = null;
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            this.mc.thePlayer.closeScreen();
            return;
        }
        if (key == Keyboard.KEY_TAB) {
            boolean toHours = this.name.isFocused();
            this.name.setFocused(!toHours);
            this.hours.setFocused(toHours);
            return;
        }
        if (this.name.isFocused()) {
            this.name.textboxKeyTyped(c, key);
            return;
        }
        if (this.hours.isFocused()) {
            if (Character.isDigit(c) || key == Keyboard.KEY_BACK
                || key == Keyboard.KEY_DELETE
                || key == Keyboard.KEY_LEFT
                || key == Keyboard.KEY_RIGHT) {
                this.hours.textboxKeyTyped(c, key);
            }
            return;
        }
        // Neither box typing: the usual keys (NEI's search box among them). The inventory key doesn't close it.
        if (key != this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            super.keyTyped(c, key);
        }
    }

    // ---------------------------------------------------------------- filling the slots

    /** True for the same item, damage and data, whatever the amount. */
    private static boolean sameItem(ItemStack a, ItemStack b) {
        return a != null && b != null
            && a.getItem() == b.getItem()
            && a.getItemDamage() == b.getItemDamage()
            && ItemStack.areItemStackTagsEqual(a, b);
    }

    /**
     * A click (or an NEI drop) on prize slot i while holding {@code stack} (null: holding nothing). Nothing held:
     * clears it. A different item: sets it, with the amount held. The same item: left-click adds 1, right-click takes 1
     * away (clearing it at 0).
     */
    private void setPrize(int i, ItemStack stack, int button) {
        ItemStack current = this.prizes[i];
        if (stack == null) {
            this.prizes[i] = null;
        } else if (!sameItem(current, stack)) {
            ItemStack copy = stack.copy();
            copy.stackSize = Math.max(1, Math.min(copy.getMaxStackSize(), copy.stackSize));
            this.prizes[i] = copy;
        } else if (button == 1) {
            if (--current.stackSize <= 0) {
                this.prizes[i] = null;
            }
        } else {
            current.stackSize = Math.min(current.getMaxStackSize(), current.stackSize + 1);
        }
    }

    /** The Fish slot only takes a raw Fishies fish that can be caught. Returns true if it took it. */
    private boolean setFish(ItemStack stack) {
        if (stack == null || stack.getItem() != CommonProxy.rawFish) {
            return false;
        }
        FishiesFood food = FishiesFood.byDamage(stack.getItemDamage());
        int index = SPECIES.indexOf(food);
        if (index < 0) {
            return false;
        }
        this.species = index;
        return true;
    }

    /**
     * An item dropped (or clicked) from NEI's item panel at (mouseX, mouseY). Returns true if it landed on the Fish
     * slot or a prize slot (see NEICompat).
     */
    public boolean neiDrop(int mouseX, int mouseY, ItemStack stack, int button) {
        boolean took = false;
        if (in(fishSlot(), mouseX, mouseY)) {
            setFish(stack);
            took = true;
        } else {
            for (int i = 0; i < this.prizes.length; ++i) {
                if (in(prizeSlot(i), mouseX, mouseY)) {
                    setPrize(i, stack, button);
                    took = true;
                    break;
                }
            }
        }
        this.neiHandled |= took;
        return took;
    }

    @Override
    public void updateScreen() {
        this.name.updateCursorCounter();
        this.hours.updateCursorCounter();
    }

    private int hoursValue() {
        try {
            return Integer.parseInt(
                this.hours.getText()
                    .trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void start() {
        NBTTagCompound settings = new NBTTagCompound();
        settings.setString(
            "Name",
            this.name.getText()
                .trim());
        settings.setInteger("Type", this.type.ordinal());
        FishiesFood food = this.species < 0 ? null : SPECIES.get(this.species);
        settings.setInteger("Species", food == null ? -1 : food.ordinal());
        settings.setInteger("Hours", Math.max(1, Math.min(TourneyManager.MAX_HOURS, hoursValue())));
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.prizes.length; ++i) {
            if (this.prizes[i] != null) {
                NBTTagCompound item = new NBTTagCompound();
                item.setByte("Slot", (byte) i);
                this.prizes[i].writeToNBT(item);
                list.appendTag(item);
            }
        }
        settings.setTag("Prizes", list);
        FishiesNetwork.CHANNEL.sendToServer(new MessageTourneyAction(MessageTourneyAction.START, 0, settings));
        this.mc.thePlayer.closeScreen();
    }

    private void click() {
        this.mc.getSoundHandler()
            .playSound(
                net.minecraft.client.audio.PositionedSoundRecord
                    .func_147674_a(new net.minecraft.util.ResourceLocation("gui.button.press"), 1.0F));
    }

    private static String t(String key) {
        return StatCollector.translateToLocal("gui.fishies.tourney." + key);
    }
}
