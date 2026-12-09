package com.xyrth.fishies.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.entity.EntityWaterSpit;
import com.xyrth.fishies.spawn.FreshwaterHabitat;

/**
 * Archerfish: when a player stands near the water (within {@link #RANGE} blocks, out of the water, above the surface
 * and in plain view), the fish rises to just under the surface and spits a jet of water at them. Then it rests a few
 * seconds before it can spit again.
 */
public class AIArcherSpit extends EntityAIBase {

    /** How far away a player can be spat at. */
    private static final double RANGE = 8.0D;
    /** How deep the water above the fish can be for it to bother rising (blocks). */
    private static final int MAX_DEPTH = 4;
    /** Ticks allowed to reach the surface. */
    private static final int RISE_TIME = 60;
    /** Speed of the jet (blocks per tick). */
    private static final float SPIT_SPEED = 1.0F;

    private final EntitySwimmingFish fish;
    private EntityPlayer target;
    /** Y of the water's surface above the fish. */
    private double surfaceY;
    private int timer;
    /** fish.ticksExisted at which it can spit again. */
    private int nextSpit;

    public AIArcherSpit(EntitySwimmingFish fish) {
        this.fish = fish;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (this.fish.ticksExisted < this.nextSpit || !this.fish.isInWater() || this.fish.getBaitHook() != null) {
            return false;
        }
        EntityPlayer player = this.fish.worldObj.getClosestVulnerablePlayerToEntity(this.fish, RANGE);
        if (player == null) {
            return false;
        }
        double surface = findSurface();
        if (surface < 0.0D || !canSpitAt(player, surface)) {
            this.nextSpit = this.fish.ticksExisted + 20; // check again in a second
            return false;
        }
        this.target = player;
        this.surfaceY = surface;
        return true;
    }

    @Override
    public void startExecuting() {
        this.timer = RISE_TIME;
    }

    @Override
    public boolean continueExecuting() {
        return this.target != null && this.target.isEntityAlive() && this.timer > 0 && this.fish.isInWater();
    }

    @Override
    public void updateTask() {
        --this.timer;
        double mouthY = this.surfaceY - 0.25D;
        if (this.fish.posY + this.fish.height >= mouthY) {
            if (canSpitAt(this.target, this.surfaceY)) {
                spit();
            }
            this.timer = 0;
            return;
        }
        // Rise straight up to just under the surface.
        this.fish.setSwimTarget(
            this,
            this.fish.posX,
            mouthY - this.fish.height * 0.5D,
            this.fish.posZ,
            this.fish.getWanderAccelerationValue() * 3.0D);
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
        this.target = null;
        if (this.nextSpit <= this.fish.ticksExisted) {
            this.nextSpit = this.fish.ticksExisted + 40
                + this.fish.getRNG()
                    .nextInt(40);
        }
    }

    /**
     * The jet leaves the surface right above the fish, aimed a little high at the player's face to allow for the drop.
     */
    private void spit() {
        World world = this.fish.worldObj;
        double x = this.fish.posX;
        double y = this.surfaceY + 0.1D;
        double z = this.fish.posZ;
        double dx = this.target.posX - x;
        double dz = this.target.posZ - z;
        double flat = MathHelper.sqrt_double(dx * dx + dz * dz);
        double dy = this.target.posY + this.target.getEyeHeight() - 0.3D - y + flat * 0.12D;

        EntityWaterSpit jet = new EntityWaterSpit(world, this.fish, x, y, z);
        jet.setThrowableHeading(dx, dy, dz, SPIT_SPEED, 1.5F);
        world.spawnEntityInWorld(jet);
        world.playSoundEffect(
            x,
            y,
            z,
            "random.splash",
            0.25F,
            1.8F + this.fish.getRNG()
                .nextFloat() * 0.3F);

        // Rest 4 to 8 seconds before the next shot.
        this.nextSpit = this.fish.ticksExisted + 80
            + this.fish.getRNG()
                .nextInt(80);
    }

    /**
     * The water's surface above the fish: the Y of the first non-water block, if it's open air within
     * {@link #MAX_DEPTH} blocks; -1 otherwise (under ice, a lily pad's fine, a solid roof isn't).
     */
    private double findSurface() {
        World world = this.fish.worldObj;
        int x = MathHelper.floor_double(this.fish.posX);
        int z = MathHelper.floor_double(this.fish.posZ);
        int y = MathHelper.floor_double(this.fish.posY);
        for (int i = 0; i <= MAX_DEPTH; ++i, ++y) {
            Block block = world.getBlock(x, y, z);
            if (FreshwaterHabitat.isVanillaWater(block)) {
                continue;
            }
            return block.getMaterial()
                .isSolid() ? -1.0D : y;
        }
        return -1.0D;
    }

    /** Out of the water, head above the surface, not too close, and nothing in the way of the jet. */
    private boolean canSpitAt(EntityPlayer player, double surface) {
        if (player.isInWater() || player.posY + player.getEyeHeight() < surface + 0.5D) {
            return false;
        }
        double dx = player.posX - this.fish.posX;
        double dz = player.posZ - this.fish.posZ;
        if (dx * dx + dz * dz < 1.5D * 1.5D) {
            return false;
        }
        Vec3 from = Vec3.createVectorHelper(this.fish.posX, surface + 0.1D, this.fish.posZ);
        Vec3 to = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        return this.fish.worldObj.func_147447_a(from, to, false, true, false) == null;
    }
}
