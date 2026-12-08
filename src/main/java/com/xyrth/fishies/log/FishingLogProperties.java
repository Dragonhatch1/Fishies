package com.xyrth.fishies.log;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/** Keeps a player's Fishing Log with the player, saved in their player data (server side). */
public class FishingLogProperties implements IExtendedEntityProperties {

    public static final String KEY = "FishiesLog";

    public final FishingLog log = new FishingLog();

    public static void register(EntityPlayer player) {
        if (player.getExtendedProperties(KEY) == null) {
            player.registerExtendedProperties(KEY, new FishingLogProperties());
        }
    }

    public static FishingLog get(EntityPlayer player) {
        FishingLogProperties props = (FishingLogProperties) player.getExtendedProperties(KEY);
        if (props == null) {
            register(player);
            props = (FishingLogProperties) player.getExtendedProperties(KEY);
        }
        return props.log;
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        tag.setTag(KEY, this.log.writeToNBT());
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        if (tag.hasKey(KEY)) {
            this.log.readFromNBT(tag.getCompoundTag(KEY));
        }
    }

    @Override
    public void init(Entity entity, World world) {}
}
