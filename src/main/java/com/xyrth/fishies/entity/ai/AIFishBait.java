package com.xyrth.fishies.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;

import com.xyrth.fishies.entity.EntitySwimmingFish;
import com.xyrth.fishies.fishing.BiteProfile;
import com.xyrth.fishies.fishing.EntityFishiesHook;

/**
 * Going for a bobber (the bobber picks the fish, see {@link EntityFishiesHook}): swim over, circle and inspect it,
 * nibble a few times, then bite and pull. The bobber handles the reel window and what happens after.
 *
 * <p>
 * Gives up if it takes too long to reach the bobber, or if the fish gets hurt (then it flees as usual).
 */
public class AIFishBait extends EntityAIBase {

    private static final int APPROACH = 0;
    private static final int INSPECT = 1;
    private static final int NIBBLE_IN = 2;
    private static final int BACK_OFF = 3;
    private static final int BITE_IN = 4;
    private static final int PULL = 5;

    /** Ticks allowed to reach the bobber. */
    private static final int APPROACH_TIME = 300;
    /** Ticks allowed for one dart in to nibble or bite. */
    private static final int DART_TIME = 60;

    private final EntitySwimmingFish fish;
    private EntityFishiesHook hook;
    private BiteProfile profile;
    private int phase;
    private int timer;
    private int nibblesLeft;
    private int retargetTimer;
    /** While hooked: whether it was running last time it picked where to go. */
    private boolean wasRunning;

    public AIFishBait(EntitySwimmingFish fish) {
        this.fish = fish;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        EntityFishiesHook bait = this.fish.getBaitHook();
        return bait != null && !bait.isDead && this.fish.isInWater();
    }

    @Override
    public void startExecuting() {
        this.hook = this.fish.getBaitHook();
        this.profile = BiteProfile.of(this.fish.getFishiesFood());
        this.nibblesLeft = this.profile.rollNibbles(this.fish.getRNG());
        this.phase = APPROACH;
        this.timer = APPROACH_TIME;
        this.retargetTimer = 0;
    }

    @Override
    public boolean continueExecuting() {
        if (this.hook == null || this.hook.isDead || this.fish.getBaitHook() != this.hook || !this.fish.isInWater()) {
            return false;
        }
        // Hurt recently: drop everything (the flee task takes over).
        return this.fish.ticksExisted - this.fish.func_142015_aE() >= 100 || this.fish.getAITarget() == null;
    }

    @Override
    public void updateTask() {
        double[] mouth = this.fish.spotUnderBobber(this.hook);
        double distance = distanceTo(mouth);

        switch (this.phase) {
            case APPROACH:
                if (distance < 1.3D) {
                    this.phase = INSPECT;
                    this.timer = this.profile.rollInspectTicks(this.fish.getRNG());
                    this.retargetTimer = 0;
                } else if (--this.timer <= 0) {
                    giveUp();
                } else if (--this.retargetTimer <= 0) {
                    this.retargetTimer = 10; // the bobber drifts, so keep aiming at it
                    swimTo(mouth, this.fish.getWanderAccelerationValue() * 2.0D);
                }
                break;

            case INSPECT:
                circle(mouth);
                if (--this.timer <= 0) {
                    startDart();
                }
                break;

            case NIBBLE_IN:
                if (distance < 0.7D) {
                    this.hook.nibble(this.fish);
                    --this.nibblesLeft;
                    this.phase = BACK_OFF;
                    this.timer = 15 + this.fish.getRNG()
                        .nextInt(26);
                    this.retargetTimer = 0;
                } else if (--this.timer <= 0) {
                    startDart(); // try again
                } else {
                    swimTo(mouth, this.fish.getWanderAccelerationValue() * 3.0D);
                }
                break;

            case BACK_OFF:
                circle(mouth);
                if (--this.timer <= 0) {
                    startDart();
                }
                break;

            case BITE_IN:
                if (distance < 0.7D) {
                    this.hook.bite(this.fish);
                    this.phase = PULL;
                    this.retargetTimer = 0;
                } else if (--this.timer <= 0) {
                    startDart();
                } else {
                    swimTo(mouth, this.fish.getFleeAccelerationValue() * 0.6D);
                }
                break;

            case PULL:
            default:
                if (this.hook.isFighting()) {
                    // Hooked (tension fishing): it runs while making a run or while the line isn't being reeled,
                    // and is dragged toward the angler otherwise.
                    // Runs take it away from the angler, but never further than the line that's out.
                    boolean running = this.hook.isFishRunning() && !beyondLine();
                    if (running != this.wasRunning || --this.retargetTimer <= 0 || !this.fish.isSwimTargetOwner(this)) {
                        this.wasRunning = running;
                        this.retargetTimer = 10;
                        if (running) {
                            runFromAngler();
                        } else {
                            dragTowardAngler();
                        }
                    }
                    break;
                }
                // Running with the bobber (2-3 seconds, timed by the bobber) until reeled in or it lets go.
                if (--this.retargetTimer <= 0 || !this.fish.isSwimTargetOwner(this)) {
                    this.retargetTimer = 15;
                    runFromAngler();
                }
                if (!this.hook.isBiting()) {
                    giveUp();
                }
                break;
        }
    }

