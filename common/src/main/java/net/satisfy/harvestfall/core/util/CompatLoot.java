package net.satisfy.harvestfall.core.util;

import dev.architectury.event.events.common.LootEvent;
import dev.architectury.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.item.StewRecipeItem;

import java.util.Set;

public final class CompatLoot {
    private static final Set<String> RAIDERS = Set.of("entities/outlaw", "entities/cinderraider", "entities/ironwarden");
    private static final Set<String> DRINK_MODS = Set.of("brewery", "vinery");
    private static final String STEW_RECIPE_CHEST = "chests/house";

    private CompatLoot() {
    }

    public static void init() {
        LootEvent.MODIFY_LOOT_TABLE.register(CompatLoot::modify);
    }

    private static void modify(ResourceKey<LootTable> key, LootEvent.LootTableModificationContext context, boolean builtin) {
        if (!builtin || !key.location().getNamespace().equals(Harvestfall.MOD_ID)) {
            return;
        }
        if (key.location().getPath().equals(STEW_RECIPE_CHEST) && Platform.isModLoaded(StewRecipeItem.REQUIRED_MOD)) {
            addTable(context, "farm_and_charm_stew_recipe");
        }
        if (!RAIDERS.contains(key.location().getPath())) {
            return;
        }
        for (String mod : DRINK_MODS) {
            if (Platform.isModLoaded(mod)) {
                addTable(context, mod + "_raider_drinks");
            }
        }
    }

    private static void addTable(LootEvent.LootTableModificationContext context, String name) {
        ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("compat/" + name));
        context.addPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(table)));
    }
}
