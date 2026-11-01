package net.satisfy.harvestfall.core.util;

import dev.architectury.event.events.common.LootEvent;
import dev.architectury.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.satisfy.harvestfall.Harvestfall;

import java.util.Set;

public final class CompatLoot {
    private static final Set<String> RAIDERS = Set.of("entities/raider", "entities/cinderraider", "entities/ironwarden");
    private static final Set<String> DRINK_MODS = Set.of("brewery", "vinery");

    private CompatLoot() {
    }

    public static void init() {
        LootEvent.MODIFY_LOOT_TABLE.register(CompatLoot::modify);
    }

    private static void modify(ResourceKey<LootTable> key, LootEvent.LootTableModificationContext context, boolean builtin) {
        if (!builtin || !key.location().getNamespace().equals(Harvestfall.MOD_ID) || !RAIDERS.contains(key.location().getPath())) {
            return;
        }
        for (String mod : DRINK_MODS) {
            if (Platform.isModLoaded(mod)) {
                ResourceKey<LootTable> drinks = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("compat/" + mod + "_raider_drinks"));
                context.addPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(drinks)));
            }
        }
    }
}
