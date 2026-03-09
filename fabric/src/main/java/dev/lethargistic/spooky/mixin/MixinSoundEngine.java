package dev.lethargistic.spooky.mixin;

import dev.lethargistic.spooky.spook.ModEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
@Environment(EnvType.CLIENT)
public class MixinSoundEngine {
    @Inject(method = "play", at = @At("HEAD"))
    private void onPlay(SoundInstance sound, CallbackInfo ci) {
        if (sound.getLocation().getPath().equals("ambient.cave")) {
            ModEvents.triggerPendingSpooky();
        }
    }
}