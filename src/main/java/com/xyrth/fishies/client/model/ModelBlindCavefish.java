package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Blind cavefish: a small, tetra-like fish with a deep body, a short eyeless head, a little adipose fin behind the
 * dorsal, a long anal fin and a deeply forked tail. Quick, flicking strokes. Faces north (-z). Texture 32x32.
 */
public class ModelBlindCavefish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer adiposeFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelBlindCavefish() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 6);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 10);
        this.head.addBox(-1.0F, -1.5F, -2.0F, 2, 3, 2);
        this.head.setRotationPoint(0.0F, 21.5F, -3.0F);

        this.tail = new ModelRenderer(this, 16, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 3);
        this.tail.setRotationPoint(0.0F, 21.0F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 22, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 2);
        this.dorsalFin.setRotationPoint(0.0F, 19.0F, -1.0F);

        this.adiposeFin = new ModelRenderer(this, 26, 0);
        this.adiposeFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 1);
        this.adiposeFin.setRotationPoint(0.0F, 19.0F, 2.0F);

        this.analFin = new ModelRenderer(this, 8, 10);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 3);
        this.analFin.setRotationPoint(0.0F, 23.0F, 0.0F);

        this.leftFin = new ModelRenderer(this, 16, 10);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 1);
        this.leftFin.setRotationPoint(1.0F, 22.0F, -2.0F);

        this.rightFin = new ModelRenderer(this, 16, 10);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 1);
        this.rightFin.setRotationPoint(-1.0F, 22.0F, -2.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.adiposeFin.render(scale);
        this.analFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // Quick flicks of the tail; the body barely bends.
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.6F) * amp * 1.3F;
        this.body.rotateAngleY = MathHelper.sin(phase * 1.6F - 1.0F) * amp * 0.12F;
        this.head.rotateAngleY = -this.body.rotateAngleY;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.adiposeFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        float flap = MathHelper.sin(phase * 2.2F) * 0.3F;
        this.leftFin.rotateAngleZ = 0.3F + flap;
        this.rightFin.rotateAngleZ = -0.3F - flap;
    }
}
