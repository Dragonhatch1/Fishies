package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Clotfish: a squat, lumpy bottom fish with a broad flat head, lumps along its back, a rounded tail and fins spread
 * flat for sitting on the bottom. Faces north (-z). Texture 64x32.
 */
public class ModelClotfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer lumpFront;
    private final ModelRenderer lumpBack;
    private final ModelRenderer tail;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelClotfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-2.0F, -2.5F, -3.5F, 4, 5, 7);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 30, 0);
        this.head.addBox(-2.0F, -2.0F, -3.0F, 4, 4, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -3.5F);

        this.lumpFront = new ModelRenderer(this, 44, 0);
        this.lumpFront.addBox(-1.0F, -1.0F, -1.0F, 2, 1, 2);
        this.lumpFront.setRotationPoint(0.5F, 18.5F, -1.5F);

        this.lumpBack = new ModelRenderer(this, 44, 0);
        this.lumpBack.addBox(-1.0F, -1.0F, -1.0F, 2, 1, 2);
        this.lumpBack.setRotationPoint(-0.5F, 18.5F, 1.5F);

        this.tail = new ModelRenderer(this, 22, 0);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 4);
        this.tail.setRotationPoint(0.0F, 21.0F, 3.5F);

        this.analFin = new ModelRenderer(this, 52, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 2);
        this.analFin.setRotationPoint(0.0F, 23.5F, 1.5F);

        this.leftFin = new ModelRenderer(this, 56, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 23.0F, -2.5F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.2F);

        this.rightFin = new ModelRenderer(this, 56, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 23.0F, -2.5F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.2F);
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
        this.lumpFront.render(scale);
        this.lumpBack.render(scale);
        this.tail.render(scale);
        this.analFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // A sluggish waddle of a stroke.
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.8F) * amp * 0.9F;
        this.body.rotateAngleY = MathHelper.sin(phase * 0.8F - 1.2F) * amp * 0.15F;
        this.lumpFront.rotateAngleY = this.body.rotateAngleY;
        this.lumpBack.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        float flap = MathHelper.sin(phase * 1.2F) * 0.15F;
        this.leftFin.rotateAngleZ = 0.2F + flap;
        this.rightFin.rotateAngleZ = -0.2F - flap;
    }
}
