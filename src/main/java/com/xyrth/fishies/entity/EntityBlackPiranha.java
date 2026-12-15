package com.xyrth.fishies.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.xyrth.fishies.entity.ai.AIPiranhaHunt;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Black piranha: a dark, red-eyed piranha of tropical waters that swims in schools and bites any player or mob in the
 * water with it (see {@link AIPiranhaHunt}). Takes live bait and rotten flesh.
 */
public class EntityBlackPiranha extends EntitySwimmingFish implements IWaterBiter {

    /** Status byte sent to clients when it bites, to snap the jaw. */
    private static final byte BITE_EVENT = 44;
    /** Client: ticks the jaw stays open after a bite. */
    private static final int BITE_ANIM_TICKS = 6;
    /** Damage (half-hearts) of each bite. */
    private static final float BITE_DAMAGE = 1.0F;

    /** Client: ticks left in the bite animation. */
    private int biteAnim;
    private int prevBiteAnim;

    public EntityBlackPiranha(World world) {
        super(world);
        this.setSize(0.4F, 0.4F);
        // Ahead of fleeing: a piranha doesn't run from something it's biting.
        this.tasks.addTask(0, new AIPiranhaHunt(this));
    }

    /** Bites the target (server side) and snaps the jaw for everyone watching. */
    @Override
    public void bite(EntityLivingBase target) {
        if (target.attackEntityFrom(DamageSource.causeMobDamage(this), BITE_DAMAGE)) {
            this.playSound("random.eat", 0.4F, 1.6F + this.rand.nextFloat() * 0.3F);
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

    /** Piranhas don't scare: a player swimming close is a meal, not a threat. */
    @Override
    protected double getFleeRange() {
        return 0.0D;
    }

    @Override
    protected double getMaxHealthValue() {
        return 6.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.006D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }
}
