package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIPredatorHunt;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Largetooth sawfish: a huge (about 2.5 blocks long), legendary ray of warm rivers and deep warm lakes. It hugs the
 * bottom and doesn't hunt, but if a player or mob in the water gets right next to it, it slashes its toothed saw
 * sideways at them. Takes live bait and shrimp; drops 4 raw fish.
 */
public class EntityLargetoothSawfish extends EntitySwimmingFish {

    /** Status byte sent to clients when it swipes, to swing the saw. */
    private static final byte SWIPE_EVENT = 44;
    /** Client: ticks one swing of the saw takes. */
    public static final int SWIPE_ANIM_TICKS = 10;
    /** How close (blocks, beyond its own hitbox) something has to be to get slashed. */
    private static final double SWIPE_REACH = 1.2D;
    /** Damage (half-hearts) of each slash of the saw. */
    private static final float SWIPE_DAMAGE = 3.0F;
    /** Ticks between swipes. */
    private static final int SWIPE_COOLDOWN = 30;

    private int swipeCooldown;
    private int swipeAnim;
    private int prevSwipeAnim;

    public EntityLargetoothSawfish(World world) {
        super(world);
        this.setSize(1.6F, 0.5F);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            this.prevSwipeAnim = this.swipeAnim;
            if (this.swipeAnim > 0) {
                --this.swipeAnim;
            }
            return;
        }
        if (this.swipeCooldown > 0) {
            --this.swipeCooldown;
        } else if (this.isEntityAlive() && this.isInWater() && this.getBaitHook() == null) {
            trySwipe();
        }
    }

    /** Slashes everything that's right beside it. */
    private void trySwipe() {
        List<?> near = this.worldObj
            .getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(SWIPE_REACH, 0.5D, SWIPE_REACH));
        boolean swiped = false;
        for (Object object : near) {
            EntityLivingBase living = (EntityLivingBase) object;
            if (!AIPredatorHunt.canAttack(this, living)) {
                continue;
            }
            if (living.attackEntityFrom(DamageSource.causeMobDamage(this), SWIPE_DAMAGE)) {
                // Knocked aside, away from the saw.
                double dx = living.posX - this.posX;
                double dz = living.posZ - this.posZ;
                double d = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
                living.addVelocity(dx / d * 0.4D, 0.05D, dz / d * 0.4D);
            }
            swiped = true;
        }
        if (swiped) {
            this.playSound("random.swim", 0.6F, 0.7F);
            this.worldObj.setEntityState(this, SWIPE_EVENT);
            this.swipeCooldown = SWIPE_COOLDOWN;
        } else {
            this.swipeCooldown = 5; // look again in a quarter second
        }
    }

    /** Client: progress through a swing of the saw, between ticks: 0 when still, 0-1 while swinging. */
    public float getSwipe(float partialTicks) {
        float ticks = this.prevSwipeAnim + (this.swipeAnim - this.prevSwipeAnim) * partialTicks;
        return ticks <= 0.0F ? 0.0F : 1.0F - ticks / SWIPE_ANIM_TICKS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == SWIPE_EVENT) {
            this.swipeAnim = SWIPE_ANIM_TICKS;
            this.prevSwipeAnim = SWIPE_ANIM_TICKS;
            return;
        }
        super.handleHealthUpdate(id);
    }

    /** Keeps to the riverbed. */
    @Override
    public double[] adjustWanderSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    public double[] adjustFleeSpot(double[] spot) {
        return spotNearBottom(spot);
    }

    @Override
    protected double getFleeRange() {
        return 4.0D;
    }

    @Override
    protected double getMaxHealthValue() {
        return 50.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.003D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.02D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 4;
    }
}
