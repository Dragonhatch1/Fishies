package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Goliath tigerfish: a big torpedo-shaped predator with dark stripes along silver sides, a tall pointed red back
 * fin, red paired fins, a little adipose fin, a forked red tail and exposed fangs at the front. Faces north (-z).
 * Built from the mockup's voxels, box for box, in three sections (front, rear and tail) so it bends as it swims.
 * Texture 128x64.
 */
public class ModelGoliathTigerfish extends ModelBase {

    private final ModelRenderer front;
    private final ModelRenderer rear;
    private final ModelRenderer tail;

    public ModelGoliathTigerfish() {
        this.textureWidth = 128;
        this.textureHeight = 64;

        this.front = new ModelRenderer(this);
        this.front.setRotationPoint(0.0F, 19.89F, -1.5F);
        this.front.setTextureOffset(60, 41)
            .addBox(-1.5F, -0.39F, -14.0F, 1, 3, 1);
        this.front.setTextureOffset(64, 41)
            .addBox(0.5F, -0.39F, -14.0F, 1, 3, 1);
        this.front.setTextureOffset(0, 0)
            .addBox(-0.5F, -2.39F, -13.0F, 1, 5, 13);
        this.front.setTextureOffset(28, 0)
            .addBox(-1.5F, -0.39F, -13.0F, 1, 1, 13);
        this.front.setTextureOffset(56, 0)
            .addBox(0.5F, -0.39F, -13.0F, 1, 1, 13);
        this.front.setTextureOffset(84, 0)
            .addBox(-1.5F, 0.61F, -12.0F, 1, 1, 12);
        this.front.setTextureOffset(0, 18)
            .addBox(0.5F, 0.61F, -12.0F, 1, 1, 12);
        this.front.setTextureOffset(26, 18)
            .addBox(-1.5F, -1.39F, -12.0F, 1, 1, 12);
        this.front.setTextureOffset(52, 18)
            .addBox(0.5F, -1.39F, -12.0F, 1, 1, 12);
        this.front.setTextureOffset(78, 18)
            .addBox(-1.5F, -2.39F, -10.0F, 1, 1, 10);
        this.front.setTextureOffset(100, 18)
            .addBox(0.5F, -2.39F, -10.0F, 1, 1, 10);
        this.front.setTextureOffset(0, 31)
            .addBox(-1.5F, 1.61F, -9.0F, 1, 1, 9);
        this.front.setTextureOffset(20, 31)
            .addBox(0.5F, 1.61F, -9.0F, 1, 1, 9);
        this.front.setTextureOffset(40, 31)
            .addBox(-0.5F, -3.39F, -9.0F, 1, 1, 9);
        this.front.setTextureOffset(74, 31)
            .addBox(-0.5F, 2.61F, -8.0F, 1, 1, 8);
        this.front.setTextureOffset(68, 41)
            .addBox(-2.5F, 0.61F, -8.0F, 1, 1, 2);
        this.front.setTextureOffset(74, 41)
            .addBox(1.5F, 0.61F, -8.0F, 1, 1, 2);
        this.front.setTextureOffset(0, 47)
            .addBox(-2.5F, 1.61F, -6.0F, 1, 1, 1);
        this.front.setTextureOffset(4, 47)
            .addBox(1.5F, 1.61F, -6.0F, 1, 1, 1);
        this.front.setTextureOffset(44, 41)
            .addBox(-1.5F, -3.39F, -5.0F, 1, 1, 3);
        this.front.setTextureOffset(52, 41)
            .addBox(0.5F, -3.39F, -5.0F, 1, 1, 3);
        this.front.setTextureOffset(28, 41)
            .addBox(-0.5F, -5.39F, -4.0F, 1, 2, 3);
        this.front.setTextureOffset(8, 47)
            .addBox(-0.5F, -6.39F, -3.0F, 1, 1, 1);

        this.rear = new ModelRenderer(this);
        this.rear.setRotationPoint(0.0F, 19.89F, -1.5F);
        this.rear.setTextureOffset(92, 31)
            .addBox(-1.5F, -2.39F, 0.0F, 3, 5, 2);
        this.rear.setTextureOffset(80, 41)
            .addBox(-0.5F, -3.39F, 0.0F, 1, 1, 2);
        this.rear.setTextureOffset(60, 31)
            .addBox(-0.5F, -1.39F, 2.0F, 1, 4, 6);
        this.rear.setTextureOffset(12, 41)
            .addBox(-1.5F, -1.39F, 2.0F, 1, 3, 3);
        this.rear.setTextureOffset(20, 41)
            .addBox(0.5F, -1.39F, 2.0F, 1, 3, 3);
        this.rear.setTextureOffset(112, 31)
            .addBox(-0.5F, -2.39F, 2.0F, 1, 1, 5);
        this.rear.setTextureOffset(0, 41)
            .addBox(-0.5F, 2.61F, 3.0F, 1, 1, 5);
        this.rear.setTextureOffset(86, 41)
            .addBox(-1.5F, -0.39F, 5.0F, 1, 1, 2);
        this.rear.setTextureOffset(92, 41)
            .addBox(0.5F, -0.39F, 5.0F, 1, 1, 2);
        this.rear.setTextureOffset(12, 47)
            .addBox(-1.5F, -1.39F, 5.0F, 1, 1, 1);
        this.rear.setTextureOffset(16, 47)
            .addBox(0.5F, -1.39F, 5.0F, 1, 1, 1);

        this.tail = new ModelRenderer(this);
        this.tail.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.tail.setTextureOffset(102, 31)
            .addBox(-0.5F, -1.39F, 0.0F, 1, 3, 4);
        this.tail.setTextureOffset(36, 41)
            .addBox(-0.5F, -1.39F, 4.0F, 1, 2, 3);
        this.tail.setTextureOffset(98, 41)
            .addBox(-0.5F, 0.61F, 5.0F, 1, 1, 2);
        this.tail.setTextureOffset(104, 41)
            .addBox(-0.5F, 1.61F, 6.0F, 1, 1, 2);
        this.tail.setTextureOffset(110, 41)
            .addBox(-0.5F, -2.39F, 6.0F, 1, 1, 2);
        this.tail.setTextureOffset(116, 41)
            .addBox(-0.5F, 2.61F, 7.0F, 1, 1, 2);
        this.tail.setTextureOffset(122, 41)
            .addBox(-0.5F, -3.39F, 7.0F, 1, 1, 2);
        this.rear.addChild(this.tail);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.front.render(scale);
        this.rear.render(scale); // also draws the tail
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // The rear section sweeps, the tail follows a beat later; the front sways the other way a little.
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.9F) * amp * 0.5F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.9F - 1.2F) * amp * 0.8F;
        this.front.rotateAngleY = -MathHelper.sin(phase * 0.9F + 0.4F) * amp * 0.08F;
    }
}
