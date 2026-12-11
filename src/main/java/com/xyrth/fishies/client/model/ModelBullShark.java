package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.xyrth.fishies.entity.EntityBullShark;

/**
 * Bull shark: a thick torpedo body with a short blunt snout, a tall swept-back first dorsal, big pectorals and a
 * crescent tail on a long stalk that sweeps side to side. The lower jaw snaps open when it bites. Faces north (-z).
 * Texture 128x64.
 */
public class ModelBullShark extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer snout;
    private final ModelRenderer jaw;
    private final ModelRenderer stalk;
    private final ModelRenderer tail;
    private final ModelRenderer dorsalFin;
    private final ModelRenderer secondDorsal;
    private final ModelRenderer analFin;
    private final ModelRenderer leftFin;
    private final ModelRenderer rightFin;
    private final ModelRenderer leftPelvic;
    private final ModelRenderer rightPelvic;

    public ModelBullShark() {
        this.textureWidth = 128;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-3.0F, -3.5F, -7.0F, 6, 7, 14);
        this.body.setRotationPoint(0.0F, 19.0F, 0.0F);

        this.head = new ModelRenderer(this, 0, 21);
        this.head.addBox(-2.5F, -3.0F, -5.0F, 5, 6, 5);
        this.head.setRotationPoint(0.0F, 19.5F, -7.0F);

        this.snout = new ModelRenderer(this, 20, 21);
        this.snout.addBox(-2.0F, -2.0F, -2.0F, 4, 3, 2);
        this.snout.setRotationPoint(0.0F, 19.5F, -12.0F);

        // Hinged at the back, so opening tips the front down.
        this.jaw = new ModelRenderer(this, 32, 21);
        this.jaw.addBox(-2.0F, 0.0F, -4.0F, 4, 1, 4);
        this.jaw.setRotationPoint(0.0F, 22.5F, -8.0F);

        this.stalk = new ModelRenderer(this, 40, 0);
        this.stalk.addBox(-1.5F, -2.0F, 0.0F, 3, 4, 7);
        this.stalk.setRotationPoint(0.0F, 19.0F, 7.0F);

        this.tail = new ModelRenderer(this, 60, 0);
        this.tail.addBox(0.0F, -8.0F, 0.0F, 0, 12, 5);
        this.tail.setRotationPoint(0.0F, 0.0F, 6.0F);
        this.stalk.addChild(this.tail);

        this.secondDorsal = new ModelRenderer(this, 80, 0);
        this.secondDorsal.addBox(0.0F, -2.0F, 0.0F, 0, 2, 2);
        this.secondDorsal.setRotationPoint(0.0F, -2.0F, 2.0F);
        this.stalk.addChild(this.secondDorsal);

        this.analFin = new ModelRenderer(this, 84, 0);
        this.analFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 2);
        this.analFin.setRotationPoint(0.0F, 2.0F, 2.0F);
        this.stalk.addChild(this.analFin);

        this.dorsalFin = new ModelRenderer(this, 70, 0);
        this.dorsalFin.addBox(0.0F, -6.0F, -2.0F, 0, 6, 5);
        this.dorsalFin.setRotationPoint(0.0F, 15.5F, -2.0F);

        this.leftFin = new ModelRenderer(this, 88, 0);
        this.leftFin.addBox(0.0F, 0.0F, 0.0F, 6, 0, 4);
        this.leftFin.setRotationPoint(3.0F, 21.0F, -5.0F);

        this.rightFin = new ModelRenderer(this, 88, 0);
        this.rightFin.mirror = true;
        this.rightFin.addBox(-6.0F, 0.0F, 0.0F, 6, 0, 4);
        this.rightFin.setRotationPoint(-3.0F, 21.0F, -5.0F);

        this.leftPelvic = new ModelRenderer(this, 108, 0);
        this.leftPelvic.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftPelvic.setRotationPoint(2.0F, 22.5F, 4.0F);

        this.rightPelvic = new ModelRenderer(this, 108, 0);
        this.rightPelvic.mirror = true;
        this.rightPelvic.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightPelvic.setRotationPoint(-2.0F, 22.5F, 4.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.body.render(scale);
        this.head.render(scale);
        this.snout.render(scale);
        this.jaw.render(scale);
        this.stalk.render(scale);
        this.dorsalFin.render(scale);
        this.leftFin.render(scale);
        this.rightFin.render(scale);
        this.leftPelvic.render(scale);
        this.rightPelvic.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // Slow, powerful sweeps: the stalk swings, the tail follows a beat behind.
        this.stalk.rotateAngleY = MathHelper.sin(phase * 0.7F) * amp * 0.45F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.7F - 0.9F) * amp * 0.6F;
        float headSway = -MathHelper.sin(phase * 0.7F) * amp * 0.08F;
        this.head.rotateAngleY = headSway;
        this.snout.rotateAngleY = headSway;
        this.jaw.rotateAngleY = headSway;

        // Pectorals held out stiff and angled down, barely moving.
        float flex = MathHelper.sin(phase * 0.5F) * 0.05F;
        this.leftFin.rotateAngleZ = 0.45F + flex;
        this.rightFin.rotateAngleZ = -0.45F - flex;
        this.leftFin.rotateAngleY = -0.35F;
        this.rightFin.rotateAngleY = 0.35F;
        this.leftPelvic.rotateAngleZ = 0.3F;
        this.rightPelvic.rotateAngleZ = -0.3F;

        float bite = entity instanceof EntityBullShark
            ? ((EntityBullShark) entity).getBite(ageInTicks - entity.ticksExisted)
            : 0.0F;
        this.jaw.rotateAngleX = bite * 0.6F;
    }
}
