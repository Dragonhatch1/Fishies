package com.xyrth.fishies.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.client.render.RenderSwimmingFish;
import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.item.ItemPolarizedSunglasses;
import com.xyrth.fishies.spawn.FishLiquid;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Polarized Sunglasses, client side. While worn, every lava fish within RANGE (24) blocks that's
 * swimming in lava, with nothing solid between it and your eyes, shows as a soft glowing outline through the lava. The
 * fish itself stays hidden. Also a faint amber tint over the screen and the glasses in the top right corner.
 *
 * <p>
 * How the outline is drawn, after the world: first the fish's shape is written into the depth buffer at the very
 * front (but not drawn), then slightly bigger copies of the shape are drawn in a warm glow colour, which only show
 * where the shape itself isn't. So only a rim round the fish glows. The hand is drawn afterwards, after Minecraft
 * clears the depth buffer, so nothing else is affected.
 */
public class SunglassesGlow {

    /** Lava fish within this many blocks glow through the lava. */
    private static final double RANGE = 24.0D;

    private static final ResourceLocation ICON = new ResourceLocation(
        Fishies.MODID,
        "textures/items/polarized_sunglasses.png");
    /**
     * The glow rims: how far each reaches out from the fish (blocks), and how strong it is. Widest and faintest last.
     */
    private static final float[] RIM_REACH = { 0.03F, 0.06F, 0.1F };
    private static final float[] RIM_ALPHA = { 0.35F, 0.18F, 0.08F };
    /** Glow colour: a warm pale yellow. */
    private static final float GLOW_R = 1.0F, GLOW_G = 0.9F, GLOW_B = 0.6F;
    /** Re-check whether a fish can be seen (a ray through the blocks) every this many ticks. */
    private static final int SIGHT_CHECK_TICKS = 5;

    /** Entity id -> {last tick checked, 1 if in sight}. */
    private final Map<Integer, long[]> sight = new HashMap<Integer, long[]>();
    private boolean worn;
    private long wornCheckedTick = -1;

    private boolean isWorn(Minecraft mc) {
        long tick = mc.theWorld.getTotalWorldTime();
        if (tick != this.wornCheckedTick) {
            this.wornCheckedTick = tick;
            this.worn = ItemPolarizedSunglasses.isWornBy(mc.thePlayer);
            if (tick % 200 == 0) {
                this.sight.clear(); // forget fish that have gone
            }
        }
        return this.worn;
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || !isWorn(mc)) {
            return;
        }
        List<EntitySwimmingFish> glowing = findGlowingFish(mc, event.partialTicks);
        if (glowing.isEmpty()) {
            return;
        }

