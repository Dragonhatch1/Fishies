package com.xyrth.fishies.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIPredatorHunt;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Bull shark: a big, rare shark (about 2 blocks long) that comes up warm rivers and into warm lakes. It hunts any
 * player or mob that comes into the water within 8 blocks of it and bites hard, slowly. Boats are safe (see
 * {@link AIPredatorHunt}). Takes live bait; drops 3 raw fish.
 */
public class EntityBullShark extends EntitySwimmingFish implements IWaterBiter {

    /** Status byte sent to clients when it bites, to snap the jaw. */
    private static final byte BITE_EVENT = 44;
    /** Client: ticks the jaw stays open after a bite. */
    private static final int BITE_ANIM_TICKS = 10;
    /** Damage (half-hearts) of each bite. */
    private static final float BITE_DAMAGE = 6.0F;

    private int biteAnim;
    private int prevBiteAnim;

    public EntityBullShark(World world) {
        super(world);
        this.setSize(1.4F, 0.8F);
        // Ahead of fleeing: a hunting shark doesn't run.
        this.tasks.addTask(0, new AIPredatorHunt(this, 8.0D, 14.0D, 40));
    }

    @Override
    public void bite(EntityLivingBase target) {
        if (target.attackEntityFrom(DamageSource.causeMobDamage(this), BITE_DAMAGE)) {
            this.playSound("random.eat", 0.8F, 0.6F + this.rand.nextFloat() * 0.2F);
            // A shove away from the bite.
            double dx = target.posX - this.posX;
            double dz = target.posZ - this.posZ;
            double d = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            target.addVelocity(dx / d * 0.3D, 0.1D, dz / d * 0.3D);
        }
        this.worldObj.setEntityState(this, BITE_EVENT);
    }

    /** Client: how far open the jaw is, between ticks (0-1). */
    public float getBite(float partialTicks) {
        float ticks = this.prevBiteAnim + (this.biteAnim - this.prevBiteAnim) * partialTicks;
        return Math.max(0.0F, ticks / BITE_ANIM_TICKS);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            this.prevBiteAnim = this.biteAnim;
            if (this.biteAnim > 0) {
                --this.biteAnim;
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == BITE_EVENT) {
            this.biteAnim = BITE_ANIM_TICKS;
            this.prevBiteAnim = BITE_ANIM_TICKS;
            return;
        }
        super.handleHealthUpdate(id);
    }

    /** Nothing in the river scares it. */
    @Override
    protected double getFleeRange() {
        return 0.0D;
    }

    @Override
    protected double getMaxHealthValue() {
        return 40.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.005D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.03D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    @Override
    protected int getDropCount() {
        return 3;
    }
}
