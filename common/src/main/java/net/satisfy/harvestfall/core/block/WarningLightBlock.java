package net.satisfy.harvestfall.core.block;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.redstone.AmbushAlarm;
import net.satisfy.harvestfall.core.redstone.TransformerField;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import net.satisfy.harvestfall.core.block.entity.WarningLightBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class WarningLightBlock extends DirectionalBlock implements EntityBlock {
    public static final MapCodec<WarningLightBlock> CODEC = simpleCodec(WarningLightBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty FLASH = BooleanProperty.create("flash");
    public static final EnumProperty<WarningLightMode> MODE = EnumProperty.create("mode", WarningLightMode.class);
    private static final int LINGER_TICKS = 60;
    private static final int FLASH_INTERVAL = 10;
    private static final int ALARM_FLASH_INTERVAL = 4;
    private static final int ALARM_TICKS = 20;
    private static final float ALARM_PITCH = 1.0F;
    private static final float ALARM_PITCH_SPREAD = 0.08F;
    private static final float ALARM_VOLUME = 0.3F;
    private static final float ALARM_VOLUME_SPREAD = 0.08F;
    private static final double ALARM_RANGE = 16.0D;
    private static final int MAX_ALARMS_IN_RANGE = 2;
    private static final Map<Level, Map<BlockPos, Long>> PLAYING_ALARMS = new WeakHashMap<>();
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        SHAPES.put(Direction.UP, Shapes.or(Block.box(3.0D, 0.0D, 3.0D, 13.0D, 2.0D, 13.0D), Block.box(4.0D, 2.0D, 4.0D, 12.0D, 12.0D, 12.0D)));
        SHAPES.put(Direction.DOWN, Shapes.or(Block.box(3.0D, 14.0D, 3.0D, 13.0D, 16.0D, 13.0D), Block.box(4.0D, 4.0D, 4.0D, 12.0D, 14.0D, 12.0D)));
        SHAPES.put(Direction.NORTH, Shapes.or(Block.box(3.0D, 3.0D, 14.0D, 13.0D, 13.0D, 16.0D), Block.box(4.0D, 4.0D, 4.0D, 12.0D, 12.0D, 14.0D)));
        SHAPES.put(Direction.SOUTH, Shapes.or(Block.box(3.0D, 3.0D, 0.0D, 13.0D, 13.0D, 2.0D), Block.box(4.0D, 4.0D, 2.0D, 12.0D, 12.0D, 12.0D)));
        SHAPES.put(Direction.WEST, Shapes.or(Block.box(14.0D, 3.0D, 3.0D, 16.0D, 13.0D, 13.0D), Block.box(4.0D, 4.0D, 4.0D, 14.0D, 12.0D, 12.0D)));
        SHAPES.put(Direction.EAST, Shapes.or(Block.box(0.0D, 3.0D, 3.0D, 2.0D, 13.0D, 13.0D), Block.box(2.0D, 4.0D, 4.0D, 12.0D, 12.0D, 12.0D)));
    }

    public WarningLightBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(POWERED, false).setValue(LIT, false).setValue(FLASH, false).setValue(MODE, WarningLightMode.ALWAYS));
    }

    @Override
    protected @NotNull MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, LIT, FLASH, MODE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getClickedFace();
        BlockState state = this.defaultBlockState().setValue(FACING, facing);
        if (!state.canSurvive(context.getLevel(), context.getClickedPos())) {
            return null;
        }
        return state.setValue(POWERED, isArmed(context.getLevel(), context.getClickedPos()));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (placer != null && level.getBlockEntity(pos) instanceof WarningLightBlockEntity light) {
            light.setOwner(placer.getUUID());
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(POWERED) && !oldState.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        WarningLightMode mode = state.getValue(MODE).next();
        level.setBlock(pos, state.setValue(MODE, mode), Block.UPDATE_CLIENTS);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5F, 1.4F);
        if (player instanceof ServerPlayer serverPlayer) {
            BlockNotice.send(serverPlayer, pos, Component.translatable("notice.harvestfall.warning_light.mode", Component.translatable("hud.harvestfall.warning_light.mode." + mode.getSerializedName())));
        }
        if (state.getValue(POWERED)) {
            level.scheduleTick(pos, this, 1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos support = pos.relative(facing.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, facing);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        boolean armed = isArmed(level, pos);
        if (armed == state.getValue(POWERED)) {
            return;
        }
        if (armed) {
            level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, 1);
        } else {
            level.scheduleTick(pos, this, 4);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof WarningLightBlockEntity light)) {
            return;
        }
        boolean armed = isArmed(level, pos);
        boolean transformerAlarm = TransformerField.isAlarmNear(level, pos);
        int interval = transformerAlarm ? ALARM_FLASH_INTERVAL : FLASH_INTERVAL;
        boolean alarm = armed && (transformerAlarm || AmbushAlarm.isActive(level, pos) || detects(level, pos, state.getValue(MODE), light));
        if (alarm) {
            light.setLinger(LINGER_TICKS);
        } else if (armed) {
            alarm = light.countDownLinger(interval);
        }
        if (!alarm) {
            light.setLinger(0);
            BlockState off = state.setValue(POWERED, armed).setValue(LIT, false).setValue(FLASH, false);
            if (off != state) {
                level.setBlock(pos, off, Block.UPDATE_CLIENTS);
                if (state.getValue(LIT)) {
                    stopAlarm(level, pos);
                    level.updateNeighbourForOutputSignal(pos, this);
                }
            }
            if (armed) {
                level.scheduleTick(pos, this, FLASH_INTERVAL);
            }
            return;
        }
        boolean starting = !state.getValue(LIT);
        boolean flash = starting || PlatformHelper.reduceFlashingLights() || !state.getValue(FLASH);
        level.setBlock(pos, state.setValue(POWERED, true).setValue(LIT, true).setValue(FLASH, flash), Block.UPDATE_CLIENTS);
        if (starting) {
            light.resetFlashes();
            playAlarm(level, pos);
            level.updateNeighbourForOutputSignal(pos, this);
        } else if (light.nextFlash(ALARM_TICKS / interval)) {
            playAlarm(level, pos);
        }
        level.scheduleTick(pos, this, interval);
    }

    private static boolean detects(ServerLevel level, BlockPos pos, WarningLightMode mode, WarningLightBlockEntity light) {
        if (mode == WarningLightMode.ALWAYS) {
            return true;
        }
        AABB area = new AABB(pos).inflate(PlatformHelper.getWarningLightRange());
        UUID owner = light.getOwner();
        return !level.getEntitiesOfClass(LivingEntity.class, area, entity -> mode.matches(entity, owner)).isEmpty();
    }

    private static boolean isArmed(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos) || TransformerField.isAlarmNear(level, pos) || AmbushAlarm.isActive(level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(LIT) && !newState.is(this)) {
            stopAlarm(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static void stopAlarm(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Map<BlockPos, Long> playing = PLAYING_ALARMS.get(level);
        if (playing != null) {
            playing.remove(pos);
        }
        ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(SoundEventRegistry.WARNING_LIGHT_ALARM.getId(), SoundSource.BLOCKS);
        for (ServerPlayer player : serverLevel.players()) {
            if (player.blockPosition().closerThan(pos, 24.0D)) {
                player.connection.send(packet);
            }
        }
    }

    private static void playAlarm(Level level, BlockPos pos) {
        Map<BlockPos, Long> playing = PLAYING_ALARMS.computeIfAbsent(level, key -> new HashMap<>());
        long now = level.getGameTime();
        playing.values().removeIf(start -> now - start >= ALARM_TICKS);
        playing.remove(pos);
        long nearby = playing.keySet().stream().filter(other -> other.closerThan(pos, ALARM_RANGE)).count();
        if (nearby >= MAX_ALARMS_IN_RANGE) {
            return;
        }
        playing.put(pos.immutable(), now);
        level.playSound(null, pos, SoundEventRegistry.WARNING_LIGHT_ALARM.get(), SoundSource.BLOCKS,
                ALARM_VOLUME + (level.random.nextFloat() * 2.0F - 1.0F) * ALARM_VOLUME_SPREAD,
                ALARM_PITCH + level.random.nextFloat() * ALARM_PITCH_SPREAD);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WarningLightBlockEntity(pos, state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
