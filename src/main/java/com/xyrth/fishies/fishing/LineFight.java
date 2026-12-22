package com.xyrth.fishies.fishing;

import java.util.Random;

/**
 * The tug-of-war after setting the hook (tension fishing). Server side; the bobber steps it once a tick and the
 * player's HUD shows it.
 *
 * <ul>
 * <li>Holding right-click reels in: tension rises and line comes in. Letting go relaxes the line.</li>
 * <li>The fish pulls all the time, harder in sudden runs (surges), and less as it tires.</li>
 * <li>A sweet spot drifts along the bar with the fish. Holding the tension in it wears the fish out.</li>
 * <li>Reeling too long in the red (high tension) snaps the line; too long slack lets the fish throw the hook. Letting
 * go
 * always saves the line: the fish alone can't pull it into the red, and the red only counts while you're reeling.</li>
 * <li>Bigger fish of a species pull harder, take longer to tire, run further and come in slower.</li>
 * <li>Reeling all the line in lands it.</li>
 * </ul>
 *
 * <p>
 * Deterministic: the same profile, size, distance and Random seed, stepped with the same reel inputs, always plays out
 * the same. The angler's client runs its own copy for an instant HUD, and the server steps its copy off the client's
 * tick-numbered inputs (lockstep), so lag can't change the outcome.
 */
public final class LineFight {

    public enum Result {
        FIGHTING,
        LANDED,
        SNAPPED,
        THROWN
    }

    /** Tension added per tick while reeling, and taken away per tick while not. (The HUD predicts with these.) */
    public static final float REEL_RATE = 0.03F;
    public static final float RELAX_RATE = 0.04F;

    /** Tension at or above this is in the red. */
    public static final float RED = 0.9F;
    /** Stamina drain outside the green zone, as a share of the in-zone drain (the fish barely tires off the zone). */
    public static final float OUT_OF_ZONE_DRAIN = 0.05F;
    /** Most line a fish can take (blocks), short of the 32-block line limit. */
    public static final float MAX_LINE = 40.0F;
    /** Tension at or below this is slack. */
    public static final float SLACK = 0.06F;
    /** Ticks reeling in the red before the line snaps (0.2 s). */
    private static final int SNAP_TICKS = 4;
    /** Ticks slack before the fish throws the hook (3 s). */
    private static final int THROW_TICKS = 60;
    /** A fight that runs longer than this (10 minutes) ends with the fish getting off. */
    private static final int MAX_TICKS = 12000;
    /** Line left at which the fish is landed (blocks). */
    private static final float LAND_AT = 1.5F;

    private final float power;
    private final float endurance;
    /** Size relative to the species' typical (0.3+): bigger fish run further and come in slower. */
    private final float size;
    private final float reelFactor;
    private final FightProfile profile;
    private final Random rand;

    public float tension = 0.4F;
    public float stamina = 1.0F;
    public float zoneCenter = 0.5F;
    /** How hard the fish pulled on the line last tick (tension added per tick); the HUD predicts with it. */
    public float pull;
    public final float zoneWidth;
    private float zoneTarget = 0.5F;
    private int zoneTimer;
    private int surgeTicks;
    private int redTicks;
    private int slackTicks;
    private int ticks;
    /** How much line is out (blocks). */
    private float lineLeft;

    public LineFight(FightProfile profile, float sizeScale, float distance, Random rand) {
        this.profile = profile;
        this.rand = rand;
        this.size = Math.max(0.3F, sizeScale);
        this.power = profile.power * (float) Math.sqrt(this.size);
        // Stamina: half again the species' base, and it grows faster than size (a fish twice as big lasts ~2.8x).
        // StrictMath: the client runs the same fight beside the server (see MessageReel), so it must come out bit for
        // bit.
        this.endurance = profile.endurance * 1.5F * (float) StrictMath.pow(this.size, 1.5D);
        this.reelFactor = 1.0F / (float) Math.sqrt(this.size);
        this.zoneWidth = profile.zoneWidth;
        this.lineLeft = Math.max(4.0F, distance);
    }

