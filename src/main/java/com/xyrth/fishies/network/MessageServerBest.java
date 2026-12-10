package com.xyrth.fishies.network;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.ServerRecords;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to everyone: someone just set a new Server Biggest or Server Smallest. Each client posts a chat line in its
 * own units and, unless turned off, plays the big on-screen announcement.
 */
public class MessageServerBest implements IMessage {

    public int food;
    /** {@link ServerRecords.Kind} ordinal. */
    public int kind;
    public String name;
    public float length;
    public float weight;

    public MessageServerBest() {}

    public MessageServerBest(ServerRecords.Kind kind, FishiesFood food, String name, float length, float weight) {
        this.kind = kind.ordinal();
        this.food = food.ordinal();
        this.name = name;
        this.length = length;
        this.weight = weight;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.food);
        buf.writeByte(this.kind);
        ByteBufUtils.writeUTF8String(buf, this.name);
        buf.writeFloat(this.length);
        buf.writeFloat(this.weight);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.food = buf.readByte();
        this.kind = buf.readByte();
        this.name = ByteBufUtils.readUTF8String(buf);
        this.length = buf.readFloat();
        this.weight = buf.readFloat();
    }

    public static class Handler implements IMessageHandler<MessageServerBest, IMessage> {

        @Override
        public IMessage onMessage(MessageServerBest message, MessageContext ctx) {
            Fishies.proxy.receiveServerBest(message);
            return null;
        }
    }
}
