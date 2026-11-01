package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.satisfy.harvestfall.core.block.IronwardenSpawnBlock;
import net.satisfy.harvestfall.core.block.WarningLightBlock;
import net.satisfy.harvestfall.core.redstone.AmbushAlarm;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.world.structure.MineStructure;

import java.util.ArrayList;
import java.util.List;

public class AmbushTriggerBlockEntity extends BlockEntity {
    private static final int ROOM_RANGE = 14;
    private static final int ROOM_DOWN = 2;
    private static final int ROOM_UP = 6;
    private static final int MIN_WARDENS = 2;
    private static final int MAX_WARDENS = 4;
    private static final long COOLDOWN = 12000L;
    private static final int ALARM_TICKS = 20 * 60;
    private long lastFired;

    public AmbushTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.AMBUSH_TRIGGER.get(), pos, state);
    }

    private boolean fire(long time) {
        if (lastFired != 0L && time - lastFired < COOLDOWN) {
            return false;
        }
        lastFired = time;
        setChanged();
        return true;
    }

    public static void spring(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof AmbushTriggerBlockEntity trigger) || !trigger.fire(level.getGameTime())) {
            return;
        }
        List<BlockPos> spawns = new ArrayList<>();
        List<BlockPos> lights = new ArrayList<>();
        BoundingBox room = room(level, pos);
        for (BlockPos at : BlockPos.betweenClosed(room.minX(), room.minY(), room.minZ(), room.maxX(), room.maxY(), room.maxZ())) {
            BlockState state = level.getBlockState(at);
            if (level.getBlockEntity(at) instanceof AmbushTriggerBlockEntity neighbour) {
                neighbour.fire(level.getGameTime());
            } else if (state.getBlock() instanceof IronwardenSpawnBlock && level.getBlockEntity(at) instanceof IronwardenSpawnBlockEntity) {
                spawns.add(at.immutable());
            } else if (state.getBlock() instanceof WarningLightBlock) {
                lights.add(at.immutable());
            }
        }
        AmbushAlarm.start(level, room, level.getGameTime() + ALARM_TICKS);
        for (BlockPos light : lights) {
            level.scheduleTick(light, level.getBlockState(light).getBlock(), 1);
        }
        Util.shuffle(spawns, level.random);
        int count = MIN_WARDENS + level.random.nextInt(MAX_WARDENS - MIN_WARDENS + 1);
        for (BlockPos spawn : spawns) {
            if (count <= 0) {
                break;
            }
            if (level.getBlockEntity(spawn) instanceof IronwardenSpawnBlockEntity point && point.claim(level.getGameTime(), COOLDOWN)) {
                spawnIronwarden(level, spawn);
                count--;
            }
        }
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.6F);
    }

    private static BoundingBox room(ServerLevel level, BlockPos pos) {
        StructureStart start = level.structureManager().getStructureWithPieceAt(pos, structure -> structure instanceof MineStructure);
        if (start.isValid()) {
            for (StructurePiece piece : start.getPieces()) {
                if (piece.getBoundingBox().isInside(pos)) {
                    return piece.getBoundingBox();
                }
            }
        }
        return new BoundingBox(pos.getX() - ROOM_RANGE, pos.getY() - ROOM_DOWN, pos.getZ() - ROOM_RANGE, pos.getX() + ROOM_RANGE, pos.getY() + ROOM_UP, pos.getZ() + ROOM_RANGE);
    }

    private static void spawnIronwarden(ServerLevel level, BlockPos pos) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        Mob mob = EntityTypeRegistry.IRONWARDEN.get().create(level);
        if (mob == null) {
            return;
        }
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        mob.setPersistenceRequired();
        level.addFreshEntityWithPassengers(mob);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 12, 0.3D, 0.6D, 0.3D, 0.02D);
        level.playSound(null, pos, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("LastFired", lastFired);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastFired = tag.getLong("LastFired");
    }
}
