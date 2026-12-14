package com.xyrth.fishies.tourney;

import java.util.Arrays;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;

import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageOpenTourneyStart;
import com.xyrth.fishies.network.MessageOpenTourneyStop;

/**
 * /fishies tourney start: opens the window for starting a Fishing Tourney. /fishies tourney stop: the window for ending
 * or
 * cancelling running ones. Server operators only (single player: with cheats
 * on). Players join tourneys from their Fishing Log instead.
 */
public class CommandFishies extends CommandBase {

    @Override
    public String getCommandName() {
        return "fishies";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/fishies tourney <start|stop>";
    }

    /** Operators (permission level 2). */
    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length != 2 || !"tourney".equalsIgnoreCase(args[0])
            || !"start".equalsIgnoreCase(args[1]) && !"stop".equalsIgnoreCase(args[1])) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if ("stop".equalsIgnoreCase(args[1])) {
            TourneyManager.sync(player); // fresh list before the window opens
            FishiesNetwork.CHANNEL.sendTo(new MessageOpenTourneyStop(), player);
        } else {
            FishiesNetwork.CHANNEL.sendTo(new MessageOpenTourneyStart(), player);
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "tourney");
        }
        return args.length == 2 && "tourney".equalsIgnoreCase(args[0])
            ? getListOfStringsMatchingLastWord(args, "start", "stop")
            : null;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List getCommandAliases() {
        return Arrays.asList();
    }
}
