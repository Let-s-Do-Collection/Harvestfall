package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;

@Environment(EnvType.CLIENT)
public final class RobeTextures {
    private static final ResourceLocation SOURCE = ResourceLocation.withDefaultNamespace("textures/entity/villager/type/plains.png");
    private static final float[][] COLORS = {{0.11F, 0.62F, 1.2F}, {0.42F, 0.5F, 1.05F}, {0.97F, 0.58F, 1.05F}, {0.66F, 0.48F, 1.15F}};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[COLORS.length];

    private RobeTextures() {
    }

    public static ResourceLocation get(int variant) {
        int index = Math.floorMod(variant, COLORS.length);
        if (TEXTURES[index] == null) {
            TEXTURES[index] = create(index);
        }
        return TEXTURES[index];
    }

    private static ResourceLocation create(int index) {
        Minecraft minecraft = Minecraft.getInstance();
        try (InputStream stream = minecraft.getResourceManager().open(SOURCE)) {
            NativeImage image = NativeImage.read(stream);
            float[] color = COLORS[index];
            float[] hsb = new float[3];
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int abgr = image.getPixelRGBA(x, y);
                    int alpha = abgr >>> 24;
                    if (alpha == 0) {
                        continue;
                    }
                    Color.RGBtoHSB(abgr & 0xFF, (abgr >> 8) & 0xFF, (abgr >> 16) & 0xFF, hsb);
                    if (hsb[1] < 0.15F) {
                        continue;
                    }
                    int rgb = Color.HSBtoRGB(color[0], color[1], Math.min(1.0F, hsb[2] * color[2]));
                    image.setPixelRGBA(x, y, alpha << 24 | (rgb & 0xFF) << 16 | (rgb & 0xFF00) | (rgb >> 16) & 0xFF);
                }
            }
            ResourceLocation location = Harvestfall.identifier("dynamic/harrower_robe_" + index);
            minecraft.getTextureManager().register(location, new DynamicTexture(image));
            return location;
        } catch (IOException e) {
            return SOURCE;
        }
    }
}
