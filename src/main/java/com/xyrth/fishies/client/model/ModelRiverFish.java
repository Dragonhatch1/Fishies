package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Streamlined river fish, used for salmon, trout and many of the cold-water fish (each has its own texture and size).
 * The Arctic grayling's version swaps the small dorsal for a tall sail (drawn from its own part of the texture). Faces
 * north (-z). Texture 32x32.
 */
public class ModelRiverFish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer bellyFin;

    public ModelRiverFish() {
        this(false);
    }

    /** sail: a tall, sail-like dorsal fin (the Arctic grayling). */
    public ModelRiverFish(boolean sail) {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -2.0F, -4.0F, 3, 4, 8);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 12);
        this.head.addBox(-1.0F, -1.5F, -3.0F, 2, 3, 3);
        this.head.setRotationPoint(0.0F, 21.0F, -4.0F);

        this.tail = new ModelRenderer(this, 22, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.tail.setRotationPoint(0.0F, 21.0F, 4.0F);

        if (sail) {
            this.dorsalFin = new ModelRenderer(this, 0, 18);
            this.dorsalFin.addBox(0.0F, -4.0F, -2.0F, 0, 4, 5);
        } else {
            this.dorsalFin = new ModelRenderer(this, 10, 12);
            this.dorsalFin.addBox(0.0F, -2.0F, -1.0F, 0, 2, 3);
        }
        this.dorsalFin.setRotationPoint(0.0F, 19.0F, 0.0F);

        this.bellyFin = new ModelRenderer(this, 16, 12);
        this.bellyFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 2);
        this.bellyFin.setRotationPoint(0.0F, 23.0F, 1.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.bellyFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // Whole-body S-curve: the tail sweeps widest, the body follows a beat behind, the head counters.
        this.tail.rotateAngleY = MathHelper.sin(phase) * amp * 1.2F;
        this.body.rotateAngleY = MathHelper.sin(phase - 1.2F) * amp * 0.3F;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.bellyFin.rotateAngleY = this.body.rotateAngleY;
    }
}
