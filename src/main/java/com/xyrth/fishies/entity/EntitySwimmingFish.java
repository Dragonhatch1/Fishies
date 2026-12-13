package com.xyrth.fishies.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.xyrth.fishies.CommonProxy;
import com.xyrth.fishies.Config;
import com.xyrth.fishies.compat.GTPollution;
import com.xyrth.fishies.entity.ai.AIFishBait;
import com.xyrth.fishies.entity.ai.AIFishFlee;
import com.xyrth.fishies.entity.ai.AIFishSeekCover;
import com.xyrth.fishies.entity.ai.AIFishWander;
import com.xyrth.fishies.entity.ai.Cover;
import com.xyrth.fishies.fishing.EntityFishiesHook;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.size.FishSizes;
import com.xyrth.fishies.spawn.FishLiquid;
import com.xyrth.fishies.spawn.FreshwaterHabitat;
import com.xyrth.fishies.spawn.IFreshwaterLife;

/**
 * Base class for fish that swim freely in water (every Fishies fish; the crawfish walks instead).
 *
 * <p>
 * Minecraft's path-finding doesn't work in water, so fish steer themselves: the AI tasks pick a "swim target" in
 * nearby water, and every tick the fish accelerates toward it. In water there's no gravity and steady drag, so fish
 * drift to a stop when they have nowhere to go. Out of water they flop around and slowly suffocate, like squid.
 */
public abstract class EntitySwimmingFish extends EntityCreature implements IFreshwaterLife {

    /** Body direction used for rendering, worked out from the fish's motion on both sides. */
    public float swimYaw;
    public float prevSwimYaw;
    public float swimPitch;
    public float prevSwimPitch;

    private boolean hasSwimTarget;
    private double swimTargetX;
    private double swimTargetY;
    private double swimTargetZ;
    private double swimAcceleration;
    /** The AI task that set the current target, so a task only clears its own target. */
    private Object swimTargetOwner;

    /**
     * Where this fish spawned: {@link FreshwaterHabitat#RIVER}, {@link FreshwaterHabitat#LAKE} or
     * {@link FreshwaterHabitat#NONE}. Decides which spawn cap it counts against. Fish from saves made before lakes
     * existed have no saved habitat and count as river fish, which is where they all came from.
     */
    private byte habitat = FreshwaterHabitat.RIVER;

    /** Slowly wandering direction (radians) for the idle sway, so it curves gently instead of jittering. */
    private float idleDriftAngle;

    /**
     * Motion saved at the start of each update. Vanilla zeroes any motion under 0.005 blocks per tick before moving a
     * mob, which would erase the small, gentle pushes fish use for lazy swimming and idle drift. Movement in water
     * restores this so slow swimming can build up.
     */
    private double savedMotionX;
    private double savedMotionY;
    private double savedMotionZ;

    /** Distance moved last tick (smoothed), for the tail animation. */
    private double lastMoveSpeed;

    /**
     * Client only: a smoothed copy of the fish's position that glides after the real one. The server only sends fish
     * positions in small steps every few ticks, which makes slow swimming look jerky; the renderer draws the fish here
     * instead, and its heading and tail come from this smooth path too.
     */
    public double smoothX;
    public double smoothY;
    public double smoothZ;
    public double prevSmoothX;
    public double prevSmoothY;
    public double prevSmoothZ;
    private boolean smoothStarted;

    /** How quickly the smoothed position catches up each tick (0-1). Lower is smoother but lags more. */
    private static final double SMOOTHING = 0.25D;

    /**
     * Client only: the swim-stroke cycle used by the models. The phase keeps adding up a little each tick (faster when
     * swimming faster) instead of being worked out from the age, so changing speed never makes the tail jump. The
     * amplitude (how wide the strokes are) eases toward its target the same way.
     */
    private float swimPhase;
    private float prevSwimPhase;
    private float swimAmplitude = 0.3F;
    private float prevSwimAmplitude = 0.3F;
    /** The phase wraps around after this many radians (100 full cycles), so it never loses precision. */
    private static final float PHASE_WRAP = (float) (Math.PI * 2.0D * 100.0D);

    // ---- jumping (server side)

    /** Status byte sent to clients for a jump splash (leaving or landing back in the water). */
    private static final byte SPLASH_EVENT = 43;
    /** Jumps only happen with a player this close, so nobody jumps where no one can see. */
    private static final double JUMP_WATCH_DISTANCE = 32.0D;

    /** Marks the swim target as "rising to the surface to jump". */
    private final Object jumpOwner = new Object();
    private boolean risingToJump;
    /** Ticks left in the current jump (0 = not jumping). */
    private int jumpTicks;
    private boolean leftWaterThisJump;
    /** A jump scheduled to happen in this many ticks (used by shad following their group), or 0. */
    private int pendingJumpDelay;
    /** True while doing a jump someone else started (so followers don't set off more followers). */
    private boolean followingJump;

    // ---- size (see FishSizes)

    /** DataWatcher slot for the fish's length (cm; 0 = not sized), so clients draw it at the right size. */
    private static final int DATA_SIZE = 17;
    /** 1 if this fish is a rare shiny (alt-colour) variant. */
    private static final int DATA_SHINY = 18;
    /** The species' hitbox at scale 1, captured the first time the size is applied. */
    private float baseWidth;
    private float baseHeight;
    /** The scale the hitbox currently has. */
    private float appliedSizeScale = 1.0F;

