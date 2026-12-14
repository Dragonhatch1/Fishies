package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Electric eel: a long, thick eel in three jointed segments with a flat head, no back fin, and one long fin running
 * under the whole body to a small tail. Faces north (-z).
 * Texture 64x32.
 */
public class ModelElectricEel extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer frontFin;
    private final ModelRenderer middle;
    private final ModelRenderer middleFin;
    private final ModelRenderer rear;
    private final ModelRenderer rearFin;
    private final ModelRenderer tail;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelElectricEel() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 48, 11);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -12.0F);

        this.front = new ModelRenderer(this, 0, 0);
        this.front.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 8);
        this.front.setRotationPoint(0.0F, 21.5F, -12.0F);

        this.frontFin = new ModelRenderer(this, 0, 11);
        this.frontFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 8);
        this.frontFin.setRotationPoint(0.0F, 1.5F, 0.0F);
        this.front.addChild(this.frontFin);

        this.middle = new ModelRenderer(this, 22, 0);
        this.middle.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 8);
        this.middle.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.front.addChild(this.middle);

        this.middleFin = new ModelRenderer(this, 16, 11);
        this.middleFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 8);
        this.middleFin.setRotationPoint(0.0F, 1.5F, 0.0F);
        this.middle.addChild(this.middleFin);

        this.rear = new ModelRenderer(this, 44, 0);
        this.rear.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 8);
        this.rear.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.middle.addChild(this.rear);

        this.rearFin = new ModelRenderer(this, 32, 11);
        this.rearFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 8);
        this.rearFin.setRotationPoint(0.0F, 1.0F, 0.0F);
        this.rear.addChild(this.rearFin);

        this.tail = new ModelRenderer(this, 60, 11);
        this.tail.addBox(0.0F, -1.0F, 0.0F, 0, 2, 2);
        this.tail.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.rear.addChild(this.tail);

        this.leftFin = new ModelRenderer(this, 0, 21);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 1, 0, 1);
        this.leftFin.setRotationPoint(1.5F, 22.0F, -11.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.4F);

        this.rightFin = new ModelRenderer(this, 0, 21);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-1.0F, 0.0F, 0.0F, 1, 0, 1);
        this.rightFin.setRotationPoint(-1.5F, 22.0F, -11.0F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.4F);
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
        this.front.rotateAngleY = MathHelper.sin(phase * 0.60F - 0.0F) * wave * 0.25F;
        this.middle.rotateAngleY = MathHelper.sin(phase * 0.60F - 1.2F) * wave * 0.45F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.60F - 2.4F) * wave * 0.60F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.60F - 3.6F) * wave * 0.5F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
        float flap = MathHelper.sin(phase * 0.90F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.40F + flap;
        this.rightFin.rotateAngleZ = -0.40F - flap;
    }
}
