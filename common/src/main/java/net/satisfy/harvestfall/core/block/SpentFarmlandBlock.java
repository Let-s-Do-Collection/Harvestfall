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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class SpentFarmlandBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 15.0D, 16.0D);

    public SpentFarmlandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (itemStack.getItem() instanceof ShovelItem) {
            if (!level.isClientSide && level.getBlockState(blockPos.above()).isAir()) {
                BlockState pathState = ObjectRegistry.PARCHED_DIRT_PATH.get().defaultBlockState();
                BlockState placedState = pushEntitiesUp(blockState, pathState, level, blockPos);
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
    protected @NotNull VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState blockState) {
        return true;
    }

    @Override
    public void stepOn(Level level, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (serverLevel.random.nextFloat() < 0.28F) {
                spawnStepParticles(serverLevel, blockPos, blockState);
            }
        }

        super.stepOn(level, blockPos, blockState, entity);
    }

    private static void spawnFlattenParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        for (int particleIndex = 0; particleIndex < 8; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            double offsetY = blockPos.getY() + 0.08D + serverLevel.random.nextDouble() * 0.14D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        }

        for (int particleIndex = 0; particleIndex < 4; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.85D;
            double offsetY = blockPos.getY() + 0.1D + serverLevel.random.nextDouble() * 0.12D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.85D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), offsetX, offsetY, offsetZ, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.12D, blockPos.getZ() + 0.5D, 3, 0.24D, 0.03D, 0.24D, 0.01D);
    }

    private static void spawnStepParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        int hayParticleCount = serverLevel.random.nextFloat() < 0.45F ? 2 : 1;
        int dirtParticleCount = 2 + serverLevel.random.nextInt(3);

        for (int particleIndex = 0; particleIndex < dirtParticleCount; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.8D;
            double offsetY = blockPos.getY() + 0.05D + serverLevel.random.nextDouble() * 0.1D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.8D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.008D, 0.0D, 0.0D);
        }

        for (int particleIndex = 0; particleIndex < hayParticleCount; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.75D;
            double offsetY = blockPos.getY() + 0.06D + serverLevel.random.nextDouble() * 0.08D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.75D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), offsetX, offsetY, offsetZ, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        }

        if (serverLevel.random.nextFloat() < 0.35F) serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.08D, blockPos.getZ() + 0.5D, 1, 0.18D, 0.01D, 0.18D, 0.01D);
    }
}