    // ---- fishing (server side)

    /** How long (ticks) a fish ignores bobbers after being spooked by a missed bite: one minute. */
    private static final int SPOOKED_TICKS = 1200;

    /** The Fishies bobber this fish is going for, or null. */
    private EntityFishiesHook baitHook;
    /** Ticks left before this fish will go for a bobber again. */
    private int baitCooldown;
    /** Marks the swim target as "bolting after being spooked". */
    private final Object spookOwner = new Object();
    /** This fish's food item, looked up once. */
    private FishiesFood fishiesFood;
    private boolean fishiesFoodLooked;

    public EntitySwimmingFish(World world) {
        super(world);
        this.tasks.addTask(0, new AIFishBait(this));
        this.tasks.addTask(1, new AIFishFlee(this, getFleeAcceleration(), getFleeRange()));
        this.tasks.addTask(2, new AIFishSeekCover(this, getWanderAcceleration()));
        this.tasks.addTask(3, new AIFishWander(this, getWanderAcceleration()));
        // Lava and blood fish don't burn.
        this.isImmuneToFire = getLiquid() != FishLiquid.WATER;
    }

    /**
     * The liquid this fish lives in: water for almost every fish, lava or blood for the Nether fish. It swims, breathes
     * and wanders only in this liquid. Must not depend on any field (it's asked from the constructor).
     */
    public FishLiquid getLiquid() {
        return FishLiquid.WATER;
    }

    /** True if this entity is in this fish's liquid (in the water, for most fish). */
    public boolean isInMyLiquid(Entity entity) {
        return getLiquid().isIn(entity);
    }

    // ---------------------------------------------------------------- per-species settings

    protected abstract double getMaxHealthValue();

    /** Acceleration per tick while wandering. Top speed is about 10x this (blocks per tick). */
    protected abstract double getWanderAcceleration();

    /** Acceleration per tick while fleeing. */
    protected abstract double getFleeAcceleration();

    /** How close (in blocks) a player can get before this fish darts away. Halved for sneaking players. */
    protected abstract double getFleeRange();

    /** The vanilla fish item this drops (raw fish damage value 0 = cod, 1 = salmon). */
    protected abstract int getDropFishType();

    /** How many fish this drops before Looting. Big fish override this. */
    protected int getDropCount() {
        return 1;
    }

    /**
     * How lazy this fish is, as a 1-in-this-many chance per tick of setting off somewhere while idle (AIFishWander
     * adjusts for Minecraft checking only every 3 ticks). The default (60) means it sets off about every 3 seconds.
     * Higher means it holds still longer.
     */
    public int getWanderChance() {
        return 60;
    }

    /**
     * How much this fish sways around while idle (1.0 = normal). Lower keeps it stiller, like a lurking pike.
     */
    public double getIdleDriftStrength() {
        return 1.0D;
    }

    /**
     * Lets a species change where it wanders to (for example, carp keep to the bottom). The default keeps the spot as
     * picked.
     */
    public double[] adjustWanderSpot(double[] spot) {
        return spot;
    }

    // ---------------------------------------------------------------- cover (per species)

    /** Doesn't look for cover. */
    public static final int COVER_NONE = 0;
    /** Hides under cover by day (bass, pike, peacock bass, catfish). */
    public static final int COVER_UNDER = 1;
    /** Hangs around the edges of cover by day, in loose groups, and darts in when scared (bluegill, perch). */
    public static final int COVER_NEAR = 2;

    /** How this species uses cover (water with something over it). The default ignores it. */
    public int getCoverStyle() {
        return COVER_NONE;
    }

    /** How many fish can share one cover spot: a couple under it, a loose group around it. */
    public int getMaxFishPerCover() {
        return getCoverStyle() == COVER_NEAR ? 5 : 2;
    }

    /**
     * Where a scared cover-loving fish bolts to by day: the nearest cover it can find further from the threat, or
     * null (then it flees the usual way).
     */
    public double[] findCoverAwayFrom(double threatX, double threatZ) {
        if (getCoverStyle() == COVER_NONE || !Cover.isDay(this.worldObj)) {
            return null;
        }
        return Cover.find(this, false, getMaxFishPerCover() + 2, threatX, threatZ);
    }

    /** Lets a species change where it flees to (for example, gar sink away). The default keeps the spot as picked. */
    public double[] adjustFleeSpot(double[] spot) {
        return spot;
    }

    // ---------------------------------------------------------------- jumping (per species)

    /**
     * How often this fish jumps out of the water, as a 1-in-this-many chance per tick while idle with a player nearby.
     * 0 (the default) means it never jumps.
     */
    protected int getJumpChance() {
        return 0;
    }

    /** How many bait it gets away with when it steals the bait off a missed bite. */
    public int getBaitStolenOnMiss() {
        return 1;
    }

    /** Multiplies the chance that this fish bites a bait (e.g. the burbot bites mostly at night). */
    public float getBiteChanceMultiplier() {
        return 1.0F;
    }

    /** Extra multiplier on the jump chance right now (trout jump more at dawn and dusk). Default 1. */
    protected float getJumpChanceMultiplier() {
        return 1.0F;
    }

    /** Upward speed of a jump. 0.35 is a small hop; 0.55 clears the water by more than a block. */
    protected double getJumpPower() {
        return 0.4D;
    }

