package com.xyrth.fishies.client.gui;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.xyrth.fishies.ClientProxy;
import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.client.log.ClientServerRecords;
import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.fishing.Bait;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.FishingLog;
import com.xyrth.fishies.log.LogHabitat;
import com.xyrth.fishies.log.ServerRecords;

/**
 * The Fishing Log (default key F): an open book.
 *
 * <ul>
 * <li>Bookmarks stick out of the left page edges, one per habitat ({@link LogHabitat}). The open habitat's bookmark
 * sticks out further.</li>
 * <li>The left page shows that habitat's fish in a 5-wide grid. Past 5 rows it scrolls (mouse wheel), with a
 * scrollbar.</li>
 * <li>The right page shows the selected fish: where it lives, how it bites, your best (heaviest) catch and, on a
 * server, the server's best with who caught it. Fish whose server record you hold get a little gold crown, on their
 * tile and beside your name.</li>
 * </ul>
 *
 * <p>
 * The pictures are the real fish models, drawn live and swimming slowly. Fish you haven't caught yet show as shadows.
 */
public class GuiFishingLog extends GuiScreen {

    // Book layout (GUI pixels)
    private static final int COVER_PAD = 3;
    private static final int EDGE_W = 5;
    private static final int PAGE_W = 136;
    private static final int PAGE_H = 224;
    private static final int SPINE_W = 1;
    private static final int BOOK_W = COVER_PAD * 2 + EDGE_W * 2 + PAGE_W * 2 + SPINE_W;
    private static final int BOOK_H = COVER_PAD * 2 + PAGE_H;

    // Bookmarks (their width is worked out from the habitat names, see measureBookmarks)
    /** Space between a bookmark's edge and its text. */
    private static final int TAB_PAD = 4;
    /**
     * Bookmarks (and their text) are drawn at half size. Their sizes below are in full-size units; on screen they are
     * multiplied by this.
     */
    private static final float TAB_SCALE = 0.5F;
    /** How much further the open habitat's bookmark sticks out. */
    private static final int TAB_OPEN_EXTRA = 8;
    /** How far a bookmark tucks into the book (over the cover and page edges). */
    private static final int TAB_TUCK = COVER_PAD + EDGE_W;
    /** Space between bookmarks, in screen (GUI) pixels. */
    private static final int TAB_GAP = 3;
    private static final int TAB_TOP = 14;

    // Fish grid
    private static final int COLS = 5;
    private static final int VISIBLE_ROWS = 5;
    private static final int GRID_W = PAGE_W - 14;
    private static final int CELL_H = 24;
    private static final int GAP = 3;
    private static final int SCROLLBAR_W = 4;

    // Colours
    private static final int COVER = 0xFF6B4423;
    private static final int COVER_EDGE = 0xFF2B1A0C;
    private static final int PAGE = 0xFFF2E7C6;
    private static final int PAGE_GUTTER = 0xFFDCCB9E;
    private static final int EDGE_LIGHT = 0xFFEFE2BD;
    private static final int EDGE_DARK = 0xFFCDBD92;
    private static final int EDGE_OUTLINE = 0xFFA8976B;
    private static final int PANEL = 0xFFE6D8AD;
    private static final int PANEL_EDGE = 0xFFB9A57A;
    private static final int INK = 0x3A2A14;
    private static final int INK_SOFT = 0x5A4528;
    private static final int INK_LABEL = 0x7A6440;
    private static final int SELECTED = 0xFF3A2A14;
    private static final int HOVER = 0xFF8A7550;
    /** A server record box when you hold the record. */
    private static final int RECORD_PANEL = 0xFFF3E3A6;
    private static final int RECORD_EDGE = 0xFFC9A23A;
    private static final int CROWN_GOLD = 0xFFF5C542;
    private static final int CROWN_DARK = 0xFFA87A12;
    private static final int CROWN_GEM = 0xFFC0392B;
    private static final int CROWN_SAPPHIRE = 0xFF2F6F99;
    private static final int CROWN_PEARL = 0xFFFFF4C2;
    /** Shadow colour for fish not caught yet (35% black over the panel colour). */
    private static final float[] SILHOUETTE = { 0x95 / 255.0F, 0x8C / 255.0F, 0x70 / 255.0F, 1.0F };

    private final Map<FishiesFood, EntitySwimmingFish> models = new EnumMap<FishiesFood, EntitySwimmingFish>(
        FishiesFood.class);
    private LogHabitat habitat = LogHabitat.values()[0];
    /** The right page's picture: showing the shiny side (for the species in shinyFood), and where it is. */
    private boolean showShiny;
    private FishiesFood shinyFood;
    private int picX0, picY0, picX1, picY1;
    /** Tooltip for the picture this frame, if the mouse is over it. */
    private String pictureHint;
    /** Scroll offset (pixels) of the right page's boxes, which species it's for, and the scrolling area. */
    private int detailScroll;
    private int detailMaxScroll;
    private FishiesFood scrolledFood;
    private int scrollX0, scrollX1, scrollY0, scrollY1;
    private static final int SCROLL_STEP = 12;
    /** The bait item under the mouse on the detail page this frame (its tooltip is drawn last). */
    private ItemStack hoveredBait;
    /** How long each bait shows in the detail page's bait slot (ms). */
    private static final long BAIT_CYCLE_MS = 1000L;
    /** The bait slot's cycle: which fish, which item is showing, and since when. */
    private FishiesFood baitFood;
    private int baitIndex;
    private long baitShownAt;
    /** Shift is down (from key events; see handleKeyboardInput). */
    private boolean shiftHeld;
    private FishiesFood selected;
    private int scrollRow;
    /** Left edge of the book (the bookmarks stick out to the left of it). */
    private int left;
    private int top;
    private int ticks;
    /** Bookmark text width: fits the longest single word of any habitat name, so words never split. */
    private int tabTextW;
    private int tabW;
    private int tabWOpen;

