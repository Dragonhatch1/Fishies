package com.xyrth.fishies.network;

import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.item.FishiesFood;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to client: the player just landed a fish. The client adds it to its copy of the log and tells the player its
 * length and weight in chat, in their chosen units.
 */
public class MessageCatch implements IMessage {

    public int food;
    public float length;
    public float weight;
    public long date;
    public boolean newBest;
    public boolean shiny;

    public MessageCatch() {}

    public MessageCatch(FishiesFood food, float length, float weight, long date, boolean newBest, boolean shiny) {
        this.shiny = shiny;
        this.food = food.ordinal();
        this.length = length;
        this.weight = weight;
        this.date = date;
        this.newBest = newBest;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.food);
        buf.writeFloat(this.length);
        buf.writeFloat(this.weight);
        buf.writeLong(this.date);
        buf.writeBoolean(this.newBest);
        buf.writeBoolean(this.shiny);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.food = buf.readByte();
        this.length = buf.readFloat();
        this.weight = buf.readFloat();
        this.date = buf.readLong();
        this.newBest = buf.readBoolean();
        this.shiny = buf.readBoolean();
    }

    public static class Handler implements IMessageHandler<MessageCatch, IMessage> {

        @Override
        public IMessage onMessage(MessageCatch message, MessageContext ctx) {
            Fishies.proxy.receiveCatch(message);
            return null;
        }
    }
}