    /** Forward speed of a jump. */
    protected double getJumpForward() {
        return 0.22D;
    }

    /** Whether this fish may start a jump right now. Species can add their own conditions. */
    protected boolean canStartJump() {
        return true;
    }

    /** Called just after this fish leaves the water in a jump (shad use it to bring their group along). */
    protected void onJumped() {}

    /** Asks this fish to jump in a few ticks, if it can (used by shad groups). */
    public void scheduleJump(int delayTicks) {
        if (this.jumpTicks == 0 && !this.risingToJump && this.pendingJumpDelay == 0) {
            this.pendingJumpDelay = Math.max(1, delayTicks);
        }
    }

    public boolean isJumping() {
        return this.jumpTicks > 0;
    }

    /** Moves a spot straight down to just above the bottom of the water. */
    protected double[] spotNearBottom(double[] spot) {
        int x = MathHelper.floor_double(spot[0]);
        int y = MathHelper.floor_double(spot[1]);
        int z = MathHelper.floor_double(spot[2]);
        while (y > 1 && isWaterAt(x + 0.5D, y - 1, z + 0.5D)) {
            --y;
        }
        // Hover just above the floor; well above it over mud or quicksand, so it doesn't sink in
        boolean soft = FreshwaterHabitat.isSinkingBlock(this.worldObj, x, y - 1, z);
        spot[1] = y + (soft && isWaterAt(x + 0.5D, y + 1, z + 0.5D) ? 0.6D : 0.2D);
        return spot;
    }

    /** Moves a spot straight up to just under the water surface (the top of the body at the surface). */
    protected double[] spotNearSurface(double[] spot) {
        int x = MathHelper.floor_double(spot[0]);
        int y = MathHelper.floor_double(spot[1]);
        int z = MathHelper.floor_double(spot[2]);
        while (y < 255 && isWaterAt(x + 0.5D, y + 1, z + 0.5D)) {
            ++y;
        }
        spot[1] = y + 1.0D - this.height - 0.05D;
        return spot;
    }

