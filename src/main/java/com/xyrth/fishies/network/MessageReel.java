package com.xyrth.fishies.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.xyrth.fishies.fishing.EntityFishiesHook;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Client to server, while fighting a fish (tension fishing): the reel input, tagged with the fight step it applies
 * from. The client plays the fight itself, and the server steps its own copy only as far as these inputs reach
 * (lockstep), so a laggy connection delays the server's copy but can't change how the fight goes. Sent whenever the
 * reel state changes and every couple of steps otherwise (that tells the server how far the client has got).
 */
public class MessageReel implements IMessage {

    public boolean reeling;
    /** The fight step this state applies from (the next step the client will play). */
    public int step;

    public MessageReel() {}

    public MessageReel(boolean reeling, int step) {
        this.reeling = reeling;
        this.step = step;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.reeling);
        buf.writeInt(this.step);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.reeling = buf.readBoolean();
        this.step = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MessageReel, IMessage> {

        @Override
        public IMessage onMessage(MessageReel message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null && player.fishEntity instanceof EntityFishiesHook) {
                // Only queued: the hook reads it on its own tick.
                ((EntityFishiesHook) player.fishEntity).queueReel(message.reeling, message.step);
            }
            return null;
        }
    }
}
