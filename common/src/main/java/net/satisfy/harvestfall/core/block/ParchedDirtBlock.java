package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class ParchedDirtBlock extends Block {
    public ParchedDirtBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (itemStack.getItem() instanceof HoeItem) {
            if (!level.isClientSide && canWorkTop(level, blockPos)) {
                BlockState farmlandState = ObjectRegistry.PARCHED_FARMLAND.get().defaultBlockState().setValue(FarmBlock.MOISTURE, 0);
                BlockState placedState = pushEntitiesUp(blockState, farmlandState, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
                spawnTillParticles((ServerLevel) level, blockPos, blockState);
                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(interactionHand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (itemStack.getItem() instanceof ShovelItem) {
            if (!level.isClientSide && canWorkTop(level, blockPos)) {
                BlockState pathState = ObjectRegistry.PARCHED_DIRT_PATH.get().defaultBlockState();
                BlockState placedState = pushEntitiesUp(blockState, pathState, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
                spawnPathParticles((ServerLevel) level, blockPos, blockState);
                itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(interactionHand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (isWaterBottle(itemStack)) {
            if (!level.isClientSide) {
                BlockState packedMudState = Blocks.PACKED_MUD.defaultBlockState();
                BlockState placedState = pushEntitiesUp(blockState, packedMudState, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.MUD_PLACE, SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.15F);
                level.playSound(null, blockPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 0.95F + level.random.nextFloat() * 0.1F);
                spawnWaterParticles((ServerLevel) level, blockPos, blockState, true);
                consumeHeldItem(player, interactionHand, itemStack, new ItemStack(Items.GLASS_BOTTLE));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (itemStack.is(Items.WATER_BUCKET)) {
            if (!level.isClientSide) {
                BlockState dirtState = Blocks.DIRT.defaultBlockState();
                BlockState placedState = pushEntitiesUp(blockState, dirtState, level, blockPos);
                level.setBlockAndUpdate(blockPos, placedState);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, placedState));
                level.playSound(null, blockPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 0.95F + level.random.nextFloat() * 0.1F);
                level.playSound(null, blockPos, SoundEvents.MUD_PLACE, SoundSource.BLOCKS, 0.9F, 0.9F + level.random.nextFloat() * 0.1F);
                spawnWaterParticles((ServerLevel) level, blockPos, blockState, false);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(interactionHand, new ItemStack(Items.BUCKET));
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

    private static boolean canWorkTop(Level level, BlockPos blockPos) {
        return level.getBlockState(blockPos.above()).isAir();
    }

    private static boolean isWaterBottle(ItemStack itemStack) {
        if (!itemStack.is(Items.POTION)) {
            return false;
        }

        PotionContents potionContents = itemStack.get(DataComponents.POTION_CONTENTS);
        return potionContents != null && potionContents.is(Potions.WATER);
    }

    private static void consumeHeldItem(Player player, InteractionHand interactionHand, ItemStack heldStack, ItemStack remainderStack) {
        if (player.getAbilities().instabuild) {
            return;
        }

        heldStack.shrink(1);

        if (heldStack.isEmpty()) {
            player.setItemInHand(interactionHand, remainderStack);
            return;
        }

        if (!player.getInventory().add(remainderStack)) {
            ItemEntity itemEntity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), remainderStack);
            itemEntity.setPickUpDelay(0);
            player.level().addFreshEntity(itemEntity);
        }
    }

    private static void spawnTillParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        for (int particleIndex = 0; particleIndex < 12; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            double offsetY = blockPos.getY() + 0.1D + serverLevel.random.nextDouble() * 0.25D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.9D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.02D, 0.0D, 0.0D);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.2D, blockPos.getZ() + 0.5D, 5, 0.28D, 0.08D, 0.28D, 0.01D);
    }

    private static void spawnPathParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        for (int particleIndex = 0; particleIndex < 10; particleIndex++) {
            double offsetX = blockPos.getX() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.95D;
            double offsetY = blockPos.getY() + 0.06D + serverLevel.random.nextDouble() * 0.18D;
            double offsetZ = blockPos.getZ() + 0.5D + (serverLevel.random.nextDouble() - 0.5D) * 0.95D;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), offsetX, offsetY, offsetZ, 1, 0.0D, 0.015D, 0.0D, 0.0D);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.12D, blockPos.getZ() + 0.5D, 4, 0.24D, 0.04D, 0.24D, 0.01D);
    }

    private static void spawnWaterParticles(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState, boolean lighterSplash) {
        int splashCount = lighterSplash ? 10 : 18;
        int blockParticleCount = lighterSplash ? 14 : 22;
        double spread = lighterSplash ? 0.35D : 0.45D;

        serverLevel.sendParticles(ParticleTypes.SPLASH, blockPos.getX() + 0.5D, blockPos.getY() + 0.55D, blockPos.getZ() + 0.5D, splashCount, spread, 0.12D, spread, 0.08D);
        serverLevel.sendParticles(ParticleTypes.FALLING_WATER, blockPos.getX() + 0.5D, blockPos.getY() + 0.8D, blockPos.getZ() + 0.5D, splashCount / 2, spread, 0.15D, spread, 0.04D);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), blockPos.getX() + 0.5D, blockPos.getY() + 0.2D, blockPos.getZ() + 0.5D, blockParticleCount, 0.35D, 0.12D, 0.35D, 0.02D);

        if (lighterSplash) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, blockPos.getX() + 0.5D, blockPos.getY() + 0.45D, blockPos.getZ() + 0.5D, 3, 0.18D, 0.05D, 0.18D, 0.01D);
        } else {
            serverLevel.sendParticles(ParticleTypes.CLOUD, blockPos.getX() + 0.5D, blockPos.getY() + 0.3D, blockPos.getZ() + 0.5D, 6, 0.24D, 0.08D, 0.24D, 0.01D);
        }
    }
}