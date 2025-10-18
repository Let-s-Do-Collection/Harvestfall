package net.satisfy.harvestfall.core.registry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.item.Item;
import net.satisfy.harvestfall.client.model.armor.DustwatchBootsModel;
import net.satisfy.harvestfall.client.model.armor.DustwatchChestplateModel;
import net.satisfy.harvestfall.client.model.armor.DustwatchHelmetModel;
import net.satisfy.harvestfall.client.model.armor.DustwatchLeggingsModel;

import java.util.HashMap;
import java.util.Map;

public class ArmorRegistry {
    private static final Map<Item, DustwatchHelmetModel<?>> models = new HashMap<>();
    private static final Map<Item, DustwatchChestplateModel<?>> chestplateModels = new HashMap<>();
    private static final Map<Item, DustwatchLeggingsModel<?>> leggingsModels = new HashMap<>();
    private static final Map<Item, DustwatchBootsModel<?>> bootsModels = new HashMap<>();

    public static Model getHatModel(Item item, ModelPart baseHead) {
        EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
        DustwatchHelmetModel<?> model = models.computeIfAbsent(item, key -> {
            if (key == ObjectRegistry.DUSTWATCH_HELMET.get()) {
                return new DustwatchHelmetModel<>(modelSet.bakeLayer(DustwatchHelmetModel.LAYER_LOCATION));
            } else {
                return null;
            }
        });

        assert model != null;
        model.copyHead(baseHead);
        model.setVerticalOffset(-22F);
        return model;
    }

    public static Model getChestplateModel(Item item, ModelPart body, ModelPart leftArm, ModelPart rightArm) {
        DustwatchChestplateModel<?> model = chestplateModels.computeIfAbsent(item, key -> {
            if (key == ObjectRegistry.DUSTWATCH_CHESTPLATE.get()) {
                return new DustwatchChestplateModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(DustwatchChestplateModel.LAYER_LOCATION));
            } else {
                return null;
            }
        });

        assert model != null;
        model.copyBody(body, leftArm, rightArm);

        return model;
    }

    public static Model getLeggingsModel(Item item, ModelPart rightLeg, ModelPart leftLeg) {
        DustwatchLeggingsModel<?> model = leggingsModels.computeIfAbsent(item, key -> {
            if (key == ObjectRegistry.DUSTWATCH_LEGGINGS.get()) {
                return new DustwatchLeggingsModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(DustwatchLeggingsModel.LAYER_LOCATION));
            } else {
                return null;
            }
        });

        assert model != null;
        model.copyLegs(rightLeg, leftLeg);

        return model;
    }

    public static Model getBootsModel(Item item, ModelPart rightLeg, ModelPart leftLeg) {
        DustwatchBootsModel<?> model = bootsModels.computeIfAbsent(item, key -> {
            if (key == ObjectRegistry.DUSTWATCH_BOOTS.get()) {
                return new DustwatchBootsModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(DustwatchBootsModel.LAYER_LOCATION));
            } else {
                return null;
            }
        });

        assert model != null;
        model.copyLegs(rightLeg, leftLeg);

        return model;
    }
}
