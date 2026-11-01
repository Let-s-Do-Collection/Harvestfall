package net.satisfy.harvestfall.core.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PersonalLoot {
    private static final int SIZE = 27;
    private final BlockEntity owner;
    private final Map<UUID, SimpleContainer> containers = new HashMap<>();
    @Nullable
    private ResourceKey<LootTable> table;

    public PersonalLoot(BlockEntity owner) {
        this.owner = owner;
    }

    public interface Holder {
        PersonalLoot harvestfall$personalLoot();
    }

    public boolean isActive() {
        return table != null;
    }

    public void setTable(ResourceKey<LootTable> table) {
        this.table = table;
        owner.setChanged();
    }

    public SimpleContainer containerFor(Player player) {
        SimpleContainer container = containers.get(player.getUUID());
        if (container == null) {
            container = create();
            if (table != null && player.level() instanceof ServerLevel level) {
                LootTable loot = level.getServer().reloadableRegistries().getLootTable(table);
                LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(owner.getBlockPos())).withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player).create(LootContextParamSets.CHEST);
                loot.fill(container, params, level.getRandom().nextLong());
            }
            containers.put(player.getUUID(), container);
            owner.setChanged();
        }
        return container;
    }

    private SimpleContainer create() {
        SimpleContainer container = new SimpleContainer(SIZE);
        container.addListener(changed -> owner.setChanged());
        return container;
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        if (table == null) {
            return;
        }
        CompoundTag personal = new CompoundTag();
        personal.putString("Table", table.location().toString());
        ListTag players = new ListTag();
        for (Map.Entry<UUID, SimpleContainer> entry : containers.entrySet()) {
            CompoundTag player = new CompoundTag();
            player.putUUID("Player", entry.getKey());
            NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
            for (int slot = 0; slot < SIZE; slot++) {
                items.set(slot, entry.getValue().getItem(slot));
            }
            ContainerHelper.saveAllItems(player, items, true, registries);
            players.add(player);
        }
        personal.put("Players", players);
        tag.put("PersonalLoot", personal);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        containers.clear();
        if (!tag.contains("PersonalLoot", Tag.TAG_COMPOUND)) {
            table = null;
            return;
        }
        CompoundTag personal = tag.getCompound("PersonalLoot");
        table = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(personal.getString("Table")));
        for (Tag entry : personal.getList("Players", Tag.TAG_COMPOUND)) {
            CompoundTag player = (CompoundTag) entry;
            NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(player, items, registries);
            SimpleContainer container = create();
            for (int slot = 0; slot < SIZE; slot++) {
                container.setItem(slot, items.get(slot));
            }
            containers.put(player.getUUID("Player"), container);
        }
    }
}
