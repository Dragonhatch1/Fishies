package com.xyrth.fishies.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.Fishies;

/** Renders the crawfish. Dead crawfish flip onto their backs. */
public class RenderCrawfish extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Fishies.MODID, "textures/entity/crawfish.png");
    private static final float SCALE = 0.55F;

    public RenderCrawfish(ModelBase model) {
        super(model, 0.2F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(SCALE, SCALE, SCALE);
    }

    @Override
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        return 180.0F;
    }
}
