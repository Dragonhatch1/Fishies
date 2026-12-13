package com.xyrth.fishies.tourney;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageTourneys;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Runs the Fishing Tourneys on the server: starting (operators only), joining and leaving (from the Fishing Log),
 * scoring catches, ending on time, and handing out prizes when winners claim them.
 *
 * <ul>
 * <li>A player can be in one running tourney at a time, and can leave whenever they like. Leaving takes their catches
 * out of it.</li>
 * <li>Only catches made after joining count.</li>
 * <li>Ties go to whoever reached the score first.</li>
 * <li>Prizes are copies of what the operator set: nothing is taken from them. Winners claim from their Fishing Log,
 * so being offline when it ends is fine.</li>
 * <li>The clock only runs while the server is up: an hour with the server off takes nothing off a tourney.</li>
 * </ul>
 *
 * Requests from players arrive on the network thread, so they're queued and handled on the server's own tick.
 * Register on the FML bus.
 */
public class TourneyManager {

    public static final int MAX_HOURS = 168;
    public static final int MAX_NAME = 32;
    /** Finished tourneys are forgotten after this long, claimed or not (real time, ms): 30 days. */
    private static final long KEEP_FINISHED_MS = 30L * 24 * 60 * 60 * 1000;
    /** Shown in the standings sent to players. */
    private static final int STANDINGS_SENT = 10;

    /**
     * Clock steps are about a second apart. A gap longer than this (ms) means the server was frozen, the computer slept,
     * or a single-player world was closed and opened again: that time doesn't count.
     */
    private static final long MAX_STEP_MS = 5000L;

    private static final ConcurrentLinkedQueue<Runnable> QUEUE = new ConcurrentLinkedQueue<Runnable>();
    private int tick;
    /** Real time of the last clock step, or 0 right after the server starts (so downtime never counts). */
    private long lastStep;

