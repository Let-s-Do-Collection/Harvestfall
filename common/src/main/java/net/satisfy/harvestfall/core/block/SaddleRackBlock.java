package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.satisfy.foundation.overlay.BlockNotice;
import org.jetbrains.annotations.NotNull;

public class SaddleRackBlock extends FacingShapeBlock {
    public static final MapCodec<SaddleRackBlock> CODEC = simpleCodec(SaddleRackBlock::new);
    public static final BooleanProperty SADDLED = BooleanProperty.create("saddled");

    public SaddleRackBlock(Properties properties) {
        super(properties, Shapes.or(Block.box(1, 0, 3, 4, 8, 6), Block.box(12, 0, 3, 15, 8, 6), Block.box(1, 0, 10, 4, 8, 13), Block.box(12, 0, 10, 15, 8, 13), Block.box(0, 8, 2, 16, 12, 14)));
        registerDefaultState(defaultBlockState().setValue(SADDLED, false));
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SADDLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(SADDLED, false);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean saddled = state.getValue(SADDLED);
        if (!saddled && stack.is(Items.SADDLE)) {
            if (!level.isClientSide) {
                stack.consume(1, player);
                level.setBlock(pos, state.setValue(SADDLED, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.HORSE_SADDLE, SoundSource.BLOCKS, 1.0F, 1.0F);
                notice(player, pos, Component.translatable("notice.harvestfall.saddle_rack.placed"));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (saddled && stack.isEmpty()) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(SADDLED, false), Block.UPDATE_ALL);
                if (!player.addItem(new ItemStack(Items.SADDLE))) {
                    player.drop(new ItemStack(Items.SADDLE), false);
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
            Block.popResource(level, pos, new ItemStack(Items.SADDLE));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static void notice(Player player, BlockPos pos, Component message) {
        if (player instanceof ServerPlayer serverPlayer) {
            BlockNotice.send(serverPlayer, pos, message);
        }
    }
}
