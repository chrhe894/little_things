package io.github.chrhe894.quietpets.mixin;

import io.github.chrhe894.quietpets.PetSoundFilter;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Entry point for all client sounds. Sounds from muted pets are dropped here.
 * {@code play} handles nearby sounds and {@code playDelayed} handles sounds more than 10 blocks away.
 */
@Mixin(SoundManager.class)
public class SoundManagerMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void quietpets$filterPlay(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (PetSoundFilter.shouldSuppress(instance)) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
		}
	}

	@Inject(method = "playDelayed", at = @At("HEAD"), cancellable = true)
	private void quietpets$filterPlayDelayed(SoundInstance instance, int delay, CallbackInfo ci) {
		if (PetSoundFilter.shouldSuppress(instance)) {
			ci.cancel();
		}
	}
}
