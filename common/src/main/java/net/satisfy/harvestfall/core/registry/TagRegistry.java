package net.satisfy.harvestfall.core.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.satisfy.harvestfall.Harvestfall;

public final class TagRegistry {
    public static final TagKey<EntityType<?>> PILLAGERS = TagKey.create(Registries.ENTITY_TYPE, Harvestfall.identifier("pillagers"));
    public static final TagKey<Block> TRANSFORMER_CONSUMERS = TagKey.create(Registries.BLOCK, Harvestfall.identifier("transformer_consumers"));

    private TagRegistry() {
    }
}
