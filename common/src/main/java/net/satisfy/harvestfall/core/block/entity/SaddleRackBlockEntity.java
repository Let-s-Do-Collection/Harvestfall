package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.SaddleRackBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class SaddleRackBlockEntity extends BlockEntity {
    private static final String SADDLE_KEY = "Saddle";
    private ItemStack saddle = ItemStack.EMPTY;

    public SaddleRackBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.SADDLE_RACK.get(), pos, state);
    }

    public ItemStack getSaddle() {
        if (saddle.isEmpty() && getBlockState().getValue(SaddleRackBlock.SADDLED)) {
            return new ItemStack(Items.SADDLE);
        }
        return saddle;
    }

    public void setSaddle(ItemStack stack) {
        saddle = stack;
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        saddle = ItemStack.parseOptional(registries, tag.getCompound(SADDLE_KEY));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(SADDLE_KEY, saddle.saveOptional(registries));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
