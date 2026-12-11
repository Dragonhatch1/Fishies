package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Leech lamprey: a long eel in three jointed segments with a round, toothed sucker disc for a mouth, a low fin down
 * the rear and a small tail fin. Faces north (-z). Texture 64x32.
 */
public class ModelLeechLamprey extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer sucker;
    private final ModelRenderer front;
    private final ModelRenderer middle;
    private final ModelRenderer rear;
    private final ModelRenderer rearFin;
    private final ModelRenderer tail;

    public ModelLeechLamprey() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 18, 9);
        this.head.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 2);
        this.head.setRotationPoint(0.0F, 21.0F, -7.0F);

        this.sucker = new ModelRenderer(this, 26, 9);
        this.sucker.addBox(-1.5F, -1.5F, -1.0F, 3, 3, 1);
        this.sucker.setRotationPoint(0.0F, 0.0F, -2.0F);
        this.head.addChild(this.sucker);

        this.front = new ModelRenderer(this, 0, 0);
        this.front.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 7);
        this.front.setRotationPoint(0.0F, 21.0F, -7.0F);

        this.middle = new ModelRenderer(this, 18, 0);
        this.middle.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 7);
        this.middle.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.front.addChild(this.middle);

        this.rear = new ModelRenderer(this, 36, 0);
        this.rear.addBox(-0.5F, -1.0F, 0.0F, 1, 2, 7);
        this.rear.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.middle.addChild(this.rear);

        this.rearFin = new ModelRenderer(this, 0, 9);
        this.rearFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 7);
        this.rearFin.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.rear.addChild(this.rearFin);

        this.tail = new ModelRenderer(this, 14, 9);
        this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 2);
        this.tail.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.rear.addChild(this.tail);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.front.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        float wave = 0.14F + amp;
        this.front.rotateAngleY = MathHelper.sin(phase * 0.75F) * wave * 0.25F;
        this.middle.rotateAngleY = MathHelper.sin(phase * 0.75F - 1.2F) * wave * 0.45F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.75F - 2.4F) * wave * 0.6F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.75F - 3.4F) * wave * 0.4F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
        // The sucker disc pulses.
        this.sucker.rotateAngleX = MathHelper.sin(ageInTicks * 0.3F) * 0.12F;
    }
}
