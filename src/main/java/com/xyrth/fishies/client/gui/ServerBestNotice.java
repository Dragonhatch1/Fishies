package com.xyrth.fishies.client.gui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.ServerRecords;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The on-screen record announcement everyone sees: the Royal crown bobbing over a big gold "SERVER BIGGEST!" or
 * "SERVER SMALLEST!", who
 * caught what and how heavy, and the fish itself swimming underneath. It pops in, stays about five seconds and fades
 * out, with a firework twinkle.
 *
 * <p>
 * Like BetterQuesting's notices, it waits until no screen is open, and several in a row play one after another.
 * Register on the Forge bus (drawing) and the FML bus (ticking).
 */
public class ServerBestNotice {

    /** Seconds on screen, the pop-in at the start and the fade at the end. */
    private static final float DURATION = 6.0F;
    private static final float POP_IN = 0.5F;
    private static final float FADE_OUT = 0.9F;
    /** More than this many waiting (a burst of records) and the oldest are dropped. */
    private static final int MAX_QUEUED = 8;

    private static final int GOLD = 0xFFCC33;
    private static final int GOLD_SHADOW = 0x5A3A00;
    private static final int[] CROWN_COLOURS = { 0xFFFFF4C2, 0xFFF5C542, 0xFF2F6F99, 0xFFC0392B, 0xFFA87A12 };
    /** Royal crown: W pearl, G gold, B sapphire, R ruby, D dark gold. Same as the Fishing Log's. */
    private static final String[] CROWN = { "W.W.W.W.W", "G.G.G.G.G", "GGGGGGGGG", "GBGGRGGBG", "GGGGGGGGG",
        "DDDDDDDDD" };

    private static final List<Notice> QUEUE = new ArrayList<Notice>();

    private final Map<FishiesFood, EntitySwimmingFish> models = new EnumMap<FishiesFood, EntitySwimmingFish>(
        FishiesFood.class);
    private World modelWorld;
    private int ticks;

    private static class Notice {

        final ServerRecords.Kind kind;
        final FishiesFood food;
        final String name;
        final float weight;
        long start = -1;

        Notice(ServerRecords.Kind kind, FishiesFood food, String name, float weight) {
            this.kind = kind;
            this.food = food;
            this.name = name;
            this.weight = weight;
        }

        float seconds() {
            return (Minecraft.getSystemTime() - this.start) / 1000.0F;
        }
    }

    /** Queues an announcement: a new Server Biggest or Server Smallest. */
    public static void show(ServerRecords.Kind kind, FishiesFood food, String name, float weight) {
        if (QUEUE.size() >= MAX_QUEUED) {
            QUEUE.remove(0);
        }
        QUEUE.add(new Notice(kind, food, name, weight));
    }

