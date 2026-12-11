package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Blind cave eel: a long, round, eyeless tube in three jointed segments behind a small pointed head, with a low fin
 * running round the rear of the body to the tip. It swims with a travelling S-wave down the whole body. Faces north
 * (-z). Texture 64x32.
 */
public class ModelCaveEel extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer front;
    private final ModelRenderer middle;
    private final ModelRenderer rear;
    private final ModelRenderer middleFin;
    private final ModelRenderer rearFin;

    public ModelCaveEel() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-1.0F, -1.0F, -3.0F, 2, 2, 3);
        this.head.setRotationPoint(0.0F, 22.0F, -8.0F);

        this.front = new ModelRenderer(this, 0, 5);
        this.front.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 6);
        this.front.setRotationPoint(0.0F, 22.0F, -8.0F);

        this.middle = new ModelRenderer(this, 16, 5);
        this.middle.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 6);
        this.middle.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.front.addChild(this.middle);

        this.rear = new ModelRenderer(this, 32, 5);
        this.rear.addBox(-0.5F, -1.0F, 0.0F, 1, 2, 6);
        this.rear.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.middle.addChild(this.rear);

        // The fin: a thin seam along the middle segment, deepening along the rear to the tip.
        this.middleFin = new ModelRenderer(this, 12, 13);
        this.middleFin.addBox(0.0F, -2.0F, 0.0F, 0, 4, 6);
        this.middle.addChild(this.middleFin);

        this.rearFin = new ModelRenderer(this, 0, 13);
        this.rearFin.addBox(0.0F, -2.0F, 0.0F, 0, 4, 6);
        this.rear.addChild(this.rearFin);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.front.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // A wave travelling from head to tail; each joint bends a beat later and a little more.
        float wave = 0.12F + amp;
        this.front.rotateAngleY = MathHelper.sin(phase * 0.7F) * wave * 0.25F;
        this.middle.rotateAngleY = MathHelper.sin(phase * 0.7F - 1.2F) * wave * 0.45F;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.7F - 2.4F) * wave * 0.6F;
        this.head.rotateAngleY = -this.front.rotateAngleY * 0.8F;
    }
}
