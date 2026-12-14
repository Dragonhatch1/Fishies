package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Siberian sturgeon: a long, heavy sturgeon with a tapering pointed snout and four barbels under it, rows of bony
 * plates along its back and both flanks, a jointed rear section, and a shark-like tail whose long upper lobe sweeps
 * up and back. Faces north (-z).
 * Texture 64x64.
 */
public class ModelSiberianSturgeon extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer backPlates;
    private final ModelRenderer leftPlates;
    private final ModelRenderer rightPlates;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer snoutTip;
    private final ModelRenderer barbels;
    private final ModelRenderer rear;
    private final ModelRenderer rearPlates;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer tail;
    private final ModelRenderer tailLow;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftPelvic;
    private final ModelRenderer rightPelvic;

    public ModelSiberianSturgeon() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-3.0F, -2.5F, -8.0F, 6, 5, 16);
        this.body.setRotationPoint(0.0F, 20.5F, 0.0F);

        this.backPlates = new ModelRenderer(this, 0, 21);
        this.backPlates.addBox(-0.5F, -1.0F, -7.0F, 1, 1, 14);
        this.backPlates.setRotationPoint(0.0F, 18.0F, 0.0F);

        this.leftPlates = new ModelRenderer(this, 30, 21);
        this.leftPlates.addBox(0.0F, -0.5F, -7.0F, 1, 1, 14);
        this.leftPlates.setRotationPoint(3.0F, 20.5F, 0.0F);

        this.rightPlates = new ModelRenderer(this, 30, 21);
        this.rightPlates.mirror = true;
        this.rightPlates.addBox(-1.0F, -0.5F, -7.0F, 1, 1, 14);
        this.rightPlates.setRotationPoint(-3.0F, 20.5F, 0.0F);

        this.head = new ModelRenderer(this, 38, 36);
        this.head.addBox(-2.0F, -2.0F, -4.0F, 4, 4, 4);
        this.head.setRotationPoint(0.0F, 21.0F, -8.0F);

        this.snout = new ModelRenderer(this, 16, 49);
        this.snout.addBox(-1.5F, -1.0F, -3.0F, 3, 2, 3);
        this.snout.setRotationPoint(0.0F, 21.5F, -12.0F);

        this.snoutTip = new ModelRenderer(this, 40, 49);
        this.snoutTip.addBox(-0.5F, -0.5F, -3.0F, 1, 1, 3);
        this.snoutTip.setRotationPoint(0.0F, 21.5F, -15.0F);

        this.barbels = new ModelRenderer(this, 22, 57);
        this.barbels.addBox(-1.5F, 0.0F, 0.0F, 3, 2, 0);
        this.barbels.setRotationPoint(0.0F, 22.5F, -13.0F);

        this.rear = new ModelRenderer(this, 0, 36);
        this.rear.addBox(-2.0F, -2.0F, 0.0F, 4, 4, 9);
        this.rear.setRotationPoint(0.0F, 20.5F, 8.0F);

        this.rearPlates = new ModelRenderer(this, 0, 49);
        this.rearPlates.addBox(-0.5F, -1.0F, 0.0F, 1, 1, 7);
        this.rearPlates.setRotationPoint(0.0F, -2.0F, 0.0F);
        this.rear.addChild(this.rearPlates);

        this.dorsalFin = new ModelRenderer(this, 28, 49);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, -3.0F, 5.0F);
        this.rear.addChild(this.dorsalFin);

        this.analFin = new ModelRenderer(this, 48, 49);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 2);
        this.analFin.setRotationPoint(0.0F, 2.0F, 5.0F);
        this.rear.addChild(this.analFin);

        this.tail = new ModelRenderer(this, 26, 36);
        this.tail.addBox(0.0F, -6.0F, 0.0F, 0, 6, 6);
        this.tail.setRotationPoint(0.0F, 0.0F, 9.0F);
        setRotation(this.tail, -0.35F, 0.0F, 0.0F);
        this.rear.addChild(this.tail);

        this.tailLow = new ModelRenderer(this, 34, 49);
        this.tailLow.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.tailLow.setRotationPoint(0.0F, 0.0F, 9.0F);
        this.rear.addChild(this.tailLow);

        this.leftFin = new ModelRenderer(this, 0, 57);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 4, 0, 3);
        this.leftFin.setRotationPoint(3.0F, 22.5F, -6.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 0, 57);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-4.0F, 0.0F, 0.0F, 4, 0, 3);
        this.rightFin.setRotationPoint(-3.0F, 22.5F, -6.0F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.3F);

        this.leftPelvic = new ModelRenderer(this, 14, 57);
        this.leftPelvic.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftPelvic.setRotationPoint(2.0F, 22.5F, 5.0F);
        setRotation(this.leftPelvic, 0.0F, 0.0F, 0.3F);

        this.rightPelvic = new ModelRenderer(this, 14, 57);
        this.rightPelvic.mirror = true;
        this.rightPelvic.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightPelvic.setRotationPoint(-2.0F, 22.5F, 5.0F);
        setRotation(this.rightPelvic, 0.0F, 0.0F, -0.3F);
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
        this.backPlates.render(scale);
        this.leftPlates.render(scale);
        this.rightPlates.render(scale);
        this.head.render(scale);
        this.snout.render(scale);
        this.snoutTip.render(scale);
        this.barbels.render(scale);
        this.rear.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
        this.leftPelvic.render(scale);
        this.rightPelvic.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // A slow, heavy S-sweep: the rear section bends and the tail follows a beat later.
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.45F) * amp * 0.55F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.45F - 1.2F) * amp * 0.9F;
        this.tailLow.rotateAngleY = this.tail.rotateAngleY;
        this.barbels.rotateAngleX = MathHelper.sin(ageInTicks * 0.08F) * 0.15F;
        float paddle = MathHelper.sin(phase * 0.45F + 1.5F) * 0.2F;
        this.leftFin.rotateAngleZ = 0.3F + paddle;
        this.rightFin.rotateAngleZ = -0.3F - paddle;
        this.leftPelvic.rotateAngleZ = 0.3F + paddle * 0.5F;
        this.rightPelvic.rotateAngleZ = -0.3F - paddle * 0.5F;
    }
}