    @Override
    public void resetTask() {
        this.fish.clearSwimTarget(this);
        if (this.hook != null && this.fish.getBaitHook() == this.hook) {
            giveUp();
        }
        this.hook = null;
    }

    /** Heads for water a few blocks further from the player, a little deeper, and fast. */
    private void runFromAngler() {
        double fromX = this.hook.field_146042_b != null ? this.hook.field_146042_b.posX : this.hook.posX;
        double fromZ = this.hook.field_146042_b != null ? this.hook.field_146042_b.posZ : this.hook.posZ;
        double dx = this.fish.posX - fromX;
        double dz = this.fish.posZ - fromZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.01D) {
            dx = this.fish.getRNG()
                .nextDouble() - 0.5D;
            dz = this.fish.getRNG()
                .nextDouble() - 0.5D;
            length = Math.sqrt(dx * dx + dz * dz);
        }
        double[] spot = this.fish.findWaterSpot(
            this.fish.posX + dx / length * 4.0D,
            this.fish.posY - 1.0D,
            this.fish.posZ + dz / length * 4.0D,
            2,
            1);
        if (spot == null) {
            spot = this.fish.findWaterSpot(this.fish.posX, this.fish.posY, this.fish.posZ, 4, 1);
        }
        if (spot != null) {
            swimTo(spot, this.fish.getFleeAccelerationValue() * 0.6D);
        }
    }

    /** True if the hooked fish is already as far from the angler as the line out allows. */
    private boolean beyondLine() {
        if (this.hook.field_146042_b == null) {
            return false;
        }
        double dx = this.fish.posX - this.hook.field_146042_b.posX;
        double dz = this.fish.posZ - this.hook.field_146042_b.posZ;
        double reach = Math.min(this.hook.getFightLine() + 1.0D, 26.0D);
        return dx * dx + dz * dz > reach * reach;
    }

    /** Hooked and being reeled: pulled through the water a couple of blocks toward the angler, struggling. */
    private void dragTowardAngler() {
        if (this.hook.field_146042_b == null) {
            return;
        }
        double dx = this.hook.field_146042_b.posX - this.fish.posX;
        double dz = this.hook.field_146042_b.posZ - this.fish.posZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.5D) {
            return;
        }
        double[] spot = this.fish.findWaterSpot(
            this.fish.posX + dx / length * 2.5D,
            this.fish.posY,
            this.fish.posZ + dz / length * 2.5D,
            1,
            1);
        if (spot != null) {
            swimTo(spot, this.fish.getFleeAccelerationValue() * 0.4D);
        }
    }

    /** Next dart in: another nibble, or the real bite. */
    private void startDart() {
        this.phase = this.nibblesLeft > 0 ? NIBBLE_IN : BITE_IN;
        this.timer = DART_TIME;
    }

    /** Hovers around the bobber, picking a new spot nearby now and then. */
    private void circle(double[] mouth) {
        if (--this.retargetTimer > 0) {
            return;
        }
        this.retargetTimer = 15 + this.fish.getRNG()
            .nextInt(15);
        double angle = this.fish.getRNG()
            .nextDouble() * Math.PI * 2.0D;
        double radius = 1.0D + this.fish.getRNG()
            .nextDouble() * 0.6D;
        double x = mouth[0] + Math.cos(angle) * radius;
        double z = mouth[2] + Math.sin(angle) * radius;
        if (this.fish.isWaterAt(x, mouth[1] + this.fish.height * 0.5D, z)) {
            swimTo(new double[] { x, mouth[1], z }, this.fish.getWanderAccelerationValue());
        }
    }

    private void swimTo(double[] spot, double acceleration) {
        this.fish.setSwimTarget(this, spot[0], spot[1], spot[2], acceleration);
    }

    private double distanceTo(double[] spot) {
        double dx = spot[0] - this.fish.posX;
        double dy = spot[1] - this.fish.posY;
        double dz = spot[2] - this.fish.posZ;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Loses interest without being spooked (it may come back later). */
    private void giveUp() {
        if (this.hook != null) {
            this.hook.releaseFish(this.fish);
            this.fish.releaseBait(this.hook);
            this.fish.setBaitCooldown(200);
        }
    }
}
