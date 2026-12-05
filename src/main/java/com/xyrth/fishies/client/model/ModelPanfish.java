package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntitySwimmingFish;

/** Deep, flat-sided panfish (bluegill) with a long dorsal fin. Faces north (-z). Texture 32x32. */
public class ModelPanfish extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer analFin;

    public ModelPanfish() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-1.0F, -2.5F, -3.0F, 2, 5, 6);
        this.body.setRotationPoint(0.0F, 20.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 11);
        this.head.addBox(-1.0F, -2.0F, -2.0F, 2, 4, 2);
        this.head.setRotationPoint(0.0F, 20.5F, -3.0F);

        this.tail = new ModelRenderer(this, 16, 0);
        this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 3);
        this.tail.setRotationPoint(0.0F, 20.5F, 3.0F);

        this.dorsalFin = new ModelRenderer(this, 8, 11);
        this.dorsalFin.addBox(0.0F, -2.0F, -2.0F, 0, 2, 5);
        this.dorsalFin.setRotationPoint(0.0F, 18.0F, 0.0F);

        this.analFin = new ModelRenderer(this, 18, 11);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 1, 3);
        this.analFin.setRotationPoint(0.0F, 23.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.tail.render(scale);
        this.dorsalFin.render(scale);
        this.analFin.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float speed = entity instanceof EntitySwimmingFish
            ? ((EntitySwimmingFish) entity).getSwimSpeedForAnimation(0.0F)
            : 0.0F;
        boolean inWater = entity.isInWater();

        // Quick little tail flicks.
        float rate = inWater ? 0.35F + speed * 0.7F : 1.3F;
        float width = inWater ? 0.15F + speed * 0.45F : 0.6F;
        this.tail.rotateAngleY = MathHelper.sin(ageInTicks * rate) * width;
    }
}
