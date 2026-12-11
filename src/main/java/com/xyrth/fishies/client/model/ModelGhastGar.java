package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Ghast gar: a long, pale gar with a needle beak, a body in two jointed halves, and its dorsal and anal fins set
 * far back by the rounded tail. Faces north (-z). Texture 64x32.
 */
public class ModelGhastGar extends ModelBase {

    private final ModelRenderer beak;
    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer rear;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer tail;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelGhastGar() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.beak = new ModelRenderer(this, 48, 0);
        this.beak.addBox(-1.0F, -0.5F, -6.0F, 2, 1, 6);
        this.beak.setRotationPoint(0.0F, 21.5F, -7.0F);

        this.head = new ModelRenderer(this, 0, 11);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.0F, -4.0F);

        this.front = new ModelRenderer(this, 0, 0);
        this.front.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 8);
        this.front.setRotationPoint(0.0F, 21.0F, -4.0F);

        this.rear = new ModelRenderer(this, 22, 0);
        this.rear.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 7);
        this.rear.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.front.addChild(this.rear);

        this.dorsalFin = new ModelRenderer(this, 12, 11);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, -1.0F, 3.0F);
        this.rear.addChild(this.dorsalFin);

        this.analFin = new ModelRenderer(this, 18, 11);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.analFin.setRotationPoint(0.0F, 1.0F, 3.0F);
        this.rear.addChild(this.analFin);

        this.tail = new ModelRenderer(this, 40, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.tail.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.rear.addChild(this.tail);

        this.leftFin = new ModelRenderer(this, 24, 11);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.5F, 22.0F, -2.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 24, 11);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.5F, 22.0F, -2.0F);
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
        this.beak.render(scale);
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
        // A long body: most of the bend is in the rear half.
        this.front.rotateAngleY = MathHelper.sin(phase * 0.8F) * amp * 0.12F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.8F - 1.3F) * amp * 0.35F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.8F - 2.4F) * amp * 0.7F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
        this.beak.rotateAngleY = this.head.rotateAngleY;
        float flap = MathHelper.sin(phase * 1.6F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.3F + flap;
        this.rightFin.rotateAngleZ = -0.3F - flap;
    }
}
