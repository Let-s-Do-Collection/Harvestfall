package net.satisfy.harvestfall.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MailBoxBlockEntity extends BlockEntity {
    public static final ResourceKey<LootTable> FARM_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("mailbox/farm"));
    private static final float SPRING = 0.09F;
    private static final float DAMPING = 0.78F;
    private static final float BOUNCE = 0.35F;
    private static final float SHAKE_DECAY = 0.82F;

    private boolean open;
    private ItemStack item = ItemStack.EMPTY;
    @Nullable
    private ResourceKey<LootTable> lootTable;
    private long lootSeed;
    private boolean placed;
    private boolean looted;
    private float openness;
    private float prevOpenness;
    private float openVelocity;
    private float shake;
    private float prevShake;
    private float hop;
    private float prevHop;
    private boolean hadItem;
    private boolean animated;

    public MailBoxBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.MAILBOX.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, MailBoxBlockEntity mailbox) {
        if (!mailbox.animated) {
            mailbox.animated = true;
            mailbox.openness = mailbox.open ? 1.0F : 0.0F;
            mailbox.hadItem = !mailbox.item.isEmpty();
        }
        mailbox.prevOpenness = mailbox.openness;
        mailbox.prevShake = mailbox.shake;
        mailbox.prevHop = mailbox.hop;

        float goal = mailbox.open ? 1.0F : 0.0F;
        mailbox.openVelocity = (mailbox.openVelocity + (goal - mailbox.openness) * SPRING) * DAMPING;
        mailbox.openness += mailbox.openVelocity;
        if (mailbox.openness < 0.0F) {
            if (mailbox.openVelocity < -0.05F) {
                mailbox.shake = Math.max(mailbox.shake, Math.min(1.0F, -mailbox.openVelocity * 4.0F));
            }
            mailbox.openness = 0.0F;
            mailbox.openVelocity = -mailbox.openVelocity * BOUNCE;
        }

        boolean hasItem = !mailbox.item.isEmpty();
        if (hasItem && !mailbox.hadItem) {
            mailbox.shake = Math.max(mailbox.shake, 0.6F);
            mailbox.hop = 1.0F;
        }
        mailbox.hadItem = hasItem;

        mailbox.shake = mailbox.shake < 0.01F ? 0.0F : mailbox.shake * SHAKE_DECAY;
        mailbox.hop = mailbox.hop < 0.01F ? 0.0F : mailbox.hop * 0.75F;
    }

    public float getOpenness(float partialTick) {
        return this.prevOpenness + (this.openness - this.prevOpenness) * partialTick;
    }

    public float getOpenVelocity() {
        return this.openVelocity;
    }

    public float getShake(float partialTick) {
        return this.prevShake + (this.shake - this.prevShake) * partialTick;
    }

    public float getHop(float partialTick) {
        return this.prevHop + (this.hop - this.prevHop) * partialTick;
    }

    public boolean isOpen() {
        return this.open;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public void setLootTable(ResourceKey<LootTable> lootTable, long seed) {
        this.lootTable = lootTable;
        this.lootSeed = seed;
        setChanged();
    }

    public void markPlaced() {
        this.placed = true;
        setChanged();
    }

    public void setOpen(boolean open, @Nullable Player player) {
        if (open) {
            unpackLoot(player);
        }
        this.open = open;
        sync();
    }

    public void setItem(ItemStack item) {
        this.item = item;
        sync();
    }

    public ItemStack takeItem() {
        ItemStack taken = this.item;
        this.item = ItemStack.EMPTY;
        sync();
        return taken;
    }

    private void unpackLoot(@Nullable Player player) {
        if (this.looted || this.placed || !(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        ResourceKey<LootTable> key = this.lootTable != null ? this.lootTable : FARM_LOOT;
        long seed = this.lootTable != null ? this.lootSeed : serverLevel.getRandom().nextLong();
        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(key);
        this.lootTable = null;
        this.looted = true;
        LootParams.Builder params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition));
        if (player != null) {
            params.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
        }
        List<ItemStack> loot = table.getRandomItems(params.create(LootContextParamSets.CHEST), seed);
        if (this.item.isEmpty() && !loot.isEmpty()) {
            this.item = loot.getFirst();
        }
    }

    private void sync() {
        setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.open = tag.getBoolean("Open");
        this.item = tag.contains("Item") ? ItemStack.parseOptional(registries, tag.getCompound("Item")) : ItemStack.EMPTY;
        this.lootTable = tag.contains("LootTable") ? ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(tag.getString("LootTable"))) : null;
        this.lootSeed = tag.getLong("LootTableSeed");
        this.placed = tag.getBoolean("Placed");
        this.looted = tag.getBoolean("Looted");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Open", this.open);
        if (!this.item.isEmpty()) {
            tag.put("Item", this.item.save(registries));
        }
        tag.putBoolean("Placed", this.placed);
        tag.putBoolean("Looted", this.looted);
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.location().toString());
            tag.putLong("LootTableSeed", this.lootSeed);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Open", this.open);
        if (!this.item.isEmpty()) {
            tag.put("Item", this.item.save(registries));
        }
        return tag;
    }
}
