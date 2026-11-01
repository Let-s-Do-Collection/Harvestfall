package net.satisfy.harvestfall.core.redstone;

import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.satisfy.harvestfall.core.block.CandelabraBlock;
import net.satisfy.harvestfall.core.block.CandlelitLanternBlock;
import net.satisfy.harvestfall.core.block.WaterPipeBlock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public final class AlarmSequence {
    private static final int RANGE = 16;
    private static final int DEPTH = 32;
    private static final int HEIGHT = 6;
    private static final int WAVES = 3;
    private static final int FIRST_WAVE = 12;
    private static final int WAVE_GAP = 12;
    private static final int STEAM_TIME = FIRST_WAVE + WAVE_GAP * (WAVES - 1) + 40;
    private static final List<Run> RUNS = new ArrayList<>();

    private AlarmSequence() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(AlarmSequence::tick);
    }

    public static void clear() {
        RUNS.clear();
    }

    public static void start(ServerLevel level, BlockPos button) {
        RUNS.removeIf(run -> run.level == level && run.button.equals(button));
        List<BlockPos> lights = new ArrayList<>();
        for (BlockPos pos : area(button)) {
            BlockState state = level.getBlockState(pos);
            if (isLight(state) && state.getValue(BlockStateProperties.LIT)) {
                lights.add(pos.immutable());
            }
        }
        lights.sort(Comparator.comparingDouble(pos -> pos.distSqr(button)));
        List<List<BlockPos>> waves = new ArrayList<>();
        for (int i = 0; i < WAVES; i++) {
            waves.add(new ArrayList<>());
        }
        for (int i = 0; i < lights.size(); i++) {
            waves.get(i * WAVES / lights.size()).add(lights.get(i));
        }
        RUNS.add(new Run(level, button.immutable(), waves, level.getGameTime()));
        level.playSound(null, button, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1.2F, 0.8F);
        level.playSound(null, button, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.9F);
    }

    public static void stop(ServerLevel level, BlockPos button) {
        RUNS.removeIf(run -> run.level == level && run.button.equals(button));
        restore(level, area(button));
    }

    public static void stopAbove(ServerLevel level, BlockPos button) {
        restore(level, areaAbove(button));
    }

    private static void restore(ServerLevel level, Iterable<BlockPos> area) {
        for (BlockPos pos : area) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof WaterPipeBlock && state.getValue(WaterPipeBlock.STEAMING)) {
                level.setBlock(pos, state.setValue(WaterPipeBlock.STEAMING, false), Block.UPDATE_CLIENTS);
            } else if (isLight(state) && !state.getValue(BlockStateProperties.LIT)) {
                level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL);
            }
        }
    }

    private static void tick(ServerLevel level) {
        Iterator<Run> iterator = RUNS.iterator();
        while (iterator.hasNext()) {
            Run run = iterator.next();
            if (run.level != level) {
                continue;
            }
            long elapsed = level.getGameTime() - run.start;
            while (run.wave < WAVES && elapsed >= FIRST_WAVE + (long) run.wave * WAVE_GAP) {
                extinguish(level, run.waves.get(run.wave));
                run.wave++;
            }
            if (elapsed >= STEAM_TIME) {
                startSteam(level, run.button);
                iterator.remove();
            }
        }
    }

    private static void extinguish(ServerLevel level, List<BlockPos> lights) {
        for (BlockPos pos : lights) {
            BlockState state = level.getBlockState(pos);
            if (!isLight(state) || !state.getValue(BlockStateProperties.LIT)) {
                continue;
            }
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.5F, 0.8F + level.random.nextFloat() * 0.2F);
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 4, 0.1D, 0.1D, 0.1D, 0.01D);
        }
    }

    private static void startSteam(ServerLevel level, BlockPos button) {
        for (BlockPos pos : area(button)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof WaterPipeBlock && !state.getValue(WaterPipeBlock.STEAMING)) {
                level.setBlock(pos, state.setValue(WaterPipeBlock.STEAMING, true), Block.UPDATE_CLIENTS);
            }
        }
        level.playSound(null, button.below(DEPTH / 2), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 3.0F, 0.5F);
        level.playSound(null, button, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 2.0F, 0.6F);
    }

    private static boolean isLight(BlockState state) {
        Block block = state.getBlock();
        return (block instanceof CandlelitLanternBlock || block instanceof CandelabraBlock || block instanceof AbstractCandleBlock) && state.hasProperty(BlockStateProperties.LIT);
    }

    private static Iterable<BlockPos> area(BlockPos center) {
        return BlockPos.betweenClosed(center.offset(-RANGE, -DEPTH, -RANGE), center.offset(RANGE, HEIGHT, RANGE));
    }

    public static Iterable<BlockPos> areaAbove(BlockPos center) {
        return BlockPos.betweenClosed(center.offset(-RANGE, -HEIGHT, -RANGE), center.offset(RANGE, DEPTH, RANGE));
    }

    private static final class Run {
        private final Level level;
        private final BlockPos button;
        private final List<List<BlockPos>> waves;
        private final long start;
        private int wave;

        private Run(Level level, BlockPos button, List<List<BlockPos>> waves, long start) {
            this.level = level;
            this.button = button;
            this.waves = waves;
            this.start = start;
        }
    }
}
