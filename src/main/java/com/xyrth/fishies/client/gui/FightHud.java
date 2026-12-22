package com.xyrth.fishies.client.gui;

import java.util.Arrays;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.fishing.FightProfile;
import com.xyrth.fishies.fishing.LineFight;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageFight;
import com.xyrth.fishies.network.MessageReel;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Tension fishing's line bar, over the hotbar while a hooked fish is being fought: "Fish on!" (the fish stays a mystery
 * until it's landed), "Hold right-click to reel", the tension bar (slack on the left in blue, the sweet spot in green,
 * drifting with the fish, the snap zone on
 * the right in red, and a marker for the tension) and the fish's stamina underneath. After a snap or a thrown hook, a
 * short message shows where the bar was.
 *
 * <p>
 * When the fish makes a run, "Fish on!" turns into an orange "It's running!", and the little fish at the end of the bar
 * tugs away from it, splashing.
 *
 * <p>
 * A little spool to the left of the bar shows how much line is out (metres, or feet with imperial units), with a ring
 * of
 * line around it that empties as the fish comes in.
 *
 * <p>
 * The fight is played here, on the client (the server gives it the fish, size, distance and a random seed), so reeling
 * feels immediate whatever the connection. Each step's reel input goes to the server (MessageReel), which plays the
 * same
 * steps in lockstep and decides how the fight ends.
 *
 * <p>
 * The reel takes a moment to catch ({@link #REEL_DELAY}), while the marker reacts to your hand at once. So the marker
 * kicks on a click, sags back, then pops up as the reel bites: the bounce.
 */
public class FightHud {

    private static final int BAR_W = 182;
    /** Ticks between right-click changing and the reel following it. Longer is a bigger bounce; at least 1. */
    private static final int REEL_DELAY = 3;
    private static final int TEXT = 0xFFFFFF;
    private static final int TEXT_HINT = 0xE8E0C0;
    private static final int BAR_BG = 0xFF2B2B2B;
    private static final int BAR_EDGE = 0xFF000000;
    private static final int SLACK = 0xFF2F4A7A;
    private static final int ZONE = 0xFF3F8F34;
    private static final int ZONE_IN = 0xFF5FBF4A;
    private static final int RED = 0xFF8F2A22;
    private static final int STAMINA = 0xFFF5C542;
    private static final int STAMINA_BG = 0x80000000;
    private static final int RUNNING = 0xFF9A3A;
    private static final int FISH_BODY = 0xFF8A9A5A;
    private static final int FISH_FIN = 0xFF6A7A42;
    private static final int FISH_EYE = 0xFF111111;
    private static final int DROP = 0xFFE8F2FF;
    /** The little fish (11 x 6): B body, F fins and tail, E eye. */
    private static final String[] FISH = { "........F..", "..BBBBBBFF.", ".BEBBBBB...", ".BBBBBBB...", "..BBBBBBFF.",
        "........F.." };

    private static boolean active;
    private static int food = -1;
    private static float tension;
    private static float zoneCenter;
    private static float zoneWidth;
    private static float stamina;
    /** The fish's latest pull (tension per tick). */
    private static float pull;
    /** True while the fish is making a run. */
    private static boolean running;
    /** When the current run started (for the splash timing). */
    private static long runStart;
    /** Line out (blocks), as sent, as shown (eased), and the most there's been this fight (a full spool). */
    private static float lineLeft;
    private static float shownLine;
    private static float maxLine;
    /** Shown values, eased toward the latest ones. */
    private static float shownTension;
    private static float shownZone;
    private static float shownStamina;
    /** This client's own copy of the fight (null when not fighting), and the next step it will play. */
    private static LineFight sim;
    private static int simStep;
    /** Right-click as it was over the last REEL_DELAY steps, waiting to reach the reel. */
    private static final boolean[] delayedReel = new boolean[REEL_DELAY];
    /** Ticks in a row the player has had no bobber on this side. */
    private static int noHookTicks;
    /** The reel state last sent to the server, and ticks since. */
    private static boolean sentReeling;
    private static int sinceSent;
    private static long lastFrame;
    /** After a snap or thrown hook: the message and until when it shows. */
    private static String endMessage;
    private static int endColour;
    private static long endUntil;

    /** The fight starting, or how it ended (main thread). The server has the last word on how it ended. */
    public static void receive(MessageFight message) {
        long now = Minecraft.getSystemTime();
        if (message.state == MessageFight.FIGHTING) {
            FishiesFood[] foods = FishiesFood.values();
            food = message.food;
            // The same fight the server plays (same fish, size, distance and seed), played here as the angler reels.
            sim = new LineFight(
                FightProfile.of(message.food >= 0 && message.food < foods.length ? foods[message.food] : null),
                message.size,
                message.distance,
                new Random(message.seed));
            simStep = 0;
            Arrays.fill(delayedReel, false);
            sinceSent = 0;
            noHookTicks = 0;
            active = true;
            running = false;
            copySim();
            shownLine = lineLeft;
            maxLine = lineLeft;
            shownTension = tension;
            shownZone = zoneCenter;
            shownStamina = stamina;
            return;
        }
        active = false;
        sim = null;
        if (message.state == MessageFight.SNAPPED) {
            endMessage = StatCollector.translateToLocal("fishies.fight.snapped");
            endColour = 0xFF6A5A;
            endUntil = now + 2500;
        } else if (message.state == MessageFight.THROWN) {
            endMessage = StatCollector.translateToLocal("fishies.fight.thrown");
            endColour = 0xC8C8C8;
            endUntil = now + 2500;
        }
    }

    /** The shown fight values, from the local copy of the fight. */
    private static void copySim() {
        tension = sim.tension;
        zoneCenter = sim.zoneCenter;
        zoneWidth = sim.zoneWidth;
        stamina = sim.stamina;
        pull = sim.pull;
        if (sim.isSurging() && !running) {
            runStart = Minecraft.getSystemTime();
        }
        running = sim.isSurging();
        lineLeft = sim.getLineLeft();
        maxLine = Math.max(maxLine, lineLeft);
    }

    /**
     * Plays one step of the fight a tick, and tells the server the reel input for it (the moment it changes, and every
     * other step otherwise, which tells the server how far we've got). The server plays the same steps as these inputs
     * arrive, so a laggy connection only delays its copy. A snap or a thrown hook shows at once; the server confirms.
     */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !active || sim == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            active = false;
            sim = null;
            return;
        }
        if (mc.isGamePaused()) {
            return; // the server isn't playing on either while the game is paused
        }
        // The client can lose sight of the bobber for a moment (the server stops tracking it when a run takes it far
        // out). The fight goes on meanwhile, and the server has the last word on how it ends; only give up on it after
        // a few seconds without a bobber.
        if (mc.thePlayer.fishEntity == null) {
            if (++noHookTicks > 100) {
                active = false;
                sim = null;
                return;
            }
        } else {
            noHookTicks = 0;
        }
        boolean held = isReelHeld();
        int slot = simStep % REEL_DELAY;
        // The reel follows your hand REEL_DELAY ticks late, except that letting go in the red works at once (so letting
        // go still always saves the line).
        boolean reeling = delayedReel[slot] && (held || sim.tension < LineFight.RED);
        delayedReel[slot] = held;
        boolean send = simStep == 0 || reeling != sentReeling || ++sinceSent >= 2;
        if (send) {
            sentReeling = reeling;
            sinceSent = 0;
            FishiesNetwork.CHANNEL.sendToServer(new MessageReel(reeling, simStep));
        }
        LineFight.Result result = sim.step(reeling);
        ++simStep;
        copySim();
        if (result != LineFight.Result.FIGHTING) {
            if (!send) {
                // The server needs this last step's input to play it too.
                FishiesNetwork.CHANNEL.sendToServer(new MessageReel(reeling, simStep - 1));
            }
            active = false;
            sim = null;
            if (result == LineFight.Result.SNAPPED || result == LineFight.Result.THROWN) {
                boolean snapped = result == LineFight.Result.SNAPPED;
                endMessage = StatCollector.translateToLocal(snapped ? "fishies.fight.snapped" : "fishies.fight.thrown");
                endColour = snapped ? 0xFF6A5A : 0xC8C8C8;
                endUntil = Minecraft.getSystemTime() + 2500;
            }
        }
    }

    private static boolean isReelHeld() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.currentScreen == null && mc.gameSettings.keyBindUseItem.getIsKeyPressed();
    }

    /** No crosshair while the bobber is out (there's nothing to aim at). */
    @SubscribeEvent
    public void onOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer != null && mc.thePlayer.fishEntity != null) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        long now = Minecraft.getSystemTime();
        float dt = Math.min(0.1F, (now - lastFrame) / 1000.0F);
        lastFrame = now;

        int x = event.resolution.getScaledWidth() / 2 - BAR_W / 2;
        int y = event.resolution.getScaledHeight() - 74;
        FontRenderer font = mc.fontRenderer;

        // (The bar stays up through a brief loss of the bobber; see onClientTick.)
        if (active && mc.thePlayer == null) {
            active = false;
            sim = null;
        }
        if (!active) {
            if (endMessage != null && now < endUntil) {
                font.drawStringWithShadow(
                    endMessage,
                    x + BAR_W / 2 - font.getStringWidth(endMessage) / 2,
                    y + 6,
                    endColour);
            }
            return;
        }

        // The marker follows your hand right away (reeling tightens, letting go relaxes) plus the fish's latest pull,
        // while being drawn back to the fight's real tension, which is REEL_DELAY behind your hand: the bounce.
        boolean held = isReelHeld();
        float perTick = (held ? LineFight.REEL_RATE : -LineFight.RELAX_RATE) + pull;
        float next = shownTension + perTick * 20.0F * dt;
        shownTension = Math.max(0.0F, Math.min(1.0F, next));
        shownTension += (tension - shownTension) * Math.min(1.0F, dt * 12.0F);
        float ease = Math.min(1.0F, dt * 20.0F);
        shownZone += (zoneCenter - shownZone) * ease;
        shownStamina += (stamina - shownStamina) * ease;
        shownLine += (lineLeft - shownLine) * ease;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        // "Fish on!", or an orange "It's running!" while it runs (the species stays a mystery until it's landed)
        String name = StatCollector.translateToLocal(running ? "fishies.fight.running" : "fishies.fight.fishon");
        font.drawStringWithShadow(name, x, y, running ? RUNNING : TEXT);
        String hint = StatCollector.translateToLocal("fishies.fight.hint");
        font.drawStringWithShadow(hint, x + BAR_W - font.getStringWidth(hint), y, TEXT_HINT);

        // The bar
        int barY = y + 11;
        int barH = 8;
        Gui.drawRect(x - 1, barY - 1, x + BAR_W + 1, barY + barH + 1, BAR_EDGE);
        Gui.drawRect(x, barY, x + BAR_W, barY + barH, BAR_BG);
        Gui.drawRect(x, barY, x + at(LineFight.SLACK), barY + barH, SLACK);
        Gui.drawRect(x + at(LineFight.RED), barY, x + BAR_W, barY + barH, RED);
        boolean inZone = Math.abs(shownTension - shownZone) <= zoneWidth * 0.5F;
        int zoneLeft = at(shownZone - zoneWidth * 0.5F);
        int zoneRight = at(shownZone + zoneWidth * 0.5F);
        Gui.drawRect(x + zoneLeft, barY, x + zoneRight, barY + barH, inZone ? ZONE_IN : ZONE);

        // The tension marker: white, red in the snap zone, blue when slack
        int marker = x + at(shownTension);
        int markerColour = shownTension >= LineFight.RED ? 0xFFFF6A5A
            : shownTension <= LineFight.SLACK ? 0xFF9AB8FF : 0xFFFFFFFF;
        Gui.drawRect(marker - 2, barY - 3, marker + 2, barY + barH + 3, BAR_EDGE);
        Gui.drawRect(marker - 1, barY - 2, marker + 1, barY + barH + 2, markerColour);

        drawTuggingFish(x + BAR_W + 4, barY + 1, now);
        drawSpool(font, x - 16, barY + barH / 2);

        // Stamina, labelled in small print across the middle of the bar
        int stamY = barY + barH + 4;
        int stamH = 5;
        Gui.drawRect(x, stamY, x + BAR_W, stamY + stamH, STAMINA_BG);
        Gui.drawRect(x, stamY, x + Math.round(BAR_W * shownStamina), stamY + stamH, STAMINA);
        String label = StatCollector.translateToLocal("fishies.fight.stamina");
        GL11.glPushMatrix();
        GL11.glTranslatef(x + BAR_W / 2.0F, stamY + 0.5F, 0.0F);
        GL11.glScalef(0.5F, 0.5F, 1.0F);
        font.drawStringWithShadow(label, -font.getStringWidth(label) / 2, 0, TEXT);
        GL11.glPopMatrix();

        GL11.glPopAttrib();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * The little fish at the end of the bar. While it runs, it tugs away from the bar (jerking out and back about three
     * times a second) and water drops flick up off it.
     */
    private static void drawTuggingFish(int x, int y, long now) {
        int tug = 0;
        if (running) {
            double phase = (now - runStart) / 330.0D * Math.PI * 2.0D;
            tug = (int) Math.round((1.0D - Math.cos(phase)) * 2.0D); // 0..4 pixels out
        }
        int fx = x + tug;
        for (int row = 0; row < FISH.length; ++row) {
            for (int col = 0; col < FISH[row].length(); ++col) {
                char c = FISH[row].charAt(col);
                int colour = c == 'B' ? FISH_BODY : c == 'F' ? FISH_FIN : c == 'E' ? FISH_EYE : 0;
                if (colour != 0) {
                    Gui.drawRect(fx + col, y + row, fx + col + 1, y + row + 1, colour);
                }
            }
        }
        if (!running) {
            return;
        }
        // Three drops, each flicking up and out on its own beat
        for (int i = 0; i < 3; ++i) {
            float t = ((now - runStart + i * 220L) % 660L) / 660.0F; // 0..1 through one flick
            int dx = (i == 1 ? 1 : -1) * Math.round(t * (4 + i * 2));
            int dy = -Math.round(t * (7 + i * 2));
            int alpha = Math.round((1.0F - t) * 255.0F);
            if (alpha > 8) {
                int px = fx + 9 + dx;
                int py = y + 1 + dy;
                Gui.drawRect(px, py, px + 1, py + 1, (alpha << 24) | (DROP & 0xFFFFFF));
            }
        }
    }

    /**
     * The spool, centred at (cx, cy): a dark reel with a pale ring of line around it that empties as the line comes in,
     * and the line out written in the middle.
     */
    private static void drawSpool(FontRenderer font, int cx, int cy) {
        float full = Math.max(0.0F, Math.min(1.0F, (shownLine - 1.5F) / Math.max(0.5F, maxLine - 1.5F)));
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        ring(cx, cy, 0.0F, 12.0F, 1.0F, 0x000000);
        ring(cx, cy, 0.0F, 11.0F, 1.0F, 0x3A2A14);
        ring(cx, cy, 7.0F, 10.0F, 1.0F, 0x5A4A30);
        ring(cx, cy, 7.0F, 10.0F, full, 0xE8E0C0);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        String text = ClientFishingLog.formatLineOut(shownLine);
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, cy, 0.0F);
        GL11.glScalef(0.75F, 0.75F, 1.0F);
        font.drawStringWithShadow(text, -font.getStringWidth(text) / 2, -4, TEXT);
        GL11.glPopMatrix();
    }

    /** A ring (or disc, with inner 0) from 12 o'clock clockwise, covering this fraction of the circle. */
    private static void ring(int cx, int cy, float inner, float outer, float fraction, int rgb) {
        if (fraction <= 0.0F) {
            return;
        }
        int segments = Math.max(2, Math.round(40 * fraction));
        Tessellator t = Tessellator.instance;
        t.startDrawing(GL11.GL_TRIANGLE_STRIP);
        t.setColorOpaque_I(rgb);
        for (int i = 0; i <= segments; ++i) {
            double angle = -Math.PI / 2.0D + Math.PI * 2.0D * fraction * i / segments;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            t.addVertex(cx + cos * outer, cy + sin * outer, 0.0D);
            t.addVertex(cx + cos * inner, cy + sin * inner, 0.0D);
        }
        t.draw();
    }

    /** Pixel position along the bar for a value 0-1. */
    private static int at(float value) {
        return Math.round(Math.max(0.0F, Math.min(1.0F, value)) * BAR_W);
    }
}
