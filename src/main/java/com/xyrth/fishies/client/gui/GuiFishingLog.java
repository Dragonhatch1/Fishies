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
import net.minecraft.init.Items;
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
import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.client.log.ClientServerRecords;
import com.xyrth.fishies.client.tourney.ClientTourneys;
import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.fishing.Bait;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.FishingLog;
import com.xyrth.fishies.log.LogHabitat;
import com.xyrth.fishies.log.ServerRecords;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageTourneyAction;
import com.xyrth.fishies.tourney.Tourney;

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
    private LogHabitat habitat = LogHabitat.shown()
        .get(0);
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

    // Fishing Tourneys bookmark
    private static final int TOURNEY_TAB = 0xFFB8860B;
    private static final int GO = 0xFF4F7A2F, STOP = 0xFF8E2A20, PLAIN = 0xFF8A7550, MUTED = 0xFFB9A57A;
    /** The Fishing Tourneys bookmark is open (instead of a habitat). */
    private boolean tourneyTab;
    /** The tourney picked on the list (by id), or -1. */
    private int tourneyPick = -1;
    /** Asking "Leave this tourney?" over the pages. */
    private boolean confirmLeave;
    /** This frame's partial ticks, for the swimming models on the tourney pages. */
    private float partialTicksNow;
    /** Clickable areas drawn this frame on the tourney pages: {x0, y0, x1, y1, action, tourney id}. */
    private final List<int[]> tourneyHits = new ArrayList<int[]>();
    private static final int HIT_PICK = 0, HIT_JOIN = 1, HIT_LEAVE = 2, HIT_CLAIM = 3, HIT_STAY = 4, HIT_LEAVE_YES = 5,
        HIT_STOP = 6, HIT_STOP_BACK = 7, HIT_END_NOW = 8, HIT_CANCEL = 9;
    /** Hits from this index on belong to the question box drawn over the pages; while it's up, only those count. */
    private int overlayHits = -1;
    /** The Stop a Tourney window (/fishies tourney stop): the tourney pages only, no bookmarks, with Stop buttons. */
    private final boolean stopMode;
    /** Asking "Stop this tourney?" about this tourney id, or -1. */
    private int confirmStop = -1;
    /** The note at the top of the Stop list after stopping one, or null. */
    private String stopNote;
    /** First tourney shown on the list (mouse wheel over the left page). */
    private int listScroll;
    /** A prize under the mouse on the tourney pages this frame (its tooltip is drawn last). */
    private ItemStack hoveredPrize;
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
        this(false);
    }

    /** The Stop a Tourney window, for operators. */
    public static GuiFishingLog stopWindow() {
        return new GuiFishingLog(true);
    }

    private GuiFishingLog(boolean stopMode) {
        this.stopMode = stopMode;
        this.tourneyTab = stopMode;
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
        this.left = this.stopMode ? (this.width - BOOK_W) / 2 : (this.width - (outside + BOOK_W)) / 2 + outside;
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
        for (LogHabitat h : LogHabitat.shown()) {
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
        if (this.tourneyTab && clickTourney(mouseX, mouseY) || this.stopMode) {
            return;
        }
        if (inTourneyTab(mouseX, mouseY)) {
            if (!this.tourneyTab) {
                this.tourneyTab = true;
                this.confirmLeave = false;
                playClick();
            }
            return;
        }
        if (!this.tourneyTab && mouseX >= this.picX0
            && mouseX < this.picX1
            && mouseY >= this.picY0
            && mouseY < this.picY1
            && ClientFishingLog.LOG.get(this.selected) != null) {
            this.showShiny = !this.showShiny;
            playClick();
            return;
        }
        LogHabitat tab = tabAt(mouseX, mouseY);
        if (tab != null) {
            if (this.tourneyTab) {
                this.tourneyTab = false;
                this.habitat = tab;
                this.scrollRow = 0;
                if (!tab.fish.isEmpty() && !tab.fish.contains(this.selected)) {
                    this.selected = tab.fish.get(0);
                }
                playClick();
                return;
            }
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
        FishiesFood clicked = this.tourneyTab ? null : cellAt(mouseX, mouseY);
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
        if (this.tourneyTab) { // the tourney list scrolls; drawTourneyList keeps it in range
            int lx = this.left + COVER_PAD + EDGE_W;
            if (mx >= lx && mx < lx + PAGE_W && my >= this.top && my < this.top + BOOK_H) {
                this.listScroll = Math.max(0, this.listScroll + (wheel > 0 ? -1 : 1));
            }
            return;
        }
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

        this.hoveredBait = null;
        this.hoveredPrize = null;
        if (this.tourneyTab) {
            this.partialTicksNow = partialTicks;
            this.pictureHint = null;
            this.tourneyHits.clear();
            this.overlayHits = -1;
            drawTourneyPages(lx, rx, py, mouseX, mouseY);
        } else {
            drawHabitatPage(lx, py, mouseX, mouseY, partialTicks);
            drawDetailPage(rx, py, mouseX, mouseY, partialTicks);
        }

        // Bookmarks last, so they sit over the cover and page edges (the Stop window has none)
        if (!this.stopMode) {
            drawBookmarks(mouseX, mouseY);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        // The hovered bait's item tooltip, over everything
        if (this.hoveredPrize != null) {
            this.renderToolTip(this.hoveredPrize, mouseX, mouseY);
        } else if (this.hoveredBait != null) {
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
        for (LogHabitat h : LogHabitat.shown()) {
            int[] r = tabRect(h);
            int colour = 0xFF000000 | h.color;
            if (h == hovered && (h != this.habitat || this.tourneyTab)) {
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
        // Fishing Tourneys: pinned to the bottom of the strip, in gold
        int[] r = tourneyTabRect();
        int colour = TOURNEY_TAB;
        if (!this.tourneyTab && inTourneyTab(mouseX, mouseY)) {
            colour = blend(colour, 0xFFFFFFFF, 0.15F);
        }
        drawRect(r[0] - 2, r[1] - 2, r[2], r[3] + 2, COVER_EDGE);
        drawRect(r[0], r[1], r[2], r[3], colour);
        drawRect(r[0], r[3] - 2, r[2], r[3], blend(colour, 0xFF000000, 0.25F));
        int textY = r[1] + 3;
        for (String line : tourneyTabLines()) {
            this.fontRendererObj.drawString(line, r[0] + TAB_PAD, textY, 0xFFFFFF);
            textY += 9;
        }
        this.fontRendererObj.drawString(tourneyTabStatus(), r[0] + TAB_PAD, textY, 0xFFF4C2);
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

    /**
     * Text that fits is drawn as is. Text too long for the width slides left to show its end, waits, then jumps back:
     * 1.5 s pause at the start, 25 px a second, 1.5 s pause at the end.
     */
    private void marquee(String s, int x, int y, int width, int colour) {
        int over = this.fontRendererObj.getStringWidth(s) - width;
        if (over <= 0) {
            this.fontRendererObj.drawString(s, x, y, colour);
            return;
        }
        long pause = 1500L, slide = over * 40L; // 40 ms a pixel = 25 px/s
        long phase = Minecraft.getSystemTime() % (pause + slide + pause);
        int shift = phase < pause ? 0 : phase < pause + slide ? (int) ((phase - pause) / 40L) : over;
        clipTo(x, y - 1, x + width, y + 9);
        this.fontRendererObj.drawString(s, x - shift, y, colour);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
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
        for (LogHabitat other : LogHabitat.shown()) {
            int height = (tabLines(other).size() + 1) * 9 + 5;
            if (other == h) {
                int right = (int) (TAB_TUCK / TAB_SCALE);
                int width = h == this.habitat && !this.tourneyTab ? this.tabWOpen : this.tabW;
                return new int[] { right - width, y, right, y + height };
            }
            y += height + (int) (TAB_GAP / TAB_SCALE);
        }
        return new int[] { 0, 0, 0, 0 };
    }

    private LogHabitat tabAt(int mouseX, int mouseY) {
        float x = (mouseX - this.left) / TAB_SCALE;
        float y = (mouseY - this.top - TAB_TOP) / TAB_SCALE;
        for (LogHabitat h : LogHabitat.shown()) {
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

    // ---------------------------------------------------------------- Fishing Tourneys bookmark

    /** The Fishing Tourneys bookmark, in full-size bookmark units like tabRect: pinned to the bottom of the strip. */
    private int[] tourneyTabRect() {
        int height = (tourneyTabLines().size() + 1) * 9 + 5;
        int bottom = (int) ((BOOK_H - TAB_TOP - 6) / TAB_SCALE);
        int right = (int) (TAB_TUCK / TAB_SCALE);
        int width = this.tourneyTab ? this.tabWOpen : this.tabW;
        return new int[] { right - width, bottom - height, right, bottom };
    }

    private boolean inTourneyTab(int mouseX, int mouseY) {
        float x = (mouseX - this.left) / TAB_SCALE;
        float y = (mouseY - this.top - TAB_TOP) / TAB_SCALE;
        int[] r = tourneyTabRect();
        return x >= r[0] && x < r[2] && y >= r[1] && y < r[3];
    }

    private List<String> tourneyTabLines() {
        return this.fontRendererObj.listFormattedStringToWidth(tt("tab"), this.tabTextW);
    }

    /** The bookmark's last line: your time left, prizes to claim, or how many are running. */
    private String tourneyTabStatus() {
        ClientTourneys.View mine = ClientTourneys.mine();
        if (mine != null) {
            return ClientTourneys.shortLeft(mine.millisLeft());
        }
        if (!ClientTourneys.claimable()
            .isEmpty()) {
            return tt("tab.claim");
        }
        int n = ClientTourneys.running()
            .size();
        return n == 0 ? tt("tab.none") : String.format(tt("tab.running"), n);
    }

    private static String tt(String key) {
        return StatCollector.translateToLocal("gui.fishies.tourney." + key);
    }

    private void hit(int x0, int y0, int x1, int y1, int action, int id) {
        this.tourneyHits.add(new int[] { x0, y0, x1, y1, action, id });
    }

    /** Handles a click on the tourney pages. Returns true if it hit something. */
    private boolean clickTourney(int mouseX, int mouseY) {
        // Last drawn first: the Leave question sits over everything.
        int first = this.overlayHits >= 0 ? this.overlayHits : 0;
        for (int i = this.tourneyHits.size() - 1; i >= first; --i) {
            int[] h = this.tourneyHits.get(i);
            if (mouseX < h[0] || mouseX >= h[2] || mouseY < h[1] || mouseY >= h[3]) {
                continue;
            }
            switch (h[4]) {
                case HIT_PICK:
                    this.tourneyPick = h[5];
                    break;
                case HIT_JOIN:
                    FishiesNetwork.CHANNEL
                        .sendToServer(new MessageTourneyAction(MessageTourneyAction.JOIN, h[5], null));
                    break;
                case HIT_LEAVE:
                    this.confirmLeave = true;
                    break;
                case HIT_STAY:
                    this.confirmLeave = false;
                    break;
                case HIT_LEAVE_YES:
                    this.confirmLeave = false;
                    FishiesNetwork.CHANNEL.sendToServer(new MessageTourneyAction(MessageTourneyAction.LEAVE, 0, null));
                    break;
                case HIT_CLAIM:
                    FishiesNetwork.CHANNEL
                        .sendToServer(new MessageTourneyAction(MessageTourneyAction.CLAIM, h[5], null));
                    break;
                case HIT_STOP:
                    this.confirmStop = h[5];
                    break;
                case HIT_STOP_BACK:
                    this.confirmStop = -1;
                    break;
                case HIT_END_NOW:
                case HIT_CANCEL: {
                    boolean end = h[4] == HIT_END_NOW;
                    ClientTourneys.View t = runningById(h[5]);
                    this.confirmStop = -1;
                    this.stopNote = t == null ? null
                        : String.format(tt(end ? "stop.note.ended" : "stop.note.cancelled"), t.name);
                    FishiesNetwork.CHANNEL.sendToServer(
                        new MessageTourneyAction(
                            end ? MessageTourneyAction.END_NOW : MessageTourneyAction.CANCEL,
                            h[5],
                            null));
                    break;
                }
                default:
                    break;
            }
            playClick();
            return true;
        }
        // While asking a question, clicks elsewhere on the book do nothing.
        return (this.confirmLeave || this.confirmStop >= 0) && mouseX >= this.left
            && mouseX < this.left + BOOK_W
            && mouseY >= this.top
            && mouseY < this.top + BOOK_H;
    }

    private static ClientTourneys.View runningById(int id) {
        for (ClientTourneys.View t : ClientTourneys.running()) {
            if (t.id == id) {
                return t;
            }
        }
        return null;
    }

    private void drawTourneyPages(int lx, int rx, int py, int mouseX, int mouseY) {
        if (this.stopMode) {
            drawStopPages(lx, rx, py, mouseX, mouseY);
            return;
        }
        ClientTourneys.View mine = ClientTourneys.mine();
        if (mine != null) {
            drawJoinedPage(mine, lx, py, mouseX, mouseY);
            drawStandingsPage(mine, rx, py);
            if (this.confirmLeave) {
                drawLeaveQuestion(mine, lx, py, mouseX, mouseY);
            }
            return;
        }
        this.confirmLeave = false;
        List<ClientTourneys.View> shown = new ArrayList<ClientTourneys.View>(ClientTourneys.claimable());
        shown.addAll(ClientTourneys.running());
        ClientTourneys.View picked = null;
        for (ClientTourneys.View t : shown) {
            if (t.id == this.tourneyPick) {
                picked = t;
            }
        }
        if (picked == null && !shown.isEmpty()) {
            picked = shown.get(0);
            this.tourneyPick = picked.id;
        }
        drawTourneyList(shown, picked, lx, py, mouseX, mouseY);
        if (picked != null) {
            drawTourneyDetail(picked, rx, py, mouseX, mouseY);
        }
    }

    /** The Stop a Tourney window: every running tourney with Stop, its details, and the Stop question. */
    private void drawStopPages(int lx, int rx, int py, int mouseX, int mouseY) {
        List<ClientTourneys.View> shown = ClientTourneys.running();
        ClientTourneys.View picked = runningById(this.tourneyPick);
        if (picked == null && !shown.isEmpty()) {
            picked = shown.get(0);
            this.tourneyPick = picked.id;
        }
        drawTourneyList(shown, picked, lx, py, mouseX, mouseY);
        if (picked != null) {
            drawTourneyDetail(picked, rx, py, mouseX, mouseY);
        }
        ClientTourneys.View asked = runningById(this.confirmStop);
        if (asked == null) {
            this.confirmStop = -1; // it ended meanwhile
        } else {
            drawStopQuestion(asked, mouseX, mouseY);
        }
    }

    /** "Stop this tourney?" across the middle of the book: End now (prizes), Cancel tourney (none), or Back. */
    private void drawStopQuestion(ClientTourneys.View t, int mouseX, int mouseY) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 300.0F); // in front of the fish models (z 100)
        drawRect(this.left, this.top, this.left + BOOK_W, this.top + BOOK_H, 0x5A000000);
        int w = 156, h = 112;
        int cx = this.left + (BOOK_W - w) / 2, cy = this.top + (BOOK_H - h) / 2;
        int tw = w - 12;
        drawRect(cx - 1, cy - 1, cx + w + 1, cy + h + 1, COVER_EDGE);
        drawRect(cx, cy, cx + w, cy + h, PAGE);
        marquee(String.format(tt("stop.ask"), t.name), cx + 6, cy + 6, tw, INK);
        int ty = cy + 18;
        String facts = String.format(tt("stop.facts"), t.anglers, ClientTourneys.clock(t.millisLeft()));
        small(smallFit(facts, tw), cx + 6, ty, INK_SOFT);
        ty += 10;
        for (String key : new String[] { "stop.endnow.what", "stop.cancel.what" }) {
            for (String line : fitLines(tt(key), (int) (tw / 0.75F), 2)) {
                small(line, cx + 6, ty, INK_SOFT);
                ty += 7;
            }
            ty += 3;
        }
        this.overlayHits = this.tourneyHits.size();
        int half = (w - 16) / 2;
        bookButton(
            cx + 6,
            cy + h - 36,
            cx + 6 + half,
            cy + h - 22,
            fitButton(tt("stop.endnow"), half),
            GO,
            HIT_END_NOW,
            t.id,
            mouseX,
            mouseY);
        bookButton(
            cx + w - 6 - half,
            cy + h - 36,
            cx + w - 6,
            cy + h - 22,
            fitButton(tt("stop.cancel"), half),
            STOP,
            HIT_CANCEL,
            t.id,
            mouseX,
            mouseY);
        bookButton(
            cx + 6,
            cy + h - 19,
            cx + w - 6,
            cy + h - 6,
            tt("stop.back"),
            PLAIN,
            HIT_STOP_BACK,
            t.id,
            mouseX,
            mouseY);
        GL11.glPopMatrix();
    }

    /** A button label cut to fit inside a button of this width. */
    private String fitButton(String label, int width) {
        return ellipsize(label, width - 6);
    }

    private void pageHeader(int x, int y, String title, String right) {
        this.fontRendererObj.drawString(title, x + 7, y + 7, INK);
        if (right != null) {
            this.fontRendererObj
                .drawString(right, x + PAGE_W - 7 - this.fontRendererObj.getStringWidth(right), y + 7, INK_SOFT);
        }
        drawRect(x + 7, y + 18, x + PAGE_W - 7, y + 19, HOVER);
    }

    /**
     * Text wrapped to a width, one drawString per line. (FontRenderer.drawSplitString draws the later lines as dark
     * blocks here, so it isn't used on the tourney pages.)
     */
    private void wrapped(String s, int x, int y, int width, int colour) {
        for (String line : this.fontRendererObj.listFormattedStringToWidth(s, width)) {
            this.fontRendererObj.drawString(line, x, y, colour);
            y += 9;
        }
    }

    /** Wraps to a width, keeping at most maxLines; a cut-off last line ends in "...". */
    @SuppressWarnings("unchecked")
    private List<String> fitLines(String s, int width, int maxLines) {
        List<String> lines = new java.util.ArrayList<String>(this.fontRendererObj.listFormattedStringToWidth(s, width));
        if (lines.size() > maxLines) {
            String rest = lines.get(maxLines - 1);
            for (int i = maxLines; i < lines.size(); ++i) {
                rest += " " + lines.get(i);
            }
            while (lines.size() > maxLines) {
                lines.remove(lines.size() - 1);
            }
            lines.set(maxLines - 1, ellipsize(rest, width));
        }
        return lines;
    }

    /** Cuts a string to a width, ending in "..." if anything was cut. */
    private String ellipsize(String s, int width) {
        if (this.fontRendererObj.getStringWidth(s) <= width) {
            return s;
        }
        String dots = "...";
        return this.fontRendererObj.trimStringToWidth(s, width - this.fontRendererObj.getStringWidth(dots))
            .trim() + dots;
    }

    /** Small (0.75x) text cut to a width in screen pixels. */
    private String smallFit(String s, int width) {
        return ellipsize(s, (int) (width / 0.75F));
    }

    private void small(String s, int x, int y, int colour) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0F);
        GL11.glScalef(0.75F, 0.75F, 1.0F);
        this.fontRendererObj.drawString(s, 0, 0, colour);
        GL11.glPopMatrix();
    }

    private int smallWidth(String s) {
        return (int) Math.ceil(this.fontRendererObj.getStringWidth(s) * 0.75F);
    }

    private void bookButton(int x0, int y0, int x1, int y1, String label, int fill, int action, int id, int mouseX,
        int mouseY) {
        boolean over = action >= 0 && mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y1;
        drawRect(x0, y0, x1, y1, COVER_EDGE);
        drawRect(x0 + 1, y0 + 1, x1 - 1, y1 - 1, over ? blend(fill, 0xFFFFFFFF, 0.15F) : fill);
        drawRect(x0 + 1, y1 - 2, x1 - 1, y1 - 1, blend(fill, 0xFF000000, 0.3F));
        int tw = this.fontRendererObj.getStringWidth(label);
        this.fontRendererObj.drawString(label, (x0 + x1 - tw) / 2, (y0 + y1 - 7) / 2, 0xFFFFFF);
        if (action >= 0) {
            hit(x0, y0, x1, y1, action, id);
        }
    }

    private void drawItem(ItemStack stack, int x, int y, int mouseX, int mouseY) {
        if (stack == null) {
            return;
        }
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, x, y);
        itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, x, y);
        restoreTextState();
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
            this.hoveredPrize = stack;
        }
    }

    /** The tourney's fish as an item picture (a vanilla raw fish for "any fish"). */
    private static ItemStack fishIcon(ClientTourneys.View t) {
        return t.species == null ? new ItemStack(Items.fish) : CommonProxy.rawFish.stackOf(t.species, 1);
    }

    /**
     * The tourney's fish in a box: its live, swimming model as it really looks (caught or not), or a raw fish item for
     * "any fish". (x, y, w, h) is the box.
     */
    private void drawTourneyFish(ClientTourneys.View t, int x, int y, int w, int h) {
        if (t.species != null && this.models.containsKey(t.species)) {
            drawFish(t.species, x + w / 2.0F, y + h / 2.0F, w, h, this.partialTicksNow, LOOK_REAL);
            restoreTextState();
            return;
        }
        float s = Math.max(1.0F, Math.min(w, h) / 18.0F);
        GL11.glPushMatrix();
        GL11.glTranslatef(x + (w - 16 * s) / 2.0F, y + (h - 16 * s) / 2.0F, 0.0F);
        GL11.glScalef(s, s, 1.0F);
        drawItem(fishIcon(t), 0, 0, -1, -1);
        GL11.glPopMatrix();
    }

    /**
     * After drawing an item or a model: lighting, the lightmap and rescaling off, colour back to white. Without this
     * the
     * next text comes out as dark blocks.
     */
    private static void restoreTextState() {
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawPrizeRows(ClientTourneys.View t, int x, int y, int mouseX, int mouseY) {
        this.fontRendererObj.drawString(tt("prizes"), x, y, INK_LABEL);
        for (int place = 0; place < Tourney.PLACES; ++place) {
            int px = x + place * 41;
            small(ClientTourneys.placeName(place), px, y + 11, INK_SOFT);
            for (int s = 0; s < Tourney.SLOTS_PER_PLACE; ++s) {
                int sx = px + s * 19;
                int sy = y + 18;
                drawRect(sx, sy, sx + 18, sy + 18, PANEL_EDGE);
                drawRect(sx + 1, sy + 1, sx + 17, sy + 17, 0xFFD9C99C);
                drawItem(t.prizes[place * Tourney.SLOTS_PER_PLACE + s], sx + 1, sy + 1, mouseX, mouseY);
            }
        }
    }

    /** Left page, not in a tourney: every running tourney (and any with prizes to claim), each with Join. */
    private void drawTourneyList(List<ClientTourneys.View> shown, ClientTourneys.View picked, int x, int y, int mouseX,
        int mouseY) {
        pageHeader(
            x,
            y,
            this.stopMode ? tt("stop.title") : tt("tab"),
            this.stopMode ? String.format(tt("tab.running"), shown.size()) : null);
        int cy = y + 24;
        if (this.stopMode && this.stopNote != null) {
            drawRect(x + 7, cy, x + PAGE_W - 7, cy + 22, RECORD_EDGE);
            drawRect(x + 8, cy + 1, x + PAGE_W - 8, cy + 21, RECORD_PANEL);
            int ny = cy + 4;
            for (String line : fitLines(this.stopNote, (int) ((PAGE_W - 22) / 0.75F), 2)) {
                small(line, x + 11, ny, INK);
                ny += 7;
            }
            cy += 26;
        }
        if (shown.isEmpty()) {
            int ty = y + 60;
            for (String line : this.fontRendererObj
                .listFormattedStringToWidth(tt(this.stopMode ? "stop.none" : "none"), PAGE_W - 20)) {
                this.fontRendererObj
                    .drawString(line, x + (PAGE_W - this.fontRendererObj.getStringWidth(line)) / 2, ty, INK_SOFT);
                ty += 10;
            }
            ty += 8;
            for (String line : this.fontRendererObj.listFormattedStringToWidth(
                tt(this.stopMode ? "stop.none.how" : "none.how"),
                (int) ((PAGE_W - 20) / 0.75F))) {
                small(line, x + (PAGE_W - smallWidth(line)) / 2, ty, INK_LABEL);
                ty += 8;
            }
            return;
        }
        int fit = Math.max(1, (y + PAGE_H - 30 - cy + 4) / 44);
        this.listScroll = Math.max(0, Math.min(this.listScroll, shown.size() - fit));
        int listTop = cy;
        for (int i = this.listScroll; i < shown.size() && i < this.listScroll + fit; ++i) {
            ClientTourneys.View t = shown.get(i);
            boolean sel = t == picked;
            drawRect(x + 7, cy, x + PAGE_W - 7, cy + 40, sel ? SELECTED : PANEL_EDGE);
            drawRect(x + 8, cy + 1, x + PAGE_W - 8, cy + 39, t.claimable ? RECORD_PANEL : PANEL);
            hit(x + 7, cy, x + PAGE_W - 7, cy + 40, HIT_PICK, t.id);
            drawTourneyFish(t, x + 9, cy + 3, 18, 16);
            int textW = PAGE_W - 8 - 29 - 3;
            marquee(t.name, x + 29, cy + 4, textW, INK);
            String sub = t.typeName() + " \u00b7 " + t.fishName();
            if (smallWidth(sub) <= textW) {
                small(sub, x + 29, cy + 14, INK_SOFT);
            } else { // type and fish on their own lines
                small(smallFit(t.typeName(), textW), x + 29, cy + 13, INK_SOFT);
                small(smallFit(t.fishName(), textW), x + 29, cy + 20, INK_SOFT);
            }
            if (this.stopMode) {
                small(
                    String.format(tt("left.anglers"), ClientTourneys.shortLeft(t.millisLeft()), t.anglers),
                    x + 10,
                    cy + 28,
                    INK_LABEL);
                bookButton(
                    x + PAGE_W - 44,
                    cy + 25,
                    x + PAGE_W - 11,
                    cy + 36,
                    tt("stop.short"),
                    STOP,
                    HIT_STOP,
                    t.id,
                    mouseX,
                    mouseY);
            } else if (t.claimable) {
                small(tt("won"), x + 10, cy + 28, INK_LABEL);
                bookButton(
                    x + PAGE_W - 44,
                    cy + 25,
                    x + PAGE_W - 11,
                    cy + 36,
                    tt("claim"),
                    TOURNEY_TAB,
                    HIT_CLAIM,
                    t.id,
                    mouseX,
                    mouseY);
            } else {
                small(
                    String.format(tt("left.anglers"), ClientTourneys.shortLeft(t.millisLeft()), t.anglers),
                    x + 10,
                    cy + 28,
                    INK_LABEL);
                bookButton(
                    x + PAGE_W - 44,
                    cy + 25,
                    x + PAGE_W - 11,
                    cy + 36,
                    tt("join"),
                    GO,
                    HIT_JOIN,
                    t.id,
                    mouseX,
                    mouseY);
            }
            cy += 44;
        }
        if (shown.size() > fit) { // a thin scroll bar in the margin beside the cards
            int barTop = listTop, barBottom = listTop + fit * 44 - 4;
            int thumbH = Math.max(6, (barBottom - barTop) * fit / shown.size());
            int thumbY = barTop + (barBottom - barTop - thumbH) * this.listScroll / (shown.size() - fit);
            drawRect(x + PAGE_W - 5, barTop, x + PAGE_W - 4, barBottom, PANEL_EDGE);
            drawRect(x + PAGE_W - 6, thumbY, x + PAGE_W - 3, thumbY + thumbH, INK_LABEL);
        }
        int ry = y + PAGE_H - 30;
        String[] rules = this.stopMode ? new String[] { tt("stop.rule.ops"), tt("stop.rule.told") }
            : new String[] { tt("rule.one"), tt("rule.leave") };
        for (String rule : rules) {
            for (String line : this.fontRendererObj.listFormattedStringToWidth(rule, (int) ((PAGE_W - 14) / 0.75F))) {
                small(line, x + 7, ry, 0x6B5634);
                ry += 8;
            }
        }
    }

    /** Right page: the picked tourney's details, prizes and leaders, and a big Join (or Claim) button. */
    private void drawTourneyDetail(ClientTourneys.View t, int x, int y, int mouseX, int mouseY) {
        int boxX = x + 8, boxY = y + 8, boxW = 62, boxH = 44;
        drawRect(boxX, boxY, boxX + boxW, boxY + boxH, PANEL_EDGE);
        drawRect(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + boxH - 1, PANEL);
        drawTourneyFish(t, boxX + 2, boxY + 3, boxW - 4, boxH - 6);
        // Name (up to 2 lines), then type and fish below it (fish may take 2 small lines); all inside the box's height.
        int tx = boxX + boxW + 6, tw = x + PAGE_W - 8 - tx;
        int ty = boxY + 1;
        for (String line : fitLines(t.name, tw, 2)) {
            this.fontRendererObj.drawString(line, tx, ty, INK);
            ty += 9;
        }
        ty += 1;
        small(smallFit(t.typeName(), tw), tx, ty, INK_SOFT);
        ty += 7;
        int fishLines = Math.max(1, (boxY + boxH - ty) / 7);
        for (String line : fitLines(t.fishName(), (int) (tw / 0.75F), fishLines)) {
            small(line, tx, ty, INK_SOFT);
            ty += 7;
        }
        drawRect(x + 8, y + 58, x + PAGE_W - 8, y + 59, PANEL_EDGE);

        String[][] facts = {
            { t.finished ? tt("ended") : tt("ends"), t.finished ? "" : ClientTourneys.clock(t.millisLeft()) },
            { tt("anglers"), String.valueOf(t.anglers) }, { tt("startedby"), t.startedBy } };
        for (int i = 0; i < facts.length; ++i) {
            int fy = y + 63 + i * 10;
            this.fontRendererObj.drawString(facts[i][0], x + 8, fy, INK_LABEL);
            this.fontRendererObj
                .drawString(facts[i][1], x + PAGE_W - 8 - this.fontRendererObj.getStringWidth(facts[i][1]), fy, INK);
        }
        drawPrizeRows(t, x + 8, y + 97, mouseX, mouseY);

        drawRect(x + 8, y + 140, x + PAGE_W - 8, y + 184, PANEL_EDGE);
        drawRect(x + 9, y + 141, x + PAGE_W - 9, y + 183, PANEL);
        this.fontRendererObj.drawString(tt("leading"), x + 12, y + 143, INK_LABEL);
        int shownRows = 0;
        for (ClientTourneys.Row r : t.standings) {
            if (r.place > 2) {
                break;
            }
            int ry = y + 153 + shownRows * 9;
            this.fontRendererObj.drawString((r.place + 1) + ". " + r.name, x + 12, ry, INK);
            String v = t.score(r.best, r.count);
            this.fontRendererObj.drawString(v, x + PAGE_W - 12 - this.fontRendererObj.getStringWidth(v), ry, INK_SOFT);
            ++shownRows;
        }
        if (shownRows == 0) {
            small(tt("nocatch"), x + 12, y + 156, INK_SOFT);
        }

        int by0 = y + PAGE_H - 30, by1 = y + PAGE_H - 14;
        if (this.stopMode) {
            bookButton(x + 8, by0, x + PAGE_W - 8, by1, tt("stop.big"), STOP, HIT_STOP, t.id, mouseX, mouseY);
        } else if (t.claimable) {
            bookButton(
                x + 8,
                by0,
                x + PAGE_W - 8,
                by1,
                tt("claim.prizes"),
                TOURNEY_TAB,
                HIT_CLAIM,
                t.id,
                mouseX,
                mouseY);
        } else if (!t.finished) {
            bookButton(x + 8, by0, x + PAGE_W - 8, by1, tt("join.big"), GO, HIT_JOIN, t.id, mouseX, mouseY);
        }
    }

    /** Left page, in a tourney: time left, your place and best, the prizes, and Leave. */
    private void drawJoinedPage(ClientTourneys.View t, int x, int y, int mouseX, int mouseY) {
        pageHeader(x, y, "", null);
        marquee(t.name, x + 7, y + 7, PAGE_W - 14, INK);
        small(smallFit(t.typeName() + " \u00b7 " + t.fishName(), PAGE_W - 14), x + 7, y + 23, INK_SOFT);

        drawRect(x + 7, y + 33, x + PAGE_W - 7, y + 63, RECORD_EDGE);
        drawRect(x + 8, y + 34, x + PAGE_W - 8, y + 62, RECORD_PANEL);
        String lbl = tt("timeleft");
        small(lbl, x + (PAGE_W - smallWidth(lbl)) / 2, y + 37, INK_LABEL);
        String clock = ClientTourneys.clock(t.millisLeft());
        GL11.glPushMatrix();
        GL11.glTranslatef(x + PAGE_W / 2.0F - this.fontRendererObj.getStringWidth(clock), y + 45, 0.0F);
        GL11.glScalef(2.0F, 2.0F, 1.0F);
        this.fontRendererObj.drawString(clock, 0, 0, INK);
        GL11.glPopMatrix();

        drawRect(x + 7, y + 68, x + PAGE_W - 7, y + 114, PANEL_EDGE);
        drawRect(x + 8, y + 69, x + PAGE_W - 8, y + 113, PANEL);
        this.fontRendererObj.drawString(tt("you"), x + 11, y + 72, INK_LABEL);
        String place = t.myPlace >= 0 ? String.format(tt("place.of"), ClientTourneys.placeName(t.myPlace), t.anglers)
            : tt("place.none");
        this.fontRendererObj
            .drawString(place, x + PAGE_W - 11 - this.fontRendererObj.getStringWidth(place), y + 72, INK);
        drawTourneyFish(t, x + 10, y + 83, 28, 26);
        boolean most = t.type == com.xyrth.fishies.tourney.TourneyType.MOST_CAUGHT;
        small(
            most ? tt("yourcount")
                : t.type == com.xyrth.fishies.tourney.TourneyType.SMALLEST ? tt("yoursmallest") : tt("yourbiggest"),
            x + 40,
            y + 84,
            INK_LABEL);
        this.fontRendererObj.drawString(t.score(t.myBest, t.myCount), x + 40, y + 93, INK);
        if (t.myPlace > 0 && !t.standings.isEmpty()) {
            ClientTourneys.Row first = t.standings.get(0);
            String gap = most ? String.format(tt("behind.count"), first.count - t.myCount)
                : String.format(tt("behind.length"), ClientFishingLog.formatLength(Math.abs(first.best - t.myBest)));
            small(gap, x + 40, y + 104, INK_SOFT);
        } else if (t.myPlace == 0) {
            small(tt("leading.you"), x + 40, y + 104, INK_SOFT);
        }

        drawPrizeRows(t, x + 7, y + 120, mouseX, mouseY);
        int cy = y + 166;
        for (String line : this.fontRendererObj
            .listFormattedStringToWidth(tt("counting"), (int) ((PAGE_W - 14) / 0.75F))) {
            small(line, x + 7, cy, 0x6B5634);
            cy += 8;
        }
        bookButton(
            x + 7,
            y + PAGE_H - 30,
            x + PAGE_W - 7,
            y + PAGE_H - 14,
            tt("leave"),
            STOP,
            this.confirmLeave ? -1 : HIT_LEAVE,
            0,
            mouseX,
            mouseY);
    }

    /** Right page, in a tourney: everyone's standing, you highlighted. */
    private void drawStandingsPage(ClientTourneys.View t, int x, int y) {
        pageHeader(x, y, tt("standings"), String.format(tt("anglers.n"), t.anglers));
        int k = 0;
        for (ClientTourneys.Row r : t.standings) {
            if (k >= 8) {
                break;
            }
            int ry = y + 24 + k * 21;
            drawRect(x + 7, ry, x + PAGE_W - 7, ry + 19, r.me ? RECORD_EDGE : PANEL_EDGE);
            drawRect(x + 8, ry + 1, x + PAGE_W - 8, ry + 18, r.me ? RECORD_PANEL : PANEL);
            this.fontRendererObj.drawString(String.valueOf(r.place + 1), x + 11, ry + 6, INK);
            if (r.place == 0) {
                drawCrown(x + 19, ry + 5);
            }
            String who = r.me ? String.format(tt("you.name"), r.name) : r.name;
            this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(who, 64), x + 31, ry + 6, INK);
            String v = t.score(r.best, r.count);
            this.fontRendererObj
                .drawString(v, x + PAGE_W - 11 - this.fontRendererObj.getStringWidth(v), ry + 6, INK_SOFT);
            ++k;
        }
        if (t.standings.isEmpty()) {
            small(tt("nocatch"), x + 7, y + 28, INK_SOFT);
        }
        int waiting = t.anglers - t.scored;
        if (waiting > 0) {
            small(String.format(tt("waiting"), waiting), x + 7, y + PAGE_H - 16, INK_LABEL);
        }
    }

    /** "Leave this tourney?" over the left page. */
    private void drawLeaveQuestion(ClientTourneys.View t, int x, int y, int mouseX, int mouseY) {
        // In front of the fish models, which are drawn further forward than the page (z 100).
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 300.0F);
        drawRect(this.left, this.top, this.left + BOOK_W, this.top + BOOK_H, 0x5A000000);
        int cx = x + 10, cy = y + 76, w = PAGE_W - 20, h = 72;
        drawRect(cx - 1, cy - 1, cx + w + 1, cy + h + 1, COVER_EDGE);
        drawRect(cx, cy, cx + w, cy + h, PAGE);
        marquee(String.format(tt("leave.ask"), t.name), cx + 6, cy + 6, w - 12, INK);
        int ty = cy + 20;
        for (String line : this.fontRendererObj
            .listFormattedStringToWidth(tt("leave.warn"), (int) ((w - 12) / 0.75F))) {
            small(line, cx + 6, ty, INK_SOFT);
            ty += 8;
        }
        this.overlayHits = this.tourneyHits.size();
        bookButton(cx + 6, cy + h - 18, cx + 52, cy + h - 5, tt("stay"), PLAIN, HIT_STAY, 0, mouseX, mouseY);
        bookButton(
            cx + w - 52,
            cy + h - 18,
            cx + w - 6,
            cy + h - 5,
            tt("leave.yes"),
            STOP,
            HIT_LEAVE_YES,
            0,
            mouseX,
            mouseY);
        GL11.glPopMatrix();
    }

    // ---------------------------------------------------------------- live fish models

    /** How drawFish shows a fish: as caught (a silhouette if not), as its shiny, or as a grey outline. */
    private static final int LOOK_AUTO = 0, LOOK_SHINY = 1, LOOK_OUTLINE = 2, LOOK_REAL = 3;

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
        // LOOK_REAL: always as it really looks, caught or not (the tourney pages).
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
