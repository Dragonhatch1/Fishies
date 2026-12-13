package com.xyrth.fishies.network;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: open the Start a Fishing Tourney window (after an operator's /fishies tourney start). */
public class MessageOpenTourneyStart implements IMessage {

    @Override
    public void toBytes(ByteBuf buf) {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<MessageOpenTourneyStart, IMessage> {

        @Override
        public IMessage onMessage(MessageOpenTourneyStart message, MessageContext ctx) {
            Fishies.proxy.openTourneyStart();
            return null;
        }
    }
}