    /** The fish swims in place, turning gently. */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || QUEUE.isEmpty()) {
            return;
        }
        ++this.ticks;
        EntitySwimmingFish fish = model(QUEUE.get(0).food);
        if (fish != null) {
            fish.tickLogDisplay(90.0F + 20.0F * (float) Math.sin(this.ticks * 0.06D));
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || QUEUE.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        Notice notice = QUEUE.get(0);
        if (notice.start < 0) {
            // Wait until the player is back in the game, so nobody misses it behind a screen.
            if (mc.currentScreen != null || mc.isGamePaused()) {
                return;
            }
            notice.start = Minecraft.getSystemTime();
            mc.getSoundHandler()
                .playSound(new TwinkleSound());
        }
        float t = notice.seconds();
        if (t >= DURATION) {
            QUEUE.remove(0);
            return;
        }

        // Pop in (overshoot a little, settle), then hold, then fade and shrink away.
        float pop;
        if (t < POP_IN) {
            float p = t / POP_IN;
            pop = p < 0.7F ? 0.2F + (1.15F - 0.2F) * (p / 0.7F) : 1.15F - 0.15F * ((p - 0.7F) / 0.3F);
        } else {
            pop = 1.0F;
        }
        float alpha = t > DURATION - FADE_OUT ? (DURATION - t) / FADE_OUT : Math.min(1.0F, t / (POP_IN * 0.6F));
        if (alpha < 0.05F) {
            return;
        }
        float bob = (float) Math.sin(t * Math.PI * 2.0D / 1.2D) * 3.0F;

        int width = event.resolution.getScaledWidth();
        int height = event.resolution.getScaledHeight();
        float cx = width / 2.0F;
        float top = height * 0.16F;
        FontRenderer font = mc.fontRenderer;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        // Everything scales about the middle of the title for the pop.
        GL11.glTranslatef(cx, top + 30.0F, 0.0F);
        GL11.glScalef(pop, pop, 1.0F);
        GL11.glTranslatef(-cx, -(top + 30.0F), 0.0F);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        int a = (int) (alpha * 255.0F) << 24;

        // Crown, 3x size, bobbing
        drawCrown(cx - 13.5F, top + bob, 3.0F, alpha);

        // SERVER BEST!, 3x size, gold with a dark gold drop shadow
        String title = StatCollector.translateToLocal(
            notice.kind == ServerRecords.Kind.SMALLEST ? "fishies.notice.title.smallest"
                : "fishies.notice.title.biggest");
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, top + 24.0F, 0.0F);
        GL11.glScalef(3.0F, 3.0F, 1.0F);
        int titleX = -font.getStringWidth(title) / 2;
        font.drawString(title, titleX + 1, 1, a | GOLD_SHADOW);
        font.drawString(title, titleX, 0, a | GOLD);
        GL11.glPopMatrix();

        // Who and what, 1.5x size
        String line = StatCollector.translateToLocalFormatted(
            "fishies.notice.line",
            notice.name,
            ClientFishingLog.formatWeight(notice.weight),
            ClientFishingLog.speciesName(notice.food));
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, top + 56.0F, 0.0F);
        GL11.glScalef(1.5F, 1.5F, 1.0F);
        font.drawStringWithShadow(line, -font.getStringWidth(line) / 2, 0, a | 0xFFFFFF);
        GL11.glPopMatrix();

        // The fish, swimming; it shrinks away as the rest fades.
        float fishScale = t > DURATION - FADE_OUT ? alpha : 1.0F;
        drawFish(notice.food, cx, top + 100.0F + bob, 110.0F * fishScale, 56.0F * fishScale, event.partialTicks);

        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void drawCrown(float x, float y, float px, float alpha) {
        int a = (int) (alpha * 255.0F);
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0F);
        GL11.glScalef(px, px, 1.0F);
        for (int row = 0; row < CROWN.length; ++row) {
            for (int col = 0; col < CROWN[row].length(); ++col) {
                int index = "WGBRD".indexOf(CROWN[row].charAt(col));
                if (index >= 0) {
                    int colour = (CROWN_COLOURS[index] & 0xFFFFFF) | (a << 24);
                    Gui.drawRect(col, row, col + 1, row + 1, colour);
                }
            }
        }
        GL11.glPopMatrix();
    }

    /** A fish for drawing only, made once per world: never spawned. */
    private EntitySwimmingFish model(FishiesFood food) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) {
            return null;
        }
        if (world != this.modelWorld) {
            this.models.clear();
            this.modelWorld = world;
        }
        EntitySwimmingFish fish = this.models.get(food);
        if (fish == null) {
            try {
                fish = (EntitySwimmingFish) food.species.entityClass.getConstructor(World.class)
                    .newInstance(world);
            } catch (Exception e) {
                Fishies.LOG.warn("Server Best notice: couldn't create a " + food.name + " to draw", e);
                return null;
            }
            this.models.put(food, fish);
        }
        return fish;
    }

    /** Draws the live fish model fitted into a box centred on cx, cy, as the Fishing Log does. */
    private void drawFish(FishiesFood food, float cx, float cy, float boxW, float boxH, float partialTicks) {
        EntitySwimmingFish fish = model(food);
        if (fish == null || boxW < 1.0F) {
            return;
        }
        LogModelFit fit = LogModelFit.of(food);
        float scale = Math.min(boxW * 0.9F / fit.length, boxH * 0.75F / fit.height);

        // Clear depth so the world behind never cuts into the fish.
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glPushMatrix();
        GL11.glTranslatef(cx, cy, 100.0F);
        GL11.glScalef(-scale, scale, scale);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GL11.glTranslatef(-fit.centreAlong, -fit.centreHeight, 0.0F);
        float viewY = RenderManager.instance.playerViewY;
        RenderManager.instance.playerViewY = 180.0F;
        RenderManager.instance.renderEntityWithPosYaw(fish, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks);
        RenderManager.instance.playerViewY = viewY;
        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
    }

    /** The firework twinkle, heard at full volume wherever you are. */
    private static class TwinkleSound extends PositionedSound {

        TwinkleSound() {
            super(new ResourceLocation("fireworks.twinkle"));
            this.volume = 1.0F;
            this.field_147663_c = 1.0F; // pitch
            this.xPosF = 0.0F;
            this.yPosF = 0.0F;
            this.zPosF = 0.0F;
            this.repeat = false;
            this.field_147665_h = 0;
            this.field_147666_i = AttenuationType.NONE;
        }
    }
}
