package net.satisfy.harvestfall.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.core.util.LegacyIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> {
    @Shadow
    public abstract ResourceKey<? extends Registry<T>> key();

    @ModifyVariable(method = {"get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;", "getHolder(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;", "containsKey(Lnet/minecraft/resources/ResourceLocation;)Z"}, at = @At("HEAD"), argsOnly = true)
    private ResourceLocation harvestfall_remapLegacyId(ResourceLocation id) {
        return LegacyIds.remap(this.key(), id);
    }

    @ModifyVariable(method = {"get(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;", "getHolder(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;", "containsKey(Lnet/minecraft/resources/ResourceKey;)Z"}, at = @At("HEAD"), argsOnly = true)
    private ResourceKey<T> harvestfall_remapLegacyKey(ResourceKey<T> key) {
        return LegacyIds.remap(key);
    }
}
