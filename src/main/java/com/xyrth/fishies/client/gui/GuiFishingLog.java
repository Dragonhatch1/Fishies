package com.xyrth.fishies.client.gui;

import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import org.lwjgl.BufferUtils;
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
    /** The Server Best box when you hold the record. */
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
    /** The bait item under the mouse on the detail page this frame (its tooltip is drawn last). */
    private ItemStack hoveredBait;
    /** Baits shown at once on the detail page. */
    private static final int BAIT_ICONS = 3;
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
        LogHabitat tab = tabAt(mouseX, mouseY);
        if (tab != null) {
            if (tab != this.habitat) {
                this.habitat = tab;
                this.scrollRow = 0;
                if (!tab.fish.contains(this.selected)) {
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

    /** Mouse wheel scrolls the fish grid. */
    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            this.scrollRow = Math.max(0, Math.min(maxScroll(), this.scrollRow + (wheel > 0 ? -1 : 1)));
        }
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
            drawFish(food, (r[0] + r[2]) / 2.0F, (r[1] + r[3]) / 2.0F, r[2] - r[0] - 2, r[3] - r[1] - 4, partialTicks);
            if (showRecords && ClientServerRecords.isMine(food)) {
                drawCrown(r[2] - CROWN_W - 2, r[1] + 2);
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
        drawRect(boxX, boxY, boxX + boxW, boxY + boxH, PANEL_EDGE);
        drawRect(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + boxH - 1, PANEL);
        drawFish(food, boxX + boxW / 2.0F, boxY + boxH / 2.0F, boxW - 4, boxH - 6, partialTicks);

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

        // Total caught, along the bottom
        int totalY = y + PAGE_H - 13;
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.caught"), x + 8, totalY, INK);
        String count = "x" + (caught ? entry.count : 0);
        this.fontRendererObj
            .drawString(count, x + PAGE_W - 8 - this.fontRendererObj.getStringWidth(count), totalY, INK);

        // Server best (on a server or LAN only), above the total
        int panelX = x + 8;
        int panelW = PAGE_W - 16;
        int bestBottom = totalY - 4;
        if (ClientServerRecords.shown()) {
            int serverY = totalY - 4 - 36;
            drawServerBest(food, panelX, serverY, panelW);
            bestBottom = serverY - 3;
        }

        // Not caught yet: a rumour (a hint at its bait) where the personal best goes
        int bestY = bestBottom - 50;
        if (!caught) {
            drawRect(panelX, bestY, panelX + panelW, bestY + 50, RECORD_EDGE);
            drawRect(panelX + 1, bestY + 1, panelX + panelW - 1, bestY + 49, RECORD_PANEL);
            this.fontRendererObj.drawString(
                StatCollector.translateToLocal("gui.fishies.log.rumour"),
                panelX + 5,
                bestY + 4,
                INK_LABEL);
            this.fontRendererObj.drawSplitString(
                "\u00a7o" + StatCollector.translateToLocal("gui.fishies.log." + food.name + ".rumour"),
                panelX + 5,
                bestY + 15,
                panelW - 10,
                0x6B4A12);
            return;
        }

        // Personal best
        drawRect(panelX, bestY, panelX + panelW, bestY + 50, PANEL_EDGE);
        drawRect(panelX + 1, bestY + 1, panelX + panelW - 1, bestY + 49, PANEL);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.best"), panelX + 5, bestY + 4, INK_LABEL);
        int col2 = panelX + panelW / 2 + 2;
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.length"), panelX + 5, bestY + 15, INK_LABEL);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.weight"), col2, bestY + 15, INK_LABEL);
        String length = caught ? ClientFishingLog.formatLength(entry.bestLength) : "-";
        String weight = caught ? ClientFishingLog.formatWeight(entry.bestWeight) : "-";
        this.fontRendererObj.drawString(length, panelX + 5, bestY + 25, INK);
        this.fontRendererObj.drawString(weight, col2, bestY + 25, INK);
        String date = caught ? ClientFishingLog.formatDate(entry.bestDate)
            : StatCollector.translateToLocal("gui.fishies.log.notcaught");
        this.fontRendererObj.drawString(date, panelX + 5, bestY + 38, INK_SOFT);

        // The baits it takes, as items along the bottom of the picture row (hover for the name). Drawn last, as
        // item drawing changes the GL state the text relies on.
        drawBaits(food, boxX + boxW + 6, boxY + boxH - 16, mouseX, mouseY);
    }

    /**
     * The baits this fish takes, as items in a row (up to 3; with more, the row slowly cycles through them). Baits with
     * several items (crawfish or signal crayfish, say) flip between them. Remembers the hovered one for its tooltip.
     */
    private void drawBaits(FishiesFood food, int x, int y, int mouseX, int mouseY) {
        List<Bait> baits = Bait.forFish(food);
        if (baits.isEmpty()) {
            return;
        }
        long tick = Minecraft.getSystemTime() / 1000L;
        int shown = Math.min(BAIT_ICONS, baits.size());
        int start = baits.size() > BAIT_ICONS ? (int) (tick / 2L % baits.size()) : 0;

        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        for (int i = 0; i < shown; ++i) {
            List<ItemStack> icons = baits.get((start + i) % baits.size())
                .getIcons();
            ItemStack stack = icons.get((int) (tick % icons.size()));
            int ix = x + i * 17;
            itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, ix, y);
            if (mouseX >= ix && mouseX < ix + 16 && mouseY >= y && mouseY < y + 16) {
                this.hoveredBait = stack;
            }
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

    /**
     * The server's heaviest catch of this species: its weight, who caught it (with a crown if it's you, and the box
     * turns gold), and its length and date. 36 pixels tall.
     */
    private void drawServerBest(FishiesFood food, int x, int y, int w) {
        ServerRecords.Record record = ClientServerRecords.get(food);
        boolean mine = ClientServerRecords.isMine(food);
        drawRect(x, y, x + w, y + 36, mine ? RECORD_EDGE : PANEL_EDGE);
        drawRect(x + 1, y + 1, x + w - 1, y + 35, mine ? RECORD_PANEL : PANEL);
        this.fontRendererObj
            .drawString(StatCollector.translateToLocal("gui.fishies.log.server"), x + 5, y + 4, INK_LABEL);
        if (record == null) {
            this.fontRendererObj.drawSplitString(
                StatCollector.translateToLocal("gui.fishies.log.norecord"),
                x + 5,
                y + 15,
                w - 10,
                INK_SOFT);
            return;
        }
        String weight = ClientFishingLog.formatWeight(record.weight);
        this.fontRendererObj.drawString(weight, x + 5, y + 15, INK);

        // Holder, right-aligned, after the crown; long names are cut to fit beside the weight.
        int nameRight = x + w - 5;
        int crownW = mine ? CROWN_W + 2 : 0;
        int room = nameRight - (x + 5 + this.fontRendererObj.getStringWidth(weight) + 6) - crownW;
        String name = this.fontRendererObj.trimStringToWidth(record.name, Math.max(0, room));
        int nameX = nameRight - this.fontRendererObj.getStringWidth(name);
        this.fontRendererObj.drawString(name, nameX, y + 15, INK);
        if (mine) {
            drawCrown(nameX - crownW, y + 15);
        }

        String details = ClientFishingLog.formatLength(record.length) + " \u00b7 "
            + ClientFishingLog.formatDate(record.date);
        this.fontRendererObj.drawString(
            this.fontRendererObj.trimStringToWidth(details, w - 10),
            x + 5,
            y + 26,
            INK_SOFT);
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

    /**
     * Draws a fish's real model, swimming, fitted into a box centred on (cx, cy). Fish not caught yet are drawn as a
     * flat shadow (fog in the shadow colour covers the whole model, keeping its exact outline).
     */
    private void drawFish(FishiesFood food, float cx, float cy, float boxW, float boxH, float partialTicks) {
        EntitySwimmingFish fish = this.models.get(food);
        if (fish == null) {
            return;
        }
        LogModelFit fit = LogModelFit.of(food);
        float scale = Math.min(boxW * 0.9F / fit.length, boxH * 0.75F / fit.height);
        boolean silhouette = ClientFishingLog.LOG.get(food) == null;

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
