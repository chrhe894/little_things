package io.github.chrhe894.potionbag.network;

import io.github.chrhe894.potionbag.menu.PotionBagMenu;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Registers the packets and the server side handlers. */
public final class BagNetworking {
	private BagNetworking() {
	}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(BagActionPayload.TYPE, BagActionPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(QuickUsePayload.TYPE, QuickUsePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BagContentsPayload.TYPE, BagContentsPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(BagActionPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			BagAction action = BagAction.fromId(payload.action());
			// Ignore anything that does not match the menu the player really has open.
			if (action != null && player.containerMenu instanceof PotionBagMenu menu && menu.containerId == payload.containerId()) {
				menu.handleAction(player, action, payload.cell());
			}
		});

		ServerPlayNetworking.registerGlobalReceiver(QuickUsePayload.TYPE, (payload, context) -> {
			QuickAction action = QuickAction.fromId(payload.action());
			if (action != null) {
				QuickUse.handle(context.player(), action);
			}
		});
	}
}
