package com.xyrth.fishies.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.Fishies;

/** Renders a walking crustacean (crab, prawn, crayfish, tadpole shrimp). Dead ones flip onto their backs. */
public class RenderCrustacean extends RenderLiving {

    private final ResourceLocation texture;
    private final float scale;

    public RenderCrustacean(ModelBase model, String textureName, float scale) {
        super(model, 0.35F * scale);
        this.texture = new ResourceLocation(Fishies.MODID, "textures/entity/" + textureName + ".png");
        this.scale = scale;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.texture;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(this.scale, this.scale, this.scale);
    }

    @Override
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        return 180.0F;
    }
}
