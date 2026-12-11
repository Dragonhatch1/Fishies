package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Cinder carp: a deep, chunky carp with a cooled crust ridged along its back, a thick-lipped mouth, a forked tail
 * and a long dorsal fin. Faces north (-z). Texture 64x32.
 */
public class ModelCinderCarp extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer crust;
    private final ModelRenderer head;
    private final ModelRenderer lip;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelCinderCarp() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-2.0F, -3.0F, -4.0F, 4, 6, 8);
        this.body.setRotationPoint(0.0F, 19.5F, 0.0F);

        this.crust = new ModelRenderer(this, 32, 0);
        this.crust.addBox(-1.5F, -1.0F, -3.0F, 3, 1, 6);
        this.crust.setRotationPoint(0.0F, 16.5F, 0.0F);

        this.head = new ModelRenderer(this, 50, 0);
        this.head.addBox(-1.5F, -2.0F, -3.0F, 3, 4, 3);
        this.head.setRotationPoint(0.0F, 20.0F, -4.0F);

        this.lip = new ModelRenderer(this, 22, 14);
        this.lip.addBox(-1.0F, -0.5F, -1.0F, 2, 1, 1);
        this.lip.setRotationPoint(0.0F, 21.0F, -7.0F);

        this.tail = new ModelRenderer(this, 24, 0);
        this.tail.addBox(0.0F, -3.0F, 0.0F, 0, 6, 4);
        this.tail.setRotationPoint(0.0F, 19.5F, 4.0F);

        this.dorsalFin = new ModelRenderer(this, 0, 14);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 5);
        this.dorsalFin.setRotationPoint(0.0F, 15.5F, -2.0F);

        this.analFin = new ModelRenderer(this, 10, 14);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 2);
        this.analFin.setRotationPoint(0.0F, 22.5F, 1.5F);

        this.leftFin = new ModelRenderer(this, 14, 14);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 22.0F, -3.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.4F);

        this.rightFin = new ModelRenderer(this, 14, 14);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 22.0F, -3.0F);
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
        this.body.render(scale);
        this.crust.render(scale);
        this.head.render(scale);
        this.lip.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.analFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // A slow, heavy stroke.
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.9F) * amp * 0.9F;
        this.body.rotateAngleY = MathHelper.sin(phase * 0.9F - 1.2F) * amp * 0.12F;
        this.crust.rotateAngleY = this.body.rotateAngleY;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        this.lip.rotateAngleY = this.head.rotateAngleY;
        float flap = MathHelper.sin(phase * 1.4F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.4F + flap;
        this.rightFin.rotateAngleZ = -0.4F - flap;
    }
}
