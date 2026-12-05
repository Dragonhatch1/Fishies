package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Long, slim northern pike with a flat duck-bill snout, and its dorsal and anal fins set far back near the tail. Faces
 * north (-z). Texture 64x32.
 */
public class ModelPike extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;
    private final ModelRenderer tail;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;

    public ModelPike() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.5F, -1.5F, -7.0F, 3, 3, 14);
        this.body.setRotationPoint(0.0F, 21.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 17);
        this.head.addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3);
        this.head.setRotationPoint(0.0F, 21.5F, -7.0F);

        this.snout = new ModelRenderer(this, 12, 17);
        this.snout.addBox(-1.0F, -0.5F, -4.0F, 2, 1, 4);
        this.snout.setRotationPoint(0.0F, 22.0F, -10.0F);

        this.dorsalFin = new ModelRenderer(this, 34, 0);
        this.dorsalFin.addBox(0.0F, -2.0F, 0.0F, 0, 2, 3);
        this.dorsalFin.setRotationPoint(0.0F, 20.0F, 3.0F);

        this.analFin = new ModelRenderer(this, 40, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.analFin.setRotationPoint(0.0F, 23.0F, 3.0F);

        this.tail = new ModelRenderer(this, 46, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.tail.setRotationPoint(0.0F, 21.5F, 7.0F);

        this.leftFin = new ModelRenderer(this, 54, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftFin.setRotationPoint(1.5F, 22.5F, -5.0F);

        this.rightFin = new ModelRenderer(this, 54, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightFin.setRotationPoint(-1.5F, 22.5F, -5.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.snout.render(scale);
        this.dorsalFin.render(scale);
        this.analFin.render(scale);
        this.tail.render(scale);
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

        // Almost motionless while lurking (just the fins trembling); a strong tail beat when it darts.
        float rate = inWater ? 0.1F + speed * 0.8F : 1.1F;
        float width = inWater ? 0.05F + speed * 0.55F : 0.6F;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate) * width;
        float tremble = MathHelper.sin(ageInTicks * 0.3F) * 0.15F;
        this.leftFin.rotateAngleZ = 0.35F + tremble;
        this.rightFin.rotateAngleZ = -0.35F - tremble;
    }
}
