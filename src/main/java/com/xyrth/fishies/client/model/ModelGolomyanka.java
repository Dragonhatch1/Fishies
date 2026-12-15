package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Golomyanka: a see-through Baikal oilfish shaped like a tadpole: a big round head-and-body, and a long, slim tail
 * leaving from the top of it in two bending segments, with a thin fin along it and a small fin at the tip. Faces
 * north (-z).
 * Texture 64x32.
 */
public class ModelGolomyanka extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer frontFin;
    private final ModelRenderer frontFinLow;
    private final ModelRenderer rear;
    private final ModelRenderer rearFin;
    private final ModelRenderer tail;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelGolomyanka() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.0F, -2.5F, -5.0F, 4, 5, 5);
        this.head.setRotationPoint(0.0F, 20.0F, -1.0F);

        this.front = new ModelRenderer(this, 18, 0);
        this.front.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 6);
        this.front.setRotationPoint(0.0F, 18.5F, -1.0F);

        this.frontFin = new ModelRenderer(this, 48, 0);
        this.frontFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 6);
        this.frontFin.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.front.addChild(this.frontFin);

        this.frontFinLow = new ModelRenderer(this, 0, 10);
        this.frontFinLow.addBox(0.0F, 0.0F, 0.0F, 0, 1, 6);
        this.frontFinLow.setRotationPoint(0.0F, 1.0F, 0.0F);
        this.front.addChild(this.frontFinLow);

        this.rear = new ModelRenderer(this, 34, 0);
        this.rear.addBox(-0.5F, -0.5F, 0.0F, 1, 1, 6);
        this.rear.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.front.addChild(this.rear);

        this.rearFin = new ModelRenderer(this, 12, 10);
        this.rearFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 6);
        this.rearFin.setRotationPoint(0.0F, -0.5F, 0.0F);
        this.rear.addChild(this.rearFin);

        this.tail = new ModelRenderer(this, 24, 10);
        this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 2);
        this.tail.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.rear.addChild(this.tail);

        this.leftFin = new ModelRenderer(this, 28, 10);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 3, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 21.0F, -4.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.5F);

        this.rightFin = new ModelRenderer(this, 28, 10);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 21.0F, -4.0F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.5F);
    }

    private static void setRotation(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.front.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        float wave = 0.14F + amp;
        this.front.rotateAngleY = MathHelper.sin(phase * 1.40F - 0.0F) * wave * 0.35F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 1.40F - 1.2F) * wave * 0.60F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.40F - 2.4F) * wave * 0.5F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.3F;
        float flap = MathHelper.sin(phase * 1.50F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.50F + flap;
        this.rightFin.rotateAngleZ = -0.50F - flap;
    }
}
