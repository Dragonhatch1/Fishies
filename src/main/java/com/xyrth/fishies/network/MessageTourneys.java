package com.xyrth.fishies.network;

import net.minecraft.nbt.NBTTagCompound;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Server to client: this player's view of the Fishing Tourneys (see TourneyManager.sync). Sent on login and whenever a
 * tourney starts, ends, gains or loses an angler, or its standings change.
 */
public class MessageTourneys implements IMessage {

    private NBTTagCompound data;

    public MessageTourneys() {}

    public MessageTourneys(NBTTagCompound data) {
        this.data = data;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, this.data);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.data = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageTourneys, IMessage> {

        @Override
        public IMessage onMessage(MessageTourneys message, MessageContext ctx) {
            Fishies.proxy.receiveTourneys(message.data);
            return null;
        }
    }
}
