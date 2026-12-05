package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Chinese mitten crab: wide shell, eye stalks, furry "mitten" claws and four legs a side. Faces north (-z). 64x32. */
public class ModelMittenCrab extends ModelBase {

    private final ModelRenderer shell;
    private final ModelRenderer[] eyes = new ModelRenderer[2];
    private final ModelRenderer[] claws = new ModelRenderer[2];
    private final ModelRenderer[][] legs = new ModelRenderer[2][4];

    public ModelMittenCrab() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.shell = new ModelRenderer(this, 0, 0);
        this.shell.addBox(-3.0F, -2.0F, -2.5F, 6, 2, 5);
        this.shell.setRotationPoint(0.0F, 21.5F, 0.0F);

        float[] legZ = { -1.6F, -0.5F, 0.6F, 1.7F };
        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            boolean mirror = side == 1;

            this.eyes[side] = new ModelRenderer(this, 22, 0);
            this.eyes[side].mirror = mirror;
            this.eyes[side].addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1);
            this.eyes[side].setRotationPoint(1.2F * s, 19.5F, -2.2F);

            // Arm and furry mitten in one piece, so they turn together.
            this.claws[side] = new ModelRenderer(this, 26, 0);
            this.claws[side].mirror = mirror;
            this.claws[side].addBox(side == 0 ? 0.0F : -1.0F, -0.5F, -2.0F, 1, 1, 2);
            this.claws[side].setTextureOffset(0, 7)
                .addBox(side == 0 ? -0.5F : -1.5F, -1.5F, -5.0F, 2, 2, 3);
            this.claws[side].setRotationPoint(2.5F * s, 21.0F, -2.5F);
            this.claws[side].rotateAngleY = -0.5F * s;

            for (int i = 0; i < 4; ++i) {
                ModelRenderer leg = new ModelRenderer(this, 32, 0);
                leg.mirror = mirror;
                leg.addBox(side == 0 ? 0.0F : -4.0F, 0.0F, -0.5F, 4, 1, 1);
                leg.setRotationPoint(3.0F * s, 20.5F, legZ[i]);
                this.legs[side][i] = leg;
            }
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.shell.render(scale);
        for (int side = 0; side < 2; ++side) {
            this.eyes[side].render(scale);
            this.claws[side].render(scale);
            for (int i = 0; i < 4; ++i) {
                this.legs[side][i].render(scale);
            }
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            for (int i = 0; i < 4; ++i) {
                // Legs angle down and splay forward/back; alternate legs lift as it scuttles sideways.
                float step = MathHelper.cos(limbSwing * 2.0F + i * 1.6F + side * 3.1F) * 0.4F * limbSwingAmount;
                this.legs[side][i].rotateAngleZ = (0.6F + step) * s;
                this.legs[side][i].rotateAngleY = (-0.15F + i * 0.12F) * s;
            }
            // Claws held up a little, with a slow wave.
            this.claws[side].rotateAngleX = -0.1F + MathHelper.sin(ageInTicks * 0.08F + side) * 0.08F;
        }
    }
}