    public GuiFishingLog() {
        // Start on the first fish caught in the first habitat, else its first fish.
        for (FishiesFood food : this.habitat.fish) {
            if (ClientFishingLog.LOG.get(food) != null) {
                this.selected = food;
                break;
            }
        }
        if (this.selected == null) {
            this.selected = this.habitat.fish.get(0);
        }
    }

    @Override
    public void initGui() {
        measureBookmarks();
        int outside = (int) Math.ceil(this.tabWOpen * TAB_SCALE) - TAB_TUCK;
        this.left = (this.width - (outside + BOOK_W)) / 2 + outside;
        this.top = (this.height - BOOK_H) / 2;
        if (this.models.isEmpty()) {
            for (FishiesFood food : FishiesFood.values()) {
                if (food.catchable) {
                    EntitySwimmingFish fish = createModel(food, this.mc.theWorld);
                    if (fish != null) {
                        this.models.put(food, fish);
                    }
                }
            }
        }
    }

    /**
     * Sizes the bookmarks to their names: wide enough for the longest word in any habitat name (and for the caught
     * count), so a long word like "Temperate" is never split across lines. Names wrap only between words.
     */
    private void measureBookmarks() {
        int widest = this.fontRendererObj.getStringWidth("00 / 00");
        for (LogHabitat h : LogHabitat.values()) {
            for (String word : habitatName(h).split(" ")) {
                widest = Math.max(widest, this.fontRendererObj.getStringWidth(word));
            }
        }
        this.tabTextW = widest;
        this.tabW = widest + TAB_PAD * 2 + (int) (TAB_TUCK / TAB_SCALE);
        this.tabWOpen = this.tabW + TAB_OPEN_EXTRA;
    }

    /** A fish for drawing only: never spawned, just animated by the log. */
    private static EntitySwimmingFish createModel(FishiesFood food, World world) {
        try {
            return (EntitySwimmingFish) food.species.entityClass.getConstructor(World.class)
                .newInstance(world);
        } catch (Exception e) {
            Fishies.LOG.warn("Fishing Log: couldn't create a " + food.name + " to draw", e);
            return null;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    /** Fish swim in place, slowly turning a little toward and away from you. */
    @Override
    public void updateScreen() {
        ++this.ticks;
        int i = 0;
        for (EntitySwimmingFish fish : this.models.values()) {
            float yaw = 90.0F + 25.0F * (float) Math.sin(this.ticks * 0.04D + i * 0.9D);
            fish.tickLogDisplay(yaw);
            ++i;
        }
    }

    /**
     * Shift held or not, from the key events themselves: polling the keyboard alone can miss Shift on some setups
     * (keyboard layouts, overlays, and mods that grab the key), so the bait pause follows the events too.
     */
    @Override
    public void handleKeyboardInput() {
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_LSHIFT || key == Keyboard.KEY_RSHIFT) {
            this.shiftHeld = Keyboard.getEventKeyState();
        }
        super.handleKeyboardInput();
    }

    private boolean shiftPaused() {
        return this.shiftHeld || isShiftKeyDown();
    }

    /** The log key (F by default) also closes it. */
    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == ClientProxy.logKey.getKeyCode()) {
            this.mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (button != 0) {
            return;
        }
        if (mouseX >= this.picX0 && mouseX < this.picX1
            && mouseY >= this.picY0
            && mouseY < this.picY1
            && ClientFishingLog.LOG.get(this.selected) != null) {
            this.showShiny = !this.showShiny;
            playClick();
            return;
        }
        LogHabitat tab = tabAt(mouseX, mouseY);
        if (tab != null) {
            if (tab != this.habitat) {
                this.habitat = tab;
                this.scrollRow = 0;
                // An empty habitat keeps showing the fish that was open.
                if (!tab.fish.isEmpty() && !tab.fish.contains(this.selected)) {
                    this.selected = tab.fish.get(0);
                }
                playClick();
            }
            return;
        }
        FishiesFood clicked = cellAt(mouseX, mouseY);
        if (clicked != null) {
            this.selected = clicked;
            playClick();
        }
    }

