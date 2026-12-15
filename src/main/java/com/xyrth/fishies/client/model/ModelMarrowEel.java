package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Marrow eel: a pale, bony eel in three jointed segments with a ridge of knobbly vertebrae down its back, red gills
 * and a small tail fin. Faces north (-z).
 * Texture 64x32.
 */
public class ModelMarrowEel extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer frontRidge;
    private final ModelRenderer middle;
    private final ModelRenderer middleRidge;
    private final ModelRenderer rear;
    private final ModelRenderer rearFin;
    private final ModelRenderer tail;

    public ModelMarrowEel() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 54, 10);
        this.head.addBox(-1.0F, -1.0F, -3.0F, 2, 2, 3);
        this.head.setRotationPoint(0.0F, 21.0F, -11.0F);

        this.front = new ModelRenderer(this, 0, 0);
        this.front.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 8);
        this.front.setRotationPoint(0.0F, 21.0F, -11.0F);

        this.frontRidge = new ModelRenderer(this, 40, 0);
        this.frontRidge.addBox(-0.5F, -1.0F, 0.0F, 1, 1, 8);
        this.frontRidge.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.front.addChild(this.frontRidge);

        this.middle = new ModelRenderer(this, 20, 0);
        this.middle.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 8);
        this.middle.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.front.addChild(this.middle);

        this.middleRidge = new ModelRenderer(this, 0, 10);
        this.middleRidge.addBox(-0.5F, -1.0F, 0.0F, 1, 1, 8);
        this.middleRidge.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.middle.addChild(this.middleRidge);

        this.rear = new ModelRenderer(this, 18, 10);
        this.rear.addBox(-0.5F, -1.0F, 0.0F, 1, 2, 7);
        this.rear.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.middle.addChild(this.rear);

        this.rearFin = new ModelRenderer(this, 34, 10);
        this.rearFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 7);
        this.rearFin.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.rear.addChild(this.rearFin);

        this.tail = new ModelRenderer(this, 48, 10);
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
        float wave = 0.14F + amp;
        this.front.rotateAngleY = MathHelper.sin(phase * 0.70F - 0.0F) * wave * 0.25F;
        this.middle.rotateAngleY = MathHelper.sin(phase * 0.70F - 1.2F) * wave * 0.45F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.70F - 2.4F) * wave * 0.60F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.70F - 3.6F) * wave * 0.5F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
    }
}
