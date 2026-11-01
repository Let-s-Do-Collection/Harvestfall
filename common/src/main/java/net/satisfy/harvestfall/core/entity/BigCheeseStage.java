package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock.Tile;
import net.satisfy.harvestfall.core.block.SteamGrateBlock;
import net.satisfy.harvestfall.core.block.WaterPipeBlock;
import net.satisfy.harvestfall.core.block.entity.DiscoBallBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RaidDeckBlockEntity;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class BigCheeseStage {
    private static final int FLOOR_RADIUS = 9;
    private static final int FLOOR_DEPTH = 4;
    private static final int SPOTLIGHT_RADIUS = 16;
    private static final int SPOTLIGHT_BELOW = 4;
    private static final int SPOTLIGHT_ABOVE = 12;
    private static final int LEAKS_PER_TICK = 2;
    private static final int HISS_CHANCE = 30;
    private static final double STEAM_HEIGHT = 3.0D;
    private static final int PODIUM_RADIUS = 2;

    private final BigCheese boss;
    private final List<BlockPos> floor = new ArrayList<>();
    private final List<BlockPos> spotlights = new ArrayList<>();
    private final List<BlockPos> vents = new ArrayList<>();
    private final List<BlockPos> pipes = new ArrayList<>();
    private final List<BlockPos> discoBalls = new ArrayList<>();

    BigCheeseStage(BigCheese boss) {
        this.boss = boss;
    }

    List<BlockPos> floor() {
        return this.floor;
    }

    List<BlockPos> spotlights() {
        return this.spotlights;
    }

    void collectFloor() {
        this.floor.clear();
        Level level = this.boss.level();
        List<BlockPos> layer = new ArrayList<>();
        for (int depth = 1; depth <= FLOOR_DEPTH; depth++) {
            BlockPos center = this.boss.blockPosition().below(depth);
            layer.clear();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-FLOOR_RADIUS, 0, -FLOOR_RADIUS), center.offset(FLOOR_RADIUS, 0, FLOOR_RADIUS))) {
                if (!pos.equals(center) && level.getBlockState(pos).is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
                    layer.add(pos.immutable());
                }
            }
            if (layer.size() > this.floor.size()) {
                this.floor.clear();
                this.floor.addAll(layer);
            }
        }
    }

    void collectSpotlights() {
        this.spotlights.clear();
        this.vents.clear();
        this.pipes.clear();
        this.discoBalls.clear();
        Level level = this.boss.level();
        BlockPos center = this.boss.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SPOTLIGHT_RADIUS, -SPOTLIGHT_BELOW, -SPOTLIGHT_RADIUS), center.offset(SPOTLIGHT_RADIUS, SPOTLIGHT_ABOVE, SPOTLIGHT_RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ObjectRegistry.SPOTLIGHT.get())) {
                this.spotlights.add(pos.immutable());
            } else if (state.is(ObjectRegistry.STEAM_GRATE.get()) || state.is(ObjectRegistry.PIPE.get()) && openEnd(pos, state) != null) {
                this.vents.add(pos.immutable());
            }
            if (state.is(ObjectRegistry.PIPE.get())) {
                this.pipes.add(pos.immutable());
            }
            if (state.is(ObjectRegistry.DISCO_BALL.get())) {
                this.discoBalls.add(pos.immutable());
            }
        }
    }

    void aim(BlockPos pos, @Nullable BlockPos target) {
        if (this.boss.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
            spotlight.setTarget(target);
        }
    }

    void aimAll(@Nullable BlockPos target) {
        for (BlockPos pos : this.spotlights) {
            aim(pos, target);
        }
    }

    void releaseSpotlights() {
        for (BlockPos pos : this.spotlights) {
            aim(pos, null);
            if (this.boss.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
                spotlight.setCue(SpotlightBlockEntity.Cue.NONE);
            }
        }
        mood(DiscoBallBlockEntity.Mood.PARTY);
    }

    void cue(SpotlightBlockEntity.Cue cue) {
        for (BlockPos pos : this.spotlights) {
            if (this.boss.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
                spotlight.setCue(cue);
            }
        }
        mood(switch (cue) {
            case ALERT, STROBE -> DiscoBallBlockEntity.Mood.ALERT;
            case STAR -> DiscoBallBlockEntity.Mood.STAR;
            default -> DiscoBallBlockEntity.Mood.PARTY;
        });
    }

    void mood(DiscoBallBlockEntity.Mood mood) {
        for (BlockPos pos : this.discoBalls) {
            if (this.boss.level().getBlockEntity(pos) instanceof DiscoBallBlockEntity disco) {
                disco.setMood(mood);
            }
        }
    }

    void finale(BlockPos center) {
        for (BlockPos pos : this.spotlights) {
            if (this.boss.level().getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight) {
                spotlight.setCue(SpotlightBlockEntity.Cue.NONE);
                spotlight.setTarget(center);
            }
        }
    }

    private @Nullable Direction openEnd(BlockPos pos, BlockState state) {
        Direction connection = null;
        for (Direction direction : Direction.values()) {
            if (WaterPipeBlock.connected(state, direction)) {
                if (connection != null) {
                    return null;
                }
                connection = direction;
            }
        }
        if (connection == null) {
            return null;
        }
        Direction open = connection.getOpposite();
        return this.boss.level().getBlockState(pos.relative(open)).isAir() ? open : null;
    }

    void leak(ServerLevel level) {
        if (this.pipes.isEmpty() || level.getNearestPlayer(this.boss, BigCheese.LOOK_RANGE) == null) {
            return;
        }
        RandomSource random = this.boss.getRandom();
        for (int i = 0; i < LEAKS_PER_TICK; i++) {
            BlockPos pipe = this.pipes.get(random.nextInt(this.pipes.size()));
            Direction side = Direction.getRandom(random);
            if (!level.getBlockState(pipe.relative(side)).isAir()) {
                continue;
            }
            Vec3 at = Vec3.atCenterOf(pipe).add(side.getStepX() * 0.3D, side.getStepY() * 0.3D, side.getStepZ() * 0.3D);
            level.sendParticles(FoundationParticles.SOUP_STEAM.get(), at.x, at.y - 0.25D, at.z, 0, side.getStepX() + (random.nextDouble() - 0.5D) * 0.4D, 0.0D, side.getStepZ() + (random.nextDouble() - 0.5D) * 0.4D, 0.4D);
        }
        if (random.nextInt(HISS_CHANCE) == 0) {
            BlockPos pipe = this.pipes.get(random.nextInt(this.pipes.size()));
            level.playSound(null, pipe, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.15F, 1.6F + random.nextFloat() * 0.3F);
        }
    }

    void vents(ServerLevel level, boolean blast) {
        RandomSource random = this.boss.getRandom();
        for (BlockPos pos : this.vents) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ObjectRegistry.STEAM_GRATE.get())) {
                if (blast) {
                    SteamGrateBlock.blast(level, pos, state);
                } else {
                    SteamGrateBlock.hiss(level, pos, state);
                }
                continue;
            }
            Direction open = state.is(ObjectRegistry.PIPE.get()) ? openEnd(pos, state) : null;
            if (open == null) {
                continue;
            }
            Vec3 nozzle = Vec3.atCenterOf(pos).add(open.getStepX() * 0.55D, open.getStepY() * 0.55D, open.getStepZ() * 0.55D);
            if (blast) {
                puff(level, nozzle, open, ParticleTypes.CLOUD, 24, 0.35D);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.2F, 0.6F + random.nextFloat() * 0.2F);
            } else {
                puff(level, nozzle, open, ParticleTypes.WHITE_SMOKE, 6, 0.08D);
            }
        }
    }

    private void puff(ServerLevel level, Vec3 nozzle, Direction direction, ParticleOptions particle, int count, double speed) {
        RandomSource random = this.boss.getRandom();
        for (int i = 0; i < count; i++) {
            double vx = direction.getStepX() + (random.nextDouble() - 0.5D) * 0.25D;
            double vy = direction.getStepY() + (random.nextDouble() - 0.5D) * 0.25D;
            double vz = direction.getStepZ() + (random.nextDouble() - 0.5D) * 0.25D;
            level.sendParticles(particle, nozzle.x, nozzle.y, nozzle.z, 0, vx, vy, vz, speed * (0.6D + random.nextDouble() * 0.6D));
        }
    }

    @Nullable BlockPos tileBelow(Player player) {
        BlockPos feet = player.blockPosition();
        for (int depth = 0; depth <= STEAM_HEIGHT; depth++) {
            BlockPos pos = feet.below(depth);
            if (this.floor.contains(pos)) {
                return pos;
            }
        }
        return null;
    }

    void paintAll(ServerLevel level, Tile tile, boolean lit) {
        for (BlockPos pos : this.floor) {
            setTile(level, pos, tile, lit);
        }
    }

    void setTile(ServerLevel level, BlockPos pos, Tile tile, boolean lit) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ObjectRegistry.HOEDOWN_FLOOR.get())) {
            return;
        }
        BlockState next = state.setValue(HoedownFloorBlock.TILE, tile).setValue(HoedownFloorBlock.LIT, lit);
        if (next != state) {
            level.setBlock(pos, next, 2);
        }
    }

    List<BlockPos> corners() {
        List<BlockPos> corners = new ArrayList<>();
        if (this.floor.isEmpty()) {
            corners.add(this.boss.blockPosition().relative(this.boss.getDirection(), 3));
            return corners;
        }
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : this.floor) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minZ = Math.min(minZ, pos.getZ());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        corners.add(freeTileNear(minX, minZ));
        corners.add(freeTileNear(maxX, maxZ));
        corners.add(freeTileNear(maxX, minZ));
        corners.add(freeTileNear(minX, maxZ));
        return corners;
    }

    private BlockPos freeTileNear(int x, int z) {
        Level level = this.boss.level();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos tile : this.floor) {
            BlockPos above = tile.above();
            if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty() || !level.getBlockState(above.above()).getCollisionShape(level, above.above()).isEmpty()) {
                continue;
            }
            double distance = (tile.getX() - x) * (tile.getX() - x) + (tile.getZ() - z) * (tile.getZ() - z);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = above;
            }
        }
        return best != null ? best : new BlockPos(x, this.floor.get(0).getY() + 1, z);
    }

    void shatterFloor(ServerLevel level) {
        Map<BlockPos, BlockState> broken = new HashMap<>();
        if (!this.floor.isEmpty()) {
            BlockPos feet = this.boss.blockPosition();
            int bottom = this.floor.get(0).getY();
            for (BlockPos pos : BlockPos.betweenClosed(feet.getX() - PODIUM_RADIUS, bottom, feet.getZ() - PODIUM_RADIUS, feet.getX() + PODIUM_RADIUS, feet.getY() - 1, feet.getZ() + PODIUM_RADIUS)) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir()) {
                    broken.put(pos.immutable(), state);
                    level.destroyBlock(pos, false);
                }
            }
        }
        for (BlockPos pos : this.floor) {
            broken.putIfAbsent(pos, level.getBlockState(pos));
            level.destroyBlock(pos, false);
        }
        RaidDeckBlockEntity deck = RaidDeckBlockEntity.nearest(level, this.boss.blockPosition());
        if (deck != null) {
            deck.remember(this.boss.blockPosition(), this.boss.getYRot(), broken);
        }
        for (RavingPillager raving_pillager : level.getEntitiesOfClass(RavingPillager.class, this.boss.getBoundingBox().inflate(BigCheese.ARENA_RANGE))) {
            raving_pillager.kill();
        }
        this.floor.clear();
    }
}
