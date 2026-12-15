package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Red-bellied pacu: a deep, round-sided piranha cousin with a red belly, blunt human-like front teeth, a tall back
 * fin, an adipose fin and a forked tail. Faces north (-z).
 * Texture 64x32.
 */
public class ModelRedBelliedPacu extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer teeth;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer adiposeFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelRedBelliedPacu() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -4.0F, -4.0F, 3, 8, 8);
        this.body.setRotationPoint(0.0F, 19.0F, 0.0F);

        this.head = new ModelRenderer(this, 30, 0);
        this.head.addBox(-1.5F, -3.0F, -3.0F, 3, 6, 3);
        this.head.setRotationPoint(0.0F, 19.5F, -4.0F);

        this.teeth = new ModelRenderer(this, 0, 16);
        this.teeth.addBox(-1.0F, -0.5F, -1.0F, 2, 1, 1);
        this.teeth.setRotationPoint(0.0F, 21.0F, -7.0F);

        this.tail = new ModelRenderer(this, 22, 0);
        this.tail.addBox(0.0F, -3.5F, 0.0F, 0, 7, 4);
        this.tail.setRotationPoint(0.0F, 19.0F, 4.0F);

        this.dorsalFin = new ModelRenderer(this, 42, 0);
        this.dorsalFin.addBox(0.0F, -3.0F, 0.0F, 0, 3, 3);
        this.dorsalFin.setRotationPoint(0.0F, 15.0F, -1.0F);

        this.adiposeFin = new ModelRenderer(this, 6, 16);
        this.adiposeFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 1);
        this.adiposeFin.setRotationPoint(0.0F, 15.5F, 3.0F);

        this.analFin = new ModelRenderer(this, 48, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.analFin.setRotationPoint(0.0F, 23.0F, 1.0F);

        this.leftFin = new ModelRenderer(this, 54, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.5F, 21.5F, -3.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.4F);

        this.rightFin = new ModelRenderer(this, 54, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.5F, 21.5F, -3.0F);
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
        this.teeth.render(scale);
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
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.90F) * amp * 1.1F;
        float sway = MathHelper.sin(phase * 0.90F - 1.2F) * amp * 0.18F;
        this.body.rotateAngleY = sway;
        this.head.rotateAngleY = -sway * 0.8F;
        this.teeth.rotateAngleY = -sway * 0.8F;
        this.dorsalFin.rotateAngleY = sway;
        this.adiposeFin.rotateAngleY = sway;
        this.analFin.rotateAngleY = sway;
        float flap = MathHelper.sin(phase * 1.35F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.40F + flap;
        this.rightFin.rotateAngleZ = -0.40F - flap;
    }
}
