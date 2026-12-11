package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

/**
 * Freshwater jellyfish: a classic bell with a four-leaf pattern inside, a fringe of tentacles and short arms in the
 * middle. The bell pulses and the tentacles trail. Drawn see-through. Texture 32x32.
 */
public class ModelJellyfish extends ModelBase {

    private final ModelRenderer bell;
    private final ModelRenderer cap;
    private final ModelRenderer arms;
    /** Tentacle fringe: north, south, west and east. */
    private final ModelRenderer[] tentacles = new ModelRenderer[4];

    /** Where the bell's rim sits (model units); the bell pulses around it. */
    private static final float RIM_Y = 18.0F;

    public ModelJellyfish() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.bell = new ModelRenderer(this, 0, 0);
        this.bell.addBox(-3.0F, -3.0F, -3.0F, 6, 3, 6);
        this.bell.setRotationPoint(0.0F, RIM_Y, 0.0F);

        this.cap = new ModelRenderer(this, 0, 9);
        this.cap.addBox(-2.0F, -1.0F, -2.0F, 4, 1, 4);
        this.cap.setRotationPoint(0.0F, RIM_Y - 3.0F, 0.0F);

        this.arms = new ModelRenderer(this, 24, 0);
        this.arms.addBox(-0.5F, 0.0F, -0.5F, 1, 4, 1);
        this.arms.setRotationPoint(0.0F, RIM_Y, 0.0F);

        this.tentacles[0] = new ModelRenderer(this, 0, 14);
        this.tentacles[0].addBox(-3.0F, 0.0F, 0.0F, 6, 6, 0);
        this.tentacles[0].setRotationPoint(0.0F, RIM_Y, -2.5F);

        this.tentacles[1] = new ModelRenderer(this, 0, 14);
        this.tentacles[1].addBox(-3.0F, 0.0F, 0.0F, 6, 6, 0);
        this.tentacles[1].setRotationPoint(0.0F, RIM_Y, 2.5F);

        this.tentacles[2] = new ModelRenderer(this, 12, 14);
        this.tentacles[2].addBox(0.0F, 0.0F, -3.0F, 0, 6, 6);
        this.tentacles[2].setRotationPoint(-2.5F, RIM_Y, 0.0F);

        this.tentacles[3] = new ModelRenderer(this, 12, 14);
        this.tentacles[3].addBox(0.0F, 0.0F, -3.0F, 0, 6, 6);
        this.tentacles[3].setRotationPoint(2.5F, RIM_Y, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);

        // Each pulse squeezes the bell narrower and taller, then it relaxes.
        float pulse = pulse(entity, ageInTicks);
        float rim = RIM_Y * scale;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, rim, 0.0F);
        GL11.glScalef(1.0F - pulse * 0.18F, 1.0F + pulse * 0.15F, 1.0F - pulse * 0.18F);
        GL11.glTranslatef(0.0F, -rim, 0.0F);
        this.bell.render(scale);
        this.cap.render(scale);
        GL11.glPopMatrix();

        this.arms.render(scale);
        for (ModelRenderer tentacle : this.tentacles) {
            tentacle.render(scale);
        }
    }

    /** 0 (relaxed) to 1 (squeezed): a quick squeeze about every 2.5 seconds. */
    private static float pulse(Entity entity, float ageInTicks) {
        float t = (ageInTicks + entity.getEntityId() * 7) % 50.0F / 50.0F;
        return t < 0.3F ? MathHelper.sin(t / 0.3F * (float) Math.PI) : 0.0F;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float pulse = pulse(entity, ageInTicks);
        float sway = MathHelper.sin(ageInTicks * 0.08F + entity.getEntityId()) * 0.12F;
        // The fringe flares out with each pulse, then drifts back and sways.
        float flare = 0.1F + pulse * 0.35F;
        this.tentacles[0].rotateAngleX = -flare + sway;
        this.tentacles[1].rotateAngleX = flare + sway;
        this.tentacles[2].rotateAngleZ = flare - sway;
        this.tentacles[3].rotateAngleZ = -flare - sway;
        this.arms.rotateAngleX = sway * 0.5F;
    }
}
