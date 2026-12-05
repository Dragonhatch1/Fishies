package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Alligator gar: a long, broad, toothy snout, a long rounded body, and a rear section that bends as it swims, with the
 * dorsal and anal fins set far back near the rounded tail. About 2 blocks long. Faces north (-z). Texture 64x64.
 */
public class ModelAlligatorGar extends ModelBase {

    private final ModelRenderer snout;
    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer rear;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelAlligatorGar() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.snout = new ModelRenderer(this, 0, 0);
        this.snout.addBox(-1.5F, -0.5F, -6.0F, 3, 1, 6);
        this.snout.setRotationPoint(0.0F, 21.5F, -9.0F);

        this.head = new ModelRenderer(this, 18, 0);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -6.0F);

        this.body = new ModelRenderer(this, 0, 7);
        this.body.addBox(-2.0F, -2.0F, -6.0F, 4, 4, 12);
        this.body.setRotationPoint(0.0F, 21.5F, 0.0F);

        // The rear section swings, and carries the tail and back fins with it.
        this.rear = new ModelRenderer(this, 0, 23);
        this.rear.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 8);
        this.rear.setRotationPoint(0.0F, 21.5F, 6.0F);

        this.tail = new ModelRenderer(this, 22, 23);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 4);
        this.tail.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.rear.addChild(this.tail);

        this.dorsalFin = new ModelRenderer(this, 30, 23);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, -1.5F, 4.0F);
        this.rear.addChild(this.dorsalFin);

        this.analFin = new ModelRenderer(this, 36, 23);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.analFin.setRotationPoint(0.0F, 1.5F, 4.0F);
        this.rear.addChild(this.analFin);

        this.leftFin = new ModelRenderer(this, 32, 7);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 23.0F, -4.0F);

        this.rightFin = new ModelRenderer(this, 32, 7);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 23.0F, -4.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.snout.render(scale);
        this.head.render(scale);
        this.body.render(scale);
        this.rear.render(scale); // also draws the tail and back fins
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float speed = entity instanceof EntitySwimmingFish ? ((EntitySwimmingFish) entity).getSwimSpeedForAnimation(0.0F)
            : 0.0F;
        boolean inWater = entity.isInWater();

        // Nearly motionless while basking; a slow, strong sweep when it moves.
        float rate = inWater ? 0.06F + speed * 0.35F : 0.8F;
        float width = inWater ? 0.06F + speed * 0.35F : 0.4F;
        this.rear.rotateAngleY = MathHelper.sin(ageInTicks * rate) * width;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate - 1.2F) * width * 1.4F;
        float paddle = MathHelper.sin(ageInTicks * 0.1F) * 0.15F;
        this.leftFin.rotateAngleZ = 0.4F + paddle;
        this.rightFin.rotateAngleZ = -0.4F - paddle;
    }
}
