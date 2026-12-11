package com.xyrth.fishies.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Olm: a long, thin, pale cave salamander. A small blunt head with red feathery gill tufts sticking out behind it on
 * each side, a slender body on four tiny legs, and a paddle-shaped tail. It swims with a slow side-to-side wriggle,
 * paddling its legs and fluttering its gills. Faces north (-z). Texture 64x32.
 */
public class ModelOlm extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer tail;
    private final ModelRenderer tailFin;
    private final ModelRenderer leftGills;
    private final ModelRenderer rightGills;
    /** Front left, front right, back left, back right. */
    private final ModelRenderer[] legs = new ModelRenderer[4];

    public ModelOlm() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-1.5F, -1.0F, -3.0F, 3, 2, 3);
        this.head.setRotationPoint(0.0F, 22.0F, -6.0F);

        this.body = new ModelRenderer(this, 0, 5);
        this.body.addBox(-1.0F, -1.0F, -6.0F, 2, 2, 12);
        this.body.setRotationPoint(0.0F, 22.0F, 0.0F);

        this.tail = new ModelRenderer(this, 28, 0);
        this.tail.addBox(-0.5F, -1.0F, 0.0F, 1, 2, 6);
        this.tail.setRotationPoint(0.0F, 22.0F, 6.0F);

        // The paddle: a flat fin above and below the tail, deepest near the tip.
        this.tailFin = new ModelRenderer(this, 28, 8);
        this.tailFin.addBox(0.0F, -2.0F, 0.0F, 0, 4, 6);
        this.tailFin.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.tail.addChild(this.tailFin);

        // Feathery gill tufts: a flat frond on each side just behind the head, swept back.
        this.leftGills = new ModelRenderer(this, 44, 0);
        this.leftGills.addBox(0.0F, -3.0F, 0.0F, 3, 3, 0);
        this.leftGills.setRotationPoint(1.0F, 22.0F, -6.0F);

        this.rightGills = new ModelRenderer(this, 44, 0);
        this.rightGills.mirror = true;
        this.rightGills.addBox(-3.0F, -3.0F, 0.0F, 3, 3, 0);
        this.rightGills.setRotationPoint(-1.0F, 22.0F, -6.0F);

        float[][] at = { { 1.0F, -4.0F }, { -1.0F, -4.0F }, { 1.0F, 4.0F }, { -1.0F, 4.0F } };
        for (int i = 0; i < 4; ++i) {
            ModelRenderer leg = new ModelRenderer(this, 50, 0);
            if (at[i][0] < 0) {
                leg.mirror = true;
            }
            leg.addBox(-0.5F, 0.0F, -0.5F, 1, 2, 1);
            leg.setRotationPoint(at[i][0], 22.5F, at[i][1]);
            this.legs[i] = leg;
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.body.render(scale);
        this.tail.render(scale);
        this.leftGills.render(scale);
        this.rightGills.render(scale);
        for (ModelRenderer leg : this.legs) {
            leg.render(scale);
        }
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity) {
        float phase = FishAnimation.phase(entity, ageInTicks);
        float amp = FishAnimation.amplitude(entity, ageInTicks);

        // A slow wriggle that grows toward the tail.
        float wave = 0.15F + amp;
        this.body.rotateAngleY = MathHelper.sin(phase * 0.6F) * wave * 0.15F;
        this.head.rotateAngleY = -this.body.rotateAngleY * 1.5F;
        this.tail.rotateAngleY = MathHelper.sin(phase * 0.6F - 1.0F) * wave * 0.7F;
        this.tailFin.rotateAngleY = MathHelper.sin(phase * 0.6F - 1.8F) * wave * 0.4F;

        // Gills swept back, fluttering gently all the time.
        float flutter = MathHelper.sin(ageInTicks * 0.25F) * 0.15F;
        this.leftGills.rotateAngleY = -0.6F + flutter + this.head.rotateAngleY;
        this.rightGills.rotateAngleY = 0.6F - flutter + this.head.rotateAngleY;

        // Tiny legs splayed out, paddling in pairs (front left with back right).
        float paddle = MathHelper.sin(phase * 0.8F) * (0.2F + amp * 0.8F);
        for (int i = 0; i < 4; ++i) {
            boolean left = i % 2 == 0;
            this.legs[i].rotateAngleZ = left ? -0.9F : 0.9F;
            this.legs[i].rotateAngleX = (i == 0 || i == 3) ? paddle : -paddle;
        }
    }
}
