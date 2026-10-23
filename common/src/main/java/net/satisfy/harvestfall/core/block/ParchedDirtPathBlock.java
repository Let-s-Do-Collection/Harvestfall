package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class ParchedDirtPathBlock extends DirtPathBlock {

    public ParchedDirtPathBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (itemStack.getItem() instanceof HoeItem) {
            if (!level.isClientSide) {
                BlockState parchedDirt = ObjectRegistry.PARCHED_DIRT.get().defaultBlockState();
                BlockState placedState = pushEntitiesUp(blockState, parchedDirt, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.15F);
                spawnDustParticles((ServerLevel) level, blockPos, blockState);
                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(interactionHand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    @Override
    public void stepOn(Level level, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!level.isClientSide && level.random.nextFloat() < 0.35F) spawnDustParticles((ServerLevel) level, blockPos, blockState);
        super.stepOn(level, blockPos, blockState, entity);
    }

    private static void spawnDustParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        for (int particleIndex = 0; particleIndex < 6; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            double offsetY = blockPos.getY() + 0.05D + serverLevel.random.nextDouble() * 0.12D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        }
        serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.1D, blockPos.getZ() + 0.5D, 2, 0.25D, 0.02D, 0.25D, 0.01D);
    }
}