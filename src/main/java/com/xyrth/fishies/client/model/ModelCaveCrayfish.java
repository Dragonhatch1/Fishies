package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Cave crayfish: slimmer and leggier than a surface crawfish, eyeless, with long, thin arms ending in narrow pincers,
 * very long antennae that sweep slowly to feel the way, eight thin legs and a fanned tail. Faces north (-z). Texture
 * 64x32.
 */
public class ModelCaveCrayfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer rostrum;
    private final ModelRenderer tail;
    private final ModelRenderer tailFan;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftPincer;
    private final ModelRenderer rightPincer;
    private final ModelRenderer leftAntenna;
    private final ModelRenderer rightAntenna;
    private final ModelRenderer[] leftLegs = new ModelRenderer[4];
    private final ModelRenderer[] rightLegs = new ModelRenderer[4];

    public ModelCaveCrayfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -1.5F, -2.0F, 2, 2, 4);
        this.body.setRotationPoint(0.0F, 22.5F, 0.0F);

        this.rostrum = new ModelRenderer(this, 12, 0);
        this.rostrum.addBox(-0.5F, -1.0F, -2.0F, 1, 1, 2);
        this.rostrum.setRotationPoint(0.0F, 22.5F, -2.0F);

        this.tail = new ModelRenderer(this, 0, 6);
        this.tail.addBox(-1.0F, -1.0F, 0.0F, 2, 1, 5);
        this.tail.setRotationPoint(0.0F, 22.5F, 2.0F);

        this.tailFan = new ModelRenderer(this, 14, 6);
        this.tailFan.addBox(-1.5F, 0.0F, 0.0F, 3, 0, 2);
        this.tailFan.setRotationPoint(0.0F, -0.5F, 5.0F);
        this.tail.addChild(this.tailFan);

        this.leftArm = new ModelRenderer(this, 0, 12);
        this.leftArm.addBox(-0.5F, -0.5F, -5.0F, 1, 1, 5);
        this.leftArm.setRotationPoint(1.0F, 22.5F, -1.5F);

        this.leftPincer = new ModelRenderer(this, 12, 12);
        this.leftPincer.addBox(-0.5F, -0.5F, -3.0F, 1, 1, 3);
        this.leftPincer.setRotationPoint(0.0F, 0.0F, -5.0F);
        this.leftArm.addChild(this.leftPincer);

        this.rightArm = new ModelRenderer(this, 0, 12);
        this.rightArm.mirror = true;
        this.rightArm.addBox(-0.5F, -0.5F, -5.0F, 1, 1, 5);
        this.rightArm.setRotationPoint(-1.0F, 22.5F, -1.5F);

        this.rightPincer = new ModelRenderer(this, 12, 12);
        this.rightPincer.mirror = true;
        this.rightPincer.addBox(-0.5F, -0.5F, -3.0F, 1, 1, 3);
        this.rightPincer.setRotationPoint(0.0F, 0.0F, -5.0F);
        this.rightArm.addChild(this.rightPincer);

        this.leftAntenna = new ModelRenderer(this, 24, 0);
        this.leftAntenna.addBox(0.0F, 0.0F, -10.0F, 0, 1, 10);
        this.leftAntenna.setRotationPoint(0.5F, 21.5F, -3.5F);

        this.rightAntenna = new ModelRenderer(this, 24, 0);
        this.rightAntenna.mirror = true;
        this.rightAntenna.addBox(0.0F, 0.0F, -10.0F, 0, 1, 10);
        this.rightAntenna.setRotationPoint(-0.5F, 21.5F, -3.5F);

        for (int i = 0; i < 4; ++i) {
            float z = -1.5F + i * 1.0F;
            this.leftLegs[i] = new ModelRenderer(this, 44, 0);
            this.leftLegs[i].addBox(0.0F, 0.0F, 0.0F, 3, 0, 1);
            this.leftLegs[i].setRotationPoint(1.0F, 22.0F, z);

            this.rightLegs[i] = new ModelRenderer(this, 44, 0);
            this.rightLegs[i].mirror = true;
            this.rightLegs[i].addBox(-3.0F, 0.0F, 0.0F, 3, 0, 1);
            this.rightLegs[i].setRotationPoint(-1.0F, 22.0F, z);
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.rostrum.render(scale);
        this.tail.render(scale);
        this.leftArm.render(scale);
        this.rightArm.render(scale);
        this.leftAntenna.render(scale);
        this.rightAntenna.render(scale);
        for (int i = 0; i < 4; ++i) {
            this.leftLegs[i].render(scale);
            this.rightLegs[i].render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        // Thin legs tilt down and step in a ripple while walking.
        for (int i = 0; i < 4; ++i) {
            float step = MathHelper.cos(limbSwing * 1.6F + i * 1.6F) * 0.45F * limbSwingAmount;
            this.leftLegs[i].rotateAngleZ = 0.7F;
            this.rightLegs[i].rotateAngleZ = -0.7F;
            this.leftLegs[i].rotateAngleY = step;
            this.rightLegs[i].rotateAngleY = -step;
        }

        // Long arms held forward and slightly apart; the pincers turn in a little.
        float reach = MathHelper.sin(ageInTicks * 0.08F) * 0.08F;
        this.leftArm.rotateAngleY = -0.25F + reach;
        this.rightArm.rotateAngleY = 0.25F - reach;
        this.leftPincer.rotateAngleY = 0.3F;
        this.rightPincer.rotateAngleY = -0.3F;

        // Blind: the antennae keep sweeping wide, feeling the way.
        float sweep = MathHelper.sin(ageInTicks * 0.1F) * 0.35F;
        this.leftAntenna.rotateAngleY = -0.45F + sweep;
        this.rightAntenna.rotateAngleY = 0.45F + sweep;
        this.leftAntenna.rotateAngleX = -0.15F;
        this.rightAntenna.rotateAngleX = -0.15F;

        this.tail.rotateAngleX = 0.05F + MathHelper.sin(ageInTicks * 0.05F) * 0.03F;
        this.tailFan.rotateAngleX = 0.1F;
    }
}
