package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityBlackPiranha;

/**
 * Black piranha: a deep, flat-sided body with a jutting lower jaw that snaps open when it bites. Faces north (-z).
 * Texture 64x32.
 */
public class ModelPiranha extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer jaw;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelPiranha() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -3.0F, -3.0F, 3, 6, 6);
        this.body.setRotationPoint(0.0F, 20.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 12);
        this.head.addBox(-1.5F, -2.0F, -2.0F, 3, 4, 2);
        this.head.setRotationPoint(0.0F, 19.5F, -3.0F);

        // Hinged at the back, so opening tips the front down.
        this.jaw = new ModelRenderer(this, 10, 12);
        this.jaw.addBox(-1.5F, 0.0F, -3.0F, 3, 1, 3);
        this.jaw.setRotationPoint(0.0F, 21.5F, -3.0F);

        this.tail = new ModelRenderer(this, 18, 0);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 3);
        this.tail.setRotationPoint(0.0F, 20.0F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 24, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, 17.0F, 0.0F);

        this.analFin = new ModelRenderer(this, 30, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 3);
        this.analFin.setRotationPoint(0.0F, 23.0F, 0.0F);

        this.leftFin = new ModelRenderer(this, 36, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.5F, 21.5F, -2.5F);

        this.rightFin = new ModelRenderer(this, 36, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.5F, 21.5F, -2.5F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.jaw.render(scale);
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

        // Quick, stiff strokes.
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.4F) * amp * 1.1F;
        this.body.rotateAngleY = MathHelper.sin(phase * 1.4F - 1.2F) * amp * 0.15F;
        this.head.rotateAngleY = -this.body.rotateAngleY;
        this.jaw.rotateAngleY = this.head.rotateAngleY;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        float flap = MathHelper.sin(phase * 2.0F) * 0.3F;
        this.leftFin.rotateAngleZ = 0.25F + flap;
        this.rightFin.rotateAngleZ = -0.25F - flap;

        float bite = entity instanceof EntityBlackPiranha
            ? ((EntityBlackPiranha) entity).getBite(ageInTicks - entity.ticksExisted)
            : 0.0F;
        this.jaw.rotateAngleX = 0.05F + bite * 0.7F;
    }
}
