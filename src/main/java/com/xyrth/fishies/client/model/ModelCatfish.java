package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/** Long, flat-headed catfish with whiskers and side fins. Faces north (-z). Texture 64x32. */
public class ModelCatfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer whiskers;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelCatfish() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-2.0F, -1.5F, -5.0F, 4, 3, 10);
        this.body.setRotationPoint(0.0F, 21.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 13);
        this.head.addBox(-2.5F, -1.5F, -3.0F, 5, 3, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -5.0F);

        this.whiskers = new ModelRenderer(this, 0, 19);
        this.whiskers.addBox(-5.0F, 0.0F, -1.0F, 10, 0, 1);
        this.whiskers.setRotationPoint(0.0F, 22.0F, -7.0F);

        this.tail = new ModelRenderer(this, 28, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 5);
        this.tail.setRotationPoint(0.0F, 21.5F, 5.0F);

        this.dorsalFin = new ModelRenderer(this, 38, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, -1.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, 20.0F, -2.0F);

        this.leftFin = new ModelRenderer(this, 44, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(2.0F, 22.5F, -3.0F);

        this.rightFin = new ModelRenderer(this, 44, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-2.0F, 22.5F, -3.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.whiskers.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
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

        // Slow, heavy tail; whiskers drift; side fins paddle.
        float rate = inWater ? 0.15F + speed * 0.4F : 1.0F;
        float width = inWater ? 0.12F + speed * 0.35F : 0.5F;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate) * width;
        this.whiskers.rotateAngleX = 0.15F + MathHelper.sin(ageInTicks * 0.08F) * 0.08F;
        float paddle = MathHelper.sin(ageInTicks * 0.2F) * 0.25F;
        this.leftFin.rotateAngleZ = 0.3F + paddle;
        this.rightFin.rotateAngleZ = -0.3F - paddle;
    }
}
