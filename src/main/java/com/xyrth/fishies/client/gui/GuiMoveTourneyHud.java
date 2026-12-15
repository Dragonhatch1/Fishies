package com.xyrth.fishies.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Mouse;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.client.tourney.ClientTourneys;

/**
 * Mod Options > Fishies > hud > Move Tourney Tracker: drag the box where you want it, scroll over it to resize. Done
 * saves, Reset puts it back in the top right at 115%, Cancel leaves it as it was. Shows your tourney if you're in one,
 * else made-up standings.
 */
public class GuiMoveTourneyHud extends GuiScreen {

    private static final int DONE = 0, RESET = 1, CANCEL = 2;

    private final GuiScreen parent;
    /** Position and size being edited (read from the config each time the screen is opened). */
    private boolean loaded;
    private int boxX, boxY, scale;
    private double fracX, fracY;
    private boolean dragging;
    private int grabX, grabY;
    private TourneyHud.Content content;

    public GuiMoveTourneyHud(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        if (!this.loaded) {
            this.loaded = true;
            this.fracX = Config.tourneyHudX;
            this.fracY = Config.tourneyHudY;
            this.scale = Config.tourneyHudScale;
        }
        ClientTourneys.View mine = this.mc.theWorld == null ? null : ClientTourneys.mine();
        this.content = mine != null ? TourneyHud.Content.of(mine) : TourneyHud.Content.sample();
        // The fraction is what's kept, so the box lands in the same spot after a resize.
        int[] at = TourneyHud
            .position(this.fracX, this.fracY, scaleF(), this.content.height(), this.width, this.height);
        this.boxX = at[0];
        this.boxY = at[1];
        this.buttonList.clear();
        int y = this.height / 2 + 30;
        this.buttonList.add(new GuiButton(DONE, this.width / 2 - 154, y, 100, 20, I18n.format("gui.done")));
        this.buttonList
            .add(new GuiButton(RESET, this.width / 2 - 50, y, 100, 20, I18n.format("fishies.config.hud.reset")));
        this.buttonList.add(new GuiButton(CANCEL, this.width / 2 + 54, y, 100, 20, I18n.format("gui.cancel")));
    }

    private float scaleF() {
        return this.scale / 100.0F;
    }

    private int boxW() {
        return (int) Math.ceil(TourneyHud.W * scaleF());
    }

    private int boxH() {
        return (int) Math.ceil(this.content.height() * scaleF());
    }

    private boolean overBox(int mx, int my) {
        return mx >= this.boxX && mx < this.boxX + boxW() && my >= this.boxY && my < this.boxY + boxH();
    }

    /** Keeps the box on screen (4 px margin) and remembers where it is as a fraction. */
    private void clampAndRemember() {
        this.boxX = Math.max(4, Math.min(this.width - 4 - boxW(), this.boxX));
        this.boxY = Math.max(4, Math.min(this.height - 4 - boxH(), this.boxY));
        double[] f = TourneyHud
            .fraction(this.boxX, this.boxY, scaleF(), this.content.height(), this.width, this.height);
        this.fracX = f[0];
        this.fracY = f[1];
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case DONE:
                Config.saveTourneyHud(this.fracX, this.fracY, this.scale);
                close();
                break;
            case RESET:
                this.fracX = 1.0D;
                this.fracY = 0.0D;
                this.scale = 115;
                int[] at = TourneyHud
                    .position(this.fracX, this.fracY, scaleF(), this.content.height(), this.width, this.height);
                this.boxX = at[0];
                this.boxY = at[1];
                break;
            default:
                close();
                break;
        }
    }

    private void close() {
        this.loaded = false; // read the config afresh next time
        this.dragging = false;
        this.mc.displayGuiScreen(this.parent);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 1) { // Esc: same as Cancel
            close();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        // Buttons first, so the box can't hide them.
        for (Object o : this.buttonList) {
            if (((GuiButton) o).mousePressed(this.mc, mouseX, mouseY)) {
                super.mouseClicked(mouseX, mouseY, button);
                return;
            }
        }
        if (button == 0 && overBox(mouseX, mouseY)) {
            this.dragging = true;
            this.grabX = mouseX - this.boxX;
            this.grabY = mouseY - this.boxY;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceClick) {
        if (this.dragging) {
            this.boxX = mouseX - this.grabX;
            this.boxY = mouseY - this.grabY;
            clampAndRemember();
        }
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int which) {
        super.mouseMovedOrUp(mouseX, mouseY, which);
        if (which == 0) {
            this.dragging = false;
        }
    }

    /** Mouse wheel over the box: 5% bigger or smaller, keeping its centre where it is. */
    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int mx = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int my = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        if (!overBox(mx, my)) {
            return;
        }
        int cx = this.boxX + boxW() / 2, cy = this.boxY + boxH() / 2;
        this.scale = Math.max(50, Math.min(200, this.scale + (wheel > 0 ? 5 : -5)));
        this.boxX = cx - boxW() / 2;
        this.boxY = cy - boxH() / 2;
        clampAndRemember();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.mc.theWorld == null) {
            drawDefaultBackground();
        } else {
            drawRect(0, 0, this.width, this.height, 0x50000000);
        }
        String[] help = { I18n.format("fishies.config.hud.help.drag"), I18n.format("fishies.config.hud.help.scroll"),
            I18n.format("fishies.config.hud.size", this.scale) };
        for (int i = 0; i < help.length; ++i) {
            drawCenteredString(
                this.fontRendererObj,
                help[i],
                this.width / 2,
                this.height / 2 - 20 + i * 11,
                i == 2 ? 0xFFFF55 : 0xFFFFFF);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        // The box last, over everything; outlined while it's under the mouse or being dragged.
        TourneyHud.draw(this.fontRendererObj, this.content, this.boxX, this.boxY, scaleF());
        if (this.dragging || overBox(mouseX, mouseY)) {
            int x0 = this.boxX - 1, y0 = this.boxY - 1, x1 = this.boxX + boxW() + 1, y1 = this.boxY + boxH() + 1;
            int c = 0xFFFFFF55;
            drawRect(x0, y0, x1, y0 + 1, c);
            drawRect(x0, y1 - 1, x1, y1, c);
            drawRect(x0, y0, x0 + 1, y1, c);
            drawRect(x1 - 1, y0, x1, y1, c);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
