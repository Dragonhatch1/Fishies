package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Tadpole shrimp (Triops): a flat round shield, a segmented tail and two tail filaments. Faces north (-z). 64x32. */
public class ModelTadpoleShrimp extends ModelBase {

    private final ModelRenderer shield;
    private final ModelRenderer tail;
    private final ModelRenderer[] cerci = new ModelRenderer[2];

    public ModelTadpoleShrimp() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        // Main shield plus a narrower front edge, so it looks rounded.
        this.shield = new ModelRenderer(this, 0, 0);
        this.shield.addBox(-3.0F, -1.0F, -3.0F, 6, 1, 6);
        this.shield.setTextureOffset(0, 7)
            .addBox(-2.0F, -1.0F, -4.0F, 4, 1, 1);
        this.shield.setRotationPoint(0.0F, 23.0F, 0.0F);

        this.tail = new ModelRenderer(this, 24, 0);
        this.tail.addBox(-1.0F, -0.5F, 0.0F, 2, 1, 5);
        this.tail.setRotationPoint(0.0F, 23.0F, 2.5F);

        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            this.cerci[side] = new ModelRenderer(this, 24, 6);
            this.cerci[side].mirror = side == 1;
            this.cerci[side].addBox(0.0F, -0.5F, 0.0F, 0, 1, 5);
            this.cerci[side].setRotationPoint(0.5F * s, 0.0F, 5.0F);
            this.tail.addChild(this.cerci[side]);
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.shield.render(scale);
        this.tail.render(scale); // also draws the two filaments
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        // The tail wiggles side to side; faster while it moves.
        float rate = 0.15F + limbSwingAmount * 0.6F;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate) * 0.25F;
        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            this.cerci[side].rotateAngleY = -0.25F * s + MathHelper.sin(ageInTicks * rate - 1.0F) * 0.15F;
        }
    }
}
