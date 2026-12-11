package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.entity.EntityStingray;

/**
 * Freshwater stingray: a flat, rounded disc built from a thick middle and thinner rings of wing toward the edges, with
 * raised eyes on top and a thin tail with a stinger. The wing edges ripple as it swims, and a resting motoro settles
 * into the sand. Shared by the motoro and the giant freshwater stingray (drawn at different sizes). Faces north (-z).
 * Texture 64x64.
 */
public class ModelStingray extends ModelBase {

    private final ModelRenderer core;
    private final ModelRenderer front;
    private final ModelRenderer back;
    private final ModelRenderer eyes;
    private final ModelRenderer leftWing;
    private final ModelRenderer leftTip;
    private final ModelRenderer rightWing;
    private final ModelRenderer rightTip;
    private final ModelRenderer tail;
    private final ModelRenderer sting;

    public ModelStingray() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.core = new ModelRenderer(this, 0, 0);
        this.core.addBox(-5.0F, -2.0F, -6.0F, 10, 2, 12);
        this.core.setRotationPoint(0.0F, 24.0F, 0.0F);

        this.front = new ModelRenderer(this, 38, 14);
        this.front.addBox(-4.0F, -1.0F, -1.0F, 8, 1, 1);
        this.front.setRotationPoint(0.0F, 24.0F, -6.0F);

        this.back = new ModelRenderer(this, 38, 16);
        this.back.addBox(-4.0F, -1.0F, 0.0F, 8, 1, 1);
        this.back.setRotationPoint(0.0F, 24.0F, 6.0F);

        this.eyes = new ModelRenderer(this, 56, 0);
        this.eyes.addBox(-2.0F, -1.0F, 0.0F, 1, 1, 1);
        this.eyes.addBox(1.0F, -1.0F, 0.0F, 1, 1, 1);
        this.eyes.setRotationPoint(0.0F, 22.0F, -4.0F);

        this.leftWing = new ModelRenderer(this, 0, 14);
        this.leftWing.addBox(0.0F, -1.0F, -5.0F, 2, 1, 10);
        this.leftWing.setRotationPoint(5.0F, 24.0F, 0.0F);

        this.leftTip = new ModelRenderer(this, 24, 14);
        this.leftTip.addBox(0.0F, -1.0F, -3.0F, 1, 1, 6);
        this.leftTip.setRotationPoint(2.0F, 0.0F, 0.0F);
        this.leftWing.addChild(this.leftTip);

        this.rightWing = new ModelRenderer(this, 0, 14);
        this.rightWing.mirror = true;
        this.rightWing.addBox(-2.0F, -1.0F, -5.0F, 2, 1, 10);
        this.rightWing.setRotationPoint(-5.0F, 24.0F, 0.0F);

        this.rightTip = new ModelRenderer(this, 24, 14);
        this.rightTip.mirror = true;
        this.rightTip.addBox(-1.0F, -1.0F, -3.0F, 1, 1, 6);
        this.rightTip.setRotationPoint(-2.0F, 0.0F, 0.0F);
        this.rightWing.addChild(this.rightTip);

        this.tail = new ModelRenderer(this, 0, 25);
        this.tail.addBox(-0.5F, -0.5F, 0.0F, 1, 1, 10);
        this.tail.setRotationPoint(0.0F, 23.5F, 7.0F);

        this.sting = new ModelRenderer(this, 22, 25);
        this.sting.addBox(0.0F, -1.0F, 0.0F, 0, 1, 2);
        this.sting.setRotationPoint(0.0F, -0.5F, 3.0F);
        this.tail.addChild(this.sting);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        float bury = entity instanceof EntityStingray
            ? ((EntityStingray) entity).getBury(ageInTicks - entity.ticksExisted)
            : 0.0F;
        GL11.glPushMatrix();
        // Settle into the sand: the model's y points down, so this lowers it.
        GL11.glTranslatef(0.0F, bury * 1.5F * scale, 0.0F);
        this.core.render(scale);
        this.front.render(scale);
        this.back.render(scale);
        this.eyes.render(scale);
        this.leftWing.render(scale);
        this.rightWing.render(scale);
        this.tail.render(scale);
        GL11.glPopMatrix();
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        float bury = entity instanceof EntityStingray
            ? ((EntityStingray) entity).getBury(ageInTicks - entity.ticksExisted)
            : 0.0F;
        float move = amp * (1.0F - bury);

        // A slow, soft wave rolls through the wings from the front edge to the back: the wing lifts, then its outer
        // edge follows a beat later, so the disc ripples instead of flapping. Gentle at rest, fuller when swimming.
        float p = phase * 0.55F;
        float strength = 0.05F + move * 0.18F;
        float wave = MathHelper.sin(p) * strength;
        float tipWave = MathHelper.sin(p - 1.1F) * strength * 1.2F;
        this.leftWing.rotateAngleZ = wave;
        this.leftTip.rotateAngleZ = tipWave;
        this.rightWing.rotateAngleZ = -wave;
        this.rightTip.rotateAngleZ = -tipWave;
        // The front and back edges of the disc lift and settle in turn with the wave.
        this.front.rotateAngleX = MathHelper.sin(p + 0.6F) * strength * 0.5F;
        this.back.rotateAngleX = MathHelper.sin(p - 1.6F) * strength * 0.7F;

        // The tail trails behind, swaying lazily a beat after the body.
        this.tail.rotateAngleY = MathHelper.sin(p * 0.6F - 1.5F) * (0.05F + move * 0.15F);
        this.tail.rotateAngleX = -0.05F + MathHelper.sin(p - 2.0F) * 0.03F;
    }
}
