package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Glowfin: a compact, deep-bodied cave fish with a blunt head, a tall dorsal fin, a forked tail, and a little glowing
 * lure on a stalk over its forehead that bobs as it swims. Faces north (-z). Texture 32x32.
 */
public class ModelGlowfin extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer lure;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelGlowfin() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -2.5F, -3.0F, 2, 5, 6);
        this.body.setRotationPoint(0.0F, 20.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 11);
        this.head.addBox(-1.0F, -2.0F, -2.0F, 2, 4, 2);
        this.head.setRotationPoint(0.0F, 20.5F, -3.0F);

        this.lure = new ModelRenderer(this, 26, 6);
        this.lure.addBox(0.0F, -3.0F, -1.0F, 0, 3, 1);
        this.lure.setRotationPoint(0.0F, 18.5F, -4.0F);

        this.tail = new ModelRenderer(this, 16, 0);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 3);
        this.tail.setRotationPoint(0.0F, 20.5F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 22, 0);
        this.dorsalFin.addBox(0.0F, -3.0F, 0.0F, 0, 3, 3);
        this.dorsalFin.setRotationPoint(0.0F, 18.0F, -1.0F);

        this.analFin = new ModelRenderer(this, 22, 6);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 2);
        this.analFin.setRotationPoint(0.0F, 23.0F, 0.0F);

        this.leftFin = new ModelRenderer(this, 8, 11);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.0F, 21.5F, -2.0F);

        this.rightFin = new ModelRenderer(this, 8, 11);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.0F, 21.5F, -2.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.lure.render(scale);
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
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.2F) * amp * 1.2F;
        this.body.rotateAngleY = MathHelper.sin(phase * 1.2F - 1.2F) * amp * 0.2F;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        this.lure.rotateAngleY = this.head.rotateAngleY;
        // The lure leans forward and bobs.
        this.lure.rotateAngleX = -0.5F + MathHelper.sin(ageInTicks * 0.15F) * 0.15F;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        float flap = MathHelper.sin(phase * 2.0F) * 0.3F;
        this.leftFin.rotateAngleZ = 0.3F + flap;
        this.rightFin.rotateAngleZ = -0.3F - flap;
    }
}
