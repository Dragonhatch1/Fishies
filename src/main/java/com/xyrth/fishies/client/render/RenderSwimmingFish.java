package com.xyrth.fishies.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.entity.EntitySwimmingFish;

/**
 * Renders salmon, trout and catfish. Turns the body to face where the fish is swimming and tips the nose up or down
 * with its climb (so jumping fish arc nose-up, then nose-down). Beached fish lie on their side, and dead fish roll
 * belly-up.
 */
public class RenderSwimmingFish extends RenderLiving {

    private final ResourceLocation texture;
    /** The shiny variant's texture: the same layout in alternate colours (textures/entity/<name>_shiny.png). */
    private final ResourceLocation shinyTexture;
    private final float scale;
    private final boolean translucent;

    /**
     * Set by {@link com.xyrth.fishies.client.SunglassesGlow} while it draws a glow outline: when above 0, the model is
     * drawn flat (no texture, in the current GL colour) and scaled up by this much. 0 for normal drawing.
     */
    public static float outlineScale = 0.0F;

    public RenderSwimmingFish(ModelBase model, String textureName, float scale) {
        this(model, textureName, scale, false);
    }

    /** @param translucent draw see-through (uses the texture's alpha), for the glass shrimp */
    public RenderSwimmingFish(ModelBase model, String textureName, float scale, boolean translucent) {
        super(model, 0.3F * scale);
        this.texture = new ResourceLocation(Fishies.MODID, "textures/entity/" + textureName + ".png");
        this.shinyTexture = new ResourceLocation(Fishies.MODID, "textures/entity/" + textureName + "_shiny.png");
        this.scale = scale;
        this.translucent = translucent;
    }

    /** See-through species are drawn with blending, the same way vanilla draws invisible-but-visible mobs. */
    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks,
        float headYaw, float headPitch, float scale) {
        if (outlineScale > 0.0F) {
            // Glow outline (Polarized Sunglasses): the shape only, in whatever colour SunglassesGlow set.
            this.mainModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);
            return;
        }
        if (!this.translucent || entity.isInvisible()) {
            super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);
            return;
        }
        this.bindEntityTexture(entity);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
        this.mainModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
    }

    /**
     * Draws the fish at its smoothed position (see EntitySwimmingFish.smoothX) instead of the raw one, so slow
     * swimming glides instead of stepping. The shadow and name tag move with it.
     */
    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        if (entity instanceof EntitySwimmingFish && ((EntitySwimmingFish) entity).hasSmoothPosition()) {
            EntitySwimmingFish fish = (EntitySwimmingFish) entity;
            double rawX = fish.lastTickPosX + (fish.posX - fish.lastTickPosX) * partialTicks;
            double rawY = fish.lastTickPosY + (fish.posY - fish.lastTickPosY) * partialTicks;
            double rawZ = fish.lastTickPosZ + (fish.posZ - fish.lastTickPosZ) * partialTicks;
            double smoothX = fish.prevSmoothX + (fish.smoothX - fish.prevSmoothX) * partialTicks;
            double smoothY = fish.prevSmoothY + (fish.smoothY - fish.prevSmoothY) * partialTicks;
            double smoothZ = fish.prevSmoothZ + (fish.smoothZ - fish.prevSmoothZ) * partialTicks;
            x += smoothX - rawX;
            y += smoothY - rawY;
            z += smoothZ - rawZ;
        }
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (entity instanceof EntitySwimmingFish && ((EntitySwimmingFish) entity).isShiny()) {
            return this.shinyTexture;
        }
        return this.texture;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        // Species scale, times this fish's own size (see FishSizes).
        float size = entity instanceof EntitySwimmingFish ? ((EntitySwimmingFish) entity).getSizeScale() : 1.0F;
        if (outlineScale > 0.0F) {
            size *= outlineScale;
        }
        GL11.glScalef(this.scale * size, this.scale * size, this.scale * size);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float ageInTicks, float bodyYaw, float partialTicks) {
        if (!(entity instanceof EntitySwimmingFish)) {
            super.rotateCorpse(entity, ageInTicks, bodyYaw, partialTicks);
            return;
        }

        EntitySwimmingFish fish = (EntitySwimmingFish) entity;
        float yaw = fish.prevSwimYaw + MathHelper.wrapAngleTo180_float(fish.swimYaw - fish.prevSwimYaw) * partialTicks;
        float pitch = fish.prevSwimPitch + (fish.swimPitch - fish.prevSwimPitch) * partialTicks;

        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);

        // Tilt and roll around the middle of the fish, not its belly.
        float pivot = fish.height * 0.5F;
        GL11.glTranslatef(0.0F, pivot, 0.0F);

        if (fish.deathTime > 0) {
            float progress = MathHelper
                .sqrt_float(Math.min(1.0F, (fish.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F));
            GL11.glRotatef(progress * 180.0F, 0.0F, 0.0F, 1.0F);
        } else if (!fish.isInWater() && fish.onGround) {
            // Beached: lie on its side. (Mid-jump fish stay upright.)
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
        }

        GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, -pivot, 0.0F);
    }
}
