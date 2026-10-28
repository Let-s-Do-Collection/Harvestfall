package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class BurningPanicGoal extends Goal {
    private static final double SPEED = 1.4D;
    private static final int RANGE = 8;
    private static final int REPATH = 12;
    private final PathfinderMob mob;
    private int repath;

    public BurningPanicGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.mob.isOnFire();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.repath = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--this.repath > 0 && !this.mob.getNavigation().isDone()) {
            return;
        }
        this.repath = REPATH + this.mob.getRandom().nextInt(REPATH);
        Vec3 spot = DefaultRandomPos.getPos(this.mob, RANGE, 3);
        if (spot != null) {
            this.mob.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED);
        }
    }
}
