package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.entity.Harvester;

import java.util.EnumSet;

public class HarvesterStrollGoal extends Goal {
    private static final int RADIUS = 6;
    private static final double SPEED = 0.8D;
    private final Harvester harvester;
    private double targetX;
    private double targetY;
    private double targetZ;

    public HarvesterStrollGoal(Harvester harvester) {
        this.harvester = harvester;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (harvester.isCompanion() || harvester.getTarget() != null || harvester.isBusy() || harvester.getRandom().nextInt(80) != 0) {
            return false;
        }
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = Mth.floor(harvester.getX()) + harvester.getRandom().nextInt(RADIUS * 2 + 1) - RADIUS;
            int z = Mth.floor(harvester.getZ()) + harvester.getRandom().nextInt(RADIUS * 2 + 1) - RADIUS;
            if (harvester.canStandAt(x, z)) {
                targetX = x + 0.5D;
                targetZ = z + 0.5D;
                targetY = harvester.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return !harvester.getNavigation().isDone() && harvester.getTarget() == null && !harvester.isBusy();
    }

    @Override
    public void start() {
        harvester.getNavigation().moveTo(targetX, targetY, targetZ, SPEED);
    }

    @Override
    public void stop() {
        harvester.getNavigation().stop();
    }
}
