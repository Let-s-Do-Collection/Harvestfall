package net.satisfy.harvestfall.core.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;

import java.util.Map;

public final class LegacyIds {
    private static final Map<String, String> RENAMED = Map.ofEntries(
            Map.entry("metal_block", "rusty_metal_block"),
            Map.entry("cut_iron_block", "cut_rusty_metal"),
            Map.entry("cut_iron_stairs", "cut_rusty_metal_stairs"),
            Map.entry("cut_iron_slab", "cut_rusty_metal_slab"),
            Map.entry("metal_door", "rusty_metal_door"),
            Map.entry("iron_ladder", "rusty_ladder"),
            Map.entry("iron_banded_door", "rust_banded_door"),
            Map.entry("locked_iron_banded_door", "locked_rust_banded_door"),
            Map.entry("torch", "raider_torch"),
            Map.entry("thrown_torch", "thrown_raider_torch"),
            Map.entry("arched_window", "rusty_arched_window"),
            Map.entry("candelaber", "candelabra"),
            Map.entry("raver", "raving_pillager"),
            Map.entry("raver_spawn_egg", "raving_pillager_spawn_egg"),
            Map.entry("raider", "outlaw"),
            Map.entry("raider_spawn_egg", "outlaw_spawn_egg")
    );

    private LegacyIds() {
    }

    public static ResourceLocation remap(ResourceLocation id) {
        if (id == null || !id.getNamespace().equals(Harvestfall.MOD_ID)) {
            return id;
        }
        String renamed = RENAMED.get(id.getPath());
        return renamed == null ? id : Harvestfall.identifier(renamed);
    }

    public static <T> ResourceKey<T> remap(ResourceKey<T> key) {
        if (key == null) {
            return null;
        }
        ResourceLocation id = remap(key.location());
        return id == key.location() ? key : ResourceKey.create(key.registryKey(), id);
    }
}
