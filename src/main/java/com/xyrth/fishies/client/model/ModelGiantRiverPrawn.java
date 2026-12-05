package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Giant river prawn: segmented body with a nose spike, very long antennae, and two long blue claws. Faces north (-z).
 * Texture 64x32.
 */
public class ModelGiantRiverPrawn extends ModelBase {

    private final ModelRenderer carapace;
    private final ModelRenderer rostrum;
    private final ModelRenderer abdomen1;
    private final ModelRenderer abdomen2;
    private final ModelRenderer tailFan;
    private final ModelRenderer[] claws = new ModelRenderer[2];
    private final ModelRenderer[] antennae = new ModelRenderer[2];
    private final ModelRenderer[][] legs = new ModelRenderer[2][3];

    public ModelGiantRiverPrawn() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.carapace = new ModelRenderer(this, 0, 0);
        this.carapace.addBox(-1.5F, -1.5F, -4.0F, 3, 3, 4);
        this.carapace.setRotationPoint(0.0F, 21.5F, 0.0F);

        this.rostrum = new ModelRenderer(this, 14, 0);
        this.rostrum.addBox(-0.5F, -0.5F, -3.0F, 1, 1, 3);
        this.rostrum.setRotationPoint(0.0F, 20.5F, -4.0F);
        this.rostrum.rotateAngleX = -0.25F;

        this.abdomen1 = new ModelRenderer(this, 0, 7);
        this.abdomen1.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 3);
        this.abdomen1.setRotationPoint(0.0F, 21.5F, 0.0F);

        this.abdomen2 = new ModelRenderer(this, 0, 13);
        this.abdomen2.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 3);
        this.abdomen2.setRotationPoint(0.0F, 21.8F, 3.0F);

        this.tailFan = new ModelRenderer(this, 12, 13);
        this.tailFan.addBox(-1.5F, -0.5F, 0.0F, 3, 1, 2);
        this.tailFan.setRotationPoint(0.0F, 22.6F, 5.8F);

        float[] legZ = { -3.0F, -2.0F, -1.0F };
        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            boolean mirror = side == 1;

            this.claws[side] = new ModelRenderer(this, 22, 0);
            this.claws[side].mirror = mirror;
            this.claws[side].addBox(side == 0 ? 0.0F : -1.0F, -0.5F, -7.0F, 1, 1, 7);
            this.claws[side].setTextureOffset(22, 8)
                .addBox(side == 0 ? -0.5F : -1.5F, -1.0F, -10.0F, 2, 1, 3);
            this.claws[side].setRotationPoint(1.2F * s, 22.3F, -3.5F);
            this.claws[side].rotateAngleY = -0.12F * s;

            this.antennae[side] = new ModelRenderer(this, 38, 0);
            this.antennae[side].mirror = mirror;
            this.antennae[side].addBox(0.0F, 0.0F, -11.0F, 0, 1, 11);
            this.antennae[side].setRotationPoint(0.5F * s, 20.5F, -4.0F);

            for (int i = 0; i < 3; ++i) {
                ModelRenderer leg = new ModelRenderer(this, 38, 12);
                leg.mirror = mirror;
                leg.addBox(side == 0 ? 0.0F : -3.0F, 0.0F, 0.0F, 3, 1, 1);
                leg.setRotationPoint(1.5F * s, 22.3F, legZ[i]);
                this.legs[side][i] = leg;
            }
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.carapace.render(scale);
        this.rostrum.render(scale);
        this.abdomen1.render(scale);
        this.abdomen2.render(scale);
        this.tailFan.render(scale);
        for (int side = 0; side < 2; ++side) {
            this.claws[side].render(scale);
            this.antennae[side].render(scale);
            for (int i = 0; i < 3; ++i) {
                this.legs[side][i].render(scale);
            }
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        // Tail curls gently; antennae sweep slowly; legs step while walking.
        this.abdomen2.rotateAngleX = 0.2F + MathHelper.sin(ageInTicks * 0.06F) * 0.05F;
        this.tailFan.rotateAngleX = 0.45F + MathHelper.sin(ageInTicks * 0.06F - 0.5F) * 0.08F;
        for (int side = 0; side < 2; ++side) {
            float s = side == 0 ? 1.0F : -1.0F;
            float sweep = MathHelper.sin(ageInTicks * 0.05F + side * 1.3F) * 0.15F;
            this.antennae[side].rotateAngleX = -0.25F;
            this.antennae[side].rotateAngleY = (-0.35F + sweep) * s;
            this.claws[side].rotateAngleX = MathHelper.sin(ageInTicks * 0.07F + side) * 0.05F;
            for (int i = 0; i < 3; ++i) {
                float step = MathHelper.cos(limbSwing * 1.8F + i * 2.1F + side * 3.1F) * 0.5F * limbSwingAmount;
                this.legs[side][i].rotateAngleZ = 0.75F * s;
                this.legs[side][i].rotateAngleY = step * s;
            }
        }
    }
}
