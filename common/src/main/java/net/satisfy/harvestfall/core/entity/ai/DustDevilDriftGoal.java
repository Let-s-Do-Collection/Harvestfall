package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.DustDevil;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.weather.TumbleweedSpawner;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class DustDevilDriftGoal extends Goal {
    private static final double WANDER_SPEED = 0.07D;
    private static final double JUMP_POWER = 0.42D;
    private static final int MIN_WANDER = 12;
    private static final int MAX_WANDER = 28;
    private static final int TARGET_ATTEMPTS = 12;
    private static final int RETARGET_TICKS = 20 * 20;
    private static final double LOOK_AHEAD = 1.5D;
    private final DustDevil devil;
    @Nullable
    private Vec3 wanderTarget;
    private int retarget;

    public DustDevilDriftGoal(DustDevil devil) {
        this.devil = devil;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (devil.getTarget() != null) {
            return false;
        }
        wanderTarget = pickTarget();
        return wanderTarget != null;
    }

    @Override
    public boolean canContinueToUse() {
        return wanderTarget != null && devil.getTarget() == null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        retarget = RETARGET_TICKS;
        devil.getNavigation().stop();
    }

    @Override
    public void stop() {
        wanderTarget = null;
    }

    @Override
    public void tick() {
        if (wanderTarget == null) {
            return;
        }
        if (--retarget <= 0 || devil.position().distanceToSqr(wanderTarget.x, devil.getY(), wanderTarget.z) < 4.0D) {
            wanderTarget = pickTarget();
            retarget = RETARGET_TICKS;
            if (wanderTarget == null) {
                return;
            }
        }
        Vec3 direction = new Vec3(wanderTarget.x - devil.getX(), 0.0D, wanderTarget.z - devil.getZ()).normalize();
        BlockPos ahead = BlockPos.containing(devil.getX() + direction.x * LOOK_AHEAD, devil.getY(), devil.getZ() + direction.z * LOOK_AHEAD);
        if (devil.level().hasChunkAt(ahead) && isAvoided(devil.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ahead))) {
            wanderTarget = null;
            return;
        }
        float yaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        devil.setYRot(Mth.approachDegrees(devil.getYRot(), yaw, 6.0F));
        devil.yBodyRot = devil.getYRot();
        devil.yHeadRot = devil.getYRot();
        double motionY = devil.getDeltaMovement().y;
        if (devil.onGround() && devil.horizontalCollision) {
            motionY = JUMP_POWER;
        }
        devil.setDeltaMovement(direction.x * WANDER_SPEED, motionY, direction.z * WANDER_SPEED);
    }

    @Nullable
    private Vec3 pickTarget() {
        float wind = TumbleweedSpawner.windYaw(devil.level());
        for (int i = 0; i < TARGET_ATTEMPTS; i++) {
            float yaw = (wind + (devil.getRandom().nextFloat() - 0.5F) * 140.0F) * Mth.DEG_TO_RAD;
            int distance = MIN_WANDER + devil.getRandom().nextInt(MAX_WANDER - MIN_WANDER + 1);
            BlockPos column = BlockPos.containing(devil.getX() - Mth.sin(yaw) * distance, 0.0D, devil.getZ() + Mth.cos(yaw) * distance);
            if (!devil.level().hasChunkAt(column)) {
                continue;
            }
            BlockPos target = devil.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (devil.level().getBiome(target).is(HarvestfallBiomeKeys.IS_HARVESTFALL) && devil.level().getFluidState(target.below()).isEmpty() && !isAvoided(target)) {
                return Vec3.atBottomCenterOf(target);
            }
        }
        return null;
    }

    private boolean isAvoided(BlockPos surface) {
        BlockState ground = devil.level().getBlockState(surface.below());
        BlockState top = devil.level().getBlockState(surface);
        return top.getBlock() instanceof CropBlock
                || ground.is(Blocks.DIRT_PATH) || ground.is(Blocks.FARMLAND)
                || ground.is(ObjectRegistry.PARCHED_DIRT_PATH.get()) || ground.is(ObjectRegistry.PARCHED_DIRT_PATH_SLAB.get())
                || ground.is(ObjectRegistry.PARCHED_FARMLAND.get()) || ground.is(ObjectRegistry.SPENT_FARMLAND.get())
                || top.is(ObjectRegistry.PARCHED_DIRT_PATH_SLAB.get());
    }
}
