package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.satisfy.harvestfall.Harvestfall;

@Environment(EnvType.CLIENT)
public final class VariantTextures {
    private static final String[] SKINS = {"grey", "pale", "dusk"};
    private final ResourceLocation[][] textures;

    public VariantTextures(String entity, String... outfits) {
        this.textures = new ResourceLocation[outfits.length][SKINS.length];
        for (int outfit = 0; outfit < outfits.length; outfit++) {
            for (int skin = 0; skin < SKINS.length; skin++) {
                this.textures[outfit][skin] = Harvestfall.identifier("textures/entity/" + entity + "/" + outfits[outfit] + "_" + SKINS[skin] + ".png");
            }
        }
    }

    public ResourceLocation get(Entity entity) {
        long bits = entity.getUUID().getMostSignificantBits();
        return this.textures[outfit(entity)][(int) Math.floorMod(bits >>> 32, (long) SKINS.length)];
    }

    public int outfit(Entity entity) {
        return (int) Math.floorMod(entity.getUUID().getMostSignificantBits(), (long) this.textures.length);
    }
}
