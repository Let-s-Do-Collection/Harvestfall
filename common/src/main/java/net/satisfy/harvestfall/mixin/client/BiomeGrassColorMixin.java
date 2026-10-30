package net.satisfy.harvestfall.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.harvestfall.client.HarvestfallGrassColor;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(Biome.class)
public abstract class BiomeGrassColorMixin {
    @Unique
    private static final Map<Biome, Boolean> HARVESTFALL$PATCHY = new ConcurrentHashMap<>();
    @Unique
    private static volatile ClientLevel harvestfall$cachedLevel;

    @Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
    private void harvestfall$patchyGrass(double x, double z, CallbackInfoReturnable<Integer> cir) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (level != harvestfall$cachedLevel) {
            HARVESTFALL$PATCHY.clear();
            harvestfall$cachedLevel = level;
        }
        Biome self = (Biome) (Object) this;
        boolean harvestfall = HARVESTFALL$PATCHY.computeIfAbsent(self, biome -> level.registryAccess().registry(Registries.BIOME)
                .flatMap(registry -> registry.getResourceKey(biome))
                .map(key -> key.equals(HarvestfallBiomeKeys.HARVESTFALL) || key.equals(HarvestfallBiomeKeys.HARVESTFALL_RIVER))
                .orElse(false));
        if (harvestfall) {
            cir.setReturnValue(HarvestfallGrassColor.modify(cir.getReturnValue(), x, z));
        }
    }
}
