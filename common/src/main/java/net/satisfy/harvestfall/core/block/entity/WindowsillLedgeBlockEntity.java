package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.WindowsillLedgeBlock;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class WindowsillLedgeBlockEntity extends BlockEntity {
    private static final float WOBBLE_SPRING = 0.25F;
    private static final float WOBBLE_DAMPING = 0.8F;
    private static final float MAX_KNOCK = 12.0F;
    private ItemStack left = ItemStack.EMPTY;
    private ItemStack right = ItemStack.EMPTY;
    private final float[] wobble = new float[2];
    private final float[] previousWobble = new float[2];
    private final float[] wobbleVelocity = new float[2];

    public WindowsillLedgeBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.WINDOWSILL_LEDGE.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WindowsillLedgeBlockEntity ledge) {
        for (int side = 0; side < 2; side++) {
            ledge.previousWobble[side] = ledge.wobble[side];
            ledge.wobbleVelocity[side] = (ledge.wobbleVelocity[side] - ledge.wobble[side] * WOBBLE_SPRING) * WOBBLE_DAMPING;
            ledge.wobble[side] += ledge.wobbleVelocity[side];
        }
    }

    public void knock(boolean leftSide, float strength) {
        wobbleVelocity[leftSide ? 0 : 1] += Math.min(strength, MAX_KNOCK);
    }

    public float getWobble(boolean leftSide, float partialTick) {
        int side = leftSide ? 0 : 1;
        return Mth.lerp(partialTick, previousWobble[side], wobble[side]);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == WindowsillLedgeBlock.EVENT_KNOCK_LEFT || id == WindowsillLedgeBlock.EVENT_KNOCK_RIGHT) {
            knock(id == WindowsillLedgeBlock.EVENT_KNOCK_LEFT, param);
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public ItemStack getPlant(boolean leftSide) {
        return leftSide ? left : right;
    }

    public void setPlant(boolean leftSide, ItemStack stack) {
        if (leftSide) {
            left = stack;
        } else {
            right = stack;
        }
        setChanged();
    }

    public ItemStack takePlant(boolean leftSide) {
        ItemStack taken = getPlant(leftSide);
        setPlant(leftSide, ItemStack.EMPTY);
        return taken;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        left = tag.contains("Left") ? ItemStack.parseOptional(registries, tag.getCompound("Left")) : ItemStack.EMPTY;
        right = tag.contains("Right") ? ItemStack.parseOptional(registries, tag.getCompound("Right")) : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Left", left.saveOptional(registries));
        tag.put("Right", right.saveOptional(registries));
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
