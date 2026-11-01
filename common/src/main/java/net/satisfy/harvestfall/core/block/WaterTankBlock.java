package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.satisfy.harvestfall.core.block.entity.WaterTankBlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WaterTankBlock extends BaseEntityBlock {
    public static final MapCodec<WaterTankBlock> CODEC = simpleCodec(WaterTankBlock::new);
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);
    public static final BooleanProperty NORTH_GLASS = BooleanProperty.create("north_glass");
    public static final BooleanProperty EAST_GLASS = BooleanProperty.create("east_glass");
    public static final BooleanProperty SOUTH_GLASS = BooleanProperty.create("south_glass");
    public static final BooleanProperty WEST_GLASS = BooleanProperty.create("west_glass");
    public static final BooleanProperty WINDOWED = BooleanProperty.create("windowed");

    public WaterTankBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TOP, true).setValue(BOTTOM, true).setValue(SHAPE, Shape.NONE)
                .setValue(NORTH_GLASS, false).setValue(EAST_GLASS, false).setValue(SOUTH_GLASS, false).setValue(WEST_GLASS, false).setValue(WINDOWED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TOP, BOTTOM, SHAPE, NORTH_GLASS, EAST_GLASS, SOUTH_GLASS, WEST_GLASS, WINDOWED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connect(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction.getAxis().isHorizontal() && isTank(neighborState) && hasGlass(state, direction)) {
            state = state.setValue(glass(direction), false);
            if (level instanceof Level world && !world.isClientSide) {
                popResource(world, pos, new ItemStack(Items.GLASS_PANE));
            }
            level.scheduleTick(pos, this, 1);
        }
        return connect(state, level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        refreshGroup(level, pos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !(placer instanceof Player player) || player.isSecondaryUseActive() || !isTank(level.getBlockState(pos.below()))) {
            return;
        }
        List<BlockPos> targets = new ArrayList<>();
        for (BlockPos below : layer(level, pos.below())) {
            BlockPos target = below.above();
            if (target.equals(pos)) {
                continue;
            }
            if (!level.getBlockState(target).canBeReplaced() || !level.isUnobstructed(defaultBlockState(), target, CollisionContext.empty()) || !level.mayInteract(player, target)) {
                return;
            }
            targets.add(target);
        }
        if (targets.isEmpty() || !player.getAbilities().instabuild && !takeTanks(player, stack, targets.size())) {
            return;
        }
        for (BlockPos target : targets) {
            level.setBlock(target, connect(defaultBlockState(), level, target), Block.UPDATE_ALL);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, target);
        }
    }

    private static List<BlockPos> layer(BlockGetter level, BlockPos start) {
        List<BlockPos> layer = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty() && layer.size() < WaterTankBlockEntity.MAX_GROUP) {
            BlockPos current = queue.poll();
            layer.add(current);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = current.relative(direction);
                if (isTank(level.getBlockState(next)) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return layer;
    }

    private boolean takeTanks(Player player, ItemStack placed, int count) {
        Inventory inventory = player.getInventory();
        int available = -1;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (item.is(asItem())) {
                available += item.getCount();
            }
        }
        if (available < count) {
            return false;
        }
        int left = count;
        for (int i = 0; i < inventory.getContainerSize() && left > 0; i++) {
            ItemStack item = inventory.getItem(i);
            if (item.is(asItem()) && item != placed) {
                int taken = Math.min(left, item.getCount());
                item.shrink(taken);
                left -= taken;
            }
        }
        placed.shrink(left);
        return true;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this) && !level.isClientSide) {
            refreshGroup(level, pos);
        }
    }

    public static void refreshGroup(Level level, BlockPos start) {
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, start);
        boolean windowed = group.tanks().stream().anyMatch(tank -> hasGlass(tank.getBlockState()));
        for (WaterTankBlockEntity tank : group.tanks()) {
            BlockState state = level.getBlockState(tank.getBlockPos());
            if (isTank(state) && state.getValue(WINDOWED) != windowed) {
                level.setBlock(tank.getBlockPos(), state.setValue(WINDOWED, windowed), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        group.distribute(group.amount());
    }

    public static boolean isWindowed(BlockState state) {
        return isTank(state) && state.getValue(WINDOWED);
    }

    public static BooleanProperty glass(Direction direction) {
        return switch (direction) {
            case EAST -> EAST_GLASS;
            case SOUTH -> SOUTH_GLASS;
            case WEST -> WEST_GLASS;
            default -> NORTH_GLASS;
        };
    }

    public static boolean hasGlass(BlockState state, Direction direction) {
        return isTank(state) && direction.getAxis().isHorizontal() && state.getValue(glass(direction));
    }

    public static boolean hasGlass(BlockState state) {
        return isTank(state) && (state.getValue(NORTH_GLASS) || state.getValue(EAST_GLASS) || state.getValue(SOUTH_GLASS) || state.getValue(WEST_GLASS));
    }

    public static boolean canAddGlass(BlockGetter level, BlockPos pos, BlockState state, Direction direction) {
        return direction.getAxis().isHorizontal() && !state.getValue(glass(direction)) && !isTank(level.getBlockState(pos.relative(direction)));
    }

    private static BlockState connect(BlockState state, BlockGetter level, BlockPos pos) {
        boolean north = isTank(level.getBlockState(pos.north()));
        boolean east = isTank(level.getBlockState(pos.east()));
        boolean south = isTank(level.getBlockState(pos.south()));
        boolean west = isTank(level.getBlockState(pos.west()));
        return state.setValue(TOP, !isTank(level.getBlockState(pos.above())))
                .setValue(BOTTOM, !isTank(level.getBlockState(pos.below())))
                .setValue(SHAPE, Shape.of(north, east, south, west));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return state.getValue(WINDOWED) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return neighbor.is(this) || super.skipRendering(state, neighbor, direction);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.GLASS_PANE)) {
            Direction face = hit.getDirection();
            if (!canAddGlass(level, pos, state, face)) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(glass(face), true), Block.UPDATE_ALL);
                refreshGroup(level, pos);
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, pos);
        if (stack.is(Items.WATER_BUCKET)) {
            if (group.space() < WaterTankBlockEntity.BUCKET) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.fill(WaterTankBlockEntity.BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.BUCKET)) {
            if (group.amount() < WaterTankBlockEntity.BUCKET) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.drain(WaterTankBlockEntity.BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (group.amount() < 1) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.drain(1);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (stack.is(Items.POTION) && potion != null && potion.is(Potions.WATER)) {
            if (group.space() < 1) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                group.fill(1);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Direction face = hit.getDirection();
        if (!player.isSecondaryUseActive() || !hasGlass(state, face)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(glass(face), false), Block.UPDATE_ALL);
            refreshGroup(level, pos);
            if (!player.getAbilities().instabuild) {
                player.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_PANE));
            }
            level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.6F, 1.2F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this)) {
            int panes = 0;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (state.getValue(glass(direction))) {
                    panes++;
                }
            }
            if (panes > 0) {
                popResource(level, pos, new ItemStack(Items.GLASS_PANE, panes));
            }
            if (!level.isClientSide) {
                for (Direction direction : Direction.values()) {
                    if (isTank(level.getBlockState(pos.relative(direction)))) {
                        refreshGroup(level, pos.relative(direction));
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof WaterTankBlockEntity tank && tank.getWater() > 0 ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, pos);
        if (group.amount() == 0) {
            return 0;
        }
        return 1 + group.amount() * 14 / group.capacity();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterTankBlockEntity(pos, state);
    }

    public static boolean isHeatSource(BlockState state) {
        return state.is(BlockTags.FIRE) || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.LAVA) || CampfireBlock.isLitCampfire(state);
    }

    public static boolean isTank(BlockState state) {
        return state.getBlock() instanceof WaterTankBlock;
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return turnGlass(state, rotation::rotate).setValue(SHAPE, state.getValue(SHAPE).rotate(rotation));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return turnGlass(state, mirror::mirror).setValue(SHAPE, state.getValue(SHAPE).mirror(mirror));
    }

    private static BlockState turnGlass(BlockState state, UnaryOperator<Direction> turn) {
        BlockState result = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            result = result.setValue(glass(turn.apply(direction)), state.getValue(glass(direction)));
        }
        return result;
    }

    public enum Shape implements StringRepresentable {
        NONE, CENTER, NORTH, NORTH_EAST, EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, WEST, NORTH_WEST;

        private static final Shape[] RING = {NORTH, NORTH_EAST, EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, WEST, NORTH_WEST};

        public Shape rotate(Rotation rotation) {
            int index = ring();
            if (index < 0) {
                return this;
            }
            int steps = switch (rotation) {
                case CLOCKWISE_90 -> 2;
                case CLOCKWISE_180 -> 4;
                case COUNTERCLOCKWISE_90 -> 6;
                default -> 0;
            };
            return RING[(index + steps) % RING.length];
        }

        public Shape mirror(Mirror mirror) {
            int index = ring();
            if (index < 0 || mirror == Mirror.NONE) {
                return this;
            }
            int mirrored = mirror == Mirror.LEFT_RIGHT ? (RING.length + 4 - index) % RING.length : (RING.length - index) % RING.length;
            return RING[mirrored];
        }

        private int ring() {
            for (int i = 0; i < RING.length; i++) {
                if (RING[i] == this) {
                    return i;
                }
            }
            return -1;
        }

        public static Shape of(boolean north, boolean east, boolean south, boolean west) {
            if (north && east && south && west) {
                return CENTER;
            }
            if (!north && east && south && west) {
                return NORTH;
            }
            if (north && !east && south && west) {
                return EAST;
            }
            if (north && east && !south && west) {
                return SOUTH;
            }
            if (north && east && south && !west) {
                return WEST;
            }
            if (!north && !west && east && south) {
                return NORTH_WEST;
            }
            if (!north && !east && south && west) {
                return NORTH_EAST;
            }
            if (!south && !east && north && west) {
                return SOUTH_EAST;
            }
            if (!south && !west && north && east) {
                return SOUTH_WEST;
            }
            return NONE;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase();
        }
    }
}
