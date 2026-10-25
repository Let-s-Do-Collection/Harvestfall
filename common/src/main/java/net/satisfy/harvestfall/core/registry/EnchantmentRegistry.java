package net.satisfy.harvestfall.core.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.satisfy.harvestfall.Harvestfall;

public class EnchantmentRegistry {
    public static final ResourceKey<Enchantment> SUNDERING = key("sundering");
    public static final ResourceKey<Enchantment> GEARBREAKER = key("gearbreaker");
    public static final ResourceKey<Enchantment> TRUESIGHT = key("truesight");
    public static final ResourceKey<Enchantment> RAIDBREAKER = key("raidbreaker");

    public static boolean hasTruesight(Player player) {
        return player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(TRUESIGHT)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, player.getItemBySlot(EquipmentSlot.HEAD)) > 0)
                .orElse(false);
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Harvestfall.identifier(name));
    }
}
