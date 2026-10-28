package net.satisfy.harvestfall.core.registry;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.satisfy.harvestfall.Harvestfall;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

@SuppressWarnings("SameParameterValue")
public class ArmorMaterialRegistry {
    private static final int ENCHANTMENT_VALUE = 15;
    private static final Holder<SoundEvent> EQUIP_SOUND = SoundEvents.ARMOR_EQUIP_NETHERITE;
    private static final float TOUGHNESS = 0.2F;
    private static final float KNOCKBACK_RESISTANCE = 0.1F;

    public static final ArmorMaterial BATTERED = createMaterial("battered", EQUIP_SOUND, () -> Ingredient.of(ObjectRegistry.RUSTY_PLATES.get()));
    public static final ArmorMaterial RAIDER = createLightMaterial("raider", SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER));
    public static final ArmorMaterial TRUESIGHT_GOGGLES = createLightMaterial("truesight_goggles", Holder.direct(SoundEvent.createVariableRangeEvent(Harvestfall.identifier("item.truesight_goggles.equip"))), () -> Ingredient.of(Items.LEATHER));

    private static ArmorMaterial createMaterial(String name, Holder<SoundEvent> equipSound, Supplier<Ingredient> repairSupplier) {
        return register(slots(2, 4, 4, 3, 5), ENCHANTMENT_VALUE, equipSound, TOUGHNESS, KNOCKBACK_RESISTANCE, repairSupplier, List.of(new ArmorMaterial.Layer(Harvestfall.identifier(name), "", false)));
    }

    private static ArmorMaterial createLightMaterial(String name, Holder<SoundEvent> equipSound, Supplier<Ingredient> repairSupplier) {
        return register(slots(1, 1, 1, 1, 1), ENCHANTMENT_VALUE, equipSound, 0.0F, 0.0F, repairSupplier, List.of(new ArmorMaterial.Layer(Harvestfall.identifier(name), "", false)));
    }

    private static ArmorMaterial register(EnumMap<ArmorItem.Type, Integer> health, int enchantValue, Holder<SoundEvent> equipSound, float toughness, float knockback, Supplier<Ingredient> repairSupplier, List<ArmorMaterial.Layer> layers) {
        EnumMap<ArmorItem.Type, Integer> copy = new EnumMap<>(ArmorItem.Type.class);
        copy.putAll(health);
        return new ArmorMaterial(copy, enchantValue, equipSound, repairSupplier, layers, toughness, knockback);
    }

    private static EnumMap<ArmorItem.Type, Integer> slots(int boots, int leggings, int chestplate, int helmet, int body) {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.LEGGINGS, leggings);
        map.put(ArmorItem.Type.CHESTPLATE, chestplate);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.BODY, body);
        return map;
    }
}
