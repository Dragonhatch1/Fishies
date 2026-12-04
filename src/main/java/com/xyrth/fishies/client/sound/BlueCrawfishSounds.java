package com.xyrth.fishies.client.sound;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

import com.xyrth.fishies.entity.EntityCrawfish;

/**
 * Starts the looping sound for any blue crawfish the player gets within hearing range of. Checks once a second, so it
 * costs almost nothing, and does nothing at all while no blue crawfish is loaded.
 */
public class BlueCrawfishSounds {

    /** Playing sounds, by crawfish entity ID. */
    private final Map<Integer, BlueCrawfishSound> playing = new HashMap<>();
    private int ticks;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            this.playing.clear();
            return;
        }

        if (++this.ticks % 20 != 0) {
            return;
        }

        // Forget sounds that have finished (crawfish gone, or the player walked away).
        Iterator<BlueCrawfishSound> it = this.playing.values()
            .iterator();
        while (it.hasNext()) {
            BlueCrawfishSound sound = it.next();
            if (sound.isDonePlaying() || !mc.getSoundHandler()
                .isSoundPlaying(sound)) {
                it.remove();
            }
        }

        double rangeSq = BlueCrawfishSound.RANGE * BlueCrawfishSound.RANGE;
        for (Object o : mc.theWorld.loadedEntityList) {
            Entity entity = (Entity) o;
            if (!(entity instanceof EntityCrawfish)) {
                continue;
            }

            EntityCrawfish crawfish = (EntityCrawfish) entity;
            if (!crawfish.isBlue() || crawfish.isDead
                || this.playing.containsKey(crawfish.getEntityId())
                || mc.thePlayer.getDistanceSqToEntity(crawfish) >= rangeSq) {
                continue;
            }

            BlueCrawfishSound sound = new BlueCrawfishSound(crawfish);
            mc.getSoundHandler()
                .playSound(sound);
            this.playing.put(crawfish.getEntityId(), sound);
        }
    }
}
