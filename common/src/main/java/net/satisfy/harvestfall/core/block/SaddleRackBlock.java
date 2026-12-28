package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.SaddleRackBlockEntity;
import org.jetbrains.annotations.NotNull;

public class SaddleRackBlock extends FacingShapeBlock implements EntityBlock {
    public static final MapCodec<SaddleRackBlock> CODEC = simpleCodec(SaddleRackBlock::new);
    public static final BooleanProperty SADDLED = BooleanProperty.create("saddled");
    public static final EnumProperty<Look> LOOK = EnumProperty.create("look", Look.class);
    public static final TagKey<Item> SADDLES = TagKey.create(Registries.ITEM, Harvestfall.identifier("saddles"));

    public SaddleRackBlock(Properties properties) {
        super(properties, Shapes.or(Block.box(1, 0, 3, 4, 8, 6), Block.box(12, 0, 3, 15, 8, 6), Block.box(1, 0, 10, 4, 8, 13), Block.box(12, 0, 10, 15, 8, 13), Block.box(0, 8, 2, 16, 12, 14)));
        registerDefaultState(defaultBlockState().setValue(SADDLED, false).setValue(LOOK, Look.SADDLE));
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SADDLED, LOOK);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(SADDLED, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SaddleRackBlockEntity(pos, state);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean saddled = state.getValue(SADDLED);
        if (!saddled && stack.is(SADDLES)) {
            if (!level.isClientSide) {
                ItemStack saddle = stack.copyWithCount(1);
                stack.consume(1, player);
                level.setBlock(pos, state.setValue(SADDLED, true).setValue(LOOK, Look.of(saddle)), Block.UPDATE_ALL);
                store(level, pos, saddle);
                level.playSound(null, pos, SoundEvents.HORSE_SADDLE, SoundSource.BLOCKS, 1.0F, 1.0F);
                notice(player, pos, Component.translatable("notice.harvestfall.saddle_rack.placed"));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (saddled && stack.isEmpty()) {
            if (!level.isClientSide) {
                ItemStack saddle = getSaddle(level, pos).copy();
                level.setBlock(pos, state.setValue(SADDLED, false).setValue(LOOK, Look.SADDLE), Block.UPDATE_ALL);
                store(level, pos, ItemStack.EMPTY);
                if (!player.addItem(saddle)) {
                    player.drop(saddle, false);
                }
                level.playSound(null, pos, SoundEvents.HORSE_SADDLE, SoundSource.BLOCKS, 1.0F, 0.8F);
                notice(player, pos, Component.translatable("notice.harvestfall.saddle_rack.taken"));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(SADDLED)) {
            Block.popResource(level, pos, getSaddle(level, pos).copy());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    public static ItemStack getSaddle(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SaddleRackBlockEntity rack ? rack.getSaddle() : new ItemStack(Items.SADDLE);
    }

    private static void store(Level level, BlockPos pos, ItemStack saddle) {
        if (level.getBlockEntity(pos) instanceof SaddleRackBlockEntity rack) {
            rack.setSaddle(saddle);
        }
    }

    private static void notice(Player player, BlockPos pos, Component message) {
        if (player instanceof ServerPlayer serverPlayer) {
            BlockNotice.send(serverPlayer, pos, message);
        }
    }

    public enum Look implements StringRepresentable {
        SADDLE("saddle", ResourceLocation.withDefaultNamespace("saddle")),
        GRIFFIN("griffin", ResourceLocation.fromNamespaceAndPath("griffins", "griffin_saddle")),
        DOUBLE("double", ResourceLocation.fromNamespaceAndPath("griffins", "double_saddle"));

        private final String name;
        private final ResourceLocation item;

        Look(String name, ResourceLocation item) {
            this.name = name;
            this.item = item;
        }

        public static Look of(ItemStack stack) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            for (Look look : values()) {
                if (look.item.equals(id)) {
                    return look;
                }
            }
            return SADDLE;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}