    // ---------------------------------------------------------------- size

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_SIZE, Float.valueOf(0.0F));
        this.dataWatcher.addObject(DATA_SHINY, Byte.valueOf((byte) 0));
    }

    // ---------------------------------------------------------------- shiny

    /** True for a rare shiny: same fish, alternate colours, a few sparkles. Rolled once, when it spawns. */
    public boolean isShiny() {
        return this.dataWatcher.getWatchableObjectByte(DATA_SHINY) != 0;
    }

    public void setShiny(boolean shiny) {
        this.dataWatcher.updateObject(DATA_SHINY, Byte.valueOf((byte) (shiny ? 1 : 0)));
    }

    /** Whether this kind of creature has a shiny variant (fish do; the see-through glass shrimp doesn't). */
    public boolean canBeShiny() {
        return true;
    }

    /** Server: one roll at spawn, 1 in Config.shinyChance (0 turns shinies off). */
    private void rollShiny() {
        setShiny(canBeShiny() && Config.shinyChance > 0 && this.rand.nextInt(Config.shinyChance) == 0);
    }

    /**
     * How big this fish looks compared with a typical one of its species: follows its length, capped at 60%-150% (1
     * for unsized creatures and fish not yet measured).
     */
    public float getSizeScale() {
        FishiesFood food = getFishiesFood();
        float length = this.dataWatcher.getWatchableObjectFloat(DATA_SIZE);
        return length > 0.0F && FishSizes.isSized(food) ? FishSizes.visualScale(food, length) : 1.0F;
    }

    /** Length of this fish in centimetres (0 for unsized creatures). */
    public float getLengthCm() {
        return FishSizes.isSized(getFishiesFood()) ? this.dataWatcher.getWatchableObjectFloat(DATA_SIZE) : 0.0F;
    }

    /** Server: sets the length, shared with clients, and scales the hitbox to match. */
    public void setLengthCm(float length) {
        this.dataWatcher.updateObject(DATA_SIZE, Float.valueOf(length));
        applySizeScale(getSizeScale());
    }

    /** Scales the hitbox from the species' normal one. */
    private void applySizeScale(float scale) {
        if (this.baseWidth <= 0.0F) {
            this.baseWidth = this.width;
            this.baseHeight = this.height;
        }
        this.appliedSizeScale = scale;
        this.setSize(this.baseWidth * scale, this.baseHeight * scale);
    }

    /** Server: gives a freshly spawned (or old, unsized) fish its random length. */
    private void rollSize() {
        FishiesFood food = getFishiesFood();
        if (FishSizes.isSized(food)) {
            setLengthCm(FishSizes.rollLength(food, this.rand));
        }
    }

    /**
     * Client, for the Fishing Log: animates this (not spawned) fish as if swimming slowly, facing the given yaw,
     * without moving it or running any of its normal update.
     */
    public void tickLogDisplay(float yaw) {
        this.prevSwimYaw = this.swimYaw;
        this.swimYaw = yaw;
        this.prevSwimPitch = this.swimPitch = 0.0F;
        updateSwimStroke();
        ++this.ticksExisted;
    }

    // ---------------------------------------------------------------- fishing

    /** This fish's Fishies food (what a rod catch gives), or null if it has none. */
    public FishiesFood getFishiesFood() {
        if (!this.fishiesFoodLooked) {
            this.fishiesFood = FishiesFood.forEntity(this);
            this.fishiesFoodLooked = true;
        }
        return this.fishiesFood;
    }

    /** True if this fish could go for a bobber right now. Glass shrimp never do. */
    public boolean canTakeBait() {
        FishiesFood food = getFishiesFood();
        return food != null && food.catchable
            && this.isEntityAlive()
            && this.isInWater()
            && this.baitHook == null
            && this.baitCooldown <= 0
            && this.jumpTicks == 0
            && !this.risingToJump
            && this.ticksExisted - this.func_142015_aE() >= 100;
    }

    public EntityFishiesHook getBaitHook() {
        if (this.baitHook != null && this.baitHook.isDead) {
            this.baitHook = null;
        }
        return this.baitHook;
    }

    /** Called by a bobber that this fish decided to go for (see AIFishBait). */
    public void takeBait(EntityFishiesHook hook) {
        this.baitHook = hook;
    }

    /** No longer going for this bobber (caught, gave up, or the bobber was reeled in). */
    public void releaseBait(EntityFishiesHook hook) {
        if (this.baitHook == hook) {
            this.baitHook = null;
        }
    }

    /** Ignore bobbers for this many ticks. */
    public void setBaitCooldown(int ticks) {
        this.baitCooldown = Math.max(this.baitCooldown, ticks);
    }

    /**
     * A missed bite (reeled too early or too late): drops the bobber, bolts away from it, and ignores bobbers for a
     * minute.
     */
    public void spook(double fromX, double fromZ) {
        this.baitHook = null;
        setBaitCooldown(SPOOKED_TICKS);

        double dx = this.posX - fromX;
        double dz = this.posZ - fromZ;
        double length = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (length < 0.01D) {
            dx = this.rand.nextDouble() - 0.5D;
            dz = this.rand.nextDouble() - 0.5D;
            length = MathHelper.sqrt_double(dx * dx + dz * dz);
        }
        double[] spot = findCoverAwayFrom(fromX, fromZ);
        if (spot == null) {
            spot = findWaterSpot(this.posX + dx / length * 6.0D, this.posY, this.posZ + dz / length * 6.0D, 2, 1);
            if (spot != null) {
                spot = adjustFleeSpot(spot);
            }
        }
        if (spot != null) {
            setSwimTarget(this.spookOwner, spot[0], spot[1], spot[2], getFleeAcceleration());
        }
    }

    /** Where this fish's mouth goes to take the bait: just under the bobber. */
    public double[] spotUnderBobber(EntityFishiesHook hook) {
        return spotNearSurface(new double[] { hook.posX, hook.posY - 0.5D, hook.posZ });
    }

    public double getWanderAccelerationValue() {
        return getWanderAcceleration();
    }

    public double getFleeAccelerationValue() {
        return getFleeAcceleration();
    }

    // ---------------------------------------------------------------- basics

    /**
     * Fish never suffocate inside blocks. Soft blocks like Biomes O' Plenty mud let them sink in until their head is
     * "inside a wall"; they float back out instead (see onLivingUpdate).
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.inWall) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(getMaxHealthValue());
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean allowLeashing() {
        return false;
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 1 + this.worldObj.rand.nextInt(3);
    }

    /**
     * Drops getDropCount() fish, plus up to one more per Looting level, cooked if it died burning.
     *
     * <p>
     * With Fishies fishing on, the species items only come from fishing, so a killed fish drops vanilla raw fish. With
     * it off, it drops its own species item instead.
     */
    @Override
    protected void dropFewItems(boolean hitByPlayer, int lootingLevel) {
        int count = getDropCount() + (lootingLevel > 0 ? this.rand.nextInt(lootingLevel + 1) : 0);
        FishiesFood food = getFishiesFood();
        ItemStack drop;
        if (!Config.fishiesFishing && food != null) {
            drop = (this.isBurning() ? CommonProxy.cookedFish : CommonProxy.rawFish).stackOf(food, count);
        } else {
            drop = this.isBurning() ? new ItemStack(Items.cooked_fished, count, getDropFishType())
                : new ItemStack(Items.fish, count, getDropFishType());
        }
        if (getLiquid() == FishLiquid.WATER) {
            this.entityDropItem(drop, 0.0F);
        } else {
            // Lava and blood fish: the drop doesn't burn up in the lava it died in.
            EntityItem item = new EntityFireproofItem(this.worldObj, this.posX, this.posY, this.posZ, drop);
            item.delayBeforeCanPickup = 10;
            this.worldObj.spawnEntityInWorld(item);
        }
    }

    /** Called once when this fish is hooked and the fight starts (the ghast gar wails). */
    public void onHooked() {}

    /**
     * Natural spawns: in river water between y 40 and 64, or in lake water (any height, open sky), and not inside
     * another mob. Which species can spawn where is decided in FreshwaterSpawning.
     */
    @Override
    public boolean getCanSpawnHere() {
        return FreshwaterHabitat.canNaturallySpawn(this);
    }

    // ---------------------------------------------------------------- habitat and spawn caps

    /** Called for natural spawns and spawn eggs: remembers whether it's a river or lake fish. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (!this.worldObj.isRemote) {
            this.habitat = FreshwaterHabitat.classify(this);
            rollSize();
            rollShiny();
        }
        return data;
    }

    @Override
    public byte getHabitat() {
        return this.habitat;
    }

    /** Only counts against the lake cap, and only if it spawned in a lake. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        if (FreshwaterHabitat.isFishiesCategory(type)) {
            return FreshwaterHabitat.countsAs(type, this.habitat);
        }
        return super.isCreatureType(type, forSpawnCount);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("FishiesHabitat", this.habitat);
        tag.setFloat("FishiesLength", this.dataWatcher.getWatchableObjectFloat(DATA_SIZE));
        tag.setBoolean("FishiesShiny", isShiny());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("FishiesHabitat")) {
            this.habitat = tag.getByte("FishiesHabitat");
        }
        setShiny(canBeShiny() && tag.getBoolean("FishiesShiny"));
        FishiesFood food = getFishiesFood();
        if (tag.hasKey("FishiesLength") && tag.getFloat("FishiesLength") > 0.0F) {
            setLengthCm(tag.getFloat("FishiesLength"));
        } else if (tag.hasKey("FishiesSize") && FishSizes.isSized(food)) {
            // Saved by the first size version (a 0.7-1.3 scale): keep the same length.
            setLengthCm(FishSizes.typicalLength(food) * tag.getFloat("FishiesSize"));
        } else {
            rollSize(); // fish from before sizes existed, or /summon
        }
    }

    /** Out of water, fish run out of air and take drowning damage, like squid. */
    @Override
    public void onEntityUpdate() {
        int air = this.getAir();
        super.onEntityUpdate();

        if (this.isEntityAlive() && !this.isInWater()) {
            --air;
            this.setAir(air);

            if (this.getAir() == -20) {
                this.setAir(0);
                this.attackEntityFrom(DamageSource.drown, 2.0F);
            }
        } else {
            this.setAir(300);
        }
    }

    // ---------------------------------------------------------------- swimming

    /**
     * Vanilla's water check trims 0.4 blocks off the top and bottom of the hitbox, which only works for mobs at least
     * 0.8 blocks tall. Salmon (0.4) and trout (0.35) are shorter, so at many heights vanilla thinks they're on land.
     * This checks the whole hitbox instead.
     */
    @Override
    public boolean handleWaterMovement() {
        // "In water" means in this fish's own liquid: lava for a lava fish, blood for a blood fish.
        FishLiquid liquid = getLiquid();
        if (this.worldObj
            .handleMaterialAcceleration(this.boundingBox.contract(0.001D, 0.001D, 0.001D), liquid.material(), this)
            && liquid.touches(this.worldObj, this.boundingBox.contract(0.001D, 0.001D, 0.001D))) {
            this.fallDistance = 0.0F;
            this.inWater = true;
            this.extinguish();
        } else {
            this.inWater = false;
        }
        return this.inWater;
    }

    /**
     * Water this fish can swim into. With GregTech, water in a badly polluted chunk next door doesn't count (so the fish
     * steers away from it as from a bank), unless the fish is already in pollution itself.
     */
    public boolean isWaterAt(double x, double y, double z) {
        int bx = MathHelper.floor_double(x);
        int bz = MathHelper.floor_double(z);
        return getLiquid().at(this.worldObj, bx, MathHelper.floor_double(y), bz)
            && !GTPollution.avoids(this, bx, bz);
    }

    public void setSwimTarget(Object owner, double x, double y, double z, double acceleration) {
        this.hasSwimTarget = true;
        this.swimTargetX = x;
        this.swimTargetY = y;
        this.swimTargetZ = z;
        this.swimAcceleration = acceleration;
        this.swimTargetOwner = owner;
    }

    public void clearSwimTarget(Object owner) {
        if (this.swimTargetOwner == owner) {
            this.hasSwimTarget = false;
            this.swimTargetOwner = null;
        }
    }

    /**
     * True while it lies dormant (a buried Motoro Ray): it won't flee, wander or seek cover until something wakes it.
     * Bait still works.
     */
    public boolean isDormant() {
        return false;
    }

    public boolean hasSwimTarget() {
        return this.hasSwimTarget;
    }

    public boolean isSwimTargetOwner(Object owner) {
        return this.hasSwimTarget && this.swimTargetOwner == owner;
    }

    /**
     * Picks a random water block near (x, y, z). Returns {x, y, z} of a point inside it, or null if none of the tries
     * hit water.
     */
    public double[] findWaterSpot(double x, double y, double z, int rangeXZ, int rangeY) {
        for (int attempt = 0; attempt < 12; ++attempt) {
            int bx = MathHelper.floor_double(x) + this.rand.nextInt(rangeXZ * 2 + 1) - rangeXZ;
            int by = MathHelper.floor_double(y) + this.rand.nextInt(rangeY * 2 + 1) - rangeY;
            int bz = MathHelper.floor_double(z) + this.rand.nextInt(rangeXZ * 2 + 1) - rangeXZ;

            if (getLiquid().at(this.worldObj, bx, by, bz)
                && !FreshwaterHabitat.isSinkingBlock(this.worldObj, bx, by - 1, bz)
                && !GTPollution.avoids(this, bx, bz)) {
                return new double[] { bx + 0.5D, by + 0.3D, bz + 0.5D };
            }
        }
        return null;
    }

    @Override
    public void onLivingUpdate() {
        if (this.worldObj.isRemote && getSizeScale() != this.appliedSizeScale) {
            applySizeScale(getSizeScale()); // size arrived from the server
        }
        // A shiny gives off the odd sparkle, so it can be spotted before you cast.
        if (this.worldObj.isRemote && isShiny() && this.rand.nextInt(12) == 0) {
            this.worldObj.spawnParticle(
                "fireworksSpark",
                this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                this.posY + this.rand.nextDouble() * this.height,
                this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                0.0D,
                0.01D,
                0.0D);
        }
        this.savedMotionX = this.motionX;
        this.savedMotionY = this.motionY;
        this.savedMotionZ = this.motionZ;

        // Sunk into mud or quicksand: float back up out of it
        if (!this.worldObj.isRemote && FreshwaterHabitat.isSunkIn(this)) {
            this.savedMotionY = Math.max(this.savedMotionY, 0.12D);
            this.motionY = this.savedMotionY;
        }

        super.onLivingUpdate(); // AI runs here, then moveEntityWithHeading (where swimming happens)

        if (!this.worldObj.isRemote) {
            updateJumping();
            if (this.baitCooldown > 0) {
                --this.baitCooldown;
            }
        }

        if (!this.worldObj.isRemote && this.jumpTicks == 0) {
            if (!this.isInWater() && this.onGround && this.rand.nextInt(10) == 0) {
                // Flop around on land.
                this.motionY = 0.3D;
                this.motionX += (this.rand.nextFloat() * 2.0F - 1.0F) * 0.15F;
                this.motionZ += (this.rand.nextFloat() * 2.0F - 1.0F) * 0.15F;
            }
        }

        if (this.worldObj.isRemote) {
            updateSmoothPosition();
        }
        updateSwimRotation();
        if (this.worldObj.isRemote) {
            updateSwimStroke();
        }
    }

    /** Client: advances the swim-stroke cycle (see swimPhase). */
    private void updateSwimStroke() {
        this.prevSwimPhase = this.swimPhase;
        this.prevSwimAmplitude = this.swimAmplitude;

        float speed = getSwimSpeedForAnimation(0.0F);
        boolean beached = !this.isInWater() && this.onGround;
        // Radians per tick: a slow, lazy stroke when idle, quicker when swimming hard, frantic when beached.
        float rate = beached ? 0.9F : 0.14F + speed * 0.5F;
        // Stroke width: wide, relaxed arcs; wider when swimming hard.
        float targetAmplitude = beached ? 0.7F : 0.32F + speed * 0.4F;

        this.swimPhase += rate;
        if (this.swimPhase > PHASE_WRAP) {
            this.swimPhase -= PHASE_WRAP;
            this.prevSwimPhase -= PHASE_WRAP;
        }
        this.swimAmplitude += (targetAmplitude - this.swimAmplitude) * 0.08F;
    }

    /** Client: the swim-stroke phase for drawing, between ticks. */
    public float getSwimPhase(float partialTicks) {
        return this.prevSwimPhase + (this.swimPhase - this.prevSwimPhase) * partialTicks;
    }

    /** Client: the swim-stroke width for drawing, between ticks. */
    public float getSwimAmplitude(float partialTicks) {
        return this.prevSwimAmplitude + (this.swimAmplitude - this.prevSwimAmplitude) * partialTicks;
    }

    /** Client: true once the smoothed position has been set up (it isn't for the first tick after spawning). */
    public boolean hasSmoothPosition() {
        return this.smoothStarted;
    }

    /** Client: ease the drawn position toward the real one. Snaps if it gets far behind (teleports, big pushes). */
    private void updateSmoothPosition() {
        if (!this.smoothStarted || Math.abs(this.posX - this.smoothX) + Math.abs(this.posY - this.smoothY)
            + Math.abs(this.posZ - this.smoothZ) > 3.0D) {
            this.smoothX = this.prevSmoothX = this.posX;
            this.smoothY = this.prevSmoothY = this.posY;
            this.smoothZ = this.prevSmoothZ = this.posZ;
            this.smoothStarted = true;
            return;
        }
        this.prevSmoothX = this.smoothX;
        this.prevSmoothY = this.smoothY;
        this.prevSmoothZ = this.smoothZ;
        // Out of the water (mid-jump or flopping) follow the real position exactly, so jumps keep their full arc.
        double catchUp = this.isInWater() ? SMOOTHING : 1.0D;
        this.smoothX += (this.posX - this.smoothX) * catchUp;
        this.smoothY += (this.posY - this.smoothY) * catchUp;
        this.smoothZ += (this.posZ - this.smoothZ) * catchUp;
    }

    /** Server: starts, runs and finishes jumps. */
    private void updateJumping() {
        // Mid-jump: watch for leaving and landing back in the water.
        if (this.jumpTicks > 0) {
            --this.jumpTicks;
            if (!this.isInWater()) {
                this.leftWaterThisJump = true;
            } else if (this.leftWaterThisJump) {
                splash(); // landed
                this.jumpTicks = 0;
            }
            if (this.jumpTicks == 0) {
                this.leftWaterThisJump = false;
            }
            return;
        }

        // Rising to the surface to jump.
        if (this.risingToJump) {
            if (this.isSwimTargetOwner(this.jumpOwner)) {
                return; // still on the way up
            }
            this.risingToJump = false;
            if (this.isInWater() && isNearSurface()) {
                launch();
            }
            this.followingJump = false;
            return; // got scared off or couldn't make it: skip this jump
        }

        if (!this.isInWater()) {
            this.pendingJumpDelay = 0;
            return;
        }

        // A jump asked for by the group (shad).
        if (this.pendingJumpDelay > 0) {
            if (--this.pendingJumpDelay == 0 && !this.hasSwimTarget && canStartJump()) {
                this.followingJump = true;
                startJump();
                if (!this.risingToJump) {
                    this.followingJump = false;
                }
            }
            return;
        }

        // Random jumps, only while idle with a player nearby.
        int chance = getJumpChance();
        if (chance <= 0 || this.hasSwimTarget || !canStartJump()) {
            return;
        }
        int adjusted = Math.max(1, Math.round(chance / Math.max(0.01F, getJumpChanceMultiplier())));
        if (this.rand.nextInt(adjusted) != 0) {
            return;
        }
        if (this.worldObj.getClosestPlayerToEntity(this, JUMP_WATCH_DISTANCE) == null) {
            return;
        }
        startJump();
    }

    /** Jumps right away if near the surface, otherwise swims up to it first. */
    private void startJump() {
        if (isNearSurface()) {
            launch();
            return;
        }
        double[] spot = spotNearSurface(new double[] { this.posX, this.posY, this.posZ });
        this.setSwimTarget(this.jumpOwner, spot[0], spot[1], spot[2], getFleeAcceleration() * 0.6D);
        this.risingToJump = true;
    }

    /** True if the top of the body is within about 0.8 blocks of the water surface. */
    private boolean isNearSurface() {
        return !isWaterAt(this.posX, this.posY + this.height + 0.8D, this.posZ);
    }

    /**
     * Leaps out of the water, in a direction where there's water to land in about 2 blocks ahead (never toward the
     * bank). Gives up if no direction works.
     */
    private void launch() {
        float baseYaw = this.swimYaw;
        int surfaceY = MathHelper.floor_double(this.posY + this.height * 0.5D);
        for (int attempt = 0; attempt < 6; ++attempt) {
            float yaw = baseYaw + (attempt == 0 ? 0.0F : (this.rand.nextFloat() - 0.5F) * 300.0F);
            double dirX = -MathHelper.sin(yaw * (float) Math.PI / 180.0F);
            double dirZ = MathHelper.cos(yaw * (float) Math.PI / 180.0F);
            boolean landsInWater = isWaterAt(this.posX + dirX * 1.0D, surfaceY, this.posZ + dirZ * 1.0D)
                && isWaterAt(this.posX + dirX * 2.0D, surfaceY, this.posZ + dirZ * 2.0D)
                && isWaterAt(this.posX + dirX * 2.5D, surfaceY, this.posZ + dirZ * 2.5D);
            if (!landsInWater) {
                continue;
            }

            double forward = getJumpForward();
            this.motionX = dirX * forward;
            this.motionZ = dirZ * forward;
            this.motionY = getJumpPower();
            this.swimYaw = yaw;
            this.jumpTicks = 60; // safety limit; ends early on landing
            this.leftWaterThisJump = false;
            splash(); // leaving the water
            if (!this.followingJump) {
                onJumped();
            }
            return;
        }
    }

    /** Splash sound and particles, bigger and deeper for bigger fish. */
    private void splash() {
        float size = MathHelper.clamp_float(this.width, 0.3F, 1.0F);
        this.worldObj.playSoundAtEntity(
            this,
            getLiquid() == FishLiquid.LAVA ? "liquid.lavapop" : "random.splash",
            0.15F + size * 0.6F,
            1.5F - size * 0.7F + (this.rand.nextFloat() - 0.5F) * 0.2F);
        this.worldObj.setEntityState(this, SPLASH_EVENT);
    }

    /** Client side: the jump splash particles. */
    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id != SPLASH_EVENT) {
            super.handleHealthUpdate(id);
            return;
        }
        int count = 6 + (int) (this.width * 14.0F);
        double surface = MathHelper.floor_double(this.posY + this.height * 0.5D) + 1.0D;
        if (getLiquid() != FishLiquid.WATER) {
            // Lava throws up embers; blood splashes red.
            boolean lava = getLiquid() == FishLiquid.LAVA;
            for (int i = 0; i < count; ++i) {
                double ox = (this.rand.nextDouble() - 0.5D) * this.width * 1.5D;
                double oz = (this.rand.nextDouble() - 0.5D) * this.width * 1.5D;
                if (lava) {
                    this.worldObj.spawnParticle("lava", this.posX + ox, surface, this.posZ + oz, 0.0D, 0.0D, 0.0D);
                } else {
                    this.worldObj.spawnParticle("reddust", this.posX + ox, surface, this.posZ + oz, 0.55D, 0.0D, 0.0D);
                }
            }
            return;
        }
        for (int i = 0; i < count; ++i) {
            double ox = (this.rand.nextDouble() - 0.5D) * this.width * 1.5D;
            double oz = (this.rand.nextDouble() - 0.5D) * this.width * 1.5D;
            this.worldObj.spawnParticle("splash", this.posX + ox, surface, this.posZ + oz, ox * 0.3D, 0.2D, oz * 0.3D);
        }
        for (int i = 0; i < count / 2; ++i) {
            this.worldObj.spawnParticle(
                "bubble",
                this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                surface - 0.3D - this.rand.nextDouble() * 0.5D,
                this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                0.0D,
                0.05D,
                0.0D);
        }
    }

    /**
     * While idle, the fish sways slowly instead of hanging dead still: a gentle push in a direction that curves a
     * little each tick, plus a slow up-and-down bob. Top speed is only about 0.3 blocks per second.
     */
    private void idleDrift() {
        double strength = getIdleDriftStrength();
        if (strength <= 0.0D) {
            return;
        }

        this.idleDriftAngle += (this.rand.nextFloat() - 0.5F) * 0.2F;

        // About to drift out of the water (toward a bank or a shallow edge)? Turn around instead.
        double aheadX = this.posX + MathHelper.cos(this.idleDriftAngle) * 0.8D;
        double aheadZ = this.posZ + MathHelper.sin(this.idleDriftAngle) * 0.8D;
        if (!isWaterAt(aheadX, this.posY + this.height * 0.5D, aheadZ)) {
            this.idleDriftAngle += (float) Math.PI;
            this.motionX *= 0.5D;
            this.motionZ *= 0.5D;
            return;
        }

        double push = 0.0015D * strength;
        this.motionX += MathHelper.cos(this.idleDriftAngle) * push;
        this.motionZ += MathHelper.sin(this.idleDriftAngle) * push;
        this.motionY += MathHelper.sin(this.ticksExisted * 0.05F) * 0.0006D * strength;
    }

    private void steerTowardTarget() {
        if (!this.hasSwimTarget) {
            return;
        }

        double dx = this.swimTargetX - this.posX;
        double dy = this.swimTargetY - this.posY;
        double dz = this.swimTargetZ - this.posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);

        if (distance < 0.6D) {
            this.hasSwimTarget = false;
            this.swimTargetOwner = null;
            return;
        }

        this.motionX += dx / distance * this.swimAcceleration;
        this.motionY += dy / distance * this.swimAcceleration;
        this.motionZ += dz / distance * this.swimAcceleration;
    }

    /** Turns the body smoothly toward the direction of travel (both sides, from motion). */
    private void updateSwimRotation() {
        this.prevSwimYaw = this.swimYaw;
        this.prevSwimPitch = this.swimPitch;

        // Use how far it actually moved this tick (on the client, along the smoothed path), not its motion: on the
        // client, slow motion is cut to zero by vanilla, but the position still updates from the server.
        double dx;
        double dy;
        double dz;
        if (this.worldObj.isRemote) {
            dx = this.smoothX - this.prevSmoothX;
            dy = this.smoothY - this.prevSmoothY;
            dz = this.smoothZ - this.prevSmoothZ;
        } else {
            dx = this.posX - this.prevPosX;
            dy = this.posY - this.prevPosY;
            dz = this.posZ - this.prevPosZ;
        }
        double horizontal = MathHelper.sqrt_double(dx * dx + dz * dz);
        double speed = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
        this.lastMoveSpeed += (speed - this.lastMoveSpeed) * 0.2D;

        if (this.isInWater()) {
            if (horizontal > 0.002D) {
                // Turn gently; turn faster when moving faster.
                float turnRate = (float) Math.min(0.2D, 0.05D + horizontal * 2.0D);
                float targetYaw = (float) (-Math.atan2(dx, dz) * 180.0D / Math.PI);
                this.swimYaw += MathHelper.wrapAngleTo180_float(targetYaw - this.swimYaw) * turnRate;
            }

            float targetPitch = (float) (Math.atan2(dy, Math.max(horizontal, 0.01D)) * 180.0D / Math.PI);
            targetPitch = MathHelper.clamp_float(targetPitch, -40.0F, 40.0F);
            this.swimPitch += (targetPitch - this.swimPitch) * 0.08F;
        } else {
            this.swimPitch += (0.0F - this.swimPitch) * 0.3F;
        }

        // Keep the vanilla body/head angles in line, so hit effects and leads look right.
        this.renderYawOffset = this.swimYaw;
        this.rotationYawHead = this.swimYaw;
        this.rotationYaw = this.swimYaw;
    }

    /** In water: no gravity, steady drag. On land: normal movement (falls, slides). */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.isInWater()) {
            if (!this.worldObj.isRemote) {
                // Undo vanilla's cutoff of slow motion (see savedMotionX), then swim.
                this.motionX = this.savedMotionX;
                this.motionY = this.savedMotionY;
                this.motionZ = this.savedMotionZ;

                if (this.jumpTicks == 0) {
                    if (this.hasSwimTarget) {
                        steerTowardTarget();
                    } else {
                        idleDrift();
                    }

                    // Don't swim up out of the water.
                    if (this.motionY > 0.0D && !isWaterAt(this.posX, this.posY + this.height + 0.1D, this.posZ)) {
                        this.motionY = -0.01D;
                    }
                }
            }
            if (!this.worldObj.isRemote) {
                this.moveEntity(this.motionX, this.motionY, this.motionZ);
            }
            // On the client the position comes only from the server (and is smoothed for drawing); moving it here too
            // would fight those updates and cause jitter.
            this.motionX *= 0.9D;
            this.motionY *= 0.9D;
            this.motionZ *= 0.9D;
        } else {
            super.moveEntityWithHeading(strafe, forward);
        }
    }

    /** How fast the fish is moving, for the tail animation (0 = still, about 1 = full speed). */
    public float getSwimSpeedForAnimation(float partialTicks) {
        return (float) Math.min(1.0D, this.lastMoveSpeed / 0.2D);
    }
}
