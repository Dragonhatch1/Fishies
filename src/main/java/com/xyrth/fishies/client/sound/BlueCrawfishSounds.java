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
 * Plays the blue crawfish sound for any blue crawfish the player is within hearing range of. The sound plays once,
 * then waits {@link #SECONDS_BETWEEN} seconds of silence before playing again. Walking into range plays it right away.
 *
 * <p>
 * Checks once a second, so it costs almost nothing, and does nothing at all while no blue crawfish is loaded.
 */
public class BlueCrawfishSounds {

    /** Seconds of silence between the end of one play and the start of the next. */
    public static final int SECONDS_BETWEEN = 10;

    private static final int CHECK_EVERY_TICKS = 20;
    private static final int TICKS_BETWEEN = SECONDS_BETWEEN * 20;

    /** Per blue crawfish (by entity ID): the sound playing now, or when the last one ended. */
    private final Map<Integer, State> states = new HashMap<>();
    private int ticks;

    private static class State {

        BlueCrawfishSound sound;
        int endedAtTick;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            this.states.clear();
            return;
        }

        if (++this.ticks % CHECK_EVERY_TICKS != 0) {
            return;
        }

        double rangeSq = BlueCrawfishSound.RANGE * BlueCrawfishSound.RANGE;

        // Forget crawfish that are gone or out of range, so walking back into range plays the sound right away.
        Iterator<Map.Entry<Integer, State>> it = this.states.entrySet()
            .iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, State> entry = it.next();
            Entity entity = mc.theWorld.getEntityByID(entry.getKey());
            if (!(entity instanceof EntityCrawfish) || entity.isDead
                || !((EntityCrawfish) entity).isBlue()
                || mc.thePlayer.getDistanceSqToEntity(entity) >= rangeSq) {
                it.remove();
            }
        }

        for (Object o : mc.theWorld.loadedEntityList) {
            Entity entity = (Entity) o;
            if (!(entity instanceof EntityCrawfish)) {
                continue;
            }

            EntityCrawfish crawfish = (EntityCrawfish) entity;
            if (!crawfish.isBlue() || crawfish.isDead || mc.thePlayer.getDistanceSqToEntity(crawfish) >= rangeSq) {
                continue;
            }

            State state = this.states.get(crawfish.getEntityId());
            if (state == null) {
                state = new State();
                this.states.put(crawfish.getEntityId(), state);
            } else if (state.sound != null) {
                if (!state.sound.isDonePlaying() && mc.getSoundHandler()
                    .isSoundPlaying(state.sound)) {
                    continue; // still playing
                }
                // Just finished: start the pause.
                state.sound = null;
                state.endedAtTick = this.ticks;
                continue;
            } else if (this.ticks - state.endedAtTick < TICKS_BETWEEN) {
                continue; // still in the pause
            }

            state.sound = new BlueCrawfishSound(crawfish);
            mc.getSoundHandler()
                .playSound(state.sound);
        }
    }
}
