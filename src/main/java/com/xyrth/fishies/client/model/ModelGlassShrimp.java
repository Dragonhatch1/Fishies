package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Glass shrimp: tiny curved body, nose spike, eye stalks and long antennae. Drawn see-through by its renderer. Faces
 * north (-z). Texture 32x32.
 */
public class ModelGlassShrimp extends ModelBase {

    private final ModelRenderer carapace;
    private final ModelRenderer abdomen;
    private final ModelRenderer tailFan;
    private final ModelRenderer rostrum;
    private final ModelRenderer[] antennae = new ModelRenderer[2];
    private final ModelRenderer[] eyes = new ModelRenderer[2];

    public ModelGlassShrimp() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.carapace = new ModelRenderer(this, 0, 0);
        this.carapace.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 3);
        this.carapace.setRotationPoint(0.0F, 22.0F, 0.0F);

        this.abdomen = new ModelRenderer(this, 0, 5);
        this.abdomen.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 4);
        this.abdomen.setRotationPoint(0.0F, 22.0F, 1.0F);

        this.tailFan = new ModelRenderer(this, 12, 0);
        this.tailFan.addBox(-1.0F, -0.5F, 0.0F, 2, 1, 2);
        this.tailFan.setRotationPoint(0.0F, 1.2F, 3.6F);
        this.abdomen.addChild(this.tailFan);

        this.rostrum = new ModelRenderer(this, 12, 3);
        this.rostrum.addBox(-0.5F, -0.5F, -2.0F, 1, 1, 2);
        this.rostrum.setRotationPoint(0.0F, 21.3F, -2.0F);
        this.rostrum.rotateAngleX = -0.2F;

        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            this.antennae[side] = new ModelRenderer(this, 18, 0);
            this.antennae[side].mirror = side == 1;
            this.antennae[side].addBox(0.0F, 0.0F, -6.0F, 0, 1, 6);
            this.antennae[side].setRotationPoint(0.4F * s, 21.3F, -2.0F);

            this.eyes[side] = new ModelRenderer(this, 18, 7);
            this.eyes[side].mirror = side == 1;
            this.eyes[side].addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1);
            this.eyes[side].setRotationPoint(0.8F * s, 21.2F, -1.8F);
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.carapace.render(scale);
        this.abdomen.render(scale); // also draws the tail fan
        this.rostrum.render(scale);
        for (int side = 0; side < 2; ++side) {
            this.antennae[side].render(scale);
            this.eyes[side].render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // Swims by flexing its curved tail up and down.
        this.abdomen.rotateAngleX = 0.3F + MathHelper.sin(phase * 1.5F) * amp * 0.5F;
        this.tailFan.rotateAngleX = 0.2F + MathHelper.sin(phase * 1.5F - 1.0F) * amp * 0.6F;
        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            this.antennae[side].rotateAngleX = -0.3F;
            this.antennae[side].rotateAngleY = (-0.3F + MathHelper.sin(ageInTicks * 0.07F + side) * 0.1F) * s;
        }
    }
}
