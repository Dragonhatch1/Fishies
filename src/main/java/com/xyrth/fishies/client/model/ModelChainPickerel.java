package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Chain pickerel: a slim little pike with a long duck-bill snout, its back and belly fins set far back by the tail.
 * Faces north (-z).
 * Texture 64x32.
 */
public class ModelChainPickerel extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelChainPickerel() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -1.5F, -6.0F, 2, 3, 12);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 36, 0);
        this.head.addBox(-1.0F, -1.5F, -4.0F, 2, 3, 4);
        this.head.setRotationPoint(0.0F, 21.0F, -6.0F);

        this.snout = new ModelRenderer(this, 0, 15);
        this.snout.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
        this.snout.setRotationPoint(0.0F, 21.5F, -10.0F);

        this.tail = new ModelRenderer(this, 28, 0);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 4);
        this.tail.setRotationPoint(0.0F, 21.0F, 6.0F);

        this.dorsalFin = new ModelRenderer(this, 48, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, 19.5F, 3.0F);

        this.analFin = new ModelRenderer(this, 54, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.analFin.setRotationPoint(0.0F, 22.5F, 3.0F);

        this.leftFin = new ModelRenderer(this, 10, 15);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.0F, 22.5F, -4.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.4F);

        this.rightFin = new ModelRenderer(this, 10, 15);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.0F, 22.5F, -4.0F);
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
        this.snout.render(scale);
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
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.00F) * amp * 1.1F;
        float sway = MathHelper.sin(phase * 1.00F - 1.2F) * amp * 0.18F;
        this.body.rotateAngleY = sway;
        this.head.rotateAngleY = -sway * 0.8F;
        this.snout.rotateAngleY = -sway * 0.8F;
        this.dorsalFin.rotateAngleY = sway;
        this.analFin.rotateAngleY = sway;
        float flap = MathHelper.sin(phase * 1.50F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.40F + flap;
        this.rightFin.rotateAngleZ = -0.40F - flap;
    }
}
