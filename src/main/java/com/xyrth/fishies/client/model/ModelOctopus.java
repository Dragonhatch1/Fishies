package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Cave octopus: a rounded mantle leaning back over a head with two eyes, and eight arms that splay out around it. The
 * arms ripple as it drifts and sweep back behind it when it swims off. Faces north (-z). Texture 64x32.
 */
public class ModelOctopus extends ModelBase {

    private static final int ARMS = 8;

    private final ModelRenderer head;
    private final ModelRenderer mantle;
    private final ModelRenderer[] arms = new ModelRenderer[ARMS];

    public ModelOctopus() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 0, 12);
        this.head.addBox(-2.5F, -3.0F, -2.5F, 5, 3, 5);
        this.head.setRotationPoint(0.0F, 19.0F, 0.0F);

        this.mantle = new ModelRenderer(this, 0, 0);
        this.mantle.addBox(-3.0F, -6.0F, -3.0F, 6, 6, 6);
        this.mantle.setRotationPoint(0.0F, 16.5F, 1.0F);

        for (int k = 0; k < ARMS; ++k) {
            double a = k * Math.PI * 2.0D / ARMS + Math.PI / ARMS;
            ModelRenderer arm = new ModelRenderer(this, 24, 0);
            arm.addBox(-0.5F, 0.0F, -0.5F, 1, 5, 1);
            arm.setRotationPoint((float) Math.cos(a) * 2.0F, 19.0F, (float) Math.sin(a) * 2.0F);
            this.arms[k] = arm;
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.mantle.render(scale);
        for (ModelRenderer arm : this.arms) {
            arm.render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // The mantle leans back and bobs a little as it breathes.
        this.mantle.rotateAngleX = -0.4F - amp * 0.4F + MathHelper.sin(ageInTicks * 0.1F) * 0.05F;

        for (int k = 0; k < ARMS; ++k) {
            double a = k * Math.PI * 2.0D / ARMS + Math.PI / ARMS;
            // Splayed out, rippling one after another; swimming pulls them in and sweeps them back.
            float splay = 0.9F - amp * 0.5F + MathHelper.sin(ageInTicks * 0.12F + k * 0.8F) * 0.2F;
            this.arms[k].rotateAngleZ = -splay * (float) Math.cos(a);
            this.arms[k].rotateAngleX = splay * (float) Math.sin(a) + amp * 0.9F;
        }
    }
}
