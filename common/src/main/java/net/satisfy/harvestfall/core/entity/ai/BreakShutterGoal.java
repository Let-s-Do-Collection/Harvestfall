package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.block.ShutterBlock;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class BreakShutterGoal extends Goal {
    private static final int SEARCH_RADIUS = 10;
    private static final int SEARCH_HEIGHT = 3;
    private static final double HIDING_DISTANCE_SQR = 36.0D;
    private static final double REACH_SQR = 6.25D;
    private static final double SPEED = 1.0D;
    private static final int HIT_INTERVAL = 20;
    private static final int HITS_TO_BREAK = 6;
    private static final int GIVE_UP_TICKS = 400;

    private final PathfinderMob mob;
    @Nullable
    private BlockPos shutter;
    private int cooldown;
    private int ticks;
    private int hits;
    private int nextHit;

    public BreakShutterGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0) {
            return false;
        }
        this.cooldown = 40;
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive() || this.mob.hasLineOfSight(target)) {
            return false;
        }
        this.shutter = findShutter(target);
        return this.shutter != null;
    }

    @Nullable
    private BlockPos findShutter(LivingEntity target) {
        Level level = this.mob.level();
        BlockPos origin = this.mob.blockPosition();
        BlockPos nearest = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS), origin.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (!isClosedShutter(state)) {
                continue;
            }
            Direction facing = state.getValue(ShutterBlock.FACING);
            Vec3 inside = Vec3.atCenterOf(pos.relative(facing.getOpposite(), 2));
            if (target.distanceToSqr(inside) > HIDING_DISTANCE_SQR) {
                continue;
            }
            double distance = pos.distSqr(origin);
            if (distance < best) {
                best = distance;
                nearest = pos.immutable();
            }
        }
        return nearest;
    }

    private static boolean isClosedShutter(BlockState state) {
        return state.getBlock() instanceof ShutterBlock && !state.getValue(ShutterBlock.OPEN);
    }

    @Override
    public boolean canContinueToUse() {
        return this.shutter != null && this.ticks < GIVE_UP_TICKS && this.mob.getTarget() != null && isClosedShutter(this.mob.level().getBlockState(this.shutter));
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.hits = 0;
        this.nextHit = 10;
        moveToFront();
    }

    @Override
    public void stop() {
        if (this.shutter != null) {
            this.mob.level().destroyBlockProgress(this.mob.getId(), this.shutter, -1);
        }
        this.shutter = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.shutter == null) {
            return;
        }
        this.ticks++;
        this.mob.getLookControl().setLookAt(this.shutter.getX() + 0.5D, this.shutter.getY() + 0.5D, this.shutter.getZ() + 0.5D);
        if (this.mob.distanceToSqr(this.shutter.getCenter()) > REACH_SQR) {
            if (this.mob.getNavigation().isDone()) {
                moveToFront();
            }
            return;
        }
        this.mob.getNavigation().stop();
        if (--this.nextHit > 0) {
            return;
        }
        this.nextHit = HIT_INTERVAL;
        Level level = this.mob.level();
        BlockState state = level.getBlockState(this.shutter);
        if (!(state.getBlock() instanceof ShutterBlock block)) {
            return;
        }
        this.mob.swing(InteractionHand.MAIN_HAND);
        if (!ShutterBlock.isBarred(state)) {
            block.setColumn(level, this.shutter, state, true, false);
            ShutterBlock.playToggle(level, this.shutter, true);
            level.blockEvent(this.shutter, block, ShutterBlock.EVENT_SLAM, 12);
            return;
        }
        this.hits++;
        if (this.hits >= HITS_TO_BREAK) {
            level.destroyBlockProgress(this.mob.getId(), this.shutter, -1);
            block.burstOpen(level, this.shutter, state);
            return;
        }
        level.destroyBlockProgress(this.mob.getId(), this.shutter, this.hits * 10 / HITS_TO_BREAK);
        level.blockEvent(this.shutter, block, ShutterBlock.EVENT_RATTLE, 6);
        level.playSound(null, this.shutter, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8F, 0.9F + level.getRandom().nextFloat() * 0.2F);
    }

    private void moveToFront() {
        if (this.shutter == null) {
            return;
        }
        Direction facing = this.mob.level().getBlockState(this.shutter).getValue(ShutterBlock.FACING);
        BlockPos front = this.shutter.relative(facing);
        this.mob.getNavigation().moveTo(front.getX() + 0.5D, front.getY(), front.getZ() + 0.5D, SPEED);
    }
}
