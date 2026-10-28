package net.satisfy.harvestfall.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.foundation.rarity.FoundationRarity;
import net.satisfy.harvestfall.core.block.entity.RappelAnchorBlockEntity;
import net.satisfy.harvestfall.core.block.entity.RappelTriggerBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RappelTriggerBlock extends BaseEntityBlock {
    public static final MapCodec<RappelTriggerBlock> CODEC = simpleCodec(RappelTriggerBlock::new);
    public static final BooleanProperty AMBUSH = BooleanProperty.create("ambush");
    private static final int GROUP_RANGE = 3;

    public RappelTriggerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AMBUSH, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof Player player && player.isCreative() ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected @NotNull VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof Player player) || player.isSpectator()) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof RappelTriggerBlockEntity trigger)) {
            return;
        }
        boolean ambush = state.getValue(AMBUSH);
        long time = level.getGameTime();
        if (ambush ? !trigger.fireAmbush(time) : !trigger.fire()) {
            return;
        }
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-GROUP_RANGE, -1, -GROUP_RANGE), pos.offset(GROUP_RANGE, 1, GROUP_RANGE))) {
            if (level.getBlockEntity(near) instanceof RappelTriggerBlockEntity neighbour) {
                if (ambush) {
                    neighbour.fireAmbush(time);
                } else {
                    neighbour.fire();
                }
            }
        }
        RappelAnchorBlockEntity.triggerAround(level, pos, ambush);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative() || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            boolean ambush = !state.getValue(AMBUSH);
            level.setBlock(pos, state.setValue(AMBUSH, ambush), Block.UPDATE_ALL);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, pos, Component.translatable(ambush ? "notice.harvestfall.rappel_trigger.ambush" : "notice.harvestfall.rappel_trigger.button"));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AMBUSH);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RappelTriggerBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.harvestfall.terminal.creative_only").withStyle(style -> style.withItalic(true).withColor(TextColor.fromRgb(FoundationRarity.ETERNAL.baseColor()))));
    }
}
