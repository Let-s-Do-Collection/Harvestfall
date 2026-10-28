package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.satisfy.harvestfall.core.block.PipeClampBlock;
import net.satisfy.harvestfall.core.block.WaterPipeBlock;
import net.satisfy.harvestfall.core.block.WaterPumpBlock;
import net.satisfy.harvestfall.core.block.WaterTankBlock;
import net.satisfy.harvestfall.core.block.WaterTroughBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WaterPumpBlockEntity extends BlockEntity {
    public static final int CRANK_TICKS = 20;
    public static final int MAX_NETWORK = 256;
    public static final int FLOW_TICKS = 120;

    private final List<Outlet> flowing = new ArrayList<>();
    private final List<Outlet> dripping = new ArrayList<>();
    private final List<BlockPos> puddles = new ArrayList<>();
    private int flowTicks;
    private int crankTicks;
    private float angle;
    private float recoil;
    private float previousRecoil;
    private float recoilVelocity;
    private float previousAngle;

    public WaterPumpBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WATER_PUMP.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WaterPumpBlockEntity pump) {
        pump.previousAngle = pump.angle;
        pump.previousRecoil = pump.recoil;
        pump.recoilVelocity = (pump.recoilVelocity - pump.recoil * 0.35F) * 0.7F;
        pump.recoil += pump.recoilVelocity;
        if (level instanceof ServerLevel serverLevel && pump.flowTicks > 0) {
            pump.flowTicks--;
            pump.spray(serverLevel);
        } else if (level instanceof ServerLevel serverLevel && pump.crankTicks <= 0) {
            pump.drip(serverLevel);
        }
        if (pump.crankTicks <= 0) {
            return;
        }
        float progress = 1.0F - (pump.crankTicks - 1) / (float) CRANK_TICKS;
        pump.angle = 360.0F * (progress - (float) Math.sin(progress * Math.PI * 2.0) / (float) (Math.PI * 2.0));
        pump.crankTicks--;
        if (pump.crankTicks == 0) {
            pump.angle = 0.0F;
            pump.previousAngle = 0.0F;
            pump.recoilVelocity = -1.0F;
            if (!level.isClientSide) {
                pump.pump();
            }
        }
    }

    public boolean isCranking() {
        return crankTicks > 0;
    }

    public float getAngle(float partialTick) {
        return previousAngle + (angle - previousAngle) * partialTick;
    }

    public float getRecoil(float partialTick) {
        return previousRecoil + (recoil - previousRecoil) * partialTick;
    }

    public void crank() {
        if (level == null) {
            return;
        }
        crankTicks = CRANK_TICKS;
        level.playSound(null, worldPosition, SoundEventRegistry.WATER_PUMP_CRANK.get(), SoundSource.BLOCKS, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private void pump() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Network network = scan(serverLevel, worldPosition, getBlockState());
        if (network.inlets().isEmpty()) {
            return;
        }
        List<Outlet> sprayed = new ArrayList<>();
        for (Outlet outlet : network.outlets()) {
            BlockPos target = outlet.target();
            double x = target.getX() + 0.5 - outlet.direction().getStepX() * 0.4;
            double y = target.getY() + 0.5 - outlet.direction().getStepY() * 0.4;
            double z = target.getZ() + 0.5 - outlet.direction().getStepZ() * 0.4;
            if (serverLevel.dimensionType().ultraWarm()) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 8, 0.15, 0.15, 0.15, 0.02);
                serverLevel.playSound(null, target, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F);
                continue;
            }
            BlockState state = serverLevel.getBlockState(target);
            if (WaterTankBlock.isTank(state)) {
                WaterTankBlockEntity.group(serverLevel, target).fill(WaterTankBlockEntity.BUCKET);
                serverLevel.playSound(null, target, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.5F, 0.8F);
                continue;
            }
            if (state.getBlock() instanceof WaterTroughBlock) {
                WaterTroughBlockEntity.group(serverLevel, target).add(WaterTroughBlockEntity.BUCKET);
                serverLevel.playSound(null, target, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.5F, 0.8F);
            }
            if (state.is(Blocks.CAULDRON)) {
                serverLevel.setBlockAndUpdate(target, Blocks.WATER_CAULDRON.defaultBlockState());
            } else if (state.is(Blocks.WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL) < 3) {
                serverLevel.setBlockAndUpdate(target, state.cycle(LayeredCauldronBlock.LEVEL));
            } else if (!(state.getBlock() instanceof WaterTroughBlock) && state.canBeReplaced(Fluids.WATER) && !state.getFluidState().isSourceOfType(Fluids.WATER)) {
                serverLevel.setBlockAndUpdate(target, Blocks.WATER.defaultBlockState());
                puddles.add(target.immutable());
            }
            serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 20, 0.15, 0.15, 0.15, 0.1);
            serverLevel.playSound(null, target, SoundEventRegistry.WATER_PIPE_SPRAY.get(), SoundSource.BLOCKS, 0.8F, 0.9F + serverLevel.random.nextFloat() * 0.2F);
            sprayed.add(outlet);
        }
        if (!sprayed.isEmpty()) {
            flowing.clear();
            flowing.addAll(sprayed);
            flowTicks = FLOW_TICKS;
        }
    }

    private void drip(ServerLevel serverLevel) {
        long time = serverLevel.getGameTime() + worldPosition.asLong();
        if (time % 40 == 0) {
            dripping.clear();
            Network network = scan(serverLevel, worldPosition, getBlockState());
            if (!network.inlets().isEmpty() && !serverLevel.dimensionType().ultraWarm()) {
                for (Outlet outlet : network.outlets()) {
                    if (!WaterTankBlock.isTank(serverLevel.getBlockState(outlet.target()))) {
                        dripping.add(outlet);
                    }
                }
            }
        }
        if (time % 8 != 0) {
            return;
        }
        for (Outlet outlet : dripping) {
            Direction direction = outlet.direction();
            double x = outlet.target().getX() + 0.5 - direction.getStepX() * 0.45;
            double y = outlet.target().getY() + 0.5 - direction.getStepY() * 0.45;
            double z = outlet.target().getZ() + 0.5 - direction.getStepZ() * 0.45;
            serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 3, 0.08, 0.08, 0.08, 0.05);
            if (serverLevel.random.nextFloat() < 0.4F) {
                serverLevel.sendParticles(ParticleTypes.FALLING_WATER, x, y - 0.05, z, 1, 0.05, 0.02, 0.05, 0.0);
            }
        }
    }

    private void spray(ServerLevel serverLevel) {
        float strength = Math.min(1.0F, flowTicks / (FLOW_TICKS * 0.4F));
        for (Outlet outlet : flowing) {
            Direction direction = outlet.direction();
            double cx = outlet.target().getX() + 0.5 - direction.getStepX();
            double cy = outlet.target().getY() + 0.5 - direction.getStepY();
            double cz = outlet.target().getZ() + 0.5 - direction.getStepZ();
            for (int i = 0; i < 4; i++) {
                double reach = 0.5 + serverLevel.random.nextFloat() * 0.1;
                double ox = direction.getStepX() == 0 ? (serverLevel.random.nextFloat() - 0.5) * 0.15 : direction.getStepX() * reach;
                double oy = direction.getStepY() == 0 ? (serverLevel.random.nextFloat() - 0.5) * 0.15 : direction.getStepY() * reach;
                double oz = direction.getStepZ() == 0 ? (serverLevel.random.nextFloat() - 0.5) * 0.15 : direction.getStepZ() * reach;
                double speed = (0.35 + serverLevel.random.nextFloat() * 0.1) * strength;
                double vx = direction.getStepX() * speed + (serverLevel.random.nextFloat() - 0.5) * 0.02;
                double vy = direction.getStepY() * speed + (serverLevel.random.nextFloat() - 0.5) * 0.02;
                double vz = direction.getStepZ() * speed + (serverLevel.random.nextFloat() - 0.5) * 0.02;
                serverLevel.sendParticles(ParticleTypeRegistry.WATER_SPRAY.get(), cx + ox, cy + oy, cz + oz, 0, vx, vy, vz, 1.0);
            }
        }
        if (flowTicks == 0) {
            flowing.clear();
            for (BlockPos puddle : puddles) {
                if (serverLevel.getFluidState(puddle).isSourceOfType(Fluids.WATER) && serverLevel.getBlockState(puddle).is(Blocks.WATER)) {
                    serverLevel.setBlockAndUpdate(puddle, Blocks.AIR.defaultBlockState());
                }
            }
            puddles.clear();
        }
    }

    public static Network scan(BlockGetter level, BlockPos pumpPos, BlockState pumpState) {
        List<BlockPos> pipes = new ArrayList<>();
        List<BlockPos> inlets = new ArrayList<>();
        List<Outlet> outlets = new ArrayList<>();
        if (!(pumpState.getBlock() instanceof WaterPumpBlock pumpBlock)) {
            return new Network(pipes, inlets, outlets);
        }
        Direction.Axis axis = pumpBlock.pipeAxis(pumpState);
        Set<BlockPos> visited = new HashSet<>();
        visited.add(pumpPos);
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (Direction side : Direction.values()) {
            if (side.getAxis() == axis) {
                BlockPos start = pumpPos.relative(side);
                if (isPipe(level.getBlockState(start)) && visited.add(start)) {
                    queue.add(start);
                }
            }
        }
        while (!queue.isEmpty() && pipes.size() < MAX_NETWORK) {
            BlockPos current = queue.poll();
            BlockState state = level.getBlockState(current);
            pipes.add(current);
            List<Direction> exits = new ArrayList<>();
            if (state.getBlock() instanceof WaterPipeBlock) {
                for (Direction direction : Direction.values()) {
                    if (WaterPipeBlock.connected(state, direction)) {
                        if (WaterTankBlock.isTank(level.getBlockState(current.relative(direction)))) {
                            outlets.add(new Outlet(current.relative(direction), direction));
                        } else {
                            exits.add(direction);
                        }
                    }
                }
                if (state.getValue(BlockStateProperties.WATERLOGGED)) {
                    inlets.add(current);
                } else if (exits.size() == 1 && countConnections(state) == 1) {
                    Direction open = exits.getFirst().getOpposite();
                    outlets.add(new Outlet(current.relative(open), open));
                }
            } else if (state.getBlock() instanceof PipeClampBlock clamp) {
                Direction.Axis clampAxis = clamp.pipeAxis(state);
                exits.add(Direction.fromAxisAndDirection(clampAxis, Direction.AxisDirection.POSITIVE));
                exits.add(Direction.fromAxisAndDirection(clampAxis, Direction.AxisDirection.NEGATIVE));
            }
            for (Direction direction : exits) {
                BlockPos next = current.relative(direction);
                if (isPipe(level.getBlockState(next)) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return new Network(pipes, inlets, outlets);
    }

    private static int countConnections(BlockState state) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (WaterPipeBlock.connected(state, direction)) {
                count++;
            }
        }
        return count;
    }

    private static boolean isPipe(BlockState state) {
        return state.getBlock() instanceof WaterPipeBlock || state.getBlock() instanceof PipeClampBlock clamp && clamp.pipeAxis(state) != null;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        crankTicks = tag.getInt("CrankTicks");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("CrankTicks", crankTicks);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public record Outlet(BlockPos target, Direction direction) {
    }

    public record Network(List<BlockPos> pipes, List<BlockPos> inlets, List<Outlet> outlets) {
    }
}
