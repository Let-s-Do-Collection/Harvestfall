package net.satisfy.harvestfall.core.util;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;

import java.util.Map;

public final class LegacyIds {
    private static final Map<String, String> RENAMES = Map.of("cellar_brick", "dustclay_brick", "cellar_door", "iron_banded_door");
    private static final String MARKER = "cellar_";

    private LegacyIds() {
    }

    public static ResourceLocation remap(ResourceKey<? extends Registry<?>> registry, ResourceLocation id) {
        if (id == null || !id.getPath().contains(MARKER) || !Harvestfall.MOD_ID.equals(id.getNamespace()) || !(registry.equals(Registries.BLOCK) || registry.equals(Registries.ITEM) || registry.equals(Registries.BLOCK_ENTITY_TYPE))) {
            return id;
        }
        String path = id.getPath();
        for (Map.Entry<String, String> rename : RENAMES.entrySet()) {
            path = path.replace(rename.getKey(), rename.getValue());
        }
        return path.equals(id.getPath()) ? id : ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path);
    }

    @SuppressWarnings("unchecked")
    public static <T> ResourceKey<T> remap(ResourceKey<T> key) {
        if (key == null || !key.location().getPath().contains(MARKER) || !Harvestfall.MOD_ID.equals(key.location().getNamespace())) {
            return key;
        }
        ResourceLocation id = remap(ResourceKey.createRegistryKey(key.registry()), key.location());
        return id == key.location() ? key : ResourceKey.create((ResourceKey<? extends Registry<T>>) (Object) ResourceKey.createRegistryKey(key.registry()), id);
    }
}
