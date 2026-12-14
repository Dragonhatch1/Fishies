package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityVeinWorm;

/**
 * Vein worm: a long, thin ringed worm in four jointed segments behind a blunt head with a pair of hooked jaws that
 * snap shut when it strikes. Faces north (-z). Texture 64x32.
 */
public class ModelVeinWorm extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer leftJaw;
    private final ModelRenderer rightJaw;
    private final ModelRenderer seg1;
    private final ModelRenderer seg2;
    private final ModelRenderer seg3;
    private final ModelRenderer seg4;

    public ModelVeinWorm() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 22, 0);
        this.head.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 2);
        this.head.setRotationPoint(0.0F, 22.0F, -8.0F);

        this.leftJaw = new ModelRenderer(this, 30, 0);
        this.leftJaw.addBox(0.0F, -0.5F, -3.0F, 1, 1, 3);
        this.leftJaw.setRotationPoint(0.5F, 0.0F, -2.0F);
        setRotation(this.leftJaw, 0.0F, -0.4F, 0.0F);
        this.head.addChild(this.leftJaw);

        this.rightJaw = new ModelRenderer(this, 30, 0);
        this.rightJaw.mirror = true;
        this.rightJaw.addBox(-1.0F, -0.5F, -3.0F, 1, 1, 3);
        this.rightJaw.setRotationPoint(-0.5F, 0.0F, -2.0F);
        setRotation(this.rightJaw, 0.0F, 0.4F, 0.0F);
        this.head.addChild(this.rightJaw);

        this.seg1 = new ModelRenderer(this, 0, 0);
        this.seg1.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 4);
        this.seg1.setRotationPoint(0.0F, 22.0F, -8.0F);

        this.seg2 = new ModelRenderer(this, 0, 0);
        this.seg2.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 4);
        this.seg2.setRotationPoint(0.0F, 0.0F, 4.0F);
        this.seg1.addChild(this.seg2);

        this.seg3 = new ModelRenderer(this, 0, 0);
        this.seg3.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 4);
        this.seg3.setRotationPoint(0.0F, 0.0F, 4.0F);
        this.seg2.addChild(this.seg3);

        this.seg4 = new ModelRenderer(this, 12, 0);
        this.seg4.addBox(-0.5F, -0.5F, 0.0F, 1, 1, 4);
        this.seg4.setRotationPoint(0.0F, 0.0F, 4.0F);
        this.seg3.addChild(this.seg4);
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
        this.head.render(scale);
        this.seg1.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);
        // A strong wriggle down the whole worm.
        float wave = 0.25F + amp;
        this.seg1.rotateAngleY = MathHelper.sin(phase * 0.9F) * wave * 0.3F;
        this.seg2.rotateAngleY = MathHelper.sin(phase * 0.9F - 1.1F) * wave * 0.5F;
        this.seg3.rotateAngleY = MathHelper.sin(phase * 0.9F - 2.2F) * wave * 0.6F;
        this.seg4.rotateAngleY = MathHelper.sin(phase * 0.9F - 3.3F) * wave * 0.7F;
        this.head.rotateAngleY = -this.seg1.rotateAngleY * 0.8F;
        // The jaws hang open, working slowly, and snap shut when it strikes.
        float snap = entity instanceof EntityVeinWorm
            ? ((EntityVeinWorm) entity).getSnap(ageInTicks - entity.ticksExisted)
            : 0.0F;
        float open = (0.4F + MathHelper.sin(ageInTicks * 0.2F) * 0.1F) * (1.0F - snap);
        this.leftJaw.rotateAngleY = -open;
        this.rightJaw.rotateAngleY = open;
        // Striking: the head lunges up a little.
        this.head.rotateAngleX = -snap * 0.3F;
    }
}
