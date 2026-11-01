package net.satisfy.harvestfall.mixin.client;

import net.minecraft.client.sounds.MusicManager;
import net.satisfy.harvestfall.client.sound.BigCheeseMusic;
import net.satisfy.harvestfall.client.sound.MineMusic;
import net.satisfy.harvestfall.client.sound.RaidDeckMusic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void harvestfall$holdForOwnMusic(CallbackInfo ci) {
        if (MineMusic.playing() || BigCheeseMusic.playing() || RaidDeckMusic.playing()) {
            ((MusicManager) (Object) this).stopPlaying();
            ci.cancel();
        }
    }
}
