package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class CoarseParchedDirtBlock extends Block {
    public CoarseParchedDirtBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (itemStack.getItem() instanceof HoeItem) {
            return convert(ObjectRegistry.PARCHED_DIRT.get().defaultBlockState(), SoundEvents.HOE_TILL, itemStack, blockState, level, blockPos, player, interactionHand);
        }

        if (itemStack.getItem() instanceof ShovelItem) {
            return convert(ObjectRegistry.PARCHED_DIRT_PATH.get().defaultBlockState(), SoundEvents.SHOVEL_FLATTEN, itemStack, blockState, level, blockPos, player, interactionHand);
        }

        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    private static ItemInteractionResult convert(BlockState targetState, SoundEvent sound, ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand) {
        if (!level.getBlockState(blockPos.above()).isAir()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide) {
            BlockState placedState = pushEntitiesUp(blockState, targetState, level, blockPos);
            level.setBlockAndUpdate(blockPos, placedState);
            level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
            level.playSound(null, blockPos, sound, SoundSource.BLOCKS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
            itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(interactionHand));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
