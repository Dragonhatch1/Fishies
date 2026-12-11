package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Magma minnow: a small, slim lava fish with a forked tail, a little dorsal fin and two pectoral fins. Faces north
 * (-z). Texture 32x32.
 */
public class ModelMagmaMinnow extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelMagmaMinnow() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -1.5F, -2.5F, 2, 3, 5);
        this.body.setRotationPoint(0.0F, 21.5F, 0.0F);

        this.head = new ModelRenderer(this, 20, 0);
        this.head.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 2);
        this.head.setRotationPoint(0.0F, 21.5F, -2.5F);

        this.tail = new ModelRenderer(this, 14, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 3);
        this.tail.setRotationPoint(0.0F, 21.5F, 2.5F);

        this.dorsalFin = new ModelRenderer(this, 28, 0);
        this.dorsalFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 2);
        this.dorsalFin.setRotationPoint(0.0F, 20.0F, -0.5F);

        this.analFin = new ModelRenderer(this, 0, 8);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 1);
        this.analFin.setRotationPoint(0.0F, 23.0F, 1.0F);

        this.leftFin = new ModelRenderer(this, 2, 8);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 1, 0, 1);
        this.leftFin.setRotationPoint(1.0F, 22.0F, -1.5F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 2, 8);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-1.0F, 0.0F, 0.0F, 1, 0, 1);
        this.rightFin.setRotationPoint(-1.0F, 22.0F, -1.5F);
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
        // Quick, darting strokes.
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.5F) * amp * 1.3F;
        this.body.rotateAngleY = MathHelper.sin(phase * 1.5F - 1.2F) * amp * 0.2F;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        float flap = MathHelper.sin(phase * 2.0F) * 0.35F;
        this.leftFin.rotateAngleZ = 0.3F + flap;
        this.rightFin.rotateAngleZ = -0.3F - flap;
    }
}
