package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Huge arapaima: a flat head, a thick front body, and a rear section that bends as it swims, carrying the tail and the
 * long dorsal and anal fins set far back. About 2 blocks long. Faces north (-z). Texture 64x64.
 */
public class ModelArapaima extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer rear;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelArapaima() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.0F, -1.5F, -4.0F, 4, 3, 4);
        this.head.setRotationPoint(0.0F, 21.0F, -6.0F);

        this.body = new ModelRenderer(this, 0, 7);
        this.body.addBox(-2.5F, -2.5F, -6.0F, 5, 5, 12);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        // The rear section swings, and carries the tail and back fins with it.
        this.rear = new ModelRenderer(this, 0, 24);
        this.rear.addBox(-2.0F, -2.0F, 0.0F, 4, 4, 8);
        this.rear.setRotationPoint(0.0F, 21.0F, 6.0F);

        this.tail = new ModelRenderer(this, 24, 24);
        this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 4);
        this.tail.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.rear.addChild(this.tail);

        this.dorsalFin = new ModelRenderer(this, 32, 24);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 6);
        this.dorsalFin.setRotationPoint(0.0F, -2.0F, 1.0F);
        this.rear.addChild(this.dorsalFin);

        this.analFin = new ModelRenderer(this, 44, 24);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 6);
        this.analFin.setRotationPoint(0.0F, 2.0F, 1.0F);
        this.rear.addChild(this.analFin);

        this.leftFin = new ModelRenderer(this, 34, 7);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 3, 0, 2);
        this.leftFin.setRotationPoint(2.5F, 22.5F, -5.0F);

        this.rightFin = new ModelRenderer(this, 34, 7);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 2);
        this.rightFin.setRotationPoint(-2.5F, 22.5F, -5.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.body.render(scale);
        this.rear.render(scale); // also draws the tail and back fins
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float speed = entity instanceof EntitySwimmingFish
            ? ((EntitySwimmingFish) entity).getSwimSpeedForAnimation(0.0F)
            : 0.0F;
        boolean inWater = entity.isInWater();

        // Slow, powerful S-shaped sweep: the rear bends one way, the tail follows a moment later.
        float rate = inWater ? 0.1F + speed * 0.3F : 0.8F;
        float width = inWater ? 0.1F + speed * 0.3F : 0.4F;
        this.rear.rotateAngleY = MathHelper.sin(ageInTicks * rate) * width;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate - 1.2F) * width * 1.4F;
        float paddle = MathHelper.sin(ageInTicks * 0.15F) * 0.2F;
        this.leftFin.rotateAngleZ = 0.3F + paddle;
        this.rightFin.rotateAngleZ = -0.3F - paddle;
    }
}