    /** Mouse wheel: over the right page's boxes it scrolls them; anywhere else it scrolls the fish grid. */
    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int mx = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int my = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        if (this.detailMaxScroll > 0 && mx >= this.scrollX0
            && mx < this.scrollX1
            && my >= this.scrollY0
            && my < this.scrollY1) {
            this.detailScroll = Math
                .max(0, Math.min(this.detailMaxScroll, this.detailScroll + (wheel > 0 ? -SCROLL_STEP : SCROLL_STEP)));
            return;
        }
        this.scrollRow = Math.max(0, Math.min(maxScroll(), this.scrollRow + (wheel > 0 ? -1 : 1)));
    }

    private void playClick() {
        this.mc.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        // Cover
        drawRect(this.left - 1, this.top - 1, this.left + BOOK_W + 1, this.top + BOOK_H + 1, COVER_EDGE);
        drawRect(this.left, this.top, this.left + BOOK_W, this.top + BOOK_H, COVER);

        // Page edges, pages and spine
        int py = this.top + COVER_PAD;
        int leftEdgeX = this.left + COVER_PAD;
        int lx = leftEdgeX + EDGE_W;
        int spineX = lx + PAGE_W;
        int rx = spineX + SPINE_W;
        int rightEdgeX = rx + PAGE_W;
        drawPageEdges(leftEdgeX, py + 2, py + PAGE_H - 2, true);
        drawPageEdges(rightEdgeX, py + 2, py + PAGE_H - 2, false);
        drawPage(lx, py, true);
        drawPage(rx, py, false);
        drawRect(spineX, py, spineX + SPINE_W, py + PAGE_H, HOVER);

        drawHabitatPage(lx, py, mouseX, mouseY, partialTicks);
        this.hoveredBait = null;
        drawDetailPage(rx, py, mouseX, mouseY, partialTicks);

        // Bookmarks last, so they sit over the cover and page edges
        drawBookmarks(mouseX, mouseY);

        super.drawScreen(mouseX, mouseY, partialTicks);

        // The hovered bait's item tooltip, over everything
        if (this.hoveredBait != null) {
            this.renderToolTip(this.hoveredBait, mouseX, mouseY);
        } else if (this.pictureHint != null) {
            this.func_146283_a(Arrays.asList(this.pictureHint), mouseX, mouseY);
        }
    }

    /** The stack of page edges along the book's outer side. */
    private void drawPageEdges(int x, int y0, int y1, boolean leftSide) {
        drawRect(x, y0, x + EDGE_W, y1, EDGE_OUTLINE);
        int inner0 = leftSide ? x + 1 : x;
        int inner1 = leftSide ? x + EDGE_W : x + EDGE_W - 1;
        for (int ex = inner0; ex < inner1; ++ex) {
            drawRect(ex, y0 + 1, ex + 1, y1 - 1, (ex - inner0) % 2 == 0 ? EDGE_LIGHT : EDGE_DARK);
        }
    }

    /** A page, shading darker toward the spine where it curves in. */
    private void drawPage(int x, int y, boolean leftPage) {
        drawRect(x, y, x + PAGE_W, y + PAGE_H, PAGE);
        int strips = 5;
        for (int i = 0; i < strips; ++i) {
            int colour = blend(PAGE, PAGE_GUTTER, (i + 1) / (float) strips);
            int sx = leftPage ? x + PAGE_W - (strips - i) * 2 : x + (strips - i - 1) * 2;
            drawRect(sx, y, sx + 2, y + PAGE_H, colour);
        }
    }

    private void drawBookmarks(int mouseX, int mouseY) {
        LogHabitat hovered = tabAt(mouseX, mouseY);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.left, this.top + TAB_TOP, 0.0F);
        GL11.glScalef(TAB_SCALE, TAB_SCALE, 1.0F);
        for (LogHabitat h : LogHabitat.values()) {
            int[] r = tabRect(h);
            int colour = 0xFF000000 | h.color;
            if (h == hovered && h != this.habitat) {
                colour = blend(colour, 0xFFFFFFFF, 0.15F);
            }
            drawRect(r[0] - 2, r[1] - 2, r[2], r[3] + 2, COVER_EDGE);
            drawRect(r[0], r[1], r[2], r[3], colour);
            drawRect(r[0], r[3] - 2, r[2], r[3], blend(colour, 0xFF000000, 0.25F));
            int textY = r[1] + 3;
            for (String line : tabLines(h)) {
                this.fontRendererObj.drawString(line, r[0] + TAB_PAD, textY, 0xFFFFFF);
                textY += 9;
            }
            this.fontRendererObj.drawString(habitatProgress(h), r[0] + TAB_PAD, textY, 0xF4ECD6);
        }
        GL11.glPopMatrix();
    }

    private void drawHabitatPage(int x, int y, int mouseX, int mouseY, float partialTicks) {
        LogHabitat h = this.habitat;
        this.fontRendererObj.drawString(habitatName(h), x + 7, y + 7, INK);
        String progress = habitatProgress(h);
        this.fontRendererObj
            .drawString(progress, x + PAGE_W - 7 - this.fontRendererObj.getStringWidth(progress), y + 7, INK_SOFT);

        // Progress bar in the habitat's colour
        int barX = x + 7;
        int barY = y + 18;
        drawRect(barX, barY, barX + GRID_W, barY + 6, HOVER);
        drawRect(barX + 1, barY + 1, barX + GRID_W - 1, barY + 5, 0xFFD9C99C);
        int fill = (GRID_W - 2) * caughtIn(h) / Math.max(1, h.fish.size());
        drawRect(barX + 1, barY + 1, barX + 1 + fill, barY + 5, 0xFF000000 | h.color);

        // Nothing found here yet: a note instead of the grid.
        if (h.fish.isEmpty()) {
            int textY = gridTop() + 20;
            for (String line : this.fontRendererObj.listFormattedStringToWidth(
                StatCollector.translateToLocal("gui.fishies.log.habitat.empty"),
                GRID_W - 10)) {
                this.fontRendererObj
                    .drawString(line, x + (PAGE_W - this.fontRendererObj.getStringWidth(line)) / 2, textY, INK_SOFT);
                textY += 10;
            }
            drawHint(x, y);
            return;
        }

        // Fish grid (5 rows visible)
        FishiesFood hovered = cellAt(mouseX, mouseY);
        boolean showRecords = ClientServerRecords.shown();
        for (int i = 0; i < h.fish.size(); ++i) {
            int[] r = cellRect(i);
            if (r == null) {
                continue;
            }
            FishiesFood food = h.fish.get(i);
            int edge = food == this.selected ? SELECTED : food == hovered ? HOVER : PANEL_EDGE;
            drawRect(r[0], r[1], r[2], r[3], edge);
            drawRect(r[0] + 1, r[1] + 1, r[2] - 1, r[3] - 1, PANEL);
            drawFish(
                food,
                (r[0] + r[2]) / 2.0F,
                (r[1] + r[3]) / 2.0F,
                r[2] - r[0] - 2,
                r[3] - r[1] - 4,
                partialTicks,
                LOOK_AUTO);
            if (showRecords && ClientServerRecords.isMine(food)) {
                drawCrown(r[2] - CROWN_W - 2, r[1] + 2);
            }
            FishingLog.Entry e = ClientFishingLog.LOG.get(food);
            if (e != null && e.shinies > 0) {
                drawStar(r[0] + 2, r[1] + 2);
            }
        }

        // Scrollbar, only when there are more than 5 rows
        if (maxScroll() > 0) {
            int sx = gridLeft() + GRID_W - SCROLLBAR_W;
            int sy = gridTop();
            int sh = gridHeight();
            drawRect(sx, sy, sx + SCROLLBAR_W, sy + sh, HOVER);
            drawRect(sx + 1, sy + 1, sx + SCROLLBAR_W - 1, sy + sh - 1, 0xFFD9C99C);
            int rows = totalRows();
            int thumbH = Math.max(8, (sh - 2) * VISIBLE_ROWS / rows);
            int thumbY = sy + 1 + (sh - 2 - thumbH) * this.scrollRow / maxScroll();
            drawRect(sx + 1, thumbY, sx + SCROLLBAR_W - 1, thumbY + thumbH, HOVER);
        }

        drawHint(x, y);
    }

    /** The "pull a bookmark" hint at the bottom of the left page. */
    private void drawHint(int x, int y) {
        this.fontRendererObj.drawSplitString(
            StatCollector.translateToLocal("gui.fishies.log.hint"),
            x + 7,
            y + PAGE_H - 24,
            GRID_W,
            0x6B5634);
    }

    private void drawDetailPage(int x, int y, int mouseX, int mouseY, float partialTicks) {
        FishiesFood food = this.selected;
        FishingLog.Entry entry = ClientFishingLog.LOG.get(food);
        boolean caught = entry != null;

        // Picture
        int boxX = x + 8;
        int boxY = y + 8;
        int boxW = 62;
        int boxH = 44;
        // Click a caught fish's picture to flip to its shiny side: the shiny if you've caught one, else a grey outline.
        if (food != this.shinyFood) {
            this.shinyFood = food;
            this.showShiny = false;
        }
        boolean hasShiny = caught && entry.shinies > 0;
        boolean flipped = caught && this.showShiny;
        this.picX0 = boxX;
        this.picY0 = boxY;
        this.picX1 = boxX + boxW;
        this.picY1 = boxY + boxH;
        drawRect(boxX, boxY, boxX + boxW, boxY + boxH, hasShiny ? RECORD_EDGE : PANEL_EDGE);
        drawRect(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + boxH - 1, flipped && hasShiny ? RECORD_PANEL : PANEL);
        int look = !flipped ? LOOK_AUTO : hasShiny ? LOOK_SHINY : LOOK_OUTLINE;
        drawFish(food, boxX + boxW / 2.0F, boxY + boxH / 2.0F, boxW - 4, boxH - 6, partialTicks, look);
        if (look == LOOK_SHINY) {
            drawSparkles(boxX, boxY, boxW, boxH);
        }
        this.pictureHint = null;
        if (caught && mouseX >= boxX && mouseX < boxX + boxW && mouseY >= boxY && mouseY < boxY + boxH) {
            this.pictureHint = StatCollector.translateToLocal(
                !flipped ? "gui.fishies.log.shiny.show"
                    : hasShiny ? "gui.fishies.log.shiny.back" : "gui.fishies.log.shiny.none");
        }

        // Name, beside the picture
        String name = caught ? ClientFishingLog.speciesName(food) : "???";
        this.fontRendererObj.drawSplitString(name, boxX + boxW + 6, boxY + 2, PAGE_W - boxW - 22, INK);

        // Where it lives and how it bites
        int textY = boxY + boxH + 6;
        String where = StatCollector.translateToLocal("gui.fishies.log." + food.name + ".where");
        this.fontRendererObj.drawSplitString(where, x + 8, textY, PAGE_W - 16, INK_SOFT);
        textY += this.fontRendererObj.listFormattedStringToWidth(where, PAGE_W - 16)
            .size() * 9 + 3;
        for (int dx = x + 8; dx < x + PAGE_W - 8; dx += 4) {
            drawRect(dx, textY, dx + 2, textY + 1, PANEL_EDGE);
        }
        textY += 4;
        String habit = StatCollector.translateToLocal("gui.fishies.log." + food.name + ".habit");
        this.fontRendererObj.drawSplitString(habit, x + 8, textY, PAGE_W - 16, 0x4A3820);
        textY += this.fontRendererObj.listFormattedStringToWidth(habit, PAGE_W - 16)
            .size() * 9 + 4;

        // Total caught, along the bottom
        int totalY = y + PAGE_H - 13;
        this.fontRendererObj.drawString(StatCollector.translateToLocal("gui.fishies.log.caught"), x + 8, totalY, INK);
        String count = "x" + (caught ? entry.count : 0);
        this.fontRendererObj
            .drawString(count, x + PAGE_W - 8 - this.fontRendererObj.getStringWidth(count), totalY, INK);

        // Between the habit and the total: a scrolling list of boxes. Personal Best (or a rumour, before the first
        // catch), then Server Biggest and Server Smallest (on a server or LAN only).
        boolean records = ClientServerRecords.shown();
        int viewTop = textY;
        int viewBottom = totalY - 4;
        int viewH = Math.max(0, viewBottom - viewTop);
        // Box heights depend on the width, which loses 5 pixels to the scrollbar when there is one.
        int panelW = PAGE_W - 16;
        int contentH = contentHeight(food, records, panelW);
        if (contentH > viewH) {
            panelW -= 5;
            contentH = contentHeight(food, records, panelW);
        }
        int maxScroll = Math.max(0, contentH - viewH);
        if (food != this.scrolledFood) {
            this.scrolledFood = food;
            this.detailScroll = 0;
        }
        this.detailScroll = Math.max(0, Math.min(maxScroll, this.detailScroll));
        this.scrollX0 = x;
        this.scrollX1 = x + PAGE_W;
        this.scrollY0 = viewTop;
        this.scrollY1 = viewBottom;
        this.detailMaxScroll = maxScroll;

        int panelX = x + 8;
        clipTo(x, viewTop, x + PAGE_W, viewBottom);
        int py = viewTop - this.detailScroll;
        if (caught) {
            drawPersonalBest(entry, panelX, py, panelW);
        } else {
            drawRumour(food, panelX, py, panelW);
        }
        py += 53;
        if (records) {
            py += drawServerRecord(ServerRecords.Kind.BIGGEST, food, panelX, py, panelW) + 3;
            drawServerRecord(ServerRecords.Kind.SMALLEST, food, panelX, py, panelW);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // Scrollbar, in the book's colours, when the boxes don't all fit
        if (maxScroll > 0) {
            int barX = x + PAGE_W - 11;
            drawRect(barX, viewTop, barX + 3, viewBottom, PANEL);
            int thumbH = Math.max(8, viewH * viewH / contentH);
            int thumbY = viewTop + (viewH - thumbH) * this.detailScroll / maxScroll;
            drawRect(barX, thumbY, barX + 3, thumbY + thumbH, PANEL_EDGE);
        }

        // The baits it takes, as items along the bottom of the picture row (hover for the name), only once it has
        // been caught: until then the rumour is the only hint. Drawn last, as item drawing changes the GL state the
        // text relies on.
        if (ClientFishingLog.LOG.get(food) != null) {
            drawBaits(food, boxX + boxW + 6, boxY + boxH - 16, mouseX, mouseY);
        }
    }

    /**
     * The baits this fish takes, in one item slot that cycles through every bait item it likes (each bait's items in
     * turn: crawfish, then signal crayfish, and so on), one a second; holding Shift pauses it. Remembers it when
     * hovered, for its tooltip.
     */
    private void drawBaits(FishiesFood food, int x, int y, int mouseX, int mouseY) {
        List<ItemStack> items = new ArrayList<ItemStack>();
        for (Bait bait : Bait.forFish(food)) {
            items.addAll(bait.getIcons());
        }
        if (items.isEmpty()) {
            return;
        }
        // Holding Shift stops the cycle on the bait showing now.
        long now = Minecraft.getSystemTime();
        if (food != this.baitFood) {
            this.baitFood = food;
            this.baitIndex = 0;
            this.baitShownAt = now;
        } else if (!shiftPaused() && now - this.baitShownAt >= BAIT_CYCLE_MS) {
            this.baitIndex = (this.baitIndex + 1) % items.size();
            this.baitShownAt = now;
        }
        ItemStack stack = items.get(this.baitIndex % items.size());

        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
            this.hoveredBait = stack;
        }
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        // Put back what the item drawing changed (text and boxes drawn after this need blending and alpha test).
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Personal Best: length, weight and the date of the heaviest one caught. 50 pixels tall. */
    private void drawPersonalBest(FishingLog.Entry entry, int panelX, int bestY, int panelW) {
        drawRect(panelX, bestY, panelX + panelW, bestY + 50, PANEL_EDGE);
        drawRect(panelX + 1, bestY + 1, panelX + panelW - 1, bestY + 49, PANEL);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.best"), panelX + 5, bestY + 4, INK_LABEL);
        int col2 = panelX + panelW / 2 + 2;
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.length"), panelX + 5, bestY + 15, INK_LABEL);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.weight"), col2, bestY + 15, INK_LABEL);
        this.fontRendererObj.drawString(ClientFishingLog.formatLength(entry.bestLength), panelX + 5, bestY + 25, INK);
        this.fontRendererObj.drawString(ClientFishingLog.formatWeight(entry.bestWeight), col2, bestY + 25, INK);
        this.fontRendererObj.drawString(ClientFishingLog.formatDate(entry.bestDate), panelX + 5, bestY + 38, INK_SOFT);
    }

    /** Not caught yet: a rumour (a hint at its bait) where the personal best goes. 50 pixels tall. */
    private void drawRumour(FishiesFood food, int panelX, int y, int panelW) {
        drawRect(panelX, y, panelX + panelW, y + 50, RECORD_EDGE);
        drawRect(panelX + 1, y + 1, panelX + panelW - 1, y + 49, RECORD_PANEL);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.rumour"), panelX + 5, y + 4, INK_LABEL);
        this.fontRendererObj.drawSplitString(
            "\u00a7o" + StatCollector.translateToLocal("gui.fishies.log." + food.name + ".rumour"),
            panelX + 5,
            y + 15,
            panelW - 10,
            0x6B4A12);
    }

    /** Only draw inside this GUI rectangle (until GL_SCISSOR_TEST is turned off). */
    private void clipTo(int x0, int y0, int x1, int y1) {
        ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int f = res.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x0 * f, this.mc.displayHeight - y1 * f, (x1 - x0) * f, Math.max(0, y1 - y0) * f);
    }

    /** Total height of the right page's scrolling boxes at this width. */
    private int contentHeight(FishiesFood food, boolean records, int w) {
        int h = 50;
        if (records) {
            h += 3 + serverRecordHeight(ServerRecords.Kind.BIGGEST, food, w)
                + 3
                + serverRecordHeight(ServerRecords.Kind.SMALLEST, food, w);
        }
        return h;
    }

    /**
     * Height of a server record box: 36 normally; taller when "nobody yet" wraps to more lines, or when the holder's
     * name (and crown) doesn't fit beside the weight and goes on a line of its own.
     */
    private int serverRecordHeight(ServerRecords.Kind kind, FishiesFood food, int w) {
        ServerRecords.Record record = ClientServerRecords.get(kind, food);
        if (record == null) {
            int lines = this.fontRendererObj
                .listFormattedStringToWidth(StatCollector.translateToLocal("gui.fishies.log.norecord"), w - 10)
                .size();
            return 15 + lines * 9 + 3;
        }
        return nameFitsBeside(kind, food, record, w) ? 36 : 47;
    }

    /** True if the holder's name (and crown) fits on the weight's line without being cut. */
    private boolean nameFitsBeside(ServerRecords.Kind kind, FishiesFood food, ServerRecords.Record record, int w) {
        int crownW = ClientServerRecords.isMine(kind, food) ? CROWN_W + 2 : 0;
        int used = this.fontRendererObj.getStringWidth(ClientFishingLog.formatWeight(record.weight)) + 6
            + crownW
            + this.fontRendererObj.getStringWidth(record.name);
        return used <= w - 10;
    }

    /**
     * One of the server's records for this species (the heaviest or the lightest catch): its weight, who caught it
     * (with a crown if it's you, and the box turns gold), and its length and date. Everything stays inside the box: it
     * grows to fit (see {@link #serverRecordHeight}). Returns its height.
     */
    private int drawServerRecord(ServerRecords.Kind kind, FishiesFood food, int x, int y, int w) {
        ServerRecords.Record record = ClientServerRecords.get(kind, food);
        boolean mine = ClientServerRecords.isMine(kind, food);
        int h = serverRecordHeight(kind, food, w);
        drawRect(x, y, x + w, y + h, mine ? RECORD_EDGE : PANEL_EDGE);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, mine ? RECORD_PANEL : PANEL);
        String label = StatCollector.translateToLocal(
            kind == ServerRecords.Kind.SMALLEST ? "gui.fishies.log.server.smallest" : "gui.fishies.log.server.biggest");
        this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(label, w - 10), x + 5, y + 4, INK_LABEL);
        if (record == null) {
            this.fontRendererObj.drawSplitString(
                StatCollector.translateToLocal("gui.fishies.log.norecord"),
                x + 5,
                y + 15,
                w - 10,
                INK_SOFT);
            return h;
        }
        String weight = ClientFishingLog.formatWeight(record.weight);
        this.fontRendererObj.drawString(weight, x + 5, y + 15, INK);

        // Holder: beside the weight (right-aligned) if it fits, else on its own line below; cut only if even that
        // line is too short for it.
        int crownW = mine ? CROWN_W + 2 : 0;
        int nameY = y + 15;
        int detailsY = y + 26;
        if (!nameFitsBeside(kind, food, record, w)) {
            nameY = y + 26;
            detailsY = y + 37;
        }
        String name = this.fontRendererObj.trimStringToWidth(record.name, Math.max(0, w - 10 - crownW));
        int nameX = x + w - 5 - this.fontRendererObj.getStringWidth(name);
        this.fontRendererObj.drawString(name, nameX, nameY, INK);
        if (mine) {
            drawCrown(nameX - crownW, nameY);
        }

        String details = ClientFishingLog.formatLength(record.length) + " \u00b7 "
            + ClientFishingLog.formatDate(record.date);
        this.fontRendererObj
            .drawString(this.fontRendererObj.trimStringToWidth(details, w - 10), x + 5, detailsY, INK_SOFT);
        return h;
    }

    /** A little gold star (5x5): you've caught a shiny of this fish. */
    private void drawStar(int x, int y) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 300.0F);
        drawRect(x + 2, y, x + 3, y + 5, CROWN_GOLD);
        drawRect(x, y + 2, x + 5, y + 3, CROWN_GOLD);
        drawRect(x + 1, y + 1, x + 4, y + 4, CROWN_GOLD);
        drawRect(x + 2, y + 2, x + 3, y + 3, CROWN_PEARL);
        GL11.glPopMatrix();
    }

    /** Twinkling sparkles around a shiny in the picture: small plus shapes fading in and out in turn. */
    private void drawSparkles(int x, int y, int w, int h) {
        int[][] spots = { { 6, 6 }, { w - 10, 10 }, { w / 2, h - 9 }, { 12, h - 14 } };
        long t = Minecraft.getSystemTime();
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 300.0F);
        for (int i = 0; i < spots.length; ++i) {
            double phase = ((t + i * 400L) % 1600L) / 1600.0D;
            int alpha = (int) (255 * Math.max(0.0D, Math.sin(phase * Math.PI)));
            if (alpha < 16) {
                continue;
            }
            int colour = (alpha << 24) | 0xFFFBE0;
            int sx = x + spots[i][0];
            int sy = y + spots[i][1];
            drawRect(sx + 1, sy, sx + 2, sy + 3, colour);
            drawRect(sx, sy + 1, sx + 3, sy + 2, colour);
        }
        GL11.glPopMatrix();
    }

    /** The Royal crown's pixels, top row first: W pearl, G gold, B sapphire, R ruby, D dark gold rim. 9x6. */
    private static final String[] CROWN = { "W.W.W.W.W", "G.G.G.G.G", "GGGGGGGGG", "GBGGRGGBG", "GGGGGGGGG",
        "DDDDDDDDD" };
    private static final int CROWN_W = 9;

    /** The little pixel-art Royal crown, top-left at x, y. Drawn in front of the fish models. */
    private void drawCrown(int x, int y) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 300.0F);
        for (int row = 0; row < CROWN.length; ++row) {
            for (int col = 0; col < CROWN_W; ++col) {
                int colour;
                switch (CROWN[row].charAt(col)) {
                    case 'W':
                        colour = CROWN_PEARL;
                        break;
                    case 'G':
                        colour = CROWN_GOLD;
                        break;
                    case 'B':
                        colour = CROWN_SAPPHIRE;
                        break;
                    case 'R':
                        colour = CROWN_GEM;
                        break;
                    case 'D':
                        colour = CROWN_DARK;
                        break;
                    default:
                        continue;
                }
                drawRect(x + col, y + row, x + col + 1, y + row + 1, colour);
            }
        }
        GL11.glPopMatrix();
    }

    // ---------------------------------------------------------------- layout

    private int gridLeft() {
        return this.left + COVER_PAD + EDGE_W + 7;
    }

    private int gridTop() {
        return this.top + COVER_PAD + 30;
    }

    private int gridHeight() {
        return VISIBLE_ROWS * CELL_H + (VISIBLE_ROWS - 1) * GAP;
    }

    private int totalRows() {
        return (this.habitat.fish.size() + COLS - 1) / COLS;
    }

    private int maxScroll() {
        return Math.max(0, totalRows() - VISIBLE_ROWS);
    }

    /** Screen rectangle {x0, y0, x1, y1} of grid cell i, or null if scrolled out of view. */
    private int[] cellRect(int i) {
        int row = i / COLS - this.scrollRow;
        if (row < 0 || row >= VISIBLE_ROWS) {
            return null;
        }
        int width = GRID_W - (maxScroll() > 0 ? SCROLLBAR_W + GAP : 0);
        int cellW = (width - (COLS - 1) * GAP) / COLS;
        int x = gridLeft() + (i % COLS) * (cellW + GAP);
        int y = gridTop() + row * (CELL_H + GAP);
        return new int[] { x, y, x + cellW, y + CELL_H };
    }

    private FishiesFood cellAt(int mouseX, int mouseY) {
        for (int i = 0; i < this.habitat.fish.size(); ++i) {
            int[] r = cellRect(i);
            if (r != null && mouseX >= r[0] && mouseX < r[2] && mouseY >= r[1] && mouseY < r[3]) {
                return this.habitat.fish.get(i);
            }
        }
        return null;
    }

    /** A bookmark's name, split to fit (e.g. "Temperate" / "Lakes"). */
    private List<String> tabLines(LogHabitat h) {
        return this.fontRendererObj.listFormattedStringToWidth(habitatName(h), this.tabTextW);
    }

    /**
     * A bookmark's rectangle {x0, y0, x1, y1} in full-size bookmark units, measured from the book's top-left corner
     * (plus TAB_TOP); multiply by TAB_SCALE for screen pixels. Its right end tucks into the book.
     */
    private int[] tabRect(LogHabitat h) {
        int y = 0;
        for (LogHabitat other : LogHabitat.values()) {
            int height = (tabLines(other).size() + 1) * 9 + 5;
            if (other == h) {
                int right = (int) (TAB_TUCK / TAB_SCALE);
                int width = h == this.habitat ? this.tabWOpen : this.tabW;
                return new int[] { right - width, y, right, y + height };
            }
            y += height + (int) (TAB_GAP / TAB_SCALE);
        }
        return new int[] { 0, 0, 0, 0 };
    }

    private LogHabitat tabAt(int mouseX, int mouseY) {
        float x = (mouseX - this.left) / TAB_SCALE;
        float y = (mouseY - this.top - TAB_TOP) / TAB_SCALE;
        for (LogHabitat h : LogHabitat.values()) {
            int[] r = tabRect(h);
            if (x >= r[0] && x < r[2] && y >= r[1] && y < r[3]) {
                return h;
            }
        }
        return null;
    }

    private static String habitatName(LogHabitat h) {
        return StatCollector.translateToLocal("gui.fishies.log.habitat." + h.key);
    }

    private static int caughtIn(LogHabitat h) {
        int caught = 0;
        for (FishiesFood food : h.fish) {
            if (ClientFishingLog.LOG.get(food) != null) {
                ++caught;
            }
        }
        return caught;
    }

    private static String habitatProgress(LogHabitat h) {
        return caughtIn(h) + " / " + h.fish.size();
    }

    /** Mixes two ARGB colours (t = 0: a, t = 1: b). */
    private static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    // ---------------------------------------------------------------- live fish models

    /** How drawFish shows a fish: as caught (a silhouette if not), as its shiny, or as a grey outline. */
    private static final int LOOK_AUTO = 0, LOOK_SHINY = 1, LOOK_OUTLINE = 2;

    /**
     * Draws a fish's real model, swimming, fitted into a box centred on (cx, cy). Fish not caught yet (or the shiny
     * side of one whose shiny you haven't caught) are drawn as a flat shadow: fog in the shadow colour covers the whole
     * model, keeping its exact outline.
     */

    private void drawFish(FishiesFood food, float cx, float cy, float boxW, float boxH, float partialTicks, int look) {
        EntitySwimmingFish fish = this.models.get(food);
        if (fish == null) {
            return;
        }
        LogModelFit fit = LogModelFit.of(food);
        float scale = Math.min(boxW * 0.9F / fit.length, boxH * 0.75F / fit.height);
        boolean silhouette = look == LOOK_OUTLINE || look == LOOK_AUTO && ClientFishingLog.LOG.get(food) == null;
        fish.setShiny(look == LOOK_SHINY); // the display fish is the log's own, so this only changes the picture

        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, cy, 100.0F);
        GL11.glScalef(-scale, scale, scale);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F); // tip it toward you a little to show the back
        RenderHelper.enableStandardItemLighting();
        GL11.glTranslatef(-fit.centreAlong, -fit.centreHeight, 0.0F);

        if (silhouette) {
            FloatBuffer colour = BufferUtils.createFloatBuffer(4);
            colour.put(SILHOUETTE)
                .flip();
            GL11.glEnable(GL11.GL_FOG);
            GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
            GL11.glFogf(GL11.GL_FOG_START, 0.0F);
            GL11.glFogf(GL11.GL_FOG_END, 0.01F);
            GL11.glFog(GL11.GL_FOG_COLOR, colour);
        }

        RenderManager.instance.playerViewY = 180.0F;
        RenderManager.instance.renderEntityWithPosYaw(fish, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks);

        if (silhouette) {
            GL11.glDisable(GL11.GL_FOG);
        }
        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
