package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Lake sturgeon: pointed snout with whiskers underneath, a broad body with a bony ridge along its back, and a rear
 * section that bends as it swims, ending in a shark-like tail (long upper lobe). About 2 blocks long. Faces north
 * (-z). Texture 64x64.
 */
public class ModelSturgeon extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer barbels;
    private final ModelRenderer body;
    private final ModelRenderer ridge;
    private final ModelRenderer rear;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelSturgeon() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-1.5F, -1.5F, -4.0F, 3, 3, 4);
        this.head.setRotationPoint(0.0F, 21.5F, -7.0F);

        this.snout = new ModelRenderer(this, 14, 0);
        this.snout.addBox(-1.0F, -0.5F, -3.0F, 2, 1, 3);
        this.snout.setRotationPoint(0.0F, 22.0F, -11.0F);

        this.barbels = new ModelRenderer(this, 24, 0);
        this.barbels.addBox(-1.0F, 0.0F, 0.0F, 2, 2, 0);
        this.barbels.setRotationPoint(0.0F, 23.0F, -10.0F);

        this.body = new ModelRenderer(this, 0, 7);
        this.body.addBox(-2.5F, -2.0F, -7.0F, 5, 4, 14);
        this.body.setRotationPoint(0.0F, 21.0F, 0.0F);

        this.ridge = new ModelRenderer(this, 38, 7);
        this.ridge.addBox(-0.5F, -1.0F, -6.0F, 1, 1, 12);
        this.ridge.setRotationPoint(0.0F, 19.0F, 0.0F);

        // The rear section swings, and carries the tail and back fin with it.
        this.rear = new ModelRenderer(this, 0, 25);
        this.rear.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 8);
        this.rear.setRotationPoint(0.0F, 21.0F, 7.0F);

        this.tail = new ModelRenderer(this, 22, 25);
        this.tail.addBox(0.0F, -4.0F, 0.0F, 0, 4, 5); // long upper lobe
        this.tail.setTextureOffset(32, 25)
            .addBox(0.0F, 0.0F, 0.0F, 0, 2, 3); // short lower lobe
        this.tail.setRotationPoint(0.0F, 0.0F, 8.0F);
        this.rear.addChild(this.tail);

        this.dorsalFin = new ModelRenderer(this, 38, 25);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, -1.5F, 4.0F);
        this.rear.addChild(this.dorsalFin);

        this.leftFin = new ModelRenderer(this, 44, 25);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 3, 0, 2);
        this.leftFin.setRotationPoint(2.5F, 22.5F, -5.0F);

        this.rightFin = new ModelRenderer(this, 44, 25);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-3.0F, 0.0F, 0.0F, 3, 0, 2);
        this.rightFin.setRotationPoint(-2.5F, 22.5F, -5.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.snout.render(scale);
        this.barbels.render(scale);
        this.body.render(scale);
        this.ridge.render(scale);
        this.rear.render(scale); // also draws the tail and back fin
        this.leftFin.render(scale);
        this.rightFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float speed = entity instanceof EntitySwimmingFish ? ((EntitySwimmingFish) entity).getSwimSpeedForAnimation(0.0F)
            : 0.0F;
        boolean inWater = entity.isInWater();

        // Slow, heavy S-sweep.
        float rate = inWater ? 0.08F + speed * 0.3F : 0.8F;
        float width = inWater ? 0.1F + speed * 0.3F : 0.4F;
        this.rear.rotateAngleY = MathHelper.sin(ageInTicks * rate) * width;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate - 1.2F) * width * 1.4F;
        this.barbels.rotateAngleX = MathHelper.sin(ageInTicks * 0.1F) * 0.15F;
        float paddle = MathHelper.sin(ageInTicks * 0.12F) * 0.2F;
        this.leftFin.rotateAngleZ = 0.3F + paddle;
        this.rightFin.rotateAngleZ = -0.3F - paddle;
    }
}
