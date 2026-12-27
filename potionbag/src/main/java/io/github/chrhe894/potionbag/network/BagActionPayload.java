package io.github.chrhe894.potionbag.network;

import io.github.chrhe894.potionbag.PotionBag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: an action on a cell in the open potion bag screen. The server checks everything. */
public record BagActionPayload(int containerId, int action, int cell) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<BagActionPayload> TYPE = new CustomPacketPayload.Type<>(PotionBag.id("bag_action"));
	public static final StreamCodec<RegistryFriendlyByteBuf, BagActionPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, BagActionPayload::containerId,
		ByteBufCodecs.VAR_INT, BagActionPayload::action,
		ByteBufCodecs.VAR_INT, BagActionPayload::cell,
		BagActionPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
