package net.satisfy.harvestfall.core.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.satisfy.harvestfall.Harvestfall;
import org.jetbrains.annotations.NotNull;

public class BatteredHorseArmorItem extends AnimalArmorItem {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/horse/armor/horse_armor_battered.png");

    public BatteredHorseArmorItem(Properties properties) {
        super(ArmorMaterials.IRON, BodyType.EQUESTRIAN, false, properties);
    }

    @Override
    public @NotNull ResourceLocation getTexture() {
        return TEXTURE;
    }
}
