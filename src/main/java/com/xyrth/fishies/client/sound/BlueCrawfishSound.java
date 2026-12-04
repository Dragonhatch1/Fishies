package com.xyrth.fishies.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.entity.EntityCrawfish;

/**
 * The looping sound of one blue crawfish (assets/fishies/sounds/blue_crawfish.ogg). It follows the crawfish and is
 * silent at {@link #RANGE} blocks away, getting louder until it's full volume right next to it. It stops itself when
 * the crawfish is gone or the player walks out of range; {@link BlueCrawfishSounds} starts it again when they return.
 */
public class BlueCrawfishSound extends MovingSound {

    /** Hearing range in blocks. */
    public static final double RANGE = 12.0D;

    private static final ResourceLocation SOUND = new ResourceLocation(Fishies.MODID, "blue_crawfish");

    private final EntityCrawfish crawfish;

    public BlueCrawfishSound(EntityCrawfish crawfish) {
        super(SOUND);
        this.crawfish = crawfish;
        this.repeat = true;
        this.field_147665_h = 0; // repeat delay: loop with no gap
        // Volume is worked out from distance below, so turn off Minecraft's own distance fade.
        this.field_147666_i = ISound.AttenuationType.NONE;
        this.volume = volumeForPlayer();
        updatePosition();
    }

    public EntityCrawfish getCrawfish() {
        return this.crawfish;
    }

    @Override
    public void update() {
        if (this.crawfish.isDead || !this.crawfish.isBlue()) {
            this.donePlaying = true;
            return;
        }

        float newVolume = volumeForPlayer();
        if (newVolume <= 0.0F) {
            this.donePlaying = true;
            return;
        }

        this.volume = newVolume;
        updatePosition();
    }

    private void updatePosition() {
        this.xPosF = (float) this.crawfish.posX;
        this.yPosF = (float) this.crawfish.posY;
        this.zPosF = (float) this.crawfish.posZ;
    }

    /** 1.0 right next to the crawfish, fading to 0.0 at RANGE blocks. */
    private float volumeForPlayer() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return 0.0F;
        }
        double distance = player.getDistanceToEntity(this.crawfish);
        return MathHelper.clamp_float((float) (1.0D - distance / RANGE), 0.0F, 1.0F);
    }
}
