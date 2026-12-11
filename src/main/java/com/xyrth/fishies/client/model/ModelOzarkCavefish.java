package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Ozark cavefish: slim and ghostly, with a wide, flat, eyeless head, small dorsal and anal fins set far back, and a
 * rounded tail. It hangs almost still, with slow, lazy tail sweeps. Faces north (-z). Texture 32x32.
 */
public class ModelOzarkCavefish extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;

    public ModelOzarkCavefish() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-1.5F, -1.0F, -3.0F, 3, 2, 3);
        this.head.setRotationPoint(0.0F, 22.0F, -4.0F);

        this.body = new ModelRenderer(this, 0, 5);
        this.body.addBox(-1.0F, -1.5F, -4.0F, 2, 3, 8);
        this.body.setRotationPoint(0.0F, 22.0F, 0.0F);

        this.tail = new ModelRenderer(this, 20, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 3);
        this.tail.setRotationPoint(0.0F, 22.0F, 4.0F);

        this.dorsalFin = new ModelRenderer(this, 26, 0);
        this.dorsalFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 2);
        this.dorsalFin.setRotationPoint(0.0F, 20.5F, 1.0F);

        this.analFin = new ModelRenderer(this, 26, 3);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 2);
        this.analFin.setRotationPoint(0.0F, 23.5F, 1.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.body.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.analFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // Slow and lazy, even at rest the tail drifts a little.
        float drift = MathHelper.sin(ageInTicks * 0.05F) * 0.12F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.7F) * amp * 1.0F + drift;
        this.body.rotateAngleY = MathHelper.sin(phase * 0.7F - 1.2F) * amp * 0.2F;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.6F;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
    }
}
