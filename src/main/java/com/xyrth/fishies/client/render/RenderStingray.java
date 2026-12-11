package com.xyrth.fishies.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.client.model.ModelStingray;
import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * The stingrays: a flat disc glides rather than nosing up and down like a fish. It only tips its nose a little when it
 * climbs or dives, banks gently into its turns, and lies flat when beached instead of rolling onto its side.
 */
public class RenderStingray extends RenderSwimmingFish {

    /** How much of a fish's nose-up/nose-down tilt a ray shows. */
    private static final float PITCH_SHARE = 0.3F;
    /** Degrees of bank per degree of turn this tick, and the most it banks. */
    private static final float BANK_PER_TURN = 3.0F;
    private static final float MAX_BANK = 18.0F;

    public RenderStingray(String texture, float scale) {
        this(new ModelStingray(), texture, scale);
    }

    /** A ray with its own model (the obsidian ray). */
    public RenderStingray(ModelBase model, String texture, float scale) {
        super(model, texture, scale);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float ageInTicks, float bodyYaw, float partialTicks) {
        if (!(entity instanceof EntitySwimmingFish)) {
            super.rotateCorpse(entity, ageInTicks, bodyYaw, partialTicks);
            return;
        }
        EntitySwimmingFish ray = (EntitySwimmingFish) entity;
        float turn = MathHelper.wrapAngleTo180_float(ray.swimYaw - ray.prevSwimYaw);
        float yaw = ray.prevSwimYaw + turn * partialTicks;
        float pitch = (ray.prevSwimPitch + (ray.swimPitch - ray.prevSwimPitch) * partialTicks) * PITCH_SHARE;
        float bank = Math.max(-MAX_BANK, Math.min(MAX_BANK, -turn * BANK_PER_TURN));

        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        float pivot = ray.height * 0.5F;
        GL11.glTranslatef(0.0F, pivot, 0.0F);
        if (ray.deathTime > 0) {
            float progress = MathHelper
                .sqrt_float(Math.min(1.0F, (ray.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F));
            GL11.glRotatef(progress * 180.0F, 0.0F, 0.0F, 1.0F);
        } else if (ray.isInWater()) {
            GL11.glRotatef(bank, 0.0F, 0.0F, 1.0F);
        }
        GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, -pivot, 0.0F);
    }
}
