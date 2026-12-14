package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * African lungfish: a long, spotted, eel-like fish in three jointed segments, with a low fin along the back and
 * belly of its rear half and long thread-like paired fins. Faces north (-z).
 * Texture 64x32.
 */
public class ModelAfricanLungfish extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer middle;
    private final ModelRenderer middleFin;
    private final ModelRenderer rear;
    private final ModelRenderer rearFin;
    private final ModelRenderer rearFinLow;
    private final ModelRenderer tail;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftPelvic;
    private final ModelRenderer rightPelvic;

    public ModelAfricanLungfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 38, 10);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -9.0F);

        this.front = new ModelRenderer(this, 0, 0);
        this.front.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 7);
        this.front.setRotationPoint(0.0F, 21.5F, -9.0F);

        this.middle = new ModelRenderer(this, 20, 0);
        this.middle.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 7);
        this.middle.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.front.addChild(this.middle);

        this.middleFin = new ModelRenderer(this, 0, 10);
        this.middleFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 7);
        this.middleFin.setRotationPoint(0.0F, -1.5F, 0.0F);
        this.middle.addChild(this.middleFin);

        this.rear = new ModelRenderer(this, 40, 0);
        this.rear.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 6);
        this.rear.setRotationPoint(0.0F, 0.0F, 7.0F);
        this.middle.addChild(this.rear);

        this.rearFin = new ModelRenderer(this, 14, 10);
        this.rearFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 6);
        this.rearFin.setRotationPoint(0.0F, -1.0F, 0.0F);
        this.rear.addChild(this.rearFin);

        this.rearFinLow = new ModelRenderer(this, 26, 10);
        this.rearFinLow.addBox(0.0F, 0.0F, 0.0F, 0, 1, 6);
        this.rearFinLow.setRotationPoint(0.0F, 1.0F, 0.0F);
        this.rear.addChild(this.rearFinLow);

        this.tail = new ModelRenderer(this, 0, 18);
        this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 2);
        this.tail.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.rear.addChild(this.tail);

        this.leftFin = new ModelRenderer(this, 50, 10);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 1, 0, 5);
        this.leftFin.setRotationPoint(1.5F, 22.5F, -7.0F);
        setRotation(this.leftFin, 0.5F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 50, 10);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-1.0F, 0.0F, 0.0F, 1, 0, 5);
        this.rightFin.setRotationPoint(-1.5F, 22.5F, -7.0F);
        setRotation(this.rightFin, 0.5F, 0.0F, -0.3F);

        this.leftPelvic = new ModelRenderer(this, 4, 18);
        this.leftPelvic.addBox(0.0F, 0.0F, 0.0F, 1, 0, 4);
        this.leftPelvic.setRotationPoint(1.0F, 1.5F, 1.0F);
        setRotation(this.leftPelvic, 0.5F, 0.0F, 0.3F);
        this.middle.addChild(this.leftPelvic);

        this.rightPelvic = new ModelRenderer(this, 4, 18);
        this.rightPelvic.mirror = true;
        this.rightPelvic.addBox(-1.0F, 0.0F, 0.0F, 1, 0, 4);
        this.rightPelvic.setRotationPoint(-1.0F, 1.5F, 1.0F);
        setRotation(this.rightPelvic, 0.5F, 0.0F, -0.3F);
        this.middle.addChild(this.rightPelvic);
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
        this.front.rotateAngleY = MathHelper.sin(phase * 0.50F - 0.0F) * wave * 0.25F;
        this.middle.rotateAngleY = MathHelper.sin(phase * 0.50F - 1.2F) * wave * 0.45F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.50F - 2.4F) * wave * 0.60F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.50F - 3.6F) * wave * 0.5F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
        float flap = MathHelper.sin(phase * 0.75F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.30F + flap;
        this.rightFin.rotateAngleZ = -0.30F - flap;
    }
}
