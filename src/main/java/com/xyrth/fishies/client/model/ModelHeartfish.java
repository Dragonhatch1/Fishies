package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.entity.EntityHeartfish;

/**
 * Heartfish: a round, very deep-bodied fish with a short blunt head, a square tail and tall fins above and below.
 * It pulses like a beating heart. Faces north (-z). Texture 64x32.
 */
public class ModelHeartfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelHeartfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -3.5F, -3.0F, 3, 7, 6);
        this.body.setRotationPoint(0.0F, 20.0F, 0.0F);

        this.head = new ModelRenderer(this, 18, 0);
        this.head.addBox(-1.0F, -2.5F, -2.0F, 2, 5, 2);
        this.head.setRotationPoint(0.0F, 20.5F, -3.0F);

        this.tail = new ModelRenderer(this, 26, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 2);
        this.tail.setRotationPoint(0.0F, 20.0F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 30, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, 16.5F, -1.0F);

        this.analFin = new ModelRenderer(this, 36, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.analFin.setRotationPoint(0.0F, 23.5F, -0.5F);

        this.leftFin = new ModelRenderer(this, 42, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.5F, 21.0F, -2.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 42, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.5F, 21.0F, -2.0F);
        setRotation(this.rightFin, 0.0F, 0.0F, -0.3F);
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
        // The whole fish swells with each heartbeat, about its middle.
        float beat = entity instanceof EntityHeartfish
            ? ((EntityHeartfish) entity).getHeartbeat(ageInTicks - entity.ticksExisted)
            : 0.0F;
        float swell = 1.0F + beat * 0.1F;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 20.0F * scale, 0.0F);
        GL11.glScalef(swell, swell, swell);
        GL11.glTranslatef(0.0F, -20.0F * scale, 0.0F);
        this.body.render(scale);
        this.head.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.analFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
        GL11.glPopMatrix();
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.2F) * amp * 1.1F;
        this.body.rotateAngleY = MathHelper.sin(phase * 1.2F - 1.2F) * amp * 0.15F;
        this.head.rotateAngleY = -this.body.rotateAngleY * 0.8F;
        this.dorsalFin.rotateAngleY = this.body.rotateAngleY;
        this.analFin.rotateAngleY = this.body.rotateAngleY;
        float flap = MathHelper.sin(phase * 2.0F) * 0.3F;
        this.leftFin.rotateAngleZ = 0.3F + flap;
        this.rightFin.rotateAngleZ = -0.3F - flap;
    }
}
