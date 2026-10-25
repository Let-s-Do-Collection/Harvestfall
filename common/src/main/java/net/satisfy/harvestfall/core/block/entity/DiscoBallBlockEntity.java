package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class DiscoBallBlockEntity extends BlockEntity {
    public static boolean motif;
    private Mood mood = Mood.PARTY;

    public DiscoBallBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.DISCO_BALL.get(), pos, state);
    }

    public Mood getMood() {
        return this.mood;
    }

    public void setMood(Mood mood) {
        if (this.mood == mood) {
            return;
        }
        this.mood = mood;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.mood = Mood.byName(tag.getString("Mood"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Mood", this.mood.getSerializedName());
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Mood", this.mood.getSerializedName());
        return tag;
    }

    public enum Mood implements StringRepresentable {
        PARTY, ALERT, STAR, WIN;

        public static Mood byName(String name) {
            for (Mood mood : values()) {
                if (mood.getSerializedName().equals(name)) {
                    return mood;
                }
            }
            return PARTY;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
