package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class HarrowerRoadWalkGoal extends Goal {
    private static final int CHANCE = 600;
    private static final int ATTEMPTS = 24;
    private static final double MIN_DISTANCE = 12.0D;
    private static final double MAX_DISTANCE = 22.0D;
    private static final int MAX_TICKS = 20 * 60;
    private static final double SPEED = 0.45D;

    private final Harrower mob;
    @Nullable
    private BlockPos target;
    private int ticks;

    public HarrowerRoadWalkGoal(Harrower mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob.isTrading() || this.mob.isBlowingHorn() || this.mob.isCowering() || this.mob.getRandom().nextInt(CHANCE) != 0) {
            return false;
        }
        this.target = findRoad();
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.ticks < MAX_TICKS && !this.mob.isTrading() && !this.mob.isBlowingHorn() && !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.mob.getNavigation().moveTo(this.target.getX() + 0.5D, this.target.getY(), this.target.getZ() + 0.5D, SPEED);
    }

    @Override
    public void tick() {
        this.ticks++;
    }

    @Override
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
    }

    private @Nullable BlockPos findRoad() {
        RandomSource random = this.mob.getRandom();
        BlockPos center = this.mob.hasRestriction() ? this.mob.getRestrictCenter() : this.mob.blockPosition();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = MIN_DISTANCE + random.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
            int x = Mth.floor(center.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(center.getZ() + Math.sin(angle) * distance);
            if (HarvestfallRoadLayer.sample(x, z).ground().isRoad() && this.mob.level().hasChunkAt(new BlockPos(x, 0, z))) {
                return new BlockPos(x, this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            }
        }
        return null;
    }
}
