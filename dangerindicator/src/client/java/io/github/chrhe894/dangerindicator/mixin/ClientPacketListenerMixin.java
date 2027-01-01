package io.github.chrhe894.dangerindicator.mixin;

import io.github.chrhe894.dangerindicator.DangerIndicatorClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hears the game event "no respawn block available", which means the respawn bed is gone. */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Inject(method = "handleGameEvent", at = @At("HEAD"))
	private void dangerindicator$onGameEvent(ClientboundGameEventPacket packet, CallbackInfo ci) {
		if (packet.getEvent() == ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE) {
			DangerIndicatorClient.home().forgetBed();
		}
	}
}
