package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityLargetoothSawfish;

/**
 * Largetooth sawfish: a long, flattened body with wide pectoral wings, two tall dorsals, a shark-like tail, and a long
 * toothed saw on the front of the head. The saw slashes side to side when it swipes. Faces north (-z). Texture 128x64.
 */
public class ModelSawfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer saw;
    private final ModelRenderer teeth;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer stalk;
    private final ModelRenderer tail;
    private final ModelRenderer secondDorsal;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer leftPelvic;
    private final ModelRenderer rightPelvic;

    public ModelSawfish() {
        this.textureWidth = 128;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-4.0F, -2.0F, -8.0F, 8, 4, 16);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 20);
        this.head.addBox(-3.5F, -1.5F, -5.0F, 7, 3, 5);
        this.head.setRotationPoint(0.0F, 21.5F, -8.0F);

        this.saw = new ModelRenderer(this, 24, 20);
        this.saw.addBox(-1.0F, -0.5F, -12.0F, 2, 1, 12);
        this.saw.setRotationPoint(0.0F, 0.0F, -5.0F);
        this.head.addChild(this.saw);

        // A flat plane a little wider than the saw: only the teeth along its edges are painted.
        this.teeth = new ModelRenderer(this, 52, 20);
        this.teeth.addBox(-2.0F, 0.0F, -11.0F, 4, 0, 11);
        this.teeth.setRotationPoint(0.0F, 0.0F, -5.0F);
        this.head.addChild(this.teeth);

        this.leftFin = new ModelRenderer(this, 0, 33);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 6, 0, 7);
        this.leftFin.setRotationPoint(4.0F, 22.0F, -6.0F);

        this.rightFin = new ModelRenderer(this, 0, 33);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-6.0F, 0.0F, 0.0F, 6, 0, 7);
        this.rightFin.setRotationPoint(-4.0F, 22.0F, -6.0F);

        this.stalk = new ModelRenderer(this, 48, 0);
        this.stalk.addBox(-2.0F, -1.5F, 0.0F, 4, 3, 8);
        this.stalk.setRotationPoint(0.0F, 20.5F, 8.0F);

        this.tail = new ModelRenderer(this, 72, 0);
        this.tail.addBox(0.0F, -5.0F, 0.0F, 0, 7, 5);
        this.tail.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.stalk.addChild(this.tail);

        this.secondDorsal = new ModelRenderer(this, 82, 0);
        this.secondDorsal.addBox(0.0F, -3.0F, 0.0F, 0, 3, 3);
        this.secondDorsal.setRotationPoint(0.0F, -1.5F, 3.0F);
        this.stalk.addChild(this.secondDorsal);

        this.dorsalFin = new ModelRenderer(this, 88, 0);
        this.dorsalFin.addBox(0.0F, -4.0F, 0.0F, 0, 4, 4);
        this.dorsalFin.setRotationPoint(0.0F, 19.0F, -1.0F);

        this.leftPelvic = new ModelRenderer(this, 96, 0);
        this.leftPelvic.addBox(0.0F, 0.0F, 0.0F, 3, 0, 3);
        this.leftPelvic.setRotationPoint(3.0F, 22.5F, 4.0F);

        this.rightPelvic = new ModelRenderer(this, 96, 0);
        this.rightPelvic.mirror = true;
        this.rightPelvic.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 3);
        this.rightPelvic.setRotationPoint(-3.0F, 22.5F, 4.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
        this.stalk.render(scale);
        this.dorsalFin.render(scale);
        this.leftPelvic.render(scale);
        this.rightPelvic.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // Shark-style sweeps of the tail; the wide pectorals ripple slowly.
        this.stalk.rotateAngleY = MathHelper.sin(phase * 0.6F) * amp * 0.4F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.6F - 0.9F) * amp * 0.6F;
        float ripple = MathHelper.sin(phase * 0.8F) * 0.12F;
        this.leftFin.rotateAngleZ = 0.05F + ripple;
        this.rightFin.rotateAngleZ = -0.05F - ripple;
        this.leftPelvic.rotateAngleZ = 0.1F;
        this.rightPelvic.rotateAngleZ = -0.1F;

        // The saw drifts a little as it swims, and slashes hard side to side when it swipes.
        float drift = -MathHelper.sin(phase * 0.6F) * amp * 0.06F;
        float swipe = entity instanceof EntityLargetoothSawfish
            ? ((EntityLargetoothSawfish) entity).getSwipe(ageInTicks - entity.ticksExisted)
            : 0.0F;
        this.head.rotateAngleY = drift + MathHelper.sin(swipe * (float) Math.PI * 2.0F) * 0.6F;
    }
}
