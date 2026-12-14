package com.xyrth.fishies.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import com.xyrth.fishies.tourney.TourneyManager;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Client to server: a Fishing Tourney request. Start (operators, with the settings from the Tourney window), join,
 * leave, claim prizes, or (operators) end a tourney now or cancel it. Handled on the server's next tick (see
 * TourneyManager.queue).
 */
public class MessageTourneyAction implements IMessage {

    public static final int START = 0, JOIN = 1, LEAVE = 2, CLAIM = 3, END_NOW = 4, CANCEL = 5;

    private int action;
    private int id;
    private NBTTagCompound settings;

    public MessageTourneyAction() {}

    public MessageTourneyAction(int action, int id, NBTTagCompound settings) {
        this.action = action;
        this.id = id;
        this.settings = settings != null ? settings : new NBTTagCompound();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.action);
        buf.writeInt(this.id);
        ByteBufUtils.writeTag(buf, this.settings);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.action = buf.readByte();
        this.id = buf.readInt();
        this.settings = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageTourneyAction, IMessage> {

        @Override
        public IMessage onMessage(final MessageTourneyAction message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            TourneyManager.queue(new Runnable() {

                @Override
                public void run() {
                    switch (message.action) {
                        case START:
                            if (message.settings != null) {
                                TourneyManager.start(player, message.settings);
                            }
                            break;
                        case JOIN:
                            TourneyManager.join(player, message.id);
                            break;
                        case LEAVE:
                            TourneyManager.leave(player);
                            break;
                        case CLAIM:
                            TourneyManager.claim(player, message.id);
                            break;
                        case END_NOW:
                            TourneyManager.stop(player, message.id, true);
                            break;
                        case CANCEL:
                            TourneyManager.stop(player, message.id, false);
                            break;
                        default:
                            break;
                    }
                }
            });
            return null;
        }
    }
}