        float pt = event.partialTicks;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_BLEND);
        // Mixed into the lava, not added on top of it (lava is already near full brightness, so adding blows out).
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        for (EntitySwimmingFish fish : glowing) {
            Render render = RenderManager.instance.getEntityRenderObject(fish);
            if (!(render instanceof RenderSwimmingFish)) {
                continue;
            }
            double x = fish.lastTickPosX + (fish.posX - fish.lastTickPosX) * pt - RenderManager.renderPosX;
            double y = fish.lastTickPosY + (fish.posY - fish.lastTickPosY) * pt - RenderManager.renderPosY;
            double z = fish.lastTickPosZ + (fish.posZ - fish.lastTickPosZ) * pt - RenderManager.renderPosZ;
            float yaw = fish.prevRotationYaw + (fish.rotationYaw - fish.prevRotationYaw) * pt;
            // No red hurt flash in the outline.
            int hurt = fish.hurtTime;
            int death = fish.deathTime;
            fish.hurtTime = 0;
            fish.deathTime = 0;
            try {
                // 1. The fish's shape, at the very front of the depth buffer, not drawn.
                GL11.glDepthRange(0.0D, 0.0D);
                GL11.glDepthFunc(GL11.GL_ALWAYS);
                GL11.glDepthMask(true);
                GL11.glColorMask(false, false, false, false);
                RenderSwimmingFish.outlineScale = 1.0F;
                render.doRender(fish, x, y, z, yaw, pt);

                // 2. Bigger copies in the glow colour: they only land outside the shape.
                GL11.glColorMask(true, true, true, true);
                GL11.glDepthMask(false);
                GL11.glDepthFunc(GL11.GL_LESS);
                float length = Math.max(0.2F, fish.width);
                for (int k = 0; k < RIM_REACH.length; ++k) {
                    RenderSwimmingFish.outlineScale = 1.0F + RIM_REACH[k] * 2.0F / length;
                    GL11.glColor4f(GLOW_R, GLOW_G, GLOW_B, RIM_ALPHA[k]);
                    GL11.glDepthMask(false);
                    render.doRender(fish, x, y, z, yaw, pt);
                }
            } finally {
                RenderSwimmingFish.outlineScale = 0.0F;
                fish.hurtTime = hurt;
                fish.deathTime = death;
            }
        }

        GL11.glDepthRange(0.0D, 1.0D);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDepthMask(true);
        GL11.glColorMask(true, true, true, true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
    }

    /** Lava fish in range, in lava, with no solid block between them and the player's eyes. */
    private List<EntitySwimmingFish> findGlowingFish(Minecraft mc, float pt) {
        List<EntitySwimmingFish> out = new ArrayList<EntitySwimmingFish>();
        EntityPlayer player = mc.thePlayer;
        double range = RANGE;
        long tick = mc.theWorld.getTotalWorldTime();
        Vec3 eye = Vec3.createVectorHelper(
            player.lastTickPosX + (player.posX - player.lastTickPosX) * pt,
            player.lastTickPosY + (player.posY - player.lastTickPosY) * pt + player.getEyeHeight(),
            player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * pt);
        List<?> nearby = mc.theWorld
            .getEntitiesWithinAABB(EntitySwimmingFish.class, player.boundingBox.expand(range, range, range));
        for (Object o : nearby) {
            EntitySwimmingFish fish = (EntitySwimmingFish) o;
            if (fish.getLiquid() != FishLiquid.LAVA || !fish.isInWater()
                || !fish.isEntityAlive()
                || fish.getDistanceSqToEntity(player) > range * range) {
                continue;
            }
            long[] seen = this.sight.get(fish.getEntityId());
            if (seen == null || tick - seen[0] >= SIGHT_CHECK_TICKS) {
                Vec3 middle = Vec3.createVectorHelper(fish.posX, fish.posY + fish.height * 0.5D, fish.posZ);
                // Lava has no collision box, so the ray passes through it and only stops at solid blocks.
                // The ray trace moves the start vector along as it steps, so each fish needs its own copy of the eye.
                Vec3 start = Vec3.createVectorHelper(eye.xCoord, eye.yCoord, eye.zCoord);
                boolean clear = mc.theWorld.func_147447_a(start, middle, false, true, false) == null;
                seen = new long[] { tick, clear ? 1 : 0 };
                this.sight.put(fish.getEntityId(), seen);
            }
            if (seen[1] == 1) {
                out.add(fish);
            }
        }
        return out;
    }

    /** A faint amber tint over the screen, and the glasses in the top right corner. */
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !Config.sunglassesOverlay) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || !isWorn(mc)) {
            return;
        }
        ScaledResolution res = event.resolution;
        int w = res.getScaledWidth();
        int h = res.getScaledHeight();
        Gui.drawRect(0, 0, w, h, 0x18784614);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(ICON);
        int x = w - 20;
        int y = 4;
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + 16, 0, 0, 1);
        t.addVertexWithUV(x + 16, y + 16, 0, 1, 1);
        t.addVertexWithUV(x + 16, y, 0, 1, 0);
        t.addVertexWithUV(x, y, 0, 0, 0);
        t.draw();
        GL11.glDisable(GL11.GL_BLEND);
    }
}