    /** Runs a player's request on the server thread, on the next tick. */
    public static void queue(Runnable job) {
        QUEUE.add(job);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Runnable job;
        while ((job = QUEUE.poll()) != null) {
            job.run();
        }
        if (++this.tick % 20 != 0) {
            return;
        }
        long now = System.currentTimeMillis();
        long gap = now - this.lastStep;
        long step = this.lastStep == 0L || gap < 0L || gap > MAX_STEP_MS ? 0L : gap;
        this.lastStep = now;
        TourneyData data = TourneyData.get();
        if (data == null || data.tourneys.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (Iterator<Tourney> it = data.tourneys.iterator(); it.hasNext();) {
            Tourney t = it.next();
            if (!t.finished) {
                t.remaining -= step;
                data.markDirty(); // saved with the world's next save
                if (t.remaining <= 0L) {
                    t.finish();
                    announceEnd(t);
                    changed = true;
                }
            }
            if (t.finished && (!t.hasUnclaimed() || now - t.finishedAt > KEEP_FINISHED_MS)) {
                it.remove();
                changed = true;
            }
        }
        if (changed) {
            data.markDirty();
            syncAll();
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            sync((EntityPlayerMP) event.player);
        }
    }

    // ---------------------------------------------------------------- requests

    /** Server operators only (single player: when cheats are on). */
    public static boolean canStart(EntityPlayer player) {
        return player.canCommandSenderUseCommand(2, "fishies");
    }

    /** Starts a tourney from the settings an operator sent from the Tourney window. */
    public static void start(EntityPlayerMP op, NBTTagCompound settings) {
        TourneyData data = TourneyData.get();
        if (data == null || !canStart(op)) {
            return;
        }
        String name = settings.getString("Name")
            .trim();
        if (name.isEmpty()) {
            name = "Fishing Tourney";
        }
        if (name.length() > MAX_NAME) {
            name = name.substring(0, MAX_NAME);
        }
        Tourney t = new Tourney();
        t.name = name;
        t.type = TourneyType.byOrdinal(settings.getInteger("Type"));
        int sp = settings.getInteger("Species");
        t.species = sp < 0 ? null : FishiesFood.byDamage(sp);
        if (t.species != null && !t.species.catchable) {
            t.species = null;
        }
        if (t.type == TourneyType.MOST_CAUGHT && t.species == null) {
            tell(op, EnumChatFormatting.RED, "gui.fishies.tourney.msg.need_species");
            return;
        }
        int hours = Math.max(1, Math.min(MAX_HOURS, settings.getInteger("Hours")));
        t.remaining = hours * 3600000L;
        t.startedBy = op.getCommandSenderName();
        Tourney.prizesFromNBT(settings.getTagList("Prizes", 10), t.prizes);
        t.id = data.takeId();
        data.tourneys.add(t);
        data.markDirty();

        IChatComponent msg = prefix().appendSibling(
            new ChatComponentTranslation(
                "gui.fishies.tourney.msg.started",
                t.name,
                new ChatComponentTranslation("gui.fishies.tourney.type." + t.type.key),
                fishName(t.species),
                hours));
        msg.getChatStyle()
            .setColor(EnumChatFormatting.GOLD);
        broadcast(msg);
        syncAll();
    }

    public static void join(EntityPlayerMP player, int id) {
        TourneyData data = TourneyData.get();
        Tourney t = data == null ? null : data.byId(id);
        if (t == null || t.finished) {
            return;
        }
        Tourney current = runningOf(data, player.getUniqueID());
        if (current == t) {
            return;
        }
        if (current != null) {
            tell(player, EnumChatFormatting.RED, "gui.fishies.tourney.msg.already", current.name);
            return;
        }
        Tourney.Angler a = new Tourney.Angler();
        a.id = player.getUniqueID();
        a.name = player.getCommandSenderName();
        t.anglers.put(a.id, a);
        data.markDirty();
        tell(player, EnumChatFormatting.GREEN, "gui.fishies.tourney.msg.joined", t.name);
        syncAll();
    }

    public static void leave(EntityPlayerMP player) {
        TourneyData data = TourneyData.get();
        Tourney t = data == null ? null : runningOf(data, player.getUniqueID());
        if (t == null) {
            return;
        }
        t.anglers.remove(player.getUniqueID());
        data.markDirty();
        tell(player, EnumChatFormatting.YELLOW, "gui.fishies.tourney.msg.left", t.name);
        syncAll();
    }

    /** Hands a winner copies of the prizes for every place they won in that tourney. */
    public static void claim(EntityPlayerMP player, int id) {
        TourneyData data = TourneyData.get();
        Tourney t = data == null ? null : data.byId(id);
        if (t == null || !t.finished) {
            return;
        }
        boolean gave = false;
        for (int place = 0; place < Tourney.PLACES; ++place) {
            if (!player.getUniqueID()
                .equals(t.winners[place]) || t.claimed[place]) {
                continue;
            }
            for (int s = 0; s < Tourney.SLOTS_PER_PLACE; ++s) {
                ItemStack prize = t.prizes[place * Tourney.SLOTS_PER_PLACE + s];
                if (prize != null) {
                    ItemStack copy = prize.copy();
                    if (!player.inventory.addItemStackToInventory(copy)) {
                        player.dropPlayerItemWithRandomChoice(copy, false);
                    }
                }
            }
            t.claimed[place] = true;
            gave = true;
        }
        if (gave) {
            player.sendContainerToPlayer(player.inventoryContainer);
            tell(player, EnumChatFormatting.GREEN, "gui.fishies.tourney.msg.claimed", t.name);
            if (!t.hasUnclaimed()) {
                data.tourneys.remove(t);
            }
            data.markDirty();
            syncAll();
        }
    }

    /** A Fishies fish was landed (server). Scores it for the angler's tourney, if they're in one. */
    public static void onCatch(EntityPlayer player, FishiesFood food, float lengthCm) {
        TourneyData data = TourneyData.get();
        if (data == null || food == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Tourney t = runningOf(data, player.getUniqueID());
        if (t == null || t.remaining <= 0L) {
            return;
        }
        Tourney.Angler a = t.anglers.get(player.getUniqueID());
        UUID before = t.leader();
        if (!t.recordCatch(a, food, lengthCm, now)) {
            return;
        }
        data.markDirty();
        if (player.getUniqueID()
            .equals(t.leader()) && !player.getUniqueID()
                .equals(before)) {
            IChatComponent msg = prefix()
                .appendSibling(new ChatComponentTranslation("gui.fishies.tourney.msg.lead", a.name, t.name, score(t, a)));
            msg.getChatStyle()
                .setColor(EnumChatFormatting.GREEN);
            broadcast(msg);
        }
        syncAll();
    }

    /**
     * An operator stops a running tourney from the Stop a Tourney window. award: end it now with the standings as they
     * are (the top 3 can claim their prizes); otherwise cancel it (no winners, no prizes, removed).
     */
    public static void stop(EntityPlayerMP op, int id, boolean award) {
        if (!canStart(op)) {
            return;
        }
        TourneyData data = TourneyData.get();
        if (data == null) {
            return;
        }
        Tourney t = null;
        for (Tourney each : data.tourneys) {
            if (each.id == id && !each.finished) {
                t = each;
            }
        }
        if (t == null) {
            sync(op); // already over: just refresh their list
            return;
        }
        if (award) {
            t.finish();
            announceEnd(t, op.getCommandSenderName());
        } else {
            data.tourneys.remove(t);
            IChatComponent msg = prefix().appendSibling(
                new ChatComponentTranslation("gui.fishies.tourney.msg.cancelled", t.name, op.getCommandSenderName()));
            msg.getChatStyle()
                .setColor(EnumChatFormatting.GOLD);
            broadcast(msg);
        }
        data.markDirty();
        syncAll();
    }

    // ---------------------------------------------------------------- the end

    private static void announceEnd(Tourney t) {
        announceEnd(t, null);
    }

    /** endedBy: the operator who ended it early, or null when its time ran out. */
    private static void announceEnd(Tourney t, String endedBy) {
        IChatComponent msg = prefix().appendSibling(
            endedBy == null ? new ChatComponentTranslation("gui.fishies.tourney.msg.over", t.name)
                : new ChatComponentTranslation("gui.fishies.tourney.msg.ended_early", t.name, endedBy));
        msg.getChatStyle()
            .setColor(EnumChatFormatting.GOLD);
        broadcast(msg);
        if (t.winners[0] == null) {
            broadcast(new ChatComponentTranslation("gui.fishies.tourney.msg.nobody"));
            return;
        }
        List<Tourney.Angler> standings = t.standings();
        for (int place = 0; place < Tourney.PLACES && place < standings.size(); ++place) {
            Tourney.Angler a = standings.get(place);
            broadcast(
                new ChatComponentTranslation(
                    "gui.fishies.tourney.msg.place",
                    new ChatComponentTranslation("gui.fishies.tourney.place." + (place + 1)),
                    a.name,
                    score(t, a)));
            EntityPlayerMP winner = online(a.id);
            if (winner != null && t.hasPrize(place)) {
                tell(winner, EnumChatFormatting.GREEN, "gui.fishies.tourney.msg.claim");
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    /** The running tourney this player is in, or null. */
    public static Tourney runningOf(TourneyData data, UUID player) {
        for (Tourney t : data.tourneys) {
            if (!t.finished && t.anglers.containsKey(player)) {
                return t;
            }
        }
        return null;
    }

    private static String score(Tourney t, Tourney.Angler a) {
        return t.type == TourneyType.MOST_CAUGHT ? String.valueOf(a.count)
            : String.format(Locale.ROOT, "%.1f cm", a.best);
    }

    private static IChatComponent fishName(FishiesFood food) {
        return food == null ? new ChatComponentTranslation("gui.fishies.tourney.anyfish")
            : new ChatComponentTranslation("entity." + food.species.fullName() + ".name");
    }

    private static IChatComponent prefix() {
        return new ChatComponentText("[")
            .appendSibling(new ChatComponentTranslation("gui.fishies.tourney.prefix"))
            .appendText("] ");
    }

    private static void tell(EntityPlayer player, EnumChatFormatting colour, String key, Object... args) {
        player.addChatMessage(
            new ChatComponentTranslation(key, args).setChatStyle(new ChatStyle().setColor(colour)));
    }

    private static void broadcast(IChatComponent msg) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            server.getConfigurationManager()
                .sendChatMsg(msg);
        }
    }

    private static EntityPlayerMP online(UUID id) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return null;
        }
        for (Object o : server.getConfigurationManager().playerEntityList) {
            EntityPlayerMP p = (EntityPlayerMP) o;
            if (p.getUniqueID()
                .equals(id)) {
                return p;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- telling players

    /** Sends everyone online their own view of the tourneys. */
    public static void syncAll() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return;
        }
        for (Object o : server.getConfigurationManager().playerEntityList) {
            sync((EntityPlayerMP) o);
        }
    }

    /**
     * Sends one player what their Fishing Log shows: every running tourney (with its standings), which one they're in,
     * and any finished tourney with prizes for them to claim.
     */
    public static void sync(EntityPlayerMP player) {
        TourneyData data = TourneyData.get();
        NBTTagCompound root = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        int mine = -1;
        if (data != null) {
            UUID me = player.getUniqueID();
            for (Tourney t : data.tourneys) {
                boolean claimable = false;
                if (t.finished) {
                    for (int place = 0; place < Tourney.PLACES; ++place) {
                        claimable |= me.equals(t.winners[place]) && !t.claimed[place] && t.hasPrize(place);
                    }
                    if (!claimable) {
                        continue;
                    }
                }
                NBTTagCompound v = new NBTTagCompound();
                v.setInteger("Id", t.id);
                v.setString("Name", t.name);
                v.setInteger("Type", t.type.ordinal());
                v.setInteger("Species", t.species == null ? -1 : t.species.ordinal());
                v.setLong("Left", Math.max(0L, t.remaining));
                v.setString("StartedBy", t.startedBy);
                v.setTag("Prizes", t.prizesToNBT());
                v.setInteger("Anglers", t.anglers.size());
                v.setBoolean("Finished", t.finished);
                v.setBoolean("Claimable", claimable);
                List<Tourney.Angler> standings = t.standings();
                NBTTagList rows = new NBTTagList();
                int myPlace = -1;
                for (int i = 0; i < standings.size(); ++i) {
                    Tourney.Angler a = standings.get(i);
                    boolean isMe = a.id.equals(me);
                    if (isMe) {
                        myPlace = i;
                    }
                    if (i < STANDINGS_SENT || isMe) {
                        NBTTagCompound r = new NBTTagCompound();
                        r.setInteger("Place", i);
                        r.setString("Name", a.name);
                        r.setFloat("Best", a.best);
                        r.setInteger("Count", a.count);
                        r.setBoolean("Me", isMe);
                        rows.appendTag(r);
                    }
                }
                v.setTag("Standings", rows);
                v.setInteger("Scored", standings.size());
                v.setInteger("MyPlace", myPlace);
                Tourney.Angler self = t.anglers.get(me);
                v.setBoolean("Joined", self != null && !t.finished);
                if (self != null) {
                    v.setFloat("MyBest", self.best);
                    v.setInteger("MyCount", self.count);
                    if (!t.finished) {
                        mine = t.id;
                    }
                }
                list.appendTag(v);
            }
        }
        root.setTag("Tourneys", list);
        root.setInteger("Mine", mine);
        root.setBoolean("CanStart", canStart(player));
        FishiesNetwork.CHANNEL.sendTo(new MessageTourneys(root), player);
    }
}