    /** True while the fish is making a run (it pulls away; otherwise it's being brought in). */
    public boolean isSurging() {
        return this.surgeTicks > 0;
    }

    /** How much line is out (blocks); the fish is landed at 1.5. */
    public float getLineLeft() {
        return this.lineLeft;
    }

    public boolean inZone() {
        return Math.abs(this.tension - this.zoneCenter) <= this.zoneWidth * 0.5F;
    }

    /** One tick of the fight. */
    public Result step(boolean reeling) {
        ++this.ticks;

        // The fish: a steady pull, sudden runs, weaker as it tires.
        if (this.surgeTicks > 0) {
            --this.surgeTicks;
        } else if (this.rand.nextFloat() < this.profile.surgeChance * (0.4F + 0.6F * this.stamina)) {
            this.surgeTicks = this.profile.surgeMin
                + this.rand.nextInt(this.profile.surgeMax - this.profile.surgeMin + 1);
            this.zoneTarget = clampZone(this.zoneCenter + 0.12F);
        }
        float fatigue = 0.35F + 0.65F * this.stamina;
        this.pull = (this.surgeTicks > 0 ? 0.045F : 0.006F) * this.power * fatigue;

        // The angler: reeling tightens the line, letting go relaxes it.
        // A strong run can drag the line into the red even with right-click let go, but only reeling counts toward a
        // snap (see redTicks below), so letting go is always safe.
        this.tension += (reeling ? REEL_RATE : -RELAX_RATE) + this.pull;
        this.tension = Math.max(0.0F, Math.min(1.0F, this.tension));

        // The sweet spot drifts with the fish.
        if (--this.zoneTimer <= 0) {
            this.zoneTimer = 40 + this.rand.nextInt(41);
            this.zoneTarget = clampZone(0.3F + this.rand.nextFloat() * 0.45F);
        }
        float drift = 0.004F * this.power;
        this.zoneCenter += Math.max(-drift, Math.min(drift, this.zoneTarget - this.zoneCenter));

        // Held in the sweet spot, the fish wears out (slowly anywhere else).
        boolean inZone = inZone();
        this.stamina -= (inZone ? 1.0F : OUT_OF_ZONE_DRAIN) / (this.endurance * 20.0F);
        this.stamina = Math.max(0.0F, this.stamina);

        // Line: reeling brings it in (faster as the fish tires, slower for big fish), runs take it out (further for
        // big fish), and so does a fresh fish while you're not reeling.
        if (reeling && this.tension < RED) {
            this.lineLeft -= (0.04F + 0.1F * (1.0F - this.stamina)) * this.reelFactor * (inZone ? 1.0F : 0.5F);
        }
        if (this.surgeTicks > 0) {
            // A tiring fish runs shorter: half again as far when fresh, down to a third of that when worn out.
            this.lineLeft += 0.08F * this.power * this.size * (0.5F + this.stamina);
        } else if (!reeling) {
            this.lineLeft += 0.04F * this.power * this.stamina;
        }
        this.lineLeft = Math.min(MAX_LINE, this.lineLeft);

        // Outcomes
        // Only reeling against the red snaps the line; let go and it's safe at once.
        this.redTicks = reeling && this.tension >= RED ? this.redTicks + 1 : 0;
        this.slackTicks = this.tension <= SLACK ? this.slackTicks + 1 : 0;
        if (this.redTicks >= SNAP_TICKS) {
            return Result.SNAPPED;
        }
        if (this.slackTicks >= THROW_TICKS || this.ticks >= MAX_TICKS) {
            return Result.THROWN;
        }
        if (this.lineLeft <= LAND_AT) {
            return Result.LANDED;
        }
        return Result.FIGHTING;
    }

    private float clampZone(float center) {
        float half = this.zoneWidth * 0.5F;
        return Math.max(SLACK + half + 0.05F, Math.min(RED - half - 0.05F, center));
    }
}
