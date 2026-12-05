package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Heavy, deep-bodied carp with a tall dorsal fin. Faces north (-z). Texture 64x32. */
public class ModelCarp extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelCarp() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-2.0F, -2.0F, -5.0F, 4, 4, 10);
        this.body.setRotationPoint(0.0F, 20.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 14);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.0F, -5.0F);

        this.tail = new ModelRenderer(this, 28, 0);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 5);
        this.tail.setRotationPoint(0.0F, 20.5F, 5.0F);

        this.dorsalFin = new ModelRenderer(this, 38, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, -3.0F, 0, 2, 6);
        this.dorsalFin.setRotationPoint(0.0F, 18.5F, 0.0F);

        this.analFin = new ModelRenderer(this, 50, 2);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 2);
        this.analFin.setRotationPoint(0.0F, 22.5F, 2.0F);

        this.leftFin = new ModelRenderer(this, 50, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 22.0F, -3.0F);

        this.rightFin = new ModelRenderer(this, 50, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 22.0F, -3.0F);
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

        // Slow, heavy strokes; side fins paddle.
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.7F) * amp * 1.1F;
        this.body.rotateAngleY = MathHelper.sin(phase * 0.7F - 1.2F) * amp * 0.2F;
        this.head.rotateAngleY = -this.body.rotateAngleY;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        float paddle = MathHelper.sin(phase * 0.7F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.3F + paddle;
        this.rightFin.rotateAngleZ = -0.3F - paddle;
    }
}
