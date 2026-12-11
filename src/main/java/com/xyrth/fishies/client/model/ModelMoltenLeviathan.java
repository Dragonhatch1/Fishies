package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Molten leviathan: a huge, deep-bodied fish armoured in dark plates with glowing seams, a heavy head with a jaw
 * that slowly opens and shuts, a long dorsal fin, and a forked tail on a jointed rear. Faces north (-z).
 * Texture 64x64.
 */
public class ModelMoltenLeviathan extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer plates;
    private final ModelRenderer head;
    private final ModelRenderer jaw;
    private final ModelRenderer rear;
    private final ModelRenderer tail;
    private final ModelRenderer analFin;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelMoltenLeviathan() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-3.0F, -4.0F, -6.0F, 6, 8, 12);
        this.body.setRotationPoint(0.0F, 18.0F, 0.0F);

        this.plates = new ModelRenderer(this, 0, 20);
        this.plates.addBox(-2.5F, -1.0F, -6.0F, 5, 1, 11);
        this.plates.setRotationPoint(0.0F, 14.0F, 0.0F);

        this.head = new ModelRenderer(this, 16, 32);
        this.head.addBox(-2.5F, -3.0F, -4.0F, 5, 6, 4);
        this.head.setRotationPoint(0.0F, 18.5F, -6.0F);

        this.jaw = new ModelRenderer(this, 42, 32);
        this.jaw.addBox(-2.0F, 0.0F, -4.0F, 4, 1, 4);
        this.jaw.setRotationPoint(0.0F, 21.5F, -6.0F);

        this.rear = new ModelRenderer(this, 32, 20);
        this.rear.addBox(-2.0F, -3.0F, 0.0F, 4, 6, 6);
        this.rear.setRotationPoint(0.0F, 18.5F, 6.0F);

        this.tail = new ModelRenderer(this, 36, 0);
        this.tail.addBox(0.0F, -4.0F, 0.0F, 0, 8, 5);
        this.tail.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.rear.addChild(this.tail);

        this.analFin = new ModelRenderer(this, 34, 32);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 4);
        this.analFin.setRotationPoint(0.0F, 3.0F, 0.0F);
        this.rear.addChild(this.analFin);

        this.dorsalFin = new ModelRenderer(this, 0, 32);
        this.dorsalFin.addBox(0.0F, -3.0F, 0.0F, 0, 3, 8);
        this.dorsalFin.setRotationPoint(0.0F, 13.0F, -4.0F);

        this.leftFin = new ModelRenderer(this, 0, 43);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 3, 0, 3);
        this.leftFin.setRotationPoint(3.0F, 21.0F, -4.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.4F);

        this.rightFin = new ModelRenderer(this, 0, 43);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 3);
        this.rightFin.setRotationPoint(-3.0F, 21.0F, -4.0F);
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
        this.plates.render(scale);
        this.head.render(scale);
        this.jaw.render(scale);
        this.rear.render(scale);
        this.dorsalFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // Slow and massive: the armoured front barely moves; the rear and tail do the work.
        this.body.rotateAngleY = MathHelper.sin(phase * 0.6F) * amp * 0.06F;
        this.plates.rotateAngleY = this.body.rotateAngleY;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        this.jaw.rotateAngleY = this.head.rotateAngleY;
        this.rear.rotateAngleY = MathHelper.sin(phase * 0.6F - 1.2F) * amp * 0.25F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.6F - 2.2F) * amp * 0.6F;
        // The jaw slowly opens and shuts, showing the glowing throat.
        this.jaw.rotateAngleX = 0.1F + (MathHelper.sin(ageInTicks * 0.05F) + 1.0F) * 0.12F;
        float flap = MathHelper.sin(phase * 1.0F) * 0.2F;
        this.leftFin.rotateAngleZ = 0.4F + flap;
        this.rightFin.rotateAngleZ = -0.4F - flap;
    }
}
