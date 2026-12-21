package com.xyrth.fishies.fishing;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Config;
import com.xyrth.fishies.Fishies;
import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.item.ItemNetheriteRod;
import com.xyrth.fishies.log.FishingLogProperties;
import com.xyrth.fishies.log.ServerRecords;
import com.xyrth.fishies.network.FishiesNetwork;
import com.xyrth.fishies.network.MessageCatch;
import com.xyrth.fishies.network.MessageFight;
import com.xyrth.fishies.network.MessageServerBest;
import com.xyrth.fishies.size.FishSizes;
import com.xyrth.fishies.spawn.IFreshwaterLife;
import com.xyrth.fishies.tourney.TourneyManager;

/**
 * The Fishies bobber. When Fishies fishing is on, it replaces the vanilla bobber thrown by any fishing rod (see
 * {@link FishingHandler}).
 *
 * <p>
 * It flies, floats and hooks mobs exactly like the vanilla bobber, but nothing bites at random. Instead, while it
 * floats it looks for real Fishies fish nearby; one that decides to go for it swims over, circles, nibbles (small
 * dips) and finally bites, pulling the bobber under and running with it for 2-3 seconds. Right-clicking at any point
 * while it runs lands that fish. Too early or too late and the fish is spooked and swims off.
 *
 * <p>
 * It only exists on the server. It isn't registered as a Fishies entity, so Minecraft tracks and sends it to players
 * exactly like a vanilla bobber: clients see an ordinary vanilla bobber that just follows this one's position. That
 * keeps the line, rod and floating looking exactly like vanilla.
 */
public class EntityFishiesHook extends EntityFishHook {

    /** How long a biting fish runs with the bobber (ticks): 2 to 3 seconds. Reel in any time during the run. */
    public static final int RUN_MIN_TICKS = 40;
    public static final int RUN_MAX_TICKS = 60;

    /** Ticks the bobber has to float before fish start noticing it. */
    private static final int SETTLE_TICKS = 20;

    // ---- vanilla bobber state (private in EntityFishHook, so kept here)
    private int xTile = -1;
    private int yTile = -1;
    private int zTile = -1;
    private Block inTile;
    private boolean inGround;
    private int ticksInGround;
    private int ticksInAir;

    // ---- fishing (server)
    /** Extra Lure and Luck of the Sea from the rod itself (Thermal Foundation's rods). */
    private int rodLure;
    private int rodLuck;
    /** The fish currently going for the bobber, or null. */
    private EntitySwimmingFish engagedFish;
    private int ticksFloating;
    private int searchCooldown;
    /** Ticks left to reel in after a bite (0 = no bite going on). */
    private int biteTicks;
    /** Ticks since the last exact position sent to players (see syncPosition). */
    private int syncTimer;
    /** Tension fishing: the fight after the hook is set, or null. */
    private LineFight fight;
    /** What the client needs to play the same fight (see MessageFight). */
    private long fightSeed;
    private float fightSize;
    private float fightDistance;
    /**
     * Whether the angler was holding right-click at the fight step last played. The fight runs in lockstep with the
     * angler's client (see MessageReel): the server plays step n only once the client has reported its input for n, so
     * a lagging connection delays the fight here but never changes how it goes.
     */
    private boolean reeling;
    /**
     * Reel inputs from the angler's client: {step, 1 if reeling}. Filled on the network thread, so guarded by itself.
     */
    private final ArrayDeque<int[]> incomingReel = new ArrayDeque<int[]>();
    /** The same, taken over on the main thread, in order. */
    private final ArrayDeque<int[]> pendingReel = new ArrayDeque<int[]>();
    /** The furthest step the client has reported an input for: steps up to this are safe to play. */
    private int knownStep;
    /** Steps of the fight played so far. */
    private int stepsPlayed;
    /** Server ticks the fight has run. */
    private int fightTicks;
    /** Set when a MessageReel arrives (network thread); the fight tick clears it. */
    private volatile boolean heardReel;
    /** Wall-clock times (ms) of the last word from the angler's client and the last fight tick, for cutting loose. */
    private volatile long lastHeardMs;
    private volatile long lastTickMs;
    /** A fight quiet for this long (8 s) can be ended with a right-click. */
    private static final long STALL_MS = 8000L;
    /** Why the fight is ending, if it isn't the usual way; for the log. */
    private String endReason = "";
    /** Fight ticks since the angler's client last reported anything. */
    private int reelSilence;
    /** Past this many ticks (30 s) without a word from the angler's client, the fish gets off. */
    private static final int REEL_TIMEOUT = 600;
    /** The most steps played in one tick, to catch up after lag. */
    private static final int MAX_STEPS_PER_TICK = 3;
    /**
     * The fight may be at most this many steps ahead of the ticks it has been running (2 s), whatever the client says.
     */
    private static final int MAX_STEPS_AHEAD = 40;
    /** The most inputs held waiting; a client sends a handful a second, so more than this is junk. */
    private static final int MAX_QUEUED_REEL = 64;

