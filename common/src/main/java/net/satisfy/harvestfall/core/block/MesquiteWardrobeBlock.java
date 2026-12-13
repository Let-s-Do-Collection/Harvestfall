package net.satisfy.harvestfall.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.block.WardrobeBlock;
import net.satisfy.foundation.block.WardrobeBlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class MesquiteWardrobeBlock extends WardrobeBlock {
    public MesquiteWardrobeBlock(Properties properties, Supplier<? extends BlockEntityType<? extends WardrobeBlockEntity>> blockEntityType) {
        super(properties, blockEntityType);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stored = stack.copyWithCount(1);
        ItemInteractionResult result = super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide() && result.consumesAction()) {
            playEquipSound(level, pos, stored);
        }
        return result;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ItemStack taken = !level.isClientSide() && player.isShiftKeyDown() ? firstStored(level, base(state, pos)) : ItemStack.EMPTY;
        InteractionResult result = super.useWithoutItem(state, level, pos, player, hit);
        if (!taken.isEmpty() && result.consumesAction()) {
            playEquipSound(level, pos, taken);
        }
        return result;
    }

    public static BlockPos base(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }

    private static ItemStack firstStored(Level level, BlockPos basePos) {
        if (level.getBlockEntity(basePos) instanceof WardrobeBlockEntity wardrobe) {
            for (ItemStack stored : wardrobe.getInventory()) {
                if (!stored.isEmpty()) {
                    return stored.copy();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static void playEquipSound(Level level, BlockPos pos, ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armor) {
            level.playSound(null, pos, armor.getMaterial().value().equipSound().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}
