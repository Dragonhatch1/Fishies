package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.entity.EntityPumicePuffer;

/**
 * Pumice puffer: a stubby, porous stone fish with a blunt head and a little fan tail. When it puffs up it swaps to
 * a stone ball about half again as big, fins tucked in. Faces north (-z).
 * Texture 64x32.
 */
public class ModelPumicePuffer extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer ball;
    private final ModelRenderer ballTail;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelPumicePuffer() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 32, 0);
        this.body.addBox(-2.5F, -2.5F, -3.0F, 5, 5, 6);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 16);
        this.head.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 2);
        this.head.setRotationPoint(0.0F, 21.0F, -3.0F);

        this.tail = new ModelRenderer(this, 54, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 3);
        this.tail.setRotationPoint(0.0F, 21.0F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 16, 16);
        this.dorsalFin.addBox(0.0F, -1.0F, 0.0F, 0, 1, 2);
        this.dorsalFin.setRotationPoint(0.0F, 18.5F, 0.0F);

        this.ball = new ModelRenderer(this, 0, 0);
        this.ball.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.ball.setRotationPoint(0.0F, 20.0F, 0.0F);

        this.ballTail = new ModelRenderer(this, 12, 16);
        this.ballTail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 2);
        this.ballTail.setRotationPoint(0.0F, 20.0F, 4.0F);

        this.leftFin = new ModelRenderer(this, 20, 16);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.5F, 21.5F, -1.0F);
        setRotation(this.leftFin, 0.0F, 0.0F, 0.3F);

        this.rightFin = new ModelRenderer(this, 20, 16);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.5F, 21.5F, -1.0F);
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
        // Calm: the fish swells a little as it starts to puff. Puffed: the stone ball, growing to full size.
        float puff = entity instanceof EntityPumicePuffer
            ? ((EntityPumicePuffer) entity).getPuff(ageInTicks - entity.ticksExisted)
            : 0.0F;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 21.0F * scale, 0.0F);
        if (puff < 0.5F) {
            float s = 1.0F + puff * 0.4F;
            GL11.glScalef(s, s, s);
            GL11.glTranslatef(0.0F, -21.0F * scale, 0.0F);
            this.body.render(scale);
            this.head.render(scale);
            this.tail.render(scale);
            this.dorsalFin.render(scale);
            this.leftFin.render(scale);
            this.rightFin.render(scale);
        } else {
            float s = 0.7F + (puff - 0.5F) * 0.6F;
            GL11.glScalef(s, s, s);
            GL11.glTranslatef(0.0F, -21.0F * scale, 0.0F);
            this.ball.render(scale);
            this.ballTail.render(scale);
        }
        GL11.glPopMatrix();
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
        this.dorsalFin.rotateAngleY = sway;
        this.ballTail.rotateAngleY = this.tail.rotateAngleY * 0.6F;
        float flap = MathHelper.sin(phase * 1.50F + 1.5F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.30F + flap;
        this.rightFin.rotateAngleZ = -0.30F - flap;
    }
}
