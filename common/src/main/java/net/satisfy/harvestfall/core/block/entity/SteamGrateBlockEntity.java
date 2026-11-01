package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.PipeClampBlock;
import net.satisfy.harvestfall.core.block.SteamGrateBlock;
import net.satisfy.harvestfall.core.block.WaterPipeBlock;
import net.satisfy.harvestfall.core.block.WaterTankBlock;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.Raider;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class SteamGrateBlockEntity extends BlockEntity {
    public static final ResourceKey<DamageType> SCALD = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("scald"));
    private static final int CYCLE = 200;
    private static final int WARNING = 150;
    private static final int BURST = 170;
    private static final int MIN_REACH = 9;
    private static final int MAX_REACH = 12;
    private static final float DAMAGE = 8.0F;
    private static final double PUSH = 0.8D;
    private static final int MAX_PIPES = 128;
    private boolean active;
    private int reach;

    public SteamGrateBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.STEAM_GRATE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SteamGrateBlockEntity grate) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        long phase = Math.floorMod(level.getGameTime() + pos.asLong(), CYCLE);
        Direction facing = state.getValue(DirectionalBlock.FACING);
        if (phase == WARNING) {
            grate.active = isBoiling(level, pos, facing);
            grate.reach = jetLength(level, pos, facing, MIN_REACH + level.random.nextInt(MAX_REACH - MIN_REACH + 1));
        }
        if (!grate.active || phase < WARNING) {
            return;
        }
        if (phase < BURST) {
            if (phase % 5 == 0) {
                SteamGrateBlock.hiss(serverLevel, pos, state);
            }
            return;
        }
        if (phase == BURST) {
            SteamGrateBlock.blast(serverLevel, pos, state);
        }
        if (phase % 2 == 0) {
            jet(serverLevel, pos, facing, grate.reach);
        }
        if (phase % 10 == 0) {
            scald(serverLevel, pos, facing, grate.reach);
        }
    }

    private static boolean isBoiling(Level level, BlockPos grate, Direction facing) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(grate);
        for (Direction direction : Direction.values()) {
            if (direction != facing) {
                BlockPos start = grate.relative(direction);
                queue.add(start);
                visited.add(start);
            }
        }
        while (!queue.isEmpty() && visited.size() <= MAX_PIPES) {
            BlockPos current = queue.poll();
            BlockState state = level.getBlockState(current);
            if (state.getBlock() instanceof WaterTankBlock) {
                return WaterTankBlockEntity.group(level, current).boiling(level);
            }
            if (!(state.getBlock() instanceof WaterPipeBlock) && !(state.getBlock() instanceof PipeClampBlock) && !(state.getBlock() instanceof SteamGrateBlock)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (visited.add(next.immutable())) {
                    queue.add(next);
                }
            }
        }
        return false;
    }

    private static int jetLength(Level level, BlockPos pos, Direction facing, int max) {
        for (int i = 1; i <= max; i++) {
            BlockPos at = pos.relative(facing, i);
            if (level.getBlockState(at).isCollisionShapeFullBlock(level, at)) {
                return i - 1;
            }
        }
        return max;
    }

    private static void jet(ServerLevel level, BlockPos pos, Direction facing, int reach) {
        Vec3 start = Vec3.atCenterOf(pos);
        Vec3 step = Vec3.atLowerCornerOf(facing.getNormal());
        for (int i = 1; i <= reach; i++) {
            Vec3 at = start.add(step.scale(i));
            level.sendParticles(i < reach / 2 ? ParticleTypes.CLOUD : ParticleTypes.WHITE_SMOKE, at.x, at.y, at.z, 2, 0.15D + i * 0.03D, 0.15D + i * 0.03D, 0.15D + i * 0.03D, 0.02D);
        }
    }

    private static boolean isRaider(LivingEntity entity) {
        return entity instanceof net.minecraft.world.entity.raid.Raider || entity instanceof Raider || entity instanceof Cinderraider;
    }

    private static void scald(ServerLevel level, BlockPos pos, Direction facing, int reach) {
        if (reach <= 0) {
            return;
        }
        AABB area = new AABB(Vec3.atLowerCornerOf(pos.relative(facing)), Vec3.atLowerCornerOf(pos.relative(facing, reach))).expandTowards(1.0D, 1.0D, 1.0D).inflate(0.2D);
        DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SCALD));
        Vec3 push = Vec3.atLowerCornerOf(facing.getNormal()).scale(PUSH);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (isRaider(entity)) {
                continue;
            }
            if (entity.hurt(source, DAMAGE)) {
                entity.push(push.x, push.y + (facing.getAxis() == Direction.Axis.Y ? 0.0D : 0.15D), push.z);
                entity.hurtMarked = true;
            }
        }
    }
}
