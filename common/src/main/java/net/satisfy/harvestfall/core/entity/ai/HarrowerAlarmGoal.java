package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class HarrowerAlarmGoal extends Goal {
    private static final double SPOT_RANGE = 10.0D;
    private static final int NOTICE_TICKS = 30;
    private static final int SCAN_INTERVAL = 10;

    private final Harrower mob;
    @Nullable
    private LivingEntity suspect;
    private int watching;
    private int scanCooldown;

    public HarrowerAlarmGoal(Harrower mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.mob.isBlowingHorn()) {
            return true;
        }
        if (!this.mob.canSoundAlarm() || this.mob.isTrading() || --this.scanCooldown > 0) {
            return false;
        }
        this.scanCooldown = reducedTickDelay(SCAN_INTERVAL);
        this.suspect = this.mob.level().getNearestPlayer(this.mob.getX(), this.mob.getY(), this.mob.getZ(), SPOT_RANGE,
                entity -> entity instanceof Player player && !player.isCreative() && !player.isSpectator() && !Harrower.isDisguised(player) && this.mob.hasLineOfSight(player));
        if (this.suspect == null) {
            this.suspect = this.mob.level().getNearestEntity(Monster.class, TargetingConditions.forCombat().range(SPOT_RANGE).selector(entity -> HarvestBrawlStars.isUndead(entity) && this.mob.hasLineOfSight(entity)),
                    this.mob, this.mob.getX(), this.mob.getY(), this.mob.getZ(), this.mob.getBoundingBox().inflate(SPOT_RANGE));
        }
        return this.suspect != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.mob.isBlowingHorn()) {
            return true;
        }
        return this.suspect != null && this.suspect.isAlive() && !(this.suspect instanceof Player player && Harrower.isDisguised(player)) && this.mob.distanceTo(this.suspect) <= SPOT_RANGE + 4.0D && this.mob.canSoundAlarm();
    }

    @Override
    public void start() {
        this.watching = 0;
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.suspect = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.suspect == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(this.suspect, 30.0F, 30.0F);
        if (this.mob.isBlowingHorn()) {
            return;
        }
        this.mob.getNavigation().stop();
        if (++this.watching >= NOTICE_TICKS) {
            this.mob.soundAlarm(this.suspect);
        }
    }
}
