package com.xyrth.fishies.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.xyrth.fishies.fishing.EntityFishiesHook;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Client to server: the player started or stopped holding right-click while fighting a fish (tension fishing). Sent
 * the moment it changes, so reeling responds right away instead of waiting on Minecraft's repeated right-clicks.
 */
public class MessageReel implements IMessage {

    public boolean reeling;

    public MessageReel() {}

    public MessageReel(boolean reeling) {
        this.reeling = reeling;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.reeling);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.reeling = buf.readBoolean();
    }

    public static class Handler implements IMessageHandler<MessageReel, IMessage> {

        @Override
        public IMessage onMessage(MessageReel message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null && player.fishEntity instanceof EntityFishiesHook) {
                // Only a flag: the hook reads it on its own tick.
                ((EntityFishiesHook) player.fishEntity).setReeling(message.reeling);
            }
            return null;
        }
    }
}
