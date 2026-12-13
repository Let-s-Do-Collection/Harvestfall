package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.BigRedButtonBlock;
import net.satisfy.harvestfall.core.entity.Harrower;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class HarrowerPressButtonGoal extends Goal {
    private static final double SPOT_RANGE = 16.0D;
    private static final int SEARCH_RADIUS = 16;
    private static final int SEARCH_HEIGHT = 6;
    private static final int SPOT_COOLDOWN = 20;
    private static final int BUTTON_COOLDOWN = 10;
    private static final double PRESS_REACH = 1.25D;
    private static final double SPEED = 0.8D;
    private static final int GIVE_UP_TICKS = 400;

    private final Harrower mob;
    @Nullable
    private BlockPos button;
    @Nullable
    private LivingEntity intruder;
    private int cooldown;
    private int ticks;

    public HarrowerPressButtonGoal(Harrower mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.mob.canSoundAlarm()) {
            return false;
        }
        if (--this.cooldown > 0) {
            return false;
        }
        LivingEntity target = this.mob.getButtonTarget();
        this.cooldown = target == null ? SPOT_COOLDOWN : BUTTON_COOLDOWN;
        if (target == null) {
            if (this.mob.isTrading()) {
                return false;
            }
            target = this.mob.level().getNearestPlayer(this.mob.getX(), this.mob.getY(), this.mob.getZ(), SPOT_RANGE,
                    entity -> entity instanceof Player player && !player.isCreative() && !player.isSpectator() && !Harrower.isDisguised(player) && this.mob.hasLineOfSight(player));
        }
        if (target == null) {
            return false;
        }
        this.button = findButton(this.mob);
        if (this.button == null) {
            if (target == this.mob.getButtonTarget()) {
                this.mob.soundAlarm(target);
            }
            return false;
        }
        this.intruder = target;
        return true;
    }

    @Nullable
    public static BlockPos findButton(Harrower mob) {
        BlockPos origin = mob.blockPosition();
        BlockPos nearest = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS), origin.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS))) {
            if (isUnpressed(mob.level().getBlockState(pos))) {
                double distance = pos.distSqr(origin);
                if (distance < best) {
                    best = distance;
                    nearest = pos.immutable();
                }
            }
        }
        return nearest;
    }

    private static boolean isUnpressed(BlockState state) {
        return state.getBlock() instanceof BigRedButtonBlock && !state.getValue(BigRedButtonBlock.POWERED);
    }

    @Override
    public boolean canContinueToUse() {
        return this.button != null && this.ticks < GIVE_UP_TICKS && isUnpressed(this.mob.level().getBlockState(this.button));
    }

    @Override
    public void start() {
        this.ticks = 0;
        if (this.mob.isTrading()) {
            this.mob.setTradingPlayer(null);
        }
        if (this.button != null) {
            walkToButton();
        }
    }

    @Override
    public void stop() {
        if (this.button != null && this.intruder != null && this.intruder.isAlive() && this.mob.isAlive()) {
            this.mob.soundAlarm(this.intruder);
        }
        this.button = null;
        this.intruder = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.button == null) {
            return;
        }
        this.ticks++;
        this.mob.getLookControl().setLookAt(this.button.getX() + 0.5D, this.button.getY() + 0.5D, this.button.getZ() + 0.5D);
        if (this.mob.getBoundingBox().inflate(PRESS_REACH).intersects(new AABB(this.button))) {
            this.mob.getNavigation().stop();
            this.mob.swing(InteractionHand.MAIN_HAND);
            BigRedButtonBlock.press(this.mob.level(), this.button, this.mob.level().getBlockState(this.button), this.mob, this.intruder);
            this.mob.onButtonPressed();
            this.button = null;
        } else if (this.mob.getNavigation().isDone()) {
            walkToButton();
        }
    }

    private void walkToButton() {
        if (this.button == null) {
            return;
        }
        Path path = this.mob.getNavigation().createPath(this.button, 1);
        if (path != null) {
            this.mob.getNavigation().moveTo(path, SPEED);
        } else {
            this.mob.getNavigation().moveTo(this.button.getX() + 0.5D, this.button.getY(), this.button.getZ() + 0.5D, SPEED);
        }
    }
}
