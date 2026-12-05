package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Crawfish: shell, segmented tail with a fan, two claws, six legs and two antennae. Faces north (-z). Texture 64x32.
 */
public class ModelCrawfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer tailFan;
    private final ModelRenderer leftClaw;
    private final ModelRenderer rightClaw;
    private final ModelRenderer leftAntenna;
    private final ModelRenderer rightAntenna;
    private final ModelRenderer[] leftLegs = new ModelRenderer[3];
    private final ModelRenderer[] rightLegs = new ModelRenderer[3];

    public ModelCrawfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -2.0F, -2.0F, 3, 2, 4);
        this.body.setRotationPoint(0.0F, 23.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 6);
        this.head.addBox(-1.0F, -1.0F, -2.0F, 2, 1, 2);
        this.head.setRotationPoint(0.0F, 22.5F, -2.0F);

        this.tail = new ModelRenderer(this, 0, 9);
        this.tail.addBox(-1.0F, -1.0F, 0.0F, 2, 1, 4);
        this.tail.setRotationPoint(0.0F, 22.5F, 2.0F);

        this.tailFan = new ModelRenderer(this, 0, 14);
        this.tailFan.addBox(-1.5F, -1.0F, 0.0F, 3, 1, 2);
        this.tailFan.setRotationPoint(0.0F, 22.5F, 6.0F);

        this.leftClaw = new ModelRenderer(this, 14, 0);
        this.leftClaw.addBox(0.0F, -0.5F, -3.0F, 1, 1, 3);
        this.leftClaw.setTextureOffset(14, 4)
            .addBox(-0.5F, -1.0F, -5.0F, 2, 1, 2);
        this.leftClaw.setRotationPoint(1.0F, 22.5F, -2.0F);

        this.rightClaw = new ModelRenderer(this, 14, 0);
        this.rightClaw.mirror = true;
        this.rightClaw.addBox(-1.0F, -0.5F, -3.0F, 1, 1, 3);
        this.rightClaw.setTextureOffset(14, 4)
            .addBox(-1.5F, -1.0F, -5.0F, 2, 1, 2);
        this.rightClaw.setRotationPoint(-1.0F, 22.5F, -2.0F);

        this.leftAntenna = new ModelRenderer(this, 30, 0);
        this.leftAntenna.addBox(0.0F, 0.0F, -6.0F, 0, 1, 6);
        this.leftAntenna.setRotationPoint(0.5F, 21.5F, -4.0F);

        this.rightAntenna = new ModelRenderer(this, 30, 0);
        this.rightAntenna.mirror = true;
        this.rightAntenna.addBox(0.0F, 0.0F, -6.0F, 0, 1, 6);
        this.rightAntenna.setRotationPoint(-0.5F, 21.5F, -4.0F);

        for (int i = 0; i < 3; ++i) {
            float z = -1.0F + i * 1.2F;

            this.leftLegs[i] = new ModelRenderer(this, 22, 0);
            this.leftLegs[i].addBox(0.0F, 0.0F, 0.0F, 3, 1, 1);
            this.leftLegs[i].setRotationPoint(1.5F, 21.6F, z);

            this.rightLegs[i] = new ModelRenderer(this, 22, 0);
            this.rightLegs[i].mirror = true;
            this.rightLegs[i].addBox(-3.0F, 0.0F, 0.0F, 3, 1, 1);
            this.rightLegs[i].setRotationPoint(-1.5F, 21.6F, z);
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.tail.render(scale);
        this.tailFan.render(scale);
        this.leftClaw.render(scale);
        this.rightClaw.render(scale);
        this.leftAntenna.render(scale);
        this.rightAntenna.render(scale);
        for (int i = 0; i < 3; ++i) {
            this.leftLegs[i].render(scale);
            this.rightLegs[i].render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        // Legs tilt down and scuttle while walking.
        for (int i = 0; i < 3; ++i) {
            float phase = i * 2.1F;
            float step = MathHelper.cos(limbSwing * 1.8F + phase) * 0.5F * limbSwingAmount;
            this.leftLegs[i].rotateAngleZ = 0.5F;
            this.rightLegs[i].rotateAngleZ = -0.5F;
            this.leftLegs[i].rotateAngleY = step;
            this.rightLegs[i].rotateAngleY = -step;
        }

        // Claws spread outward and bob a little; antennae sweep up and around.
        float bob = MathHelper.sin(ageInTicks * 0.1F) * 0.06F;
        this.leftClaw.rotateAngleY = -0.35F;
        this.rightClaw.rotateAngleY = 0.35F;
        this.leftClaw.rotateAngleX = bob;
        this.rightClaw.rotateAngleX = -bob;

        float sweep = MathHelper.sin(ageInTicks * 0.07F) * 0.15F;
        this.leftAntenna.rotateAngleY = -0.35F + sweep;
        this.rightAntenna.rotateAngleY = 0.35F - sweep;
        this.leftAntenna.rotateAngleX = -0.35F;
        this.rightAntenna.rotateAngleX = -0.35F;

        // Tail curls slightly.
        this.tail.rotateAngleX = 0.05F + MathHelper.sin(ageInTicks * 0.05F) * 0.03F;
        this.tailFan.rotateAngleX = 0.15F;
    }
}