    /** Thrown by a player (server only). */
    public EntityFishiesHook(World world, EntityPlayer angler) {
        super(world, angler);
        // Never shown on fire; whether it survives lava depends on the rod (see burnUp).
        this.isImmuneToFire = true;
    }

    public void setRodBonus(int lure, int luck) {
        this.rodLure = lure;
        this.rodLuck = luck;
    }

    /** Durability a normal rod loses when its bobber burns up in lava. */
    private static final int BURN_DAMAGE = 3;

    // ---------------------------------------------------------------- spawning and saving

    /** Bobbers are never saved with the chunk (vanilla's aren't either). */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {}

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {}

    // ---------------------------------------------------------------- update (vanilla movement, Fishies biting)

    @Override
    public void onUpdate() {
        // Entity.onUpdate(), skipping the vanilla bobber's update (which has the random bites).
        this.onEntityUpdate();

        EntityPlayer angler = this.field_146042_b;

        if (!this.worldObj.isRemote) {
            if (angler == null) {
                this.setDead();
                return;
            }
            ItemStack held = angler.getCurrentEquippedItem();
            if (angler.isDead || !angler.isEntityAlive()
                || held == null
                || !(held.getItem() instanceof ItemFishingRod)
                || this.getDistanceSqToEntity(angler) > 1024.0D) {
                this.setDead();
                return;
            }

            syncPosition();

            // Hooked onto a mob: follow it.
            if (this.field_146043_c != null) {
                if (!this.field_146043_c.isDead) {
                    this.posX = this.field_146043_c.posX;
                    this.posY = this.field_146043_c.boundingBox.minY + this.field_146043_c.height * 0.8D;
                    this.posZ = this.field_146043_c.posZ;
                    return;
                }
                this.field_146043_c = null;
            }
        }

        if (this.field_146044_a > 0) {
            --this.field_146044_a;
        }

        if (this.fight != null) {
            this.inGround = false;
        }
        if (this.inGround) {
            if (this.worldObj.getBlock(this.xTile, this.yTile, this.zTile) == this.inTile) {
                if (++this.ticksInGround == 1200) {
                    this.setDead();
                }
                return;
            }
            this.inGround = false;
            this.motionX *= this.rand.nextFloat() * 0.2F;
            this.motionY *= this.rand.nextFloat() * 0.2F;
            this.motionZ *= this.rand.nextFloat() * 0.2F;
            this.ticksInGround = 0;
            this.ticksInAir = 0;
        } else {
            ++this.ticksInAir;
        }

        // Flight: hit blocks or mobs.
        Vec3 start = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        Vec3 end = Vec3
            .createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        MovingObjectPosition hit = this.worldObj.rayTraceBlocks(start, end);
        start = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        end = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        if (hit != null) {
            end = Vec3.createVectorHelper(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
        }

        Entity hitEntity = null;
        List<?> nearby = this.worldObj.getEntitiesWithinAABBExcludingEntity(
            this,
            this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ)
                .expand(1.0D, 1.0D, 1.0D));
        double closest = 0.0D;
        for (Object object : nearby) {
            Entity entity = (Entity) object;
            // Fishies creatures are never snagged by the bobber: fish swimming past (or coming to bite) would get
            // hooked like a mob, drag the bobber along on top of them and couldn't be landed.
            if (entity instanceof IFreshwaterLife) {
                continue;
            }
            if (entity.canBeCollidedWith() && (entity != angler || this.ticksInAir >= 5)) {
                AxisAlignedBB box = entity.boundingBox.expand(0.3D, 0.3D, 0.3D);
                MovingObjectPosition intercept = box.calculateIntercept(start, end);
                if (intercept != null) {
                    double distance = start.distanceTo(intercept.hitVec);
                    if (distance < closest || closest == 0.0D) {
                        hitEntity = entity;
                        closest = distance;
                    }
                }
            }
        }
        if (hitEntity != null) {
            hit = new MovingObjectPosition(hitEntity);
        }

        // Not while fighting: the bobber is towed along the bottom and through the fish's mouth, and a hit would stick
        // it
        // in the ground and freeze the fight (nothing ticked it, nothing ended it, right-click did nothing).
        if (hit != null && this.fight == null) {
            if (hit.entityHit != null) {
                if (hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, angler), 0.0F)) {
                    this.field_146043_c = hit.entityHit;
                }
            } else {
                this.inGround = true;
            }
        }

        if (this.inGround) {
            return;
        }

        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        updateFlightRotation();

        // Lava: only a Netherite Rod's bobber survives it. Any other rod's bobber burns up.
        boolean inLava = this.worldObj.isAABBInMaterial(this.boundingBox, Material.lava);
        if (inLava && !this.worldObj.isRemote) {
            ItemStack rod = angler.getCurrentEquippedItem();
            if (rod == null || !(rod.getItem() instanceof ItemNetheriteRod)) {
                burnUp();
                return;
            }
        }

        float drag = this.onGround || this.isCollidedHorizontally ? 0.5F : 0.92F;

        // How much of the bobber is under water (0-1).
        int slices = 5;
        double submerged = 0.0D;
        for (int i = 0; i < slices; ++i) {
            double minY = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * i / slices;
            double maxY = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (i + 1) / slices;
            AxisAlignedBB slice = AxisAlignedBB.getBoundingBox(
                this.boundingBox.minX,
                minY,
                this.boundingBox.minZ,
                this.boundingBox.maxX,
                maxY,
                this.boundingBox.maxZ);
            // Water, or lava for a Netherite Rod (any other rod's bobber has burned up by now).
            if (this.worldObj.isAABBInMaterial(slice, Material.water)
                || inLava && this.worldObj.isAABBInMaterial(slice, Material.lava)) {
                submerged += 1.0D / slices;
            }
        }

        if (!this.worldObj.isRemote) {
            if (this.fight != null) {
                // Fighting a hooked fish: the bobber stays in its mouth wherever it goes (even out of the water).
                stepFight();
                this.setPosition(this.posX, this.posY, this.posZ);
                return;
            }
            if (submerged > 0.0D) {
                if (updateFishing()) {
                    // Being dragged by a biting fish: no floating or drag this tick.
                    this.setPosition(this.posX, this.posY, this.posZ);
                    return;
                }
            } else {
                stopFishing();
            }
        }

        this.motionY += 0.04D * (submerged * 2.0D - 1.0D);
        if (submerged > 0.0D) {
            drag *= 0.9F;
            this.motionY *= 0.8D;
        }
        this.motionX *= drag;
        this.motionY *= drag;
        this.motionZ *= drag;
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    /** Points the bobber along its flight path, smoothly (as vanilla). */
    private void updateFlightRotation() {
        float horizontal = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
        this.rotationYaw = (float) (Math.atan2(this.motionX, this.motionZ) * 180.0D / Math.PI);
        this.rotationPitch = (float) (Math.atan2(this.motionY, horizontal) * 180.0D / Math.PI);
        while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
            this.prevRotationPitch -= 360.0F;
        }
        while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
            this.prevRotationPitch += 360.0F;
        }
        while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
            this.prevRotationYaw -= 360.0F;
        }
        while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
            this.prevRotationYaw += 360.0F;
        }
        this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
        this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
    }

    /**
     * Sends players the bobber's exact position now and then (every tick or two while a fish has it).
     *
     * <p>
     * Vanilla 1.7.10 has a long-standing bug (MC-11877) where a bobber cast close by, or onto land, shows on the client
     * about a block higher than it really is: the client's starting position gets out of step with the server's, and
     * the small position updates sent afterwards only carry the difference, so the error never goes away. An exact
     * position (a teleport packet) fixes it. Sending it often while a fish is biting also makes nibbles and runs look
     * smoother than vanilla's every-5-ticks updates.
     */
    private void syncPosition() {
        int interval = this.biteTicks > 0 || this.fight != null ? 2 : this.engagedFish != null ? 5 : 20;
        if (++this.syncTimer < interval) {
            return;
        }
        this.syncTimer = 0;
        ((WorldServer) this.worldObj).getEntityTracker()
            .func_151247_a(this, new S18PacketEntityTeleport(this));
    }

    // ---------------------------------------------------------------- fishing (server)

    /** Server, while the bobber is in water. Returns true if a biting fish is dragging the bobber this tick. */
    private boolean updateFishing() {
        ++this.ticksFloating;

        // A bite is on: the fish has the bobber in its mouth and drags it under until the window runs out.
        if (this.biteTicks > 0) {
            if (--this.biteTicks == 0 || this.engagedFish == null || !this.engagedFish.isEntityAlive()) {
                this.biteTicks = 0;
                missedBite();
                return false;
            }
            towToMouth(this.engagedFish);
            return true;
        }

        if (this.engagedFish != null) {
            if (!this.engagedFish.isEntityAlive() || this.engagedFish.getBaitHook() != this) {
                this.engagedFish = null; // it lost interest
                this.searchCooldown = 20;
            }
            return false;
        }

        if (this.ticksFloating < SETTLE_TICKS || --this.searchCooldown > 0) {
            return false;
        }
        int lure = EnchantmentHelper.func_151387_h(this.field_146042_b) + this.rodLure;
        this.searchCooldown = Math.max(10, 40 - lure * 8);
        findFish(lure, EnchantmentHelper.func_151386_g(this.field_146042_b) + this.rodLuck);
        return false;
    }

    /** Moves the bobber to the front of the fish's head, so it looks held in its mouth. */
    private void towToMouth(EntitySwimmingFish fish) {
        float yaw = fish.swimYaw * (float) Math.PI / 180.0F;
        double reach = fish.width * 0.55D;
        double mouthX = fish.posX - MathHelper.sin(yaw) * reach;
        double mouthY = fish.posY + fish.height * 0.5D - this.height * 0.5D;
        double mouthZ = fish.posZ + MathHelper.cos(yaw) * reach;
        this.motionX = (mouthX - this.posX) * 0.6D;
        this.motionY = (mouthY - this.posY) * 0.6D;
        this.motionZ = (mouthZ - this.posZ) * 0.6D;
    }

    /**
     * Looks for a fish near the bobber that decides to go for it. Lure: fish notice from further away, check more
     * often and are a bit bolder. Luck of the Sea: rare fish are more willing. Rain makes every fish bolder.
     */
    private void findFish(int lure, int luck) {
        // Only fish that like the bait on the hook (the first bait in the angler's hotbar) are interested.
        ItemStack bait = Bait.firstBait(this.field_146042_b);
        if (bait == null) {
            return;
        }
        double range = 6.0D + lure * 2.0D;
        List<?> candidates = this.worldObj
            .getEntitiesWithinAABB(EntitySwimmingFish.class, this.boundingBox.expand(range, 4.0D, range));
        if (candidates.isEmpty()) {
            return;
        }
        Collections.shuffle(candidates, this.rand);

        float weather = this.worldObj.canLightningStrikeAt(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY) + 1,
            MathHelper.floor_double(this.posZ)) ? 1.25F : 1.0F;

        for (Object object : candidates) {
            EntitySwimmingFish fish = (EntitySwimmingFish) object;
            if (!fish.canTakeBait() || fish.getDistanceSqToEntity(this) > range * range
                || !Bait.attracts(bait, fish.getFishiesFood())) {
                continue;
            }
            BiteProfile profile = BiteProfile.of(fish.getFishiesFood());
            float chance = profile.boldness * (1.0F + lure * 0.25F) * weather * fish.getBiteChanceMultiplier();
            if (profile.rare) {
                chance *= 1.0F + luck * 0.75F;
            }
            if (this.rand.nextFloat() < chance) {
                this.engagedFish = fish;
                fish.takeBait(this);
                return;
            }
        }
    }

    /** The bobber left the water (or never landed in it): any fish on the way loses interest. */
    private void stopFishing() {
        this.ticksFloating = 0;
        this.biteTicks = 0;
        if (this.engagedFish != null) {
            this.engagedFish.releaseBait(this);
            this.engagedFish = null;
        }
    }

    /** True while the bobber is pulled under (a bite, or a hooked fish being fought). */
    public boolean isBiting() {
        return this.biteTicks > 0 || this.fight != null;
    }

    /** True while a hooked fish is being fought (tension fishing). */
    public boolean isFighting() {
        return this.fight != null;
    }

    /**
     * While fighting: true if the fish is pulling away (making a run, or the angler isn't reeling); false if it's being
     * brought in.
     */
    public boolean isFishRunning() {
        return this.fight != null && (this.fight.isSurging() || !isReeling());
    }

    /** While fighting: how much line is out (blocks); 0 otherwise. */
    public float getFightLine() {
        return this.fight != null ? this.fight.getLineLeft() : 0.0F;
    }

    private boolean isReeling() {
        return this.reeling;
    }

    /**
     * From the angler's client (network thread): right-click held (true) or let go (false) from this fight step on.
     * Anything out of order or past the cap is dropped.
     */
    public void queueReel(boolean reeling, int step) {
        this.heardReel = true;
        this.lastHeardMs = System.currentTimeMillis();
        synchronized (this.incomingReel) {
            int[] last = this.incomingReel.peekLast();
            if (step < 0 || (last != null && step < last[0]) || this.incomingReel.size() >= MAX_QUEUED_REEL) {
                return;
            }
            this.incomingReel.addLast(new int[] { step, reeling ? 1 : 0 });
        }
    }

    /** A small dip: a fish mouthing the bait. */
    public void nibble(EntitySwimmingFish fish) {
        if (fish != this.engagedFish || this.biteTicks > 0) {
            return;
        }
        this.motionY -= 0.06D;
        this.playSound("random.splash", 0.08F, 1.6F + (this.rand.nextFloat() - 0.5F) * 0.3F);
        double surface = MathHelper.floor_double(this.boundingBox.minY) + 1.0D;
        ((WorldServer) this.worldObj).func_147487_a("splash", this.posX, surface, this.posZ, 3, 0.1D, 0.0D, 0.1D, 0.0D);
    }

    /** The real bite: the bobber is pulled under and the reel window opens. */
    public void bite(EntitySwimmingFish fish) {
        if (fish != this.engagedFish || this.biteTicks > 0 || this.fight != null) {
            return;
        }
        this.biteTicks = RUN_MIN_TICKS + this.rand.nextInt(RUN_MAX_TICKS - RUN_MIN_TICKS + 1);
        this.motionY -= 0.2D;
        this.playSound("random.splash", 0.25F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
        double surface = MathHelper.floor_double(this.boundingBox.minY) + 1.0D;
        int count = (int) (1.0F + this.width * 20.0F);
        WorldServer world = (WorldServer) this.worldObj;
        world.func_147487_a("bubble", this.posX, surface, this.posZ, count, this.width, 0.0D, this.width, 0.2D);
        world.func_147487_a("wake", this.posX, surface, this.posZ, count, this.width, 0.0D, this.width, 0.2D);
    }

    /** Called by a fish that gives up on the bobber by itself. */
    public void releaseFish(EntitySwimmingFish fish) {
        if (fish == this.engagedFish) {
            this.engagedFish = null;
            this.biteTicks = 0;
            this.searchCooldown = 20;
        }
    }

    /** Nobody reeled in during the bite: the fish is spooked and swims off. */
    private void missedBite() {
        if (this.engagedFish != null) {
            // It got away with the bait (a bait thief like the cave octopus takes more).
            for (int i = this.engagedFish.getBaitStolenOnMiss(); i > 0; --i) {
                Bait.useOne(this.field_146042_b, Bait.find(this.field_146042_b));
            }
            this.engagedFish.spook(this.posX, this.posZ);
            this.engagedFish = null;
        }
        this.searchCooldown = 40;
    }

    // ---------------------------------------------------------------- reeling in

    /**
     * Reeling in (right-click with the rod). Returns the damage to the rod, as vanilla: 3 for a hooked mob, 1 for a
     * catch, 2 if stuck in a block.
     */
    @Override
    public int func_146034_e() {
        if (this.worldObj.isRemote) {
            return 0;
        }
        EntityPlayer angler = this.field_146042_b;
        int damage = 0;

        // Tension fishing: while fighting, right-click is the reel (its input comes from MessageReel). But a fight
        // that's gone quiet (the client stopped reporting, or the bobber stopped ticking) can be cut loose, so the line
        // can never be stuck out.
        if (this.fight != null) {
            long now = System.currentTimeMillis();
            if (now - this.lastHeardMs > STALL_MS || now - this.lastTickMs > STALL_MS) {
                this.endReason = "cut loose by right-click after the fight stalled";
                loseFish();
            }
            return 0;
        }
        // Setting the hook on a bite uses up one bait. If the bait on the hook isn't one this fish takes any more
        // (the hotbar changed), it lets go: handled below like reeling in too early.
        boolean onBite = this.field_146043_c == null && this.biteTicks > 0
            && this.engagedFish != null
            && this.engagedFish.isEntityAlive();
        if (onBite) {
            Bait.Ref bait = Bait.find(angler);
            if (bait != null && Bait.attracts(bait.stack, this.engagedFish.getFishiesFood())) {
                Bait.useOne(angler, bait);
            } else {
                onBite = false;
                this.biteTicks = 0;
            }
        }

        // Tension fishing: right-clicking the bite sets the hook and the fight begins.
        if (Config.tensionFishing && onBite) {
            startFight(this.engagedFish);
            return 0;
        }

        if (this.field_146043_c != null) {
            // Pull the hooked mob toward the player (vanilla).
            double dx = angler.posX - this.posX;
            double dy = angler.posY - this.posY;
            double dz = angler.posZ - this.posZ;
            double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
            this.field_146043_c.motionX += dx * 0.1D;
            this.field_146043_c.motionY += dy * 0.1D + MathHelper.sqrt_double(distance) * 0.08D;
            this.field_146043_c.motionZ += dz * 0.1D;
            damage = 3;
        } else if (onBite) {
            landFish(this.engagedFish);
            damage = 1;
        } else if (this.engagedFish != null) {
            // Too early: the fish bolts.
            this.engagedFish.spook(this.posX, this.posZ);
        }
        this.engagedFish = null;
        this.biteTicks = 0;

        if (this.inGround) {
            damage = 2;
        }

        this.setDead();
        angler.fishEntity = null;
        return damage;
    }

    // ---------------------------------------------------------------- tension fight

    private void startFight(EntitySwimmingFish fish) {
        this.biteTicks = 0;
        double dx = fish.posX - this.field_146042_b.posX;
        double dz = fish.posZ - this.field_146042_b.posZ;
        float distance = MathHelper.sqrt_double(dx * dx + dz * dz);
        // Its own Random from a seed the client is given too, so both sides play the same fight.
        this.fightSeed = this.rand.nextLong();
        this.fightSize = fish.getSizeScale();
        this.fightDistance = distance;
        this.fight = new LineFight(
            FightProfile.of(fish.getFishiesFood()),
            this.fightSize,
            this.fightDistance,
            new Random(this.fightSeed));
        this.reeling = true; // the click that set the hook is still held (the client's first input says otherwise)
        synchronized (this.incomingReel) {
            this.incomingReel.clear();
        }
        this.pendingReel.clear();
        this.knownStep = -1;
        this.stepsPlayed = 0;
        this.fightTicks = 0;
        this.heardReel = false;
        this.reelSilence = 0;
        this.inGround = false;
        this.lastHeardMs = System.currentTimeMillis();
        this.lastTickMs = this.lastHeardMs;
        this.endReason = "";
        this.playSound("random.splash", 0.3F, 0.8F + this.rand.nextFloat() * 0.3F);
        sendFight(MessageFight.FIGHTING);
        fish.onHooked(this.field_146042_b);
    }

    /** Takes over the reel inputs the network thread has queued, noting how far the client has got. */
    private void collectReelInputs() {
        synchronized (this.incomingReel) {
            int[] input;
            while ((input = this.incomingReel.pollFirst()) != null) {
                this.pendingReel.addLast(input);
                this.knownStep = Math.max(this.knownStep, input[0]);
            }
        }
    }

    /** One tick of the fight: the bobber follows the fish's mouth, and the fight plays out. */
    private void stepFight() {
        this.lastTickMs = System.currentTimeMillis();
        EntitySwimmingFish fish = this.engagedFish;
        if (fish == null || !fish.isEntityAlive()) {
            this.endReason = "the fish was gone";
            loseFish();
            return;
        }
        towToMouth(fish);

        // Lockstep: play the steps the angler's client has reported inputs for (a few at a time to catch up after lag,
        // never far ahead of the ticks the fight has run). Nothing new from a lagging client just holds the fight where
        // it is; a client that goes quiet for good loses the fish.
        ++this.fightTicks;
        if (this.heardReel) {
            this.heardReel = false;
            this.reelSilence = 0;
        } else if (++this.reelSilence > REEL_TIMEOUT) {
            fish.spook(this.field_146042_b.posX, this.field_146042_b.posZ);
            this.endReason = "the angler's client went silent";
            loseFish();
            return;
        }
        collectReelInputs();
        int playedNow = 0;
        while (playedNow < MAX_STEPS_PER_TICK && this.stepsPlayed <= this.knownStep
            && this.stepsPlayed < this.fightTicks + MAX_STEPS_AHEAD) {
            // The inputs that apply from this step on (the last one wins).
            while (!this.pendingReel.isEmpty() && this.pendingReel.peekFirst()[0] <= this.stepsPlayed) {
                this.reeling = this.pendingReel.pollFirst()[1] != 0;
            }
            LineFight.Result result = this.fight.step(this.reeling);
            ++this.stepsPlayed;
            ++playedNow;
            if (finishFight(result, fish)) {
                return;
            }
        }

        // Splashes when it makes a run near the surface.
        if (this.fight.isSurging() && this.ticksExisted % 6 == 0) {
            double surface = MathHelper.floor_double(this.posY) + 1.0D;
            ((WorldServer) this.worldObj).func_147487_a(
                "splash",
                this.posX,
                surface,
                this.posZ,
                4,
                fish.width * 0.4D,
                0.0D,
                fish.width * 0.4D,
                0.0D);
        }
    }

    /** Acts on a step's result. True if the fight is over (and this bobber may be gone). */
    private boolean finishFight(LineFight.Result result, EntitySwimmingFish fish) {
        switch (result) {
            case LANDED:
                landFish(fish);
                damageRod(1);
                endFight(MessageFight.LANDED);
                this.setDead();
                this.field_146042_b.fishEntity = null;
                return true;
            case SNAPPED:
                // The line breaks: the fish swims off with a fright, the rod takes a beating, and the bobber is gone.
                fish.spook(this.field_146042_b.posX, this.field_146042_b.posZ);
                this.playSound("random.break", 0.6F, 1.2F);
                damageRod(5);
                endFight(MessageFight.SNAPPED);
                this.setDead();
                this.field_146042_b.fishEntity = null;
                return true;
            case THROWN:
                // Too much slack: it shakes the hook and bolts, and the line comes back empty.
                fish.spook(this.field_146042_b.posX, this.field_146042_b.posZ);
                loseFish();
                return true;
            default:
                return false;
        }
    }

    /** One line in the log per fight end, so a stuck or vanished fight can be traced to its cause. */
    private void logFightEnd(byte how) {
        String result = how == MessageFight.LANDED ? "landed"
            : how == MessageFight.SNAPPED ? "snapped" : how == MessageFight.THROWN ? "thrown" : "ended";
        FishiesFood food = this.engagedFish != null ? this.engagedFish.getFishiesFood() : null;
        Fishies.LOG.info(
            "Fight " + result
                + " ("
                + (food != null ? food.name() : "unknown fish")
                + ", angler "
                + (this.field_146042_b != null ? this.field_146042_b.getCommandSenderName() : "none")
                + "): steps played "
                + this.stepsPlayed
                + ", client reached "
                + this.knownStep
                + ", server ticks "
                + this.fightTicks
                + ", silent ticks "
                + this.reelSilence
                + (this.endReason.isEmpty() ? "" : ", reason: " + this.endReason));
        this.endReason = "";
    }

    /** The fish got off: the fight ends and the bobber comes in with the line (no rod damage, the bait is gone). */
    private void loseFish() {
        endFight(MessageFight.THROWN);
        this.setDead();
        this.field_146042_b.fishEntity = null;
    }

    /** The fight is over (any way): tell the angler's HUD and let go of the fish. */
    private void endFight(byte how) {
        logFightEnd(how);
        sendFight(how);
        this.fight = null;
        if (this.engagedFish != null) {
            this.engagedFish.releaseBait(this);
            this.engagedFish = null;
        }
        this.searchCooldown = 40;
    }

    private void sendFight(byte state) {
        if (!(this.field_146042_b instanceof EntityPlayerMP) || this.fight == null) {
            return;
        }
        FishiesFood food = this.engagedFish != null ? this.engagedFish.getFishiesFood() : null;
        FishiesNetwork.CHANNEL.sendTo(
            new MessageFight(
                state,
                food != null ? food.ordinal() : -1,
                this.fightSeed,
                this.fightSize,
                this.fightDistance),
            (EntityPlayerMP) this.field_146042_b);
    }

    /**
     * A normal rod's bobber touched lava: it burns up, the line comes back, the rod loses BURN_DAMAGE durability, and
     * the angler is told.
     */
    private void burnUp() {
        EntityPlayer angler = this.field_146042_b;
        damageRod(BURN_DAMAGE);
        angler.addChatMessage(
            new ChatComponentTranslation("fishies.bobber.burned")
                .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
        this.worldObj.playSoundAtEntity(this, "random.fizz", 0.7F, 1.6F + this.rand.nextFloat() * 0.4F);
        ((WorldServer) this.worldObj)
            .func_147487_a("largesmoke", this.posX, this.posY + 0.2D, this.posZ, 8, 0.15D, 0.1D, 0.15D, 0.02D);
        this.setDead();
        angler.fishEntity = null;
    }

    /** Wears the rod in the angler's hand (vanilla only does this on a right-click). */
    private void damageRod(int amount) {
        ItemStack held = this.field_146042_b.getCurrentEquippedItem();
        if (held != null && held.getItem() instanceof ItemFishingRod) {
            held.damageItem(amount, this.field_146042_b);
            if (held.stackSize <= 0) {
                this.field_146042_b.destroyCurrentEquippedItem();
            }
        }
    }

    /** The fish comes out of the water as its item and flies to the player, like a vanilla catch. */
    private void landFish(EntitySwimmingFish fish) {
        EntityPlayer angler = this.field_146042_b;
        FishiesFood food = fish.getFishiesFood();
        ItemStack stack = CommonProxy.rawFish.stackOf(food, 1);

        // Straight into the angler's inventory (a thrown item can fall short underwater). Full inventory: it drops
        // at their feet instead.
        if (!angler.inventory.addItemStackToInventory(stack)) {
            angler.dropPlayerItemWithRandomChoice(stack, false);
        } else if (angler instanceof EntityPlayerMP) {
            // Send the whole inventory: when this happens during the rod's right-click, vanilla holds back updates to
            // every slot but the held one, so the fish wouldn't show until the stack was picked up.
            ((EntityPlayerMP) angler).sendContainerToPlayer(angler.inventoryContainer);
        }
        this.worldObj.playSoundAtEntity(
            angler,
            "random.pop",
            0.2F,
            ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);

        this.worldObj.spawnEntityInWorld(
            new EntityXPOrb(
                this.worldObj,
                angler.posX,
                angler.posY + 0.5D,
                angler.posZ + 0.5D,
                this.rand.nextInt(6) + 1));
        angler.addStat(StatList.fishCaughtStat, 1);
        logCatch(angler, fish, food);
        // Fishing Tourneys: score it, if the angler is in one.
        TourneyManager.onCatch(angler, food, fish.getLengthCm());

        float size = MathHelper.clamp_float(fish.width, 0.3F, 1.0F);
        this.worldObj.playSoundAtEntity(fish, "random.splash", 0.3F + size * 0.5F, 1.4F - size * 0.6F);
        ((WorldServer) this.worldObj).func_147487_a(
            "splash",
            fish.posX,
            MathHelper.floor_double(this.boundingBox.minY) + 1.0D,
            fish.posZ,
            6 + (int) (size * 14.0F),
            fish.width * 0.5D,
            0.0D,
            fish.width * 0.5D,
            0.0D);

        fish.releaseBait(this);
        fish.setDead();
    }

    /**
     * Measures the catch (its length from its size, a weight rolled from that), adds it to the player's Fishing Log
     * and tells only that player, in chat, what they caught.
     */
    private void logCatch(EntityPlayer angler, EntitySwimmingFish fish, FishiesFood food) {
        if (!FishSizes.isSized(food)) {
            return;
        }
        float length = fish.getLengthCm();
        float weight = FishSizes.rollWeight(food, length, this.rand);
        long date = System.currentTimeMillis();
        boolean shiny = fish.isShiny();
        boolean newBest = FishingLogProperties.get(angler)
            .record(food, length, weight, date, shiny);
        if (angler instanceof EntityPlayerMP) {
            FishiesNetwork.CHANNEL
                .sendTo(new MessageCatch(food, length, weight, date, newBest, shiny), (EntityPlayerMP) angler);
        }
        // The server's biggest and smallest of this species: everyone's log shows them, so tell everyone when one
        // changes. The first catch of a species sets both; that's announced once, as the biggest.
        ServerRecords records = ServerRecords.get();
        int set = records == null ? 0 : records.submit(angler, food, length, weight, date);
        if (set != 0) {
            FishiesNetwork.broadcastRecords();
            ServerRecords.Kind kind = (set & ServerRecords.Kind.BIGGEST.bit()) != 0 ? ServerRecords.Kind.BIGGEST
                : ServerRecords.Kind.SMALLEST;
            FishiesNetwork.CHANNEL
                .sendToAll(new MessageServerBest(kind, food, angler.getCommandSenderName(), length, weight));
        }
    }

    @Override
    public void setDead() {
        // Reeled in some other way (switched items, walked off): a fight in progress is lost.
        if (this.fight != null && !this.worldObj.isRemote) {
            if (this.engagedFish != null) {
                this.engagedFish.spook(this.posX, this.posZ);
            }
            if (this.endReason.isEmpty()) {
                this.endReason = "the bobber was removed (item switched, angler left or died, too far, or timed out)";
            }
            endFight(MessageFight.THROWN);
        }
        if (this.engagedFish != null) {
            this.engagedFish.releaseBait(this);
            this.engagedFish = null;
        }
        super.setDead();
    }
}
