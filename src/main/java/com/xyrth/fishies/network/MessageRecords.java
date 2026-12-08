package com.xyrth.fishies.network;

import net.minecraft.nbt.NBTTagCompound;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to client: the server's best catch of every species. Sent on login, and to everyone whenever a record falls
 * (the whole table is only a few hundred bytes).
 */
public class MessageRecords implements IMessage {

    private NBTTagCompound records;

    public MessageRecords() {}

    public MessageRecords(NBTTagCompound records) {
        this.records = records;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, this.records);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.records = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageRecords, IMessage> {

        @Override
        public IMessage onMessage(MessageRecords message, MessageContext ctx) {
            Fishies.proxy.receiveServerRecords(message.records);
            return null;
        }
    }
}
