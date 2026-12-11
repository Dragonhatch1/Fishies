package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.entity.EntityMbuPufferfish;

/**
 * Mbu pufferfish: a round body with a blunt head, a little beak and a fan tail. When it puffs up it swaps to a spiny
 * ball, growing into it over a few ticks. Faces north (-z). Texture 64x32.
 */
public class ModelPufferfish extends ModelBase {

    // Normal
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer beak;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    // Puffed up
    private final ModelRenderer ball;
    private final ModelRenderer ballBeak;
    private final ModelRenderer ballTail;
    private final ModelRenderer spines;

    /** The ball's middle (model units), which it grows from. */
    private static final float BALL_CENTRE_Y = 20.0F;

    public ModelPufferfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-2.5F, -2.5F, -3.5F, 5, 5, 7);
        this.body.setRotationPoint(0.0F, 20.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 12);
        this.head.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 2);
        this.head.setRotationPoint(0.0F, 21.0F, -3.5F);

        this.beak = new ModelRenderer(this, 12, 12);
        this.beak.addBox(-1.0F, -0.5F, -1.0F, 2, 1, 1);
        this.beak.setRotationPoint(0.0F, 22.0F, -5.5F);

        this.tail = new ModelRenderer(this, 24, 0);
        this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 3);
        this.tail.setRotationPoint(0.0F, 20.5F, 3.5F);

        this.dorsalFin = new ModelRenderer(this, 30, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 2);
        this.dorsalFin.setRotationPoint(0.0F, 18.0F, 1.0F);

        this.analFin = new ModelRenderer(this, 34, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 2);
        this.analFin.setRotationPoint(0.0F, 23.0F, 1.0F);

        this.leftFin = new ModelRenderer(this, 38, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.5F, 21.5F, -2.5F);

        this.rightFin = new ModelRenderer(this, 38, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.5F, 21.5F, -2.5F);

        this.ball = new ModelRenderer(this, 32, 16);
        this.ball.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.ball.setRotationPoint(0.0F, BALL_CENTRE_Y, 0.0F);

        this.ballBeak = new ModelRenderer(this, 12, 12);
        this.ballBeak.addBox(-1.0F, -0.5F, -1.0F, 2, 1, 1);
        this.ballBeak.setRotationPoint(0.0F, 21.5F, -4.0F);

        this.ballTail = new ModelRenderer(this, 46, 0);
        this.ballTail.addBox(0.0F, -1.0F, 0.0F, 0, 2, 2);
        this.ballTail.setRotationPoint(0.0F, BALL_CENTRE_Y, 4.0F);

        // Short spines all over the ball, one texture square each.
        this.spines = new ModelRenderer(this, 50, 0);
        float[][] at = {
            // top and bottom
            { -2.5F, -5.0F, -2.5F }, { 1.5F, -5.0F, -0.5F }, { -0.5F, -5.0F, 1.5F }, { -2.5F, 4.0F, 0.5F },
            { 1.5F, 4.0F, -2.5F },
            // sides
            { 4.0F, -2.5F, -2.5F }, { 4.0F, 1.5F, 1.5F }, { 4.0F, -0.5F, 2.5F }, { -5.0F, -2.5F, 0.5F },
            { -5.0F, 1.5F, -2.5F }, { -5.0F, -0.5F, 2.5F },
            // front (clear of the beak) and back (clear of the tail)
            { -2.5F, -2.5F, -5.0F }, { 1.5F, -2.5F, -5.0F }, { -2.5F, 1.5F, 4.0F }, { 1.5F, -2.5F, 4.0F } };
        for (float[] p : at) {
            this.spines.addBox(p[0], p[1], p[2], 1, 1, 1);
        }
        this.spines.setRotationPoint(0.0F, BALL_CENTRE_Y, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        float puff = entity instanceof EntityMbuPufferfish
            ? ((EntityMbuPufferfish) entity).getPuff(ageInTicks - entity.ticksExisted)
            : 0.0F;

        float centre = BALL_CENTRE_Y * scale;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, centre, 0.0F);
        if (puff < 0.5F) {
            // Swelling: the normal fish grows a little before it pops into a ball.
            float s = 1.0F + puff * 0.4F;
            GL11.glScalef(s, s, s);
            GL11.glTranslatef(0.0F, -centre, 0.0F);
            this.body.render(scale);
            this.head.render(scale);
            this.beak.render(scale);
            this.tail.render(scale);
            this.dorsalFin.render(scale);
            this.analFin.render(scale);
            this.leftFin.render(scale);
            this.rightFin.render(scale);
        } else {
            float s = 0.7F + (puff - 0.5F) * 0.6F;
            GL11.glScalef(s, s, s);
            GL11.glTranslatef(0.0F, -centre, 0.0F);
            this.ball.render(scale);
            this.ballBeak.render(scale);
            this.ballTail.render(scale);
            this.spines.render(scale);
        }
        GL11.glPopMatrix();
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // Puffers potter along on their little fins, the tail mostly steering.
        this.tail.rotateAngleY = MathHelper.sin(phase * 1.0F) * amp * 0.9F;
        this.ballTail.rotateAngleY = MathHelper.sin(phase * 1.5F) * amp * 1.2F;
        float flap = MathHelper.sin(phase * 2.0F) * 0.35F;
        this.leftFin.rotateAngleZ = 0.2F + flap;
        this.rightFin.rotateAngleZ = -0.2F - flap;
        this.dorsalFin.rotateAngleY = MathHelper.sin(phase * 1.5F) * 0.25F;
        this.analFin.rotateAngleY = -this.dorsalFin.rotateAngleY;
    }
}
