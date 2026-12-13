package com.xyrth.fishies.network;

import com.xyrth.fishies.Fishies;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: open the Stop a Tourney window (after an operator's /fishies tourney stop). */
public class MessageOpenTourneyStop implements IMessage {

    @Override
    public void toBytes(ByteBuf buf) {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<MessageOpenTourneyStop, IMessage> {

        @Override
        public IMessage onMessage(MessageOpenTourneyStop message, MessageContext ctx) {
            Fishies.proxy.openTourneyStop();
            return null;
        }
    }
}
