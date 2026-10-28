package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.rarity.FoundationRarity;
import net.satisfy.harvestfall.core.block.entity.RappelAnchorBlockEntity;
import net.satisfy.harvestfall.core.redstone.AlarmSequence;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BigBlueButtonBlock extends BigButtonBlock {
    public static final MapCodec<BigBlueButtonBlock> CODEC = simpleCodec(BigBlueButtonBlock::new);
    private static final int RELEASE_DELAY = 20;

    public BigBlueButtonBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(POWERED)) {
            return InteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel serverLevel) {
            press(serverLevel, pos, state, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void press(ServerLevel level, BlockPos pos, BlockState state, @Nullable Entity presser) {
        level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, RELEASE_DELAY);
        List<BlockPos> redButtons = new ArrayList<>();
        for (BlockPos other : AlarmSequence.areaAbove(pos)) {
            BlockState otherState = level.getBlockState(other);
            if (otherState.getBlock() instanceof BigRedButtonBlock && otherState.getValue(POWERED)) {
                redButtons.add(other.immutable());
            }
        }
        for (BlockPos redButton : redButtons) {
            BigRedButtonBlock.reset(level, redButton, level.getBlockState(redButton), presser);
        }
        AlarmSequence.stopAbove(level, pos);
        RappelAnchorBlockEntity.armAround(level, pos, false);
        Vec3 center = pos.getCenter();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 8, 0.2D, 0.2D, 0.2D, 0.1D);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.8F, 1.2F);
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.6F, 1.4F);
        level.gameEvent(presser, GameEvent.BLOCK_ACTIVATE, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED)) {
            return;
        }
        level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.8F, 0.9F);
        level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.harvestfall.big_blue_button.acronym").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.harvestfall.terminal.creative_only").withStyle(style -> style.withItalic(true).withColor(TextColor.fromRgb(FoundationRarity.ETERNAL.baseColor()))));
    }
}
