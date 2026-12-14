package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Blaze eel: a long eel in three jointed segments behind a small head, with a tall flame fin over the front of the
 * back that dies down halfway along, and a low fin under the rear. It swims with a travelling S-wave and its flames
 * flicker. Faces north (-z). Texture 64x32.
 */
public class ModelBlazeEel extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer frontFlame;
    private final ModelRenderer middle;
    private final ModelRenderer middleFlame;
    private final ModelRenderer rear;
    private final ModelRenderer rearFin;
    private final ModelRenderer tail;

    public ModelBlazeEel() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 36, 12);
        this.head.addBox(-1.0F, -1.0F, -3.0F, 2, 2, 3);
        this.head.setRotationPoint(0.0F, 21.0F, -10.0F);

        this.front = new ModelRenderer(this, 28, 0);
        this.front.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 7);
        this.front.setRotationPoint(0.0F, 21.0F, -10.0F);

        this.frontFlame = new ModelRenderer(this, 0, 0);
        this.frontFlame.addBox(0.0F, -5.0F, 0.0F, 0, 5, 7);
        this.frontFlame.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.front.addChild(this.frontFlame);

        this.middle = new ModelRenderer(this, 46, 0);
        this.middle.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 7);
        this.middle.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.front.addChild(this.middle);

        this.middleFlame = new ModelRenderer(this, 14, 0);
        this.middleFlame.addBox(0.0F, -4.0F, 0.0F, 0, 4, 7);
        this.middleFlame.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.middle.addChild(this.middleFlame);

        this.rear = new ModelRenderer(this, 0, 12);
        this.rear.addBox(-0.5F, -1.0F, 0.0F, 1, 2, 7);
        this.rear.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.middle.addChild(this.rear);

        this.rearFin = new ModelRenderer(this, 16, 12);
        this.rearFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 7);
        this.rearFin.setRotationPoint(0.0F, 1.0F, 0.0F);
        this.rear.addChild(this.rearFin);

        this.tail = new ModelRenderer(this, 30, 12);
        this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 3);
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
        // A wave travelling from head to tail; each joint bends a beat later and a little more.
        float wave = 0.14F + amp;
        this.front.rotateAngleY = MathHelper.sin(phase * 0.7F) * wave * 0.25F;
        this.middle.rotateAngleY = MathHelper.sin(phase * 0.7F - 1.2F) * wave * 0.45F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.7F - 2.4F) * wave * 0.6F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.7F - 3.4F) * wave * 0.5F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
        // The flames flicker: a quick, uneven sway.
        this.frontFlame.rotateAngleZ = MathHelper.sin(ageInTicks * 0.9F) * 0.08F
            + MathHelper.sin(ageInTicks * 2.3F) * 0.05F;
        this.middleFlame.rotateAngleZ = MathHelper.sin(ageInTicks * 1.1F + 1.0F) * 0.08F;
    }
}
