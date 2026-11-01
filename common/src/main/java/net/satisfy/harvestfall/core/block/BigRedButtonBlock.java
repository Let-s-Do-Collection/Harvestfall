package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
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
import net.satisfy.harvestfall.core.world.structure.MineTracker;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.core.world.spawner.RaiderSpawner;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BigRedButtonBlock extends BigButtonBlock {
    public static final MapCodec<BigRedButtonBlock> CODEC = simpleCodec(BigRedButtonBlock::new);

    public BigRedButtonBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(POWERED)) {
            if (player.isCreative() && player.isShiftKeyDown()) {
                if (!level.isClientSide) {
                    setPowered(level, pos, state, false, player);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            press(level, pos, state, player, player.isCreative() || player.isSpectator() ? null : player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static boolean press(Level level, BlockPos pos, BlockState state, @Nullable Entity presser, @Nullable LivingEntity intruder) {
        if (!(state.getBlock() instanceof BigRedButtonBlock) || state.getValue(POWERED)) {
            return false;
        }
        setPowered(level, pos, state, true, presser);
        if (level instanceof ServerLevel serverLevel) {
            Vec3 center = pos.getCenter();
            serverLevel.sendParticles(ParticleTypeRegistry.ELECTRIC_SPARK.get(), center.x, center.y, center.z, 12, 0.25D, 0.25D, 0.25D, 0.15D);
            serverLevel.sendParticles(ParticleTypes.SMOKE, center.x, center.y, center.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
            if (intruder != null && intruder.isAlive() && !RaiderSpawner.hasEnoughHelp(serverLevel, pos)) {
                RaiderSpawner.summonSquad(serverLevel, pos, intruder);
            }
        }
        return true;
    }

    public static void reset(Level level, BlockPos pos, BlockState state, @Nullable Entity entity) {
        if (state.getBlock() instanceof BigRedButtonBlock && state.getValue(POWERED)) {
            setPowered(level, pos, state, false, entity);
        }
    }

    private static void setPowered(Level level, BlockPos pos, BlockState state, boolean powered, @Nullable Entity entity) {
        BlockState updated = state.setValue(POWERED, powered);
        level.setBlock(pos, updated, Block.UPDATE_ALL);
        updateNeighbours(level, pos, updated);
        RappelAnchorBlockEntity.armAround(level, pos, powered);
        if (level instanceof ServerLevel serverLevel && MineTracker.inSteamRoom(serverLevel, pos)) {
            if (powered) {
                AlarmSequence.start(serverLevel, pos);
            } else {
                AlarmSequence.stop(serverLevel, pos);
            }
        }
        level.playSound(null, pos, powered ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF, SoundSource.BLOCKS, 0.8F, powered ? 0.8F : 0.6F);
        level.gameEvent(entity, powered ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) && state.getValue(FACING) == direction ? 15 : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.harvestfall.big_red_button.acronym").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.harvestfall.terminal.creative_only").withStyle(style -> style.withItalic(true).withColor(TextColor.fromRgb(FoundationRarity.ETERNAL.baseColor()))));
    }
}
