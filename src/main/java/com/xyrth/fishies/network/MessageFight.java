package com.xyrth.fishies.network;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to the angler, for tension fishing. Sent once when the fight starts (FIGHTING, with what the client needs to
 * run its own copy of the fight: the fish, its size, the distance and the random seed) and once when it ends (with how
 * it ended: the server has the last word). In between the client plays the fight itself and reports its reel inputs
 * (see {@link MessageReel}).
 */
public class MessageFight implements IMessage {

    public static final byte FIGHTING = 0;
    public static final byte LANDED = 1;
    public static final byte SNAPPED = 2;
    public static final byte THROWN = 3;

    public byte state;
    /** The fish's FishiesFood ordinal (only meaningful when the fight starts). */
    public int food;
    /** The fight's random seed (start only). */
    public long seed;
    /** The fish's size relative to its species' typical (start only). */
    public float size;
    /** Distance to the fish, blocks (start only). */
    public float distance;

    public MessageFight() {}

    public MessageFight(byte state, int food, long seed, float size, float distance) {
        this.state = state;
        this.food = food;
        this.seed = seed;
        this.size = size;
        this.distance = distance;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.state);
        if (this.state == FIGHTING) {
            buf.writeByte(this.food);
            buf.writeLong(this.seed);
            buf.writeFloat(this.size);
            buf.writeFloat(this.distance);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.state = buf.readByte();
        if (this.state == FIGHTING) {
            this.food = buf.readByte();
            this.seed = buf.readLong();
            this.size = buf.readFloat();
            this.distance = buf.readFloat();
        }
    }

    public static class Handler implements IMessageHandler<MessageFight, IMessage> {

        @Override
        public IMessage onMessage(MessageFight message, MessageContext ctx) {
            Fishies.proxy.receiveFight(message);
            return null;
        }
    }
}
