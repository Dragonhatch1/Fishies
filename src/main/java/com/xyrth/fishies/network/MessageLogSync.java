package com.xyrth.fishies.network;

import net.minecraft.nbt.NBTTagCompound;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: the player's whole Fishing Log (on login). */
public class MessageLogSync implements IMessage {

    private NBTTagCompound log;

    public MessageLogSync() {}

    public MessageLogSync(NBTTagCompound log) {
        this.log = log;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, this.log);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.log = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageLogSync, IMessage> {

        @Override
        public IMessage onMessage(MessageLogSync message, MessageContext ctx) {
            Fishies.proxy.receiveFishingLog(message.log);
            return null;
        }
    }
}
