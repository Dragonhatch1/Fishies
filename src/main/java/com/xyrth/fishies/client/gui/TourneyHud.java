package com.xyrth.fishies.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.client.tourney.ClientTourneys;
import com.xyrth.fishies.item.ItemPolarizedSunglasses;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The Tourney Tracker: while you're in a Fishing Tourney, a small standings box on screen (its name, the fish and time
 * left, and the top 3). Hidden while any window is open. On/off, size and position are in Mod Options (hud); the
 * position is set by dragging it there (GuiMoveTourneyHud).
 */
public class TourneyHud {

    /** Unscaled width. */
    public static final int W = 130;

    /** What the box shows: from your tourney, or a sample while placing it. */
    public static class Content {

        public String name;
        public String sub;
        /** Up to 3 rows: {place text, name, score}; me marks your row. */
        public final List<String[]> rows = new ArrayList<String[]>();
        public final List<Boolean> me = new ArrayList<Boolean>();

        public int height() {
            return 24 + Math.max(1, this.rows.size()) * 10;
        }

        public static Content of(ClientTourneys.View t) {
            Content c = new Content();
            c.name = t.name;
            c.sub = t.fishName() + " · " + ClientTourneys.clock(t.millisLeft());
            for (int i = 0; i < Math.min(3, t.standings.size()); ++i) {
                ClientTourneys.Row r = t.standings.get(i);
                c.rows.add(new String[] { (r.place + 1) + ". ", r.name, t.score(r.best, r.count) });
                c.me.add(r.me);
            }
            return c;
        }

        /** Made-up standings, for placing the box when you're not in a tourney. */
        public static Content sample() {
            Content c = new Content();
            c.name = "Spring Bass Classic";
            c.sub = "Largemouth Bass · 1:42:10";
            String[][] rows = { { "1. ", "Steve", "52.3 cm" }, { "2. ", "You", "48.9 cm" },
                { "3. ", "Alex", "44.1 cm" } };
            for (int i = 0; i < rows.length; ++i) {
                c.rows.add(rows[i]);
                c.me.add(i == 1);
            }
            return c;
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !Config.tourneyHud) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null || mc.gameSettings.showDebugInfo) {
            return;
        }
        ClientTourneys.View t = ClientTourneys.mine();
        if (t == null) {
            return;
        }
        Content c = Content.of(t);
        float scale = Config.tourneyHudScale / 100.0F;
        int sw = event.resolution.getScaledWidth(), sh = event.resolution.getScaledHeight();
        int[] at = position(Config.tourneyHudX, Config.tourneyHudY, scale, c.height(), sw, sh);
        // Keep clear of the sunglasses' corner icon (top right, 24 x 24) if that's showing.
        if (Config.sunglassesOverlay && ItemPolarizedSunglasses.isWornBy(mc.thePlayer)
            && at[0] + W * scale > sw - 24
            && at[1] < 24) {
            at[1] = Math.min(24, Math.max(0, sh - (int) Math.ceil(c.height() * scale)));
        }
        draw(mc.fontRenderer, c, at[0], at[1], scale);
    }

    /** Top-left corner on screen for a position fraction, keeping a 4 px margin from the edges. */
    public static int[] position(double fx, double fy, float scale, int height, int screenW, int screenH) {
        int bw = (int) Math.ceil(W * scale), bh = (int) Math.ceil(height * scale);
        int x = 4 + (int) Math.round(fx * Math.max(0, screenW - 8 - bw));
        int y = 4 + (int) Math.round(fy * Math.max(0, screenH - 8 - bh));
        return new int[] { x, y };
    }

    /** The position fraction for a top-left corner (the reverse of position). */
    public static double[] fraction(int x, int y, float scale, int height, int screenW, int screenH) {
        int bw = (int) Math.ceil(W * scale), bh = (int) Math.ceil(height * scale);
        int roomX = Math.max(1, screenW - 8 - bw), roomY = Math.max(1, screenH - 8 - bh);
        return new double[] { Math.max(0.0D, Math.min(1.0D, (x - 4) / (double) roomX)),
            Math.max(0.0D, Math.min(1.0D, (y - 4) / (double) roomY)) };
    }

    /** Draws the box with its top-left corner at (x, y), scaled. */
    public static void draw(FontRenderer font, Content c, int x, int y, float scale) {
        int h = c.height();
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        Gui.drawRect(0, 0, W, h, 0x70000000);
        font.drawStringWithShadow(font.trimStringToWidth(c.name, W - 8), 4, 3, 0xFFAA00);
        font.drawStringWithShadow(font.trimStringToWidth(c.sub, W - 8), 4, 13, 0xAAAAAA);
        if (c.rows.isEmpty()) {
            font.drawStringWithShadow("—", 4, 24, 0xAAAAAA);
        }
        for (int i = 0; i < c.rows.size(); ++i) {
            String[] r = c.rows.get(i);
            int ry = 24 + i * 10;
            font.drawStringWithShadow(r[0], 4, ry, 0xFFFF55);
            font.drawStringWithShadow(font.trimStringToWidth(r[1], 70), 16, ry, c.me.get(i) ? 0x55FF55 : 0xFFFFFF);
            font.drawStringWithShadow(r[2], W - 4 - font.getStringWidth(r[2]), ry, 0xAAAAAA);
        }
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
