package net.satisfy.harvestfall.core.registry;

import net.minecraft.world.entity.LivingEntity;
import net.satisfy.foundation.armor.ArmorSet;

public final class ArmorSetRegistry {
    private static ArmorSet battered;

    private ArmorSetRegistry() {
    }

    public static void init() {
        battered = ArmorSet.builder("tooltip.harvestfall.armor.battered_armor")
                .piece(ObjectRegistry.BATTERED_HELMET)
                .piece(ObjectRegistry.BATTERED_CHESTPLATE)
                .piece(ObjectRegistry.BATTERED_LEGGINGS)
                .piece(ObjectRegistry.BATTERED_BOOTS)
                .bonus("tooltip.harvestfall.armor.battered_armor_bonus")
                .register();
    }

    public static boolean hasBatteredBonus(LivingEntity entity) {
        return battered != null && battered.isBonusActive(entity);
    }
}
