package net.satisfy.harvestfall.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.harvestfall.client.HarvestfallGrassColor;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class BiomeGrassColorMixin {
    @Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
    private void harvestfall$patchyGrass(double x, double z, CallbackInfoReturnable<Integer> cir) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Biome self = (Biome) (Object) this;
        boolean harvestfall = level.registryAccess().registry(Registries.BIOME)
                .flatMap(registry -> registry.getResourceKey(self))
                .map(key -> key.equals(HarvestfallBiomeKeys.HARVESTFALL) || key.equals(HarvestfallBiomeKeys.HARVESTFALL_RIVER))
                .orElse(false);
        if (harvestfall) {
            cir.setReturnValue(HarvestfallGrassColor.modify(cir.getReturnValue(), x, z));
        }
    }
}
