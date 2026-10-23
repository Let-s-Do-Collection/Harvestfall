package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.entity.Harvester;

import java.util.EnumSet;

public class HarvesterFollowOwnerGoal extends Goal {
    private static final double START_DISTANCE = 6.0D;
    private static final double STOP_DISTANCE = 3.0D;
    private static final double SPEED = 1.6D;
    private static final int REPATH_INTERVAL = 10;
    private final Harvester harvester;
    private Player owner;
    private int repath;

    public HarvesterFollowOwnerGoal(Harvester harvester) {
        this.harvester = harvester;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!harvester.isCompanion() || harvester.getTarget() != null || harvester.isBusy()) {
            return false;
        }
        Player player = harvester.getOwner();
        if (player == null || player.isSpectator() || harvester.distanceTo(player) < START_DISTANCE) {
            return false;
        }
        owner = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return harvester.isCompanion() && harvester.getTarget() == null && owner.isAlive() && harvester.distanceTo(owner) > STOP_DISTANCE;
    }

    @Override
    public void start() {
        repath = 0;
    }

    @Override
    public void tick() {
        harvester.getLookControl().setLookAt(owner, 10.0F, harvester.getMaxHeadXRot());
        if (--repath <= 0) {
            repath = REPATH_INTERVAL;
            harvester.getNavigation().moveTo(owner, SPEED);
        }
    }

    @Override
    public void stop() {
        owner = null;
        harvester.getNavigation().stop();
    }
}
