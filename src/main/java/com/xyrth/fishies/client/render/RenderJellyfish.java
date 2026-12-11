package com.xyrth.fishies.client.render;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.client.model.ModelJellyfish;
import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * The freshwater jellyfish: see-through, and always upright. It turns to face where it drifts but never tips its nose
 * up or down like a fish; a dead one slowly flips over.
 */
public class RenderJellyfish extends RenderSwimmingFish {

    public RenderJellyfish() {
        super(new ModelJellyfish(), "freshwater_jellyfish", 0.5F, true);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float ageInTicks, float bodyYaw, float partialTicks) {
        if (!(entity instanceof EntitySwimmingFish)) {
            super.rotateCorpse(entity, ageInTicks, bodyYaw, partialTicks);
            return;
        }
        EntitySwimmingFish jelly = (EntitySwimmingFish) entity;
        float yaw = jelly.prevSwimYaw
            + MathHelper.wrapAngleTo180_float(jelly.swimYaw - jelly.prevSwimYaw) * partialTicks;
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        if (jelly.deathTime > 0) {
            float pivot = jelly.height * 0.5F;
            float progress = Math.min(1.0F, (jelly.deathTime + partialTicks - 1.0F) / 20.0F);
            GL11.glTranslatef(0.0F, pivot, 0.0F);
            GL11.glRotatef(progress * 180.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -pivot, 0.0F);
        }
    }
}
