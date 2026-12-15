package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Paddlefish: a long grey-blue fish with a flat paddle of a snout as long as its head and body front, a wide mouth,
 * a bending rear section and a shark-like tail. Faces north (-z).
 * Texture 64x32.
 */
public class ModelPaddlefish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer paddle;
    private final ModelRenderer paddleTip;
    private final ModelRenderer rear;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelPaddlefish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-2.0F, -2.0F, -6.0F, 4, 4, 12);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 18, 16);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -6.0F);

        this.paddle = new ModelRenderer(this, 0, 16);
        this.paddle.addBox(-1.0F, -0.5F, -7.0F, 2, 1, 7);
        this.paddle.setRotationPoint(0.0F, 21.5F, -9.0F);

        this.paddleTip = new ModelRenderer(this, 36, 16);
        this.paddleTip.addBox(-1.5F, -0.5F, -3.0F, 3, 1, 3);
        this.paddleTip.setRotationPoint(0.0F, 21.5F, -16.0F);

        this.rear = new ModelRenderer(this, 42, 0);
        this.rear.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 6);
        this.rear.setRotationPoint(0.0F, 21.0F, 6.0F);

        this.tail = new ModelRenderer(this, 32, 0);
        this.tail.addBox(0.0F, -5.0F, 0.0F, 0, 6, 5);
        this.tail.setRotationPoint(0.0F, 0.0F, 6.0F);
        setRotation(this.tail, -0.3F, 0.0F, 0.0F);
        this.rear.addChild(this.tail);

        this.dorsalFin = new ModelRenderer(this, 30, 16);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, -1.5F, 1.0F);
        this.rear.addChild(this.dorsalFin);

        this.analFin = new ModelRenderer(this, 48, 16);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 2);
        this.analFin.setRotationPoint(0.0F, 1.5F, 1.0F);
        this.rear.addChild(this.analFin);

        this.leftFin = new ModelRenderer(this, 52, 16);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 3, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 22.5F, -4.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 52, 16);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 22.5F, -4.0F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.3F);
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
        this.body.render(scale);
        this.head.render(scale);
        this.paddle.render(scale);
        this.paddleTip.render(scale);
        this.rear.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.60F) * amp * 0.55F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.60F - 1.2F) * amp * 0.9F;
        float sway = MathHelper.sin(phase * 0.60F + 1.6F) * amp * 0.08F;
        this.body.rotateAngleY = sway;
        this.head.rotateAngleY = -sway;
        this.paddle.rotateAngleY = -sway;
        this.paddleTip.rotateAngleY = -sway;
        float flap = MathHelper.sin(phase * 0.90F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.30F + flap;
        this.rightFin.rotateAngleZ = -0.30F - flap;
    }
}
