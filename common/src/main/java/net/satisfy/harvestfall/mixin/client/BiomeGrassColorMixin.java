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

@Mixin(Biome.class)
public abstract class BiomeGrassColorMixin {
    @Unique
    private static final byte HARVESTFALL$UNKNOWN = 0;
    @Unique
    private static final byte HARVESTFALL$PATCHY = 1;
    @Unique
    private static final byte HARVESTFALL$PLAIN = 2;
    @Unique
    private volatile byte harvestfall$patchy = HARVESTFALL$UNKNOWN;

    @Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
    private void harvestfall$patchyGrass(double x, double z, CallbackInfoReturnable<Integer> cir) {
        byte patchy = harvestfall$patchy;
        if (patchy == HARVESTFALL$UNKNOWN) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            Biome self = (Biome) (Object) this;
            boolean harvestfall = level.registryAccess().registry(Registries.BIOME)
                    .flatMap(registry -> registry.getResourceKey(self))
                    .map(key -> key.equals(HarvestfallBiomeKeys.HARVESTFALL) || key.equals(HarvestfallBiomeKeys.HARVESTFALL_RIVER))
                    .orElse(false);
            patchy = harvestfall ? HARVESTFALL$PATCHY : HARVESTFALL$PLAIN;
            harvestfall$patchy = patchy;
        }
        if (patchy == HARVESTFALL$PATCHY) {
            cir.setReturnValue(HarvestfallGrassColor.modify(cir.getReturnValue(), x, z));
        }
    }
}
