package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Visceral angler: a big-headed anglerfish with a slowly gaping toothed jaw, a short body and rounded tail, and a
 * long lure that rises from the forehead, reaches forward and hangs an eyeball in front of its mouth. Faces north
 * (-z). Texture 64x32.
 */
public class ModelVisceralAngler extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer jaw;
    private final ModelRenderer body;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer stalk;
    private final ModelRenderer reach;
    private final ModelRenderer drop;
    private final ModelRenderer eyeball;

    public ModelVisceralAngler() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.5F, -3.0F, -5.0F, 5, 6, 5);
        this.head.setRotationPoint(0.0F, 19.0F, -3.0F);

        this.jaw = new ModelRenderer(this, 14, 11);
        this.jaw.addBox(-2.5F, 0.0F, -5.0F, 5, 1, 5);
        this.jaw.setRotationPoint(0.0F, 22.0F, -3.0F);

        this.body = new ModelRenderer(this, 20, 0);
        this.body.addBox(-2.0F, -2.5F, 0.0F, 4, 5, 6);
        this.body.setRotationPoint(0.0F, 19.5F, -3.0F);

        this.tail = new ModelRenderer(this, 40, 0);
        this.tail.addBox(0.0F, -3.0F, 0.0F, 0, 6, 4);
        this.tail.setRotationPoint(0.0F, 19.5F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 38, 11);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, 17.0F, 0.0F);

        this.leftFin = new ModelRenderer(this, 52, 11);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 3, 0, 3);
        this.leftFin.setRotationPoint(2.0F, 21.0F, -1.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 52, 11);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 3);
        this.rightFin.setRotationPoint(-2.0F, 21.0F, -1.0F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.3F);

        this.stalk = new ModelRenderer(this, 34, 11);
        this.stalk.addBox(-0.5F, -5.0F, -0.5F, 1, 5, 1);
        this.stalk.setRotationPoint(0.0F, 16.0F, -6.0F);

        this.reach = new ModelRenderer(this, 0, 11);
        this.reach.addBox(-0.5F, -0.5F, -6.0F, 1, 1, 6);
        this.reach.setRotationPoint(0.0F, -4.5F, 0.0F);
        this.stalk.addChild(this.reach);

        this.drop = new ModelRenderer(this, 48, 0);
        this.drop.addBox(-0.5F, 0.0F, -0.5F, 1, 9, 1);
        this.drop.setRotationPoint(0.0F, 0.0F, -5.5F);
        this.reach.addChild(this.drop);

        this.eyeball = new ModelRenderer(this, 44, 11);
        this.eyeball.addBox(-1.0F, 0.0F, -1.0F, 2, 2, 2);
        this.eyeball.setRotationPoint(0.0F, 9.0F, 0.0F);
        this.drop.addChild(this.eyeball);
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
        this.head.render(scale);
        this.jaw.render(scale);
        this.body.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
        this.stalk.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.9F) * amp * 0.9F;
        this.body.rotateAngleY = MathHelper.sin(phase * 0.9F - 1.2F) * amp * 0.15F;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.6F;
        this.jaw.rotateAngleY = this.head.rotateAngleY;
        this.stalk.rotateAngleY = this.head.rotateAngleY;
        // The jaw gapes slowly; the eyeball sways on its line in front of the mouth.
        this.jaw.rotateAngleX = 0.05F + (MathHelper.sin(ageInTicks * 0.06F) + 1.0F) * 0.15F;
        this.reach.rotateAngleX = MathHelper.sin(ageInTicks * 0.08F) * 0.06F;
        this.drop.rotateAngleX = MathHelper.sin(ageInTicks * 0.1F + 0.6F) * 0.15F;
        this.drop.rotateAngleZ = MathHelper.sin(ageInTicks * 0.07F) * 0.1F;
        float flap = MathHelper.sin(phase * 1.4F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.3F + flap;
        this.rightFin.rotateAngleZ = -0.3F - flap;
    }
}
