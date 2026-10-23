package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class ParchedFarmlandBlock extends FarmBlock {

    public ParchedFarmlandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (itemStack.getItem() instanceof HoeItem) {
            if (!level.isClientSide) {
                BlockState farmlandState = net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState().setValue(MOISTURE, 0);
                BlockState placedState = pushEntitiesUp(blockState, farmlandState, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
                spawnDustParticles((ServerLevel) level, blockPos, blockState);
                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(interactionHand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (itemStack.getItem() instanceof ShovelItem) {
            if (!level.isClientSide && level.getBlockState(blockPos.above()).isAir()) {
                BlockState harvestedState = ObjectRegistry.SPENT_FARMLAND.get().defaultBlockState();
                BlockState placedState = pushEntitiesUp(blockState, harvestedState, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
                spawnFlattenParticles((ServerLevel) level, blockPos, blockState);
                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(interactionHand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    @Override
    public void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
    }

    @Override
    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
    }

    @Override
    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(blockState, level, blockPos, block, neighborPos, movedByPiston);

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!neighborPos.equals(blockPos.above())) {
            return;
        }

        if (serverLevel.random.nextFloat() >= 0.18F) {
            return;
        }

        spawnDustParticles(serverLevel, blockPos, blockState);
    }

    @Override
    public void fallOn(Level level, BlockState blockState, BlockPos blockPos, Entity entity, float fallDistance) {
    }

    @Override
    public void stepOn(Level level, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!level.isClientSide && level.random.nextFloat() < 0.18F) {
            spawnDustParticles((ServerLevel) level, blockPos, blockState);
        }

        super.stepOn(level, blockPos, blockState, entity);
    }

    private static void spawnDustParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        for (int particleIndex = 0; particleIndex < 5; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.85D;
            double offsetY = blockPos.getY() + 0.06D + serverLevel.random.nextDouble() * 0.12D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.85D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.08D, blockPos.getZ() + 0.5D, 1, 0.18D, 0.01D, 0.18D, 0.01D);
    }

    private static void spawnFlattenParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        for (int particleIndex = 0; particleIndex < 7; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            double offsetY = blockPos.getY() + 0.08D + serverLevel.random.nextDouble() * 0.14D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.12D, blockPos.getZ() + 0.5D, 2, 0.22D, 0.03D, 0.22D, 0.01D);
    }
}