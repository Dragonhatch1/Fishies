package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Obsidian ray: a flat, glassy black disc with a rounded snout, broad wings that ripple, a row of obsidian spikes
 * down the middle of the back, and a long thin tail tipped with a glowing barb. Faces north (-z). Texture 64x32.
 */
public class ModelObsidianRay extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer snout;
    private final ModelRenderer leftWing;
    private final ModelRenderer leftTip;
    private final ModelRenderer rightWing;
    private final ModelRenderer rightTip;
    private final ModelRenderer spikes;
    private final ModelRenderer tail;
    private final ModelRenderer barb;

    public ModelObsidianRay() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 22, 0);
        this.body.addBox(-3.0F, -1.0F, -4.0F, 6, 2, 8);
        this.body.setRotationPoint(0.0F, 23.0F, 0.0F);

        this.snout = new ModelRenderer(this, 0, 20);
        this.snout.addBox(-2.0F, -0.5F, -2.0F, 4, 1, 2);
        this.snout.setRotationPoint(0.0F, 23.0F, -4.0F);

        this.leftWing = new ModelRenderer(this, 0, 11);
        this.leftWing.addBox(0.0F, -0.5F, -4.0F, 3, 1, 8);
        this.leftWing.setRotationPoint(3.0F, 23.0F, 0.0F);

        this.leftTip = new ModelRenderer(this, 22, 11);
        this.leftTip.addBox(0.0F, -0.5F, -3.0F, 2, 1, 6);
        this.leftTip.setRotationPoint(3.0F, 0.0F, 0.0F);
        this.leftWing.addChild(this.leftTip);

        this.rightWing = new ModelRenderer(this, 0, 11);
        this.rightWing.mirror = true;
        this.rightWing.addBox(-3.0F, -0.5F, -4.0F, 3, 1, 8);
        this.rightWing.setRotationPoint(-3.0F, 23.0F, 0.0F);

        this.rightTip = new ModelRenderer(this, 22, 11);
        this.rightTip.mirror = true;
        this.rightTip.addBox(-2.0F, -0.5F, -3.0F, 2, 1, 6);
        this.rightTip.setRotationPoint(-3.0F, 0.0F, 0.0F);
        this.rightWing.addChild(this.rightTip);

        this.spikes = new ModelRenderer(this, 38, 11);
        this.spikes.addBox(-0.5F, -1.0F, -3.0F, 1, 1, 6);
        this.spikes.setRotationPoint(0.0F, 22.0F, 0.0F);

        this.tail = new ModelRenderer(this, 0, 0);
        this.tail.addBox(-0.5F, -0.5F, 0.0F, 1, 1, 10);
        this.tail.setRotationPoint(0.0F, 23.0F, 4.0F);

        this.barb = new ModelRenderer(this, 52, 11);
        this.barb.addBox(0.0F, -1.0F, 0.0F, 0, 2, 2);
        this.barb.setRotationPoint(0.0F, 0.0F, 10.0F);
        this.tail.addChild(this.barb);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.snout.render(scale);
        this.leftWing.render(scale);
        this.rightWing.render(scale);
        this.spikes.render(scale);
        this.tail.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks) * 0.55F;
        float move = FishAnimation.amplitude(entity, ageInTicks);
        // The wings ripple: the outer tips lag a beat behind.
        float strength = 0.05F + move * 0.18F;
        float wing = MathHelper.sin(phase) * strength;
        float tip = MathHelper.sin(phase - 1.1F) * strength * 1.4F;
        this.leftWing.rotateAngleZ = wing;
        this.rightWing.rotateAngleZ = -wing;
        this.leftTip.rotateAngleZ = tip;
        this.rightTip.rotateAngleZ = -tip;
        // A lazy tail.
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.6F - 0.8F) * 0.15F;
    }
}
