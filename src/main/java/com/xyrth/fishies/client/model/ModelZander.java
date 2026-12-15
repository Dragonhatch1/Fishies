package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Zander: a long, glassy-eyed perch with two back fins (the front one spiny), a forked tail and fangs. Faces north
 * (-z).
 * Texture 64x32.
 */
public class ModelZander extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer rearDorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelZander() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -2.5F, -5.0F, 3, 5, 10);
        this.body.setRotationPoint(0.0F, 20.0F, 0.0F);

        this.head = new ModelRenderer(this, 34, 0);
        this.head.addBox(-1.5F, -2.0F, -4.0F, 3, 4, 4);
        this.head.setRotationPoint(0.0F, 20.5F, -5.0F);

        this.tail = new ModelRenderer(this, 26, 0);
        this.tail.addBox(0.0F, -3.0F, 0.0F, 0, 6, 4);
        this.tail.setRotationPoint(0.0F, 20.0F, 5.0F);

        this.dorsalFin = new ModelRenderer(this, 48, 0);
        this.dorsalFin.addBox(0.0F, -3.0F, 0.0F, 0, 3, 4);
        this.dorsalFin.setRotationPoint(0.0F, 17.5F, -3.0F);

        this.rearDorsalFin = new ModelRenderer(this, 56, 0);
        this.rearDorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.rearDorsalFin.setRotationPoint(0.0F, 17.5F, 1.5F);

        this.analFin = new ModelRenderer(this, 0, 15);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 2);
        this.analFin.setRotationPoint(0.0F, 22.5F, 2.0F);

        this.leftFin = new ModelRenderer(this, 4, 15);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.5F, 22.0F, -4.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.4F);

        this.rightFin = new ModelRenderer(this, 4, 15);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.5F, 22.0F, -4.0F);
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
        this.head.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.rearDorsalFin.render(scale);
        this.analFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.00F) * amp * 1.1F;
        float sway = MathHelper.sin(phase * 1.00F - 1.2F) * amp * 0.18F;
        this.body.rotateAngleY = sway;
        this.head.rotateAngleY = -sway * 0.8F;
        this.dorsalFin.rotateAngleY = sway;
        this.rearDorsalFin.rotateAngleY = sway;
        this.analFin.rotateAngleY = sway;
        float flap = MathHelper.sin(phase * 1.50F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.40F + flap;
        this.rightFin.rotateAngleZ = -0.40F - flap;
    }
}
