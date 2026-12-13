package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.entity.Outlaw;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class RaiderPatrolGoal extends Goal {
    private static final double LEADER_SPEED = 0.7D;
    private static final double FOLLOWER_SPEED = 0.85D;
    private static final double ARRIVED = 9.0D;
    private static final double FOLLOW_DISTANCE = 16.0D;
    private static final int ATTEMPTS = 24;
    private final Outlaw raider;
    private int recalculate;

    public RaiderPatrolGoal(Outlaw raider) {
        this.raider = raider;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (raider.isHidden() || raider.getTarget() != null || !raider.isPatrolling()) {
            return false;
        }
        if (raider.isPatrolLeader()) {
            return true;
        }
        Outlaw leader = raider.findPatrolLeader();
        if (leader == null) {
            Outlaw successor = Outlaw.findSuccessor(raider, raider.getPatrolLeaderId());
            if (successor == null || successor == raider) {
                raider.setPatrolLeaderId(null);
                raider.setPatrolLeader(true);
                return true;
            }
            raider.setPatrolLeaderId(successor.getUUID());
            leader = successor;
        }
        return raider.distanceToSqr(leader) > FOLLOW_DISTANCE;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        recalculate = 0;
    }

    @Override
    public void stop() {
        raider.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--recalculate > 0) {
            return;
        }
        recalculate = 10;
        if (raider.isPatrolLeader()) {
            BlockPos target = raider.getPatrolTarget();
            if (target == null || raider.distanceToSqr(target.getX() + 0.5D, raider.getY(), target.getZ() + 0.5D) < ARRIVED || raider.getNavigation().isDone()) {
                target = nextRoadPoint(target);
                raider.setPatrolTarget(target);
            }
            if (target != null) {
                raider.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, LEADER_SPEED);
            }
            return;
        }
        Outlaw leader = raider.findPatrolLeader();
        if (leader != null) {
            raider.getNavigation().moveTo(leader, FOLLOWER_SPEED);
        }
    }

    private @Nullable BlockPos nextRoadPoint(@Nullable BlockPos previous) {
        RandomSource random = raider.getRandom();
        double heading = previous != null
                ? Math.atan2(previous.getZ() + 0.5D - raider.getZ(), previous.getX() + 0.5D - raider.getX())
                : (raider.getYRot() + 90.0F) * Mth.DEG_TO_RAD;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double spread = attempt < ATTEMPTS / 2 ? Math.PI / 2.5D : Math.PI;
            double angle = heading + (random.nextDouble() * 2.0D - 1.0D) * spread;
            double distance = 14.0D + random.nextDouble() * 14.0D;
            int x = Mth.floor(raider.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(raider.getZ() + Math.sin(angle) * distance);
            if (HarvestfallRoadLayer.sample(x, z).ground().isRoad() && raider.level().hasChunkAt(new BlockPos(x, 0, z))) {
                return new BlockPos(x, raider.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            }
        }
        double angle = heading + (random.nextDouble() * 2.0D - 1.0D) * Math.PI / 2.5D;
        int x = Mth.floor(raider.getX() + Math.cos(angle) * 16.0D);
        int z = Mth.floor(raider.getZ() + Math.sin(angle) * 16.0D);
        if (!raider.level().hasChunkAt(new BlockPos(x, 0, z))) {
            return null;
        }
        return new BlockPos(x, raider.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }
}
