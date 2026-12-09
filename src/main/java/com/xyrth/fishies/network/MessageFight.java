package com.xyrth.fishies.network;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to the angler: the state of their tension fight, for the line bar over the hotbar. Sent every other tick
 * while fighting, and once more when it ends (with how it ended).
 */
public class MessageFight implements IMessage {

    public static final byte FIGHTING = 0;
    public static final byte LANDED = 1;
    public static final byte SNAPPED = 2;
    public static final byte THROWN = 3;

    public byte state;
    public int food;
    public float tension;
    public float zoneCenter;
    public float zoneWidth;
    public float stamina;
    /** The fish's pull last tick (tension per tick). */
    public float pull;
    /** True while the fish is making a run. */
    public boolean running;
    /** Line out, in blocks (metres). */
    public float lineLeft;

    public MessageFight() {}

    public MessageFight(byte state, int food, float tension, float zoneCenter, float zoneWidth, float stamina,
        float pull, boolean running, float lineLeft) {
        this.state = state;
        this.food = food;
        this.tension = tension;
        this.zoneCenter = zoneCenter;
        this.zoneWidth = zoneWidth;
        this.stamina = stamina;
        this.pull = pull;
        this.running = running;
        this.lineLeft = lineLeft;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.state);
        buf.writeByte(this.food);
        buf.writeFloat(this.tension);
        buf.writeFloat(this.zoneCenter);
        buf.writeFloat(this.zoneWidth);
        buf.writeFloat(this.stamina);
        buf.writeFloat(this.pull);
        buf.writeBoolean(this.running);
        buf.writeFloat(this.lineLeft);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.state = buf.readByte();
        this.food = buf.readByte();
        this.tension = buf.readFloat();
        this.zoneCenter = buf.readFloat();
        this.zoneWidth = buf.readFloat();
        this.stamina = buf.readFloat();
        this.pull = buf.readFloat();
        this.running = buf.readBoolean();
        this.lineLeft = buf.readFloat();
    }

    public static class Handler implements IMessageHandler<MessageFight, IMessage> {

        @Override
        public IMessage onMessage(MessageFight message, MessageContext ctx) {
            Fishies.proxy.receiveFight(message);
            return null;
        }
    }
}
