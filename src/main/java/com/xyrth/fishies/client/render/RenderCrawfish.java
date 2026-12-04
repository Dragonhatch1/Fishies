package com.xyrth.fishies.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.entity.EntityCrawfish;

/**
 * Renders the crawfish. Dead crawfish flip onto their backs. Blue crawfish use a blue texture plus a faint glow layer,
 * drawn the same way vanilla draws spider eyes (full brightness, added on top), so it shows up in the dark.
 */
public class RenderCrawfish extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Fishies.MODID, "textures/entity/crawfish.png");
    private static final ResourceLocation BLUE_TEXTURE = new ResourceLocation(
        Fishies.MODID,
        "textures/entity/blue_crawfish.png");
    private static final ResourceLocation BLUE_GLOW_TEXTURE = new ResourceLocation(
        Fishies.MODID,
        "textures/entity/blue_crawfish_glow.png");
    private static final float SCALE = 0.55F;

    /** Glow strength: 0 = none, 1 = as bright as spider eyes. */
    private static final float GLOW_STRENGTH = 0.55F;

    /**
     * @param model     the crawfish model
     * @param glowModel a second copy of the model, used to draw the blue crawfish's glow layer
     */
    public RenderCrawfish(ModelBase model, ModelBase glowModel) {
        super(model, 0.2F);
        this.setRenderPassModel(glowModel);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return entity instanceof EntityCrawfish && ((EntityCrawfish) entity).isBlue() ? BLUE_TEXTURE : TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(SCALE, SCALE, SCALE);
    }

    @Override
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        return 180.0F;
    }

    /** Pass 0 on blue crawfish: the glow layer. */
    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || !(entity instanceof EntityCrawfish) || !((EntityCrawfish) entity).isBlue()) {
            return -1;
        }

        this.bindTexture(BLUE_GLOW_TEXTURE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(!entity.isInvisible());

        // Full brightness, whatever the light level.
        char fullBright = 61680;
        OpenGlHelper.setLightmapTextureCoords(
            OpenGlHelper.lightmapTexUnit,
            (float) (fullBright % 65536),
            (float) (fullBright / 65536));
        GL11.glColor4f(GLOW_STRENGTH, GLOW_STRENGTH, GLOW_STRENGTH, 1.0F);
        return 1;
    }
}
