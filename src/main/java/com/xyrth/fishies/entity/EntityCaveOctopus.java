package com.xyrth.fishies.entity;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Cave octopus: a pale, almost see-through octopus of cave pools (made up: real octopuses need salt water).
 * Hides in cracks, squirts blinding ink at swimmers, and steals bait. Rare.
 */
public class EntityCaveOctopus extends EntitySwimmingFish {

    /** Status byte sent to clients when it inks, for the ink cloud. */
    private static final byte INK_EVENT = 45;
    /** A player swimming this close (blocks) makes it ink. */
    private static final double INK_RANGE = 3.0D;
    /** Players this close when it inks are blinded. */
    private static final double BLIND_RANGE = 4.0D;
    /** Blindness from the ink: 3 seconds. */
    private static final int BLIND_TICKS = 60;
    /** Ticks before it can ink again: 15 seconds. */
    private static final int INK_COOLDOWN = 300;

    private int inkCooldown;

    public EntityCaveOctopus(World world) {
        super(world);
        this.setSize(0.6F, 0.5F);
    }

    @Override
    protected double getMaxHealthValue() {
        return 8.0D;
    }

    @Override
    protected double getWanderAcceleration() {
        return 0.004D;
    }

    @Override
    protected double getFleeAcceleration() {
        return 0.035D;
    }

    @Override
    protected double getFleeRange() {
        return 3.0D;
    }

    @Override
    protected int getDropFishType() {
        return 0;
    }

    /** Squirts ink when a player swims close: everyone nearby in the water is blinded for a moment, and it flees. */
    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote || !this.isEntityAlive() || !this.isInWater()) {
            return;
        }
        if (this.inkCooldown > 0) {
            --this.inkCooldown;
            return;
        }
        EntityPlayer near = this.worldObj.getClosestPlayerToEntity(this, INK_RANGE);
        if (near == null || !near.isInWater() || near.capabilities.disableDamage || this.getBaitHook() != null) {
            return;
        }
        List<?> players = this.worldObj
            .getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(BLIND_RANGE, BLIND_RANGE, BLIND_RANGE));
        for (Object object : players) {
            EntityPlayer player = (EntityPlayer) object;
            if (player.isInWater() && !player.capabilities.disableDamage) {
                player.addPotionEffect(new PotionEffect(Potion.blindness.id, BLIND_TICKS, 0));
            }
        }
        this.worldObj.setEntityState(this, INK_EVENT);
        this.playSound("random.fizz", 0.4F, 0.6F);
        this.spook(near.posX, near.posZ);
        this.inkCooldown = INK_COOLDOWN;
    }

    /** Client: a cloud of ink. */
    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id != INK_EVENT) {
            super.handleHealthUpdate(id);
            return;
        }
        for (int i = 0; i < 24; ++i) {
            this.worldObj.spawnParticle(
                "largesmoke",
                this.posX + (this.rand.nextDouble() - 0.5D) * 1.2D,
                this.posY + this.rand.nextDouble() * 0.8D,
                this.posZ + (this.rand.nextDouble() - 0.5D) * 1.2D,
                (this.rand.nextDouble() - 0.5D) * 0.05D,
                0.02D,
                (this.rand.nextDouble() - 0.5D) * 0.05D);
        }
    }

    /** A bait thief: gets away with two bait off a missed bite. */
    @Override
    public int getBaitStolenOnMiss() {
        return 2;
    }

    /** Hides in cracks and under ledges by day. */
    @Override
    public int getCoverStyle() {
        return COVER_UNDER;
    }

    /** Pale and soft: no shiny. */
    @Override
    public boolean canBeShiny() {
        return false;
    }
}
