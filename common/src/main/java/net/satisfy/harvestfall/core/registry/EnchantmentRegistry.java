package net.satisfy.harvestfall.core.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.satisfy.harvestfall.Harvestfall;

public class EnchantmentRegistry {
    public static final ResourceKey<Enchantment> SUNDERING = key("sundering");
    public static final ResourceKey<Enchantment> GEARBREAKER = key("gearbreaker");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Harvestfall.identifier(name));
    }
}